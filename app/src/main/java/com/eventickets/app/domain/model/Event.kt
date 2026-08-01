package com.eventickets.app.domain.model

import java.time.LocalDateTime

enum class EventCategory { MUSIC, SPORTS, THEATER, STANDUP, FESTIVAL, OTHER }

/**
 * Um evento vendável no catálogo. Modelado pensando em uma futura API REST — todo campo
 * aqui pertence exclusivamente ao evento (nada de estoque de tipos de ingresso, que é uma
 * decisão de venda/checkout modelada separadamente em [TicketType]).
 *
 * `dateTime`/`endDateTime` já chegam combinados (data + hora) neste nível: a fonte de dados
 * (hoje `assets/events.json`, futuramente uma API) é quem lida com campos separados de
 * data/hora — ver `EventJsonDto` — o domínio trabalha só com o tipo já pronto para uso.
 */
data class Event(
    val id: String,
    val name: String,
    val description: String,
    val city: City,
    val venue: String,
    val address: String,
    val category: EventCategory,
    val dateTime: LocalDateTime,
    val endDateTime: LocalDateTime,
    val price: Money,
    val currency: String,
    val imageUrl: String,
    val featured: Boolean,
    val availableTickets: Int,
)
