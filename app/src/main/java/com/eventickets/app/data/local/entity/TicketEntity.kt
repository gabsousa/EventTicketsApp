package com.eventickets.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representação persistida do ingresso. Guardamos data/hora como epoch millis (Long),
 * o tipo mais estável para Room, convertendo para LocalDateTime só no mapper.
 */
@Entity(tableName = "tickets")
data class TicketEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val eventTitle: String,
    val eventDateTimeEpoch: Long,
    val venue: String,
    val ticketTypeName: String,
    val qrCodeContent: String,
    val purchasedAtEpoch: Long,
)
