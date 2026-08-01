package com.eventickets.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChargeRequestDto(
    @SerialName("event_id") val eventId: String,
    val items: List<ChargeItemDto>,
    val method: String,
    @SerialName("card_token") val cardToken: String? = null,
    @SerialName("buyer_email") val buyerEmail: String,
)

@Serializable
data class ChargeItemDto(
    @SerialName("ticket_type_id") val ticketTypeId: String,
    val quantity: Int,
)

@Serializable
data class ChargeResponseDto(
    val status: String,
    @SerialName("transaction_id") val transactionId: String? = null,
    @SerialName("paid_amount_cents") val paidAmountCents: Long = 0,
    @SerialName("decline_reason") val declineReason: String? = null,
    val tickets: List<TicketDto> = emptyList(),
)

@Serializable
data class TicketDto(
    val id: String,
    @SerialName("order_id") val orderId: String,
    @SerialName("event_title") val eventTitle: String,
    @SerialName("event_date_time") val eventDateTime: String,
    val venue: String,
    val city: String = "",
    @SerialName("ticket_type_name") val ticketTypeName: String,
    @SerialName("qr_code") val qrCode: String,
    @SerialName("purchased_at") val purchasedAt: String,
)
