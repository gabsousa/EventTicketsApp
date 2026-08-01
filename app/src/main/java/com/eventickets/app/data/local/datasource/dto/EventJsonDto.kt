package com.eventickets.app.data.local.datasource.dto

import kotlinx.serialization.Serializable

/**
 * Formato exato de cada item em `assets/events.json`. Deliberadamente "achatado" e com
 * `date`/`startTime`/`endTime` separados — é assim que uma API REST tende a modelar esses
 * campos, e é exatamente por isso que este DTO existe: quando `events.json` virar uma
 * chamada HTTP, este mesmo formato (ou muito perto dele) tende a ser o corpo da resposta.
 * Nada além deste arquivo precisa saber que o formato é "assim".
 */
@Serializable
data class EventJsonDto(
    val id: String,
    val name: String,
    val description: String,
    val city: String,
    val venue: String,
    val address: String,
    val category: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val price: Long,
    val currency: String,
    val imageUrl: String,
    val featured: Boolean,
    val availableTickets: Int,
)
