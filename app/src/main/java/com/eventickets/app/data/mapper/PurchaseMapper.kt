package com.eventickets.app.data.mapper

import com.eventickets.app.data.local.entity.PurchaseEntity
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.Purchase

fun Purchase.toEntity(): PurchaseEntity = PurchaseEntity(
    purchaseId = purchaseId,
    userId = userId,
    eventId = eventId,
    eventName = eventName,
    city = city,
    venue = venue,
    eventDateEpoch = eventDate.toEpoch(),
    quantity = quantity,
    unitPriceCents = unitPrice.cents,
    totalPriceCents = totalPrice.cents,
    purchaseDateEpoch = purchaseDate.toEpoch(),
    status = status,
    qrCode = qrCode,
)

fun PurchaseEntity.toDomain(): Purchase = Purchase(
    purchaseId = purchaseId,
    userId = userId,
    eventId = eventId,
    eventName = eventName,
    city = city,
    venue = venue,
    eventDate = eventDateEpoch.toLocalDateTime(),
    quantity = quantity,
    unitPrice = Money(unitPriceCents),
    totalPrice = Money(totalPriceCents),
    purchaseDate = purchaseDateEpoch.toLocalDateTime(),
    status = status,
    qrCode = qrCode,
)
