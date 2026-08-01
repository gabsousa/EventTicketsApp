package com.eventickets.app.data.mapper

import com.eventickets.app.data.local.entity.TicketEntity
import com.eventickets.app.data.remote.dto.TicketDto
import com.eventickets.app.domain.model.Ticket
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Conversões de/para o modelo de domínio [Ticket].
 * Concentra a (des)serialização de data para epoch usada pelo Room.
 */
private val zone: ZoneId = ZoneId.systemDefault()

fun LocalDateTime.toEpoch(): Long = atZone(zone).toInstant().toEpochMilli()

fun Long.toLocalDateTime(): LocalDateTime =
    LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(this), zone)

fun TicketDto.toEntity(): TicketEntity = TicketEntity(
    id = id,
    orderId = orderId,
    eventTitle = eventTitle,
    eventDateTimeEpoch = parse(eventDateTime).toEpoch(),
    venue = venue,
    ticketTypeName = ticketTypeName,
    qrCodeContent = qrCode,
    purchasedAtEpoch = parse(purchasedAt).toEpoch(),
)

fun TicketEntity.toDomain(): Ticket = Ticket(
    id = id,
    orderId = orderId,
    eventTitle = eventTitle,
    eventDateTime = eventDateTimeEpoch.toLocalDateTime(),
    venue = venue,
    ticketTypeName = ticketTypeName,
    qrCodeContent = qrCodeContent,
    purchasedAt = purchasedAtEpoch.toLocalDateTime(),
)

private fun parse(raw: String): LocalDateTime =
    runCatching { LocalDateTime.parse(raw) }.getOrDefault(LocalDateTime.now())
