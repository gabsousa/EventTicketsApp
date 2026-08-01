package com.eventickets.app.domain.model

/**
 * Um tipo/lote de ingresso vendável dentro de um evento (ex.: "Pista", "VIP").
 */
data class TicketType(
    val id: String,
    val eventId: String,
    val name: String,
    val description: String,
    val price: Money,
    val available: Int,
    val maxPerOrder: Int,
) {
    val isSoldOut: Boolean get() = available <= 0
}
