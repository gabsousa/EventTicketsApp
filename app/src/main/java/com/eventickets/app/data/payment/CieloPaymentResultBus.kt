package com.eventickets.app.data.payment

import kotlinx.coroutines.channels.Channel

/**
 * Ponte corrotina entre [CieloResponseActivity] (que recebe o callback da Cielo via Intent)
 * e [CieloPaymentGateway] (que está suspenso aguardando o resultado).
 *
 * Usa CONFLATED para descartar resultados obsoletos de pagamentos anteriores interrompidos —
 * só o resultado mais recente importa, e há no máximo um pagamento em voo ao mesmo tempo
 * (garantido pela ViewModel).
 */
class CieloPaymentResultBus {
    val resultChannel = Channel<String>(Channel.CONFLATED)
}
