package com.eventickets.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventDto(
    val id: String,
    val title: String,
    val description: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    val venue: String = "",
    val city: CityDto,
    @SerialName("date_time") val dateTime: String,
    val category: String = "OTHER",
    @SerialName("from_price_cents") val fromPriceCents: Long = 0,
    val featured: Boolean = false,
)
