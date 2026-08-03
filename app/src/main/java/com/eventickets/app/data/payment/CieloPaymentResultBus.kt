package com.eventickets.app.data.payment

import kotlinx.coroutines.channels.Channel

/**
 * Ponte corrotina entre [CieloResponseActivity] (que recebe o callback da Cielo via Intent)
 * e [CieloPaymentGateway] (que está suspenso aguardando o resultado).
 *
 * Usa CONFLATED para descartar resultados obsoletos de pagamentos anteriores interrompidos —
 * só o resultado mais recente importa, e há no máximo um pagamento em voo ao mesmo tempo
 * (garantido pela ViewModel).
 *
 * `order://response` é um scheme customizado: o Android não verifica quem enviou a Intent, então
 * qualquer app instalado (ou o próprio usuário via `adb`) poderia, em tese, abrir essa URI com uma
 * resposta de sucesso forjada. [awaitingResult] é o gate contra isso — [CieloResponseActivity] só
 * consegue entregar um resultado a [CieloPaymentGateway] enquanto ele estiver de fato aguardando
 * uma cobrança que ele mesmo iniciou (ver [beginAwaiting]/[endAwaiting]); fora dessa janela, a
 * resposta é descartada. Isso não elimina o risco por completo — dentro da janela de uma cobrança
 * legítima em andamento, uma resposta forjada ainda pode competir em uma corrida com o terminal
 * real da Cielo — mas reduz a superfície de ataque de "a qualquer momento" para "só durante um
 * pagamento que o próprio usuário iniciou". A mitigação completa exigiria validar o pagamento
 * diretamente com a Cielo no backend antes de emitir o ingresso.
 */
class CieloPaymentResultBus {
    val resultChannel = Channel<String>(Channel.CONFLATED)

    @Volatile
    private var awaitingResult = false

    /** Chamado por [CieloPaymentGateway.charge] antes de abrir o app da Cielo. */
    fun beginAwaiting() {
        resultChannel.tryReceive() // descarta qualquer resultado obsoleto/forjado já acumulado
        awaitingResult = true
    }

    /** Chamado por [CieloPaymentGateway.charge] ao terminar de aguardar (sucesso, erro ou timeout). */
    fun endAwaiting() {
        awaitingResult = false
    }

    /**
     * Chamado por [CieloResponseActivity] ao receber o callback da Cielo.
     * Só encaminha a resposta se houver de fato uma cobrança aguardando; caso contrário, descarta
     * silenciosamente. Retorna se a resposta foi encaminhada, para fins de log.
     */
    fun offerResult(rawJson: String): Boolean =
        awaitingResult && resultChannel.trySend(rawJson).isSuccess
}
