package com.eventickets.app.data.mapper

import com.eventickets.app.data.remote.firebase.dto.EventDto
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventCategory
import com.eventickets.app.domain.model.Money
import java.time.LocalDateTime

/**
 * Fronteira anticorrupção: `EventDto` (Firestore) nunca vaza para o domínio — só [Event].
 */
fun EventDto.toDomain(): Event = Event(
    id = id,
    name = title,
    description = description,
    city = City(id = city, name = city, state = state),
    venue = venue,
    address = address,
    category = category.toEventCategory(),
    dateTime = date?.toLocalDateTime() ?: LocalDateTime.MIN,
    endDateTime = endDate?.toLocalDateTime() ?: LocalDateTime.MIN,
    price = Money(priceCents),
    currency = currency,
    imageUrl = imageUrl,
    featured = featured,
    availableTickets = availableTickets,
)

private fun String.toEventCategory(): EventCategory =
    runCatching { EventCategory.valueOf(uppercase()) }.getOrDefault(EventCategory.OTHER)
