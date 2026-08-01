package com.eventickets.app.presentation.ticket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.util.EventFormatter
import com.eventickets.app.domain.model.Purchase
import com.eventickets.app.domain.usecase.ObserveActivePurchasesUseCase
import com.eventickets.app.domain.usecase.ObserveFinishedPurchasesUseCase
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de "Meus ingressos". Observa o Room (fonte da verdade, via [PurchaseRepository]
 * [com.eventickets.app.domain.repository.PurchaseRepository]) e reflete automaticamente
 * qualquer compra concluída — não existe backend para sincronizar compras, então não há mais
 * um passo de "refresh" explícito: os dois [kotlinx.coroutines.flow.Flow] (ativos/encerrados)
 * ficam continuamente vivos.
 *
 * A separação em Ativos/Encerrados é decidida em SQL
 * ([com.eventickets.app.data.local.dao.PurchaseDao]), não em Kotlin — Single Source of Truth.
 */
class TicketViewModel(
    private val observeActivePurchases: ObserveActivePurchasesUseCase,
    private val observeFinishedPurchases: ObserveFinishedPurchasesUseCase,
    private val observeSelectedCity: ObserveSelectedCityUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState(isLoading = true))
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TicketEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        observeActive()
        observeFinished()
        observeCity()
    }

    fun onEvent(event: TicketEvent) {
        when (event) {
            // Room é observado continuamente (sem passo de sync remoto) — não há o que "tentar de novo".
            TicketEvent.Retry -> Unit
            TicketEvent.CityClicked -> emit(TicketEffect.OpenCityPicker)
            is TicketEvent.TabSelected ->
                _uiState.value = _uiState.value.copy(selectedTab = event.tab)
        }
    }

    private fun observeActive() {
        viewModelScope.launch {
            observeActivePurchases().collect { purchases ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    activeTickets = purchases.map { it.toUi() },
                )
            }
        }
    }

    private fun observeFinished() {
        viewModelScope.launch {
            observeFinishedPurchases().collect { purchases ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    endedTickets = purchases.map { it.toUi() },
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

    private fun Purchase.toUi(): TicketUi = TicketUi(
        id = purchaseId,
        eventTitle = eventName,
        dateText = EventFormatter.fullDate(eventDate),
        venueText = venue,
        cityText = city,
        ticketTypeName = if (quantity == 1) "1 ingresso" else "$quantity ingressos",
        qrCodeContent = qrCode,
    )

    private fun emit(effect: TicketEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
