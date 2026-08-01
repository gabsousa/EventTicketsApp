package com.eventickets.app.presentation.ticket

import androidx.compose.runtime.Immutable
import com.eventickets.app.core.ui.UiText
import com.eventickets.app.core.ui.cityLabel

@Immutable
data class TicketUi(
    val id: String,
    val eventTitle: String,
    val dateText: String,
    val venueText: String,
    val cityText: String,
    val ticketTypeName: String,
    val qrCodeContent: String,
)

enum class TicketTab(val label: String) {
    ACTIVE("Ativos"),
    ENDED("Encerrados"),
}

@Immutable
data class TicketUiState(
    val isLoading: Boolean = false,
    val selectedCityName: String? = null,
    val selectedTab: TicketTab = TicketTab.ACTIVE,
    val activeTickets: List<TicketUi> = emptyList(),
    val endedTickets: List<TicketUi> = emptyList(),
    val errorMessage: UiText? = null,
) {
    /** Rótulo exibido no [FilterHeader][com.eventickets.app.core.designsystem.component.FilterHeader]. */
    val cityLabel: String
        get() = cityLabel(selectedCityName)

    /** Lista da aba atualmente selecionada — a tela nunca decide qual lista mostrar. */
    val visibleTickets: List<TicketUi>
        get() = when (selectedTab) {
            TicketTab.ACTIVE -> activeTickets
            TicketTab.ENDED -> endedTickets
        }

    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && visibleTickets.isEmpty()
}

sealed interface TicketEvent {
    data object Retry : TicketEvent
    data object CityClicked : TicketEvent
    data class TabSelected(val tab: TicketTab) : TicketEvent
}

sealed interface TicketEffect {
    data object OpenCityPicker : TicketEffect
}
