package com.eventickets.app.data.remote.firebase.dto

import com.google.firebase.Timestamp

/**
 * Espelha o documento `events/{eventId}` no Cloud Firestore. Todos os campos têm default
 * (exigido pelo `toObject<EventDto>()` do Firestore, que desserializa via construtor sem
 * argumentos).
 */
data class EventDto(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val city: String = "",
    val state: String = "",
    val venue: String = "",
    val address: String = "",
    val date: Timestamp? = null,
    val endDate: Timestamp? = null,
    val priceCents: Long = 0,
    val currency: String = "",
    val imageUrl: String = "",
    val featured: Boolean = false,
    val availableTickets: Int = 0,
)
