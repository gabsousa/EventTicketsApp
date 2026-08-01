package com.eventickets.app.domain.model

import java.time.LocalDateTime

/**
 * Uma linha do "carrinho": um tipo de ingresso e a quantidade escolhida pelo usuário.
 */
data class TicketSelection(
    val ticketType: TicketType,
    val quantity: Int,
) {
    val subtotal: Money get() = ticketType.price * quantity
}

/**
 * Conjunto de seleções que compõem uma compra, junto dos dados do evento necessários
 * para emitir os ingressos após o pagamento.
 *
 * As regras de "total"/"quantidade" moram no domínio, nunca na tela.
 */
data class Cart(
    val eventId: String,
    val eventTitle: String,
    val venue: String,
    val city: String,
    val eventDateTime: LocalDateTime,
    val selections: List<TicketSelection>,
) {
    val total: Money = selections.fold(Money.ZERO) { acc, item -> acc + item.subtotal }
    val totalItems: Int = selections.sumOf { it.quantity }
    val isEmpty: Boolean = totalItems == 0
}
