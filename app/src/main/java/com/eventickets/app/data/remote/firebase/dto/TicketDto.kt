package com.eventickets.app.data.remote.firebase.dto

import com.google.firebase.Timestamp

/**
 * Espelha o documento `tickets/{ticketId}` no Cloud Firestore. Todos os campos têm default
 * (exigido pelo `toObject<TicketDto>()` do Firestore, que desserializa via construtor sem
 * argumentos).
 */
data class TicketDto(
    val ticketId: String = "",
    val userId: String = "",
    val eventId: String = "",
    val eventTitle: String = "",
    val city: String = "",
    val venue: String = "",
    val eventDate: Timestamp? = null,
    val quantity: Int = 0,
    val unitPriceCents: Long = 0,
    val totalPriceCents: Long = 0,
    val currency: String = "",
    val purchaseDate: Timestamp? = null,
    val status: String = "",
    val qrCode: String = "",
    val cancelledAt: Timestamp? = null,
)
