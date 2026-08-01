package com.eventickets.app.data.mapper

import com.eventickets.app.data.local.datasource.dto.EventJsonDto
import com.eventickets.app.data.local.entity.EventEntity
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventCategory
import com.eventickets.app.domain.model.Money
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Fronteira anticorrupção em duas etapas: JSON -> Entity -> Domain (nunca JSON -> Domain
 * direto, e nunca Entity usada como Domain Model — ver `docs/ARCHITECTURE.md`).
 *
 * `city`/`state` guardados separadamente na Entity, mas `events.json` só tem o nome da
 * cidade — [CITY_STATES] resolve a UF a partir do nome. É uma simplificação deliberada da
 * fase "só JSON local": numa API REST futura, o estado viria pronto no payload e esta tabela
 * simplesmente deixaria de ser necessária (mudança isolada neste arquivo).
 */
fun EventJsonDto.toEntity(): EventEntity = EventEntity(
    id = id,
    name = name,
    description = description,
    city = city,
    state = CITY_STATES[city].orEmpty(),
    venue = venue,
    address = address,
    category = category,
    dateEpoch = combine(date, startTime).toEpoch(),
    endDateEpoch = combine(date, endTime).toEpoch(),
    priceCents = price,
    currency = currency,
    imageUrl = imageUrl,
    featured = featured,
    availableTickets = availableTickets,
)

fun EventEntity.toDomain(): Event = Event(
    id = id,
    name = name,
    description = description,
    city = City(id = city, name = city, state = state),
    venue = venue,
    address = address,
    category = category.toEventCategory(),
    dateTime = dateEpoch.toLocalDateTime(),
    endDateTime = endDateEpoch.toLocalDateTime(),
    price = Money(priceCents),
    currency = currency,
    imageUrl = imageUrl,
    featured = featured,
    availableTickets = availableTickets,
)

private fun String.toEventCategory(): EventCategory =
    runCatching { EventCategory.valueOf(uppercase()) }.getOrDefault(EventCategory.OTHER)

private fun combine(date: String, time: String): LocalDateTime =
    LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time))

private val CITY_STATES = mapOf(
    "São Paulo" to "SP",
    "Rio de Janeiro" to "RJ",
    "Campinas" to "SP",
    "Curitiba" to "PR",
    "Belo Horizonte" to "MG",
)
