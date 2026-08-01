package com.eventickets.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TicketTypeDto(
    val id: String,
    @SerialName("event_id") val eventId: String,
    val name: String,
    val description: String = "",
    @SerialName("price_cents") val priceCents: Long,
    val available: Int,
    @SerialName("max_per_order") val maxPerOrder: Int = 6,
)
