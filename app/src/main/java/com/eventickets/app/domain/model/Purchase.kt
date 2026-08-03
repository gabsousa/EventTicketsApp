package com.eventickets.app.domain.model

import java.time.LocalDateTime

/**
 * Uma compra realizada pelo usuário dentro do aplicativo. É o que aparece na aba "Meus
 * ingressos" — representa a TRANSAÇÃO (um evento, uma quantidade, um preço total), não um
 * ingresso físico por unidade.
 *
 * Propositalmente NÃO carrega nada específico de gateway de pagamento (NSU, TID, código de
 * autorização, adquirente, terminal...). Esses dados pertencem ao gateway, não ao domínio do
 * app — ver [PaymentInfo] e o comentário em `docs/ARCHITECTURE.md` sobre essa decisão.
 *
 * `venue` não está na lista de campos original do pedido, mas foi mantido aqui porque a tela
 * de ingressos já existente (`TicketCard`) exibe o local do evento — sem esse campo seria
 * necessário alterar a UI, o que o requisito pede para evitar.
 */
data class Purchase(
    val purchaseId: String,
    val userId: String,
    val eventId: String,
    val eventName: String,
    val city: String,
    val venue: String,
    val eventDate: LocalDateTime,
    val quantity: Int,
    val unitPrice: Money,
    val totalPrice: Money,
    val purchaseDate: LocalDateTime,
    val status: PurchaseStatus,
    val qrCode: String,
    val cancelledAt: LocalDateTime? = null,
)
