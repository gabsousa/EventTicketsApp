package com.eventickets.app.presentation.ticket

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.eventickets.app.R
import com.eventickets.app.core.ui.UiText
import com.eventickets.app.core.ui.cityLabel

@Immutable
data class TicketUi(
    val id: String,
    val eventId: String,
    val eventTitle: String,
    val dateText: String,
    val venueText: String,
    val cityText: String,
    val ticketTypeName: String,
    val qrCodeContent: String,
    val isCancelled: Boolean,
)

enum class TicketTab(@StringRes val labelRes: Int) {
    PURCHASED(R.string.tab_purchased),
    CANCELLED(R.string.tab_cancelled),
}

@Immutable
data class TicketUiState(
    val isLoading: Boolean = false,
    val selectedCityName: String? = null,
    val selectedTab: TicketTab = TicketTab.PURCHASED,
    val purchasedTickets: List<TicketUi> = emptyList(),
    val cancelledTickets: List<TicketUi> = emptyList(),
    val errorMessage: UiText? = null,
    /** Ingresso com o diálogo de confirmação de cancelamento aberto. */
    val ticketPendingCancelId: String? = null,
    /** Ingresso cuja chamada de cancelamento está em voo — desabilita o botão daquele card. */
    val cancellingTicketId: String? = null,
) {
    /** Rótulo exibido no [FilterHeader][com.eventickets.app.core.designsystem.component.FilterHeader]. */
    val cityLabel: String
        @Composable get() = cityLabel(selectedCityName)

    /** Lista da aba atualmente selecionada — a tela nunca decide qual lista mostrar. */
    val visibleTickets: List<TicketUi>
        get() = when (selectedTab) {
            TicketTab.PURCHASED -> purchasedTickets
            TicketTab.CANCELLED -> cancelledTickets
        }

    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && visibleTickets.isEmpty()
}

sealed interface TicketEvent {
    data object Retry : TicketEvent
    data object CityClicked : TicketEvent
    data class TabSelected(val tab: TicketTab) : TicketEvent
    data class CancelClicked(val ticketId: String) : TicketEvent
    data object CancelDismissed : TicketEvent
    data object CancelConfirmed : TicketEvent
}

sealed interface TicketEffect {
    data object OpenCityPicker : TicketEffect
    data class ShowCancelError(val message: UiText) : TicketEffect
    /** Sem sessão ativa ao abrir a aba — "Meus ingressos" exige login. */
    data object NavigateToLogin : TicketEffect
}
