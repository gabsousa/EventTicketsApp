package com.eventickets.app.domain.model

import java.time.LocalDateTime

enum class EventCategory { MUSIC, SPORTS, THEATER, STANDUP, FESTIVAL, OTHER }

data class Event(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val venue: String,
    val city: City,
    val dateTime: LocalDateTime,
    val category: EventCategory,
    val fromPrice: Money,
    val isFeatured: Boolean,
)
