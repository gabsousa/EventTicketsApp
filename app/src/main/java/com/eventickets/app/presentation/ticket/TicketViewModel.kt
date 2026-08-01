package com.eventickets.app.presentation.ticket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.core.util.EventFormatter
import com.eventickets.app.domain.model.Ticket
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import com.eventickets.app.domain.usecase.ObserveTicketsUseCase
import com.eventickets.app.domain.usecase.RefreshTicketsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de "Meus ingressos". Observa o Room (fonte da verdade) e reflete automaticamente
 * qualquer compra concluída. O refresh de rede é best-effort e não bloqueia o cache local.
 */
class TicketViewModel(
    private val observeTickets: ObserveTicketsUseCase,
    private val refreshTickets: RefreshTicketsUseCase,
    private val observeSelectedCity: ObserveSelectedCityUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState(isLoading = true))
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TicketEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        observe()
        observeCity()
        refresh()
    }

    fun onEvent(event: TicketEvent) {
        when (event) {
            TicketEvent.Retry -> refresh()
            TicketEvent.CityClicked -> emit(TicketEffect.OpenCityPicker)
        }
    }

    private fun observe() {
        viewModelScope.launch {
            observeTickets().collect { tickets ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    tickets = tickets.map { it.toUi() },
                )
            }
        }
    }

    private fun observeCity() {
        viewModelScope.launch {
            observeSelectedCity().collect { city ->
                _uiState.value = _uiState.value.copy(selectedCityName = city?.displayName)
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            if (refreshTickets() is Resource.Failure) {
                // Falha de rede não apaga o cache; só informamos se não há nada em cache.
                if (_uiState.value.tickets.isEmpty()) {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        }
    }

    private fun Ticket.toUi(): TicketUi = TicketUi(
        id = id,
        eventTitle = eventTitle,
        dateText = EventFormatter.fullDate(eventDateTime),
        venueText = venue,
        ticketTypeName = ticketTypeName,
        qrCodeContent = qrCodeContent,
    )

    private fun emit(effect: TicketEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
