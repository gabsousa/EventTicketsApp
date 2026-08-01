package com.eventickets.app.presentation.ticket

import com.eventickets.app.core.ui.UiText

data class TicketUi(
    val id: String,
    val eventTitle: String,
    val dateText: String,
    val venueText: String,
    val ticketTypeName: String,
    val qrCodeContent: String,
)

data class TicketUiState(
    val isLoading: Boolean = false,
    val selectedCityName: String? = null,
    val tickets: List<TicketUi> = emptyList(),
    val errorMessage: UiText? = null,
) {
    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && tickets.isEmpty()
}

sealed interface TicketEvent {
    data object Retry : TicketEvent
    data object CityClicked : TicketEvent
}

sealed interface TicketEffect {
    data object OpenCityPicker : TicketEffect
}
