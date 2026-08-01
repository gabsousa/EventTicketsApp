package com.eventickets.app.data.payment

import com.eventickets.app.core.network.safeApiCall
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.remote.api.EventTicketsApi
import com.eventickets.app.data.remote.dto.ChargeItemDto
import com.eventickets.app.data.remote.dto.ChargeRequestDto
import com.eventickets.app.data.remote.dto.ChargeResponseDto
import com.eventickets.app.domain.gateway.PaymentGateway
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.PaymentRequest

/**
 * Adaptador que implementa a porta [PaymentGateway] sobre o backend próprio.
 *
 * Para plugar Cielo/Stripe/PagSeguro, basta criar outra implementação desta interface e
 * trocá-la no módulo Koin — nada nas camadas de domínio/apresentação muda (Open/Closed +
 * Dependency Inversion).
 */
class RemotePaymentGateway(
    private val api: EventTicketsApi,
) : PaymentGateway {

    override suspend fun charge(request: PaymentRequest): Resource<PaymentConfirmation> {
        val body = ChargeRequestDto(
            eventId = request.cart.eventId,
            items = request.cart.selections.map {
                ChargeItemDto(ticketTypeId = it.ticketType.id, quantity = it.quantity)
            },
            method = request.method.name,
            cardToken = request.cardToken,
            buyerEmail = request.buyerEmail,
        )

        return when (val result = safeApiCall { api.charge(body) }) {
            is Resource.Failure -> result
            is Resource.Success -> result.data.toConfirmation(request)
        }
    }

    private fun ChargeResponseDto.toConfirmation(
        request: PaymentRequest,
    ): Resource<PaymentConfirmation> = when {
        status.equals("APPROVED", ignoreCase = true) && transactionId != null ->
            Resource.Success(
                PaymentConfirmation(
                    transactionId = transactionId,
                    method = request.method,
                    paidAmount = Money(paidAmountCents),
                ),
            )
        status.equals("CANCELLED", ignoreCase = true) ->
            Resource.Failure(AppError.PaymentCancelled)
        else ->
            Resource.Failure(AppError.PaymentDeclined(declineReason))
    }
}
