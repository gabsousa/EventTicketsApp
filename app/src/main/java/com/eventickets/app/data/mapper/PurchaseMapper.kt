package com.eventickets.app.data.mapper

import com.eventickets.app.data.remote.firebase.dto.TicketDto
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.Purchase
import com.eventickets.app.domain.model.PurchaseStatus
import java.time.LocalDateTime

fun TicketDto.toDomain(): Purchase = Purchase(
    purchaseId = ticketId,
    userId = userId,
    eventId = eventId,
    eventName = eventTitle,
    city = city,
    venue = venue,
    eventDate = eventDate?.toLocalDateTime() ?: LocalDateTime.MIN,
    quantity = quantity,
    unitPrice = Money(unitPriceCents),
    totalPrice = Money(totalPriceCents),
    purchaseDate = purchaseDate?.toLocalDateTime() ?: LocalDateTime.MIN,
    status = runCatching { PurchaseStatus.valueOf(status) }.getOrDefault(PurchaseStatus.PURCHASED),
    qrCode = qrCode,
    cancelledAt = cancelledAt?.toLocalDateTime(),
)

fun Purchase.toDto(): TicketDto = TicketDto(
    ticketId = purchaseId,
    userId = userId,
    eventId = eventId,
    eventTitle = eventName,
    city = city,
    venue = venue,
    eventDate = eventDate.toTimestamp(),
    quantity = quantity,
    unitPriceCents = unitPrice.cents,
    totalPriceCents = totalPrice.cents,
    currency = "BRL",
    purchaseDate = purchaseDate.toTimestamp(),
    status = status.name,
    qrCode = qrCode,
    cancelledAt = cancelledAt?.toTimestamp(),
)
