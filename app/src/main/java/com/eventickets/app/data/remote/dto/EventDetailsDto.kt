package com.eventickets.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventDetailsDto(
    val event: EventDto,
    @SerialName("ticket_types") val ticketTypes: List<TicketTypeDto> = emptyList(),
)
