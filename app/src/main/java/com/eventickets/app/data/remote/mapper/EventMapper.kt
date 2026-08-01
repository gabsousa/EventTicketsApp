package com.eventickets.app.data.remote.mapper

import com.eventickets.app.data.remote.dto.CityDto
import com.eventickets.app.data.remote.dto.EventDetailsDto
import com.eventickets.app.data.remote.dto.EventDto
import com.eventickets.app.data.remote.dto.TicketTypeDto
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventCategory
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.TicketType
import java.time.LocalDateTime

/**
 * Fronteira anticorrupção: DTO (formato do backend) -> modelo de domínio (formato do app).
 * Mantê-los separados permite o backend evoluir sem quebrar o domínio, e vice-versa.
 */
fun CityDto.toDomain() = City(id = id, name = name, state = state)

fun EventDto.toDomain(): Event = Event(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    venue = venue,
    city = city.toDomain(),
    dateTime = parseDateTime(dateTime),
    category = category.toEventCategory(),
    fromPrice = Money(fromPriceCents),
    isFeatured = featured,
)

fun TicketTypeDto.toDomain(): TicketType = TicketType(
    id = id,
    eventId = eventId,
    name = name,
    description = description,
    price = Money(priceCents),
    available = available,
    maxPerOrder = maxPerOrder,
)

fun EventDetailsDto.toDomain(): EventDetails = EventDetails(
    event = event.toDomain(),
    ticketTypes = ticketTypes.map(TicketTypeDto::toDomain),
)

private fun String.toEventCategory(): EventCategory =
    runCatching { EventCategory.valueOf(uppercase()) }.getOrDefault(EventCategory.OTHER)

private fun parseDateTime(raw: String): LocalDateTime =
    runCatching { LocalDateTime.parse(raw) }.getOrDefault(LocalDateTime.now())
