package com.eventickets.app.data.payment

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.eventickets.app.BuildConfig
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.payment.dto.CieloErrorResponseDto
import com.eventickets.app.data.payment.dto.CieloItemDto
import com.eventickets.app.data.payment.dto.CieloOrderResponseDto
import com.eventickets.app.data.payment.dto.CieloPaymentRequestDto
import com.eventickets.app.domain.gateway.PaymentGateway
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.PaymentMethod
import com.eventickets.app.domain.model.PaymentRequest
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class CieloPaymentGateway(
    private val context: Context,
    private val resultBus: CieloPaymentResultBus,
) : PaymentGateway {

    // explicitNulls=false: omite campos nulos (ex: email ausente) em vez de "email": null.
    // encodeDefaults=true: sempre inclui campos com valor default (ex: "installments": 0),
    // pois o exemplo oficial da Cielo sempre traz esse campo — omiti-lo causa
    // code=2 "Parâmetros inválidos: Json inválido" no Emulador Cielo.
    @OptIn(ExperimentalSerializationApi::class)
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    override suspend fun charge(request: PaymentRequest): Resource<PaymentConfirmation> {
        Log.d(TAG, "=== charge() iniciado ===")

        // Abre a janela em que uma resposta em order://response é aceita — fora dela,
        // CieloResponseActivity descarta qualquer callback recebido (ver CieloPaymentResultBus).
        resultBus.beginAwaiting()
        try {
            return chargeWhileAwaiting(request)
        } finally {
            resultBus.endAwaiting()
        }
    }

    private suspend fun chargeWhileAwaiting(request: PaymentRequest): Resource<PaymentConfirmation> {
        // Verifica se o emulador está instalado (requer <queries> no manifest para Android 11+).
        val isInstalled = runCatching {
            context.packageManager.getPackageInfo(CIELO_PACKAGE, PackageManager.GET_ACTIVITIES)
        }.isSuccess
        Log.d(TAG, "Emulador Cielo ($CIELO_PACKAGE) instalado: $isInstalled")

        val requestJson = buildRequestJson(request)
        Log.d(TAG, "Request JSON: ${requestJson.maskCieloCredentials()}")

        val base64 = Base64.encodeToString(requestJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        Log.d(TAG, "Deep link: lio://payment?request=<${base64.length} chars>&urlCallback=order://response")

        try {
            val deepLink = "lio://payment?request=$base64&urlCallback=order://response"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Log.d(TAG, "startActivity() OK — aguardando callback da Cielo (timeout: ${PAYMENT_TIMEOUT_MS / 1000}s)...")
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "ActivityNotFoundException: nenhum app resolve lio://payment. Emulador instalado=$isInstalled", e)
            return Resource.Failure(
                AppError.PaymentDeclined(
                    "Emulador Cielo não encontrado (scheme lio:// não resolvido). " +
                        "Instale o APK do emulador e selecione 'Deep Link' na tela inicial.",
                ),
            )
        } catch (e: Exception) {
            Log.e(TAG, "Exceção inesperada ao chamar startActivity(): ${e::class.simpleName}", e)
            return Resource.Failure(AppError.PaymentDeclined("Erro ao abrir a Cielo: ${e.message}"))
        }

        val responseJson = withTimeoutOrNull(PAYMENT_TIMEOUT_MS) {
            Log.d(TAG, "Corrotina suspensa — aguardando canal resultBus...")
            resultBus.resultChannel.receive()
        }

        if (responseJson == null) {
            Log.e(TAG, "Timeout de ${PAYMENT_TIMEOUT_MS / 1000}s atingido sem resposta da Cielo.")
            return Resource.Failure(AppError.PaymentDeclined("Tempo de resposta esgotado. Tente novamente."))
        }

        Log.d(TAG, "Resposta recebida: $responseJson")
        return parseResponse(responseJson, request.method)
    }

    /**
     * accessToken/clientID nunca devem aparecer em log, nem em debug — um logcat capturado
     * (bug report, dispositivo com apps de leitura de log) vazaria credenciais reais da
     * integração Cielo. Substitui pelo valor real conhecido do próprio [BuildConfig], então
     * funciona independente de mudanças futuras no formato do JSON serializado.
     */
    private fun String.maskCieloCredentials(): String {
        var masked = this
        if (BuildConfig.CIELO_ACCESS_TOKEN.isNotBlank()) {
            masked = masked.replace(BuildConfig.CIELO_ACCESS_TOKEN, "***")
        }
        if (BuildConfig.CIELO_CLIENT_ID.isNotBlank()) {
            masked = masked.replace(BuildConfig.CIELO_CLIENT_ID, "***")
        }
        return masked
    }

    private fun buildRequestJson(request: PaymentRequest): String {
        val dto = CieloPaymentRequestDto(
            accessToken = BuildConfig.CIELO_ACCESS_TOKEN,
            clientID = BuildConfig.CIELO_CLIENT_ID,
            reference = UUID.randomUUID().toString(),
            email = request.buyerEmail.takeIf { it.isNotBlank() },
            // Conforme documentação Cielo LIO: 0 = à vista; 2+ = número de parcelas.
            installments = if (request.method == PaymentMethod.CREDIT_CARD && request.installments > 1) {
                request.installments
            } else {
                0
            },
            items = request.cart.selections.map { selection ->
                CieloItemDto(
                    name = selection.ticketType.name,
                    quantity = selection.quantity,
                    sku = selection.ticketType.id,
                    unitOfMeasure = "unidade",
                    unitPrice = selection.ticketType.price.cents.toInt(),
                )
            },
            paymentCode = request.toCieloPaymentCode(),
            value = request.cart.total.cents.toString(),
        )
        return json.encodeToString(dto)
    }

    private fun parseResponse(responseJson: String, method: PaymentMethod): Resource<PaymentConfirmation> {
        // Tenta interpretar como resposta de sucesso primeiro.
        return try {
            val order = json.decodeFromString<CieloOrderResponseDto>(responseJson)
            Log.d(TAG, "Parse de sucesso: id=${order.id}, status=${order.status}, price=${order.price}, payments=${order.payments.size}")
            val transactionId = order.payments.firstOrNull()?.id
                ?.takeIf { it.isNotEmpty() }
                ?: order.id
            Resource.Success(
                PaymentConfirmation(
                    transactionId = transactionId,
                    method = method,
                    paidAmount = Money(order.price),
                ),
            )
        } catch (successEx: Exception) {
            Log.w(TAG, "Não é resposta de sucesso (${successEx::class.simpleName}): ${successEx.message}")
            // Fallback: interpreta como resposta de erro/cancelamento.
            try {
                val error = json.decodeFromString<CieloErrorResponseDto>(responseJson)
                Log.e(TAG, "Erro Cielo: code=${error.code}, reason='${error.reason}'")
                when (error.code) {
                    1 -> Resource.Failure(AppError.PaymentCancelled)
                    4 -> Resource.Failure(AppError.Unauthorized)
                    else -> Resource.Failure(AppError.PaymentDeclined(error.reason.ifBlank { null }))
                }
            } catch (errorEx: Exception) {
                Log.e(TAG, "Falha ao interpretar resposta de erro (${errorEx::class.simpleName}): ${errorEx.message}. JSON bruto: $responseJson")
                Resource.Failure(AppError.Unknown("Resposta inválida da Cielo: $responseJson"))
            }
        }
    }

    /**
     * Códigos conforme o manual de integração da Cielo LIO
     * (https://developercielo.github.io/manual/cielo-lio): CREDITO_PARCELADO_LOJA é o
     * parcelamento sem juros custeado pela loja; DEBITO_AVISTA é o único código de débito.
     */
    private fun PaymentRequest.toCieloPaymentCode(): String = when (method) {
        PaymentMethod.CREDIT_CARD -> if (installments > 1) "CREDITO_PARCELADO_LOJA" else "CREDITO_AVISTA"
        PaymentMethod.DEBIT_CARD -> "DEBITO_AVISTA"
        PaymentMethod.PIX -> "PIX"
    }

    private companion object {
        const val TAG = "CieloGateway"
        const val CIELO_PACKAGE = "com.ads.lio.uriappclient"
        const val PAYMENT_TIMEOUT_MS = 300_000L // 5 minutos
    }
}
