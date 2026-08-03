package com.eventickets.app.domain.model

import java.time.LocalDateTime

/**
 * Representação desacoplada da resposta de um gateway de pagamento (Cielo Smart, Stripe,
 * PagSeguro...). Existe para dar um formato comum e estável a qualquer [PaymentGateway]
 * que a app venha a integrar, sem obrigar o domínio a conhecer o vocabulário de nenhum
 * provedor específico.
 *
 * DECISÃO ARQUITETURAL — por que este modelo NÃO é persistido hoje:
 * [Purchase]/`TicketDto` guardam apenas o que pertence ao aplicativo (evento, quantidade,
 * preço, status, QR code). Campos de gateway (NSU, TID, código de autorização, adquirente,
 * terminal) NUNCA entram nessas classes — eles mudam de formato a cada provedor e vazariam
 * um detalhe de infraestrutura de pagamento para o domínio/Firestore, violando Clean
 * Architecture e amarrando o schema do banco a um fornecedor específico.
 *
 * Por ora só existe para deixar a arquitetura pronta: quando a integração com a Cielo Smart
 * acontecer, [PaymentGateway.charge] poderá passar a devolver (ou logar) um [PaymentInfo]
 * junto da [PaymentConfirmation] — sem exigir nenhuma mudança em [Purchase], no Firestore, nos
 * use cases de compra ou nas telas. Mais detalhes em `docs/ARCHITECTURE.md`.
 */
data class PaymentInfo(
    val provider: String,
    val transactionId: String,
    val authorizationCode: String?,
    val status: String,
    val createdAt: LocalDateTime,
)
