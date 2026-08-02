package com.eventickets.app.presentation.payment

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.util.Log
import androidx.activity.ComponentActivity
import com.eventickets.app.data.payment.CieloPaymentResultBus
import org.koin.android.ext.android.inject

class CieloResponseActivity : ComponentActivity() {

    private val resultBus: CieloPaymentResultBus by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate() — intent: action=${intent.action} data=${intent.data}")
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Log.d(TAG, "onNewIntent() — action=${intent.action} data=${intent.data}")
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        if (Intent.ACTION_VIEW != intent.action) {
            Log.w(TAG, "Action inesperada '${intent.action}'. Esperado ACTION_VIEW. Encerrando.")
            finish()
            return
        }

        val responseBase64 = intent.data?.getQueryParameter("response")
        if (responseBase64 == null) {
            Log.e(TAG, "Parâmetro 'response' ausente no URI: ${intent.data}. Encerrando.")
            finish()
            return
        }

        Log.d(TAG, "Base64 recebido (${responseBase64.length} chars): ${responseBase64.take(60)}…")

        val responseJson = try {
            String(Base64.decode(responseBase64, Base64.DEFAULT), Charsets.UTF_8)
        } catch (e: Exception) {
            Log.e(TAG, "Falha ao decodificar Base64: ${e.message}", e)
            finish()
            return
        }

        Log.d(TAG, "JSON decodificado: $responseJson")

        // trySend é não bloqueante e sempre bem-sucedido em um canal CONFLATED.
        val result = resultBus.resultChannel.trySend(responseJson)
        Log.d(TAG, "trySend → $result. Encerrando CieloResponseActivity.")
        finish()
    }

    private companion object {
        const val TAG = "CieloResponse"
    }
}
