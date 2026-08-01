package com.eventickets.app.presentation.eventdetails

import androidx.compose.runtime.Immutable
import com.eventickets.app.core.ui.UiText

/** Cabeçalho do evento, já formatado para exibição. */
@Immutable
data class EventHeaderUi(
    val title: String,
    val imageUrl: String,
    val dateText: String,
    val venueText: String,
    val description: String,
)

/** Uma linha de tipo de ingresso com a quantidade escolhida e regras de habilitação. */
@Immutable
data class TicketRowUi(
    val id: String,
    val name: String,
    val description: String,
    val priceText: String,
    val quantity: Int,
    val canIncrement: Boolean,
    val canDecrement: Boolean,
    val isSoldOut: Boolean,
    val availabilityText: String,
)

@Immutable
data class EventDetailsUiState(
    val isLoading: Boolean = false,
    val header: EventHeaderUi? = null,
    val ticketRows: List<TicketRowUi> = emptyList(),
    val totalText: String = "",
    val totalItems: Int = 0,
    val errorMessage: UiText? = null,
) {
    val canCheckout: Boolean get() = totalItems > 0
}

sealed interface EventDetailsEvent {
    data object Retry : EventDetailsEvent
    data object BackClicked : EventDetailsEvent
    data class IncrementTicket(val ticketTypeId: String) : EventDetailsEvent
    data class DecrementTicket(val ticketTypeId: String) : EventDetailsEvent
    data object CheckoutClicked : EventDetailsEvent
}

sealed interface EventDetailsEffect {
    data object OpenPayment : EventDetailsEffect
    data object NavigateBack : EventDetailsEffect
}
