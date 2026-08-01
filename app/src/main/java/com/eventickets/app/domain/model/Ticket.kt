package com.eventickets.app.domain.model

import java.time.LocalDateTime

/**
 * Ingresso emitido após uma compra bem-sucedida. É o que aparece na aba "Meus ingressos".
 */
data class Ticket(
    val id: String,
    val orderId: String,
    val eventTitle: String,
    val eventDateTime: LocalDateTime,
    val venue: String,
    val ticketTypeName: String,
    val qrCodeContent: String,
    val purchasedAt: LocalDateTime,
)
