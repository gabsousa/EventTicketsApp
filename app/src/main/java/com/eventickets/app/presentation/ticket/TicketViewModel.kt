package com.eventickets.app.presentation.ticket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.core.util.EventFormatter
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.Purchase
import com.eventickets.app.domain.model.PurchaseStatus
import com.eventickets.app.domain.usecase.CancelTicketUseCase
import com.eventickets.app.domain.usecase.IsUserAuthenticatedUseCase
import com.eventickets.app.domain.usecase.ObservePurchasesUseCase
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de "Meus ingressos". Observa o Firestore (fonte da verdade, via [PurchaseRepository]
 * [com.eventickets.app.domain.repository.PurchaseRepository], em tempo real) e reflete
 * automaticamente qualquer compra/cancelamento — um único [kotlinx.coroutines.flow.Flow] traz
 * todos os ingressos do usuário, e a separação Comprados/Cancelados é uma simples filtragem por
 * `status`, feita aqui (não há regra de negócio nela, ao contrário do antigo corte por data).
 *
 * "Meus ingressos" exige sessão — sem uma, nem chega a observar o Firestore (que retornaria
 * lista vazia mesmo, já que a consulta é por `userId`): [IsUserAuthenticatedUseCase] é checado
 * antes de qualquer coisa, e a ausência de sessão emite [TicketEffect.NavigateToLogin] direto,
 * igual ao Profile e ao Payment.
 */
class TicketViewModel(
    private val observePurchases: ObservePurchasesUseCase,
    private val cancelTicket: CancelTicketUseCase,
    private val observeSelectedCity: ObserveSelectedCityUseCase,
    private val isUserAuthenticated: IsUserAuthenticatedUseCase,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState(isLoading = true))
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TicketEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    /** Permite reassinar o listener do Firestore em [TicketEvent.Retry] após um erro. */
    private var observeJob: Job? = null

    init {
        if (isUserAuthenticated()) {
            analytics.logOpenMyTickets()
            observeTickets()
            observeCity()
        } else {
            emit(TicketEffect.NavigateToLogin)
        }
    }

    fun onEvent(event: TicketEvent) {
        when (event) {
            // Reassina o listener: um erro anterior (ex.: índice do Firestore faltando) fechou
            // o Flow — a única forma de voltar a observar é criar uma nova assinatura.
            TicketEvent.Retry -> {
                // Mantém o `errorMessage` anterior durante o retry (só o sucesso ou uma nova
                // falha o substitui) para a tela continuar mostrando o ErrorView com o botão em
                // loading, em vez de trocar para o skeleton.
                _uiState.value = _uiState.value.copy(isLoading = true)
                observeTickets()
            }
            TicketEvent.CityClicked -> emit(TicketEffect.OpenCityPicker)
            is TicketEvent.TabSelected ->
                _uiState.value = _uiState.value.copy(selectedTab = event.tab)
            is TicketEvent.CancelClicked ->
                _uiState.value = _uiState.value.copy(ticketPendingCancelId = event.ticketId)
            TicketEvent.CancelDismissed ->
                _uiState.value = _uiState.value.copy(ticketPendingCancelId = null)
            TicketEvent.CancelConfirmed -> confirmCancel()
        }
    }

    private fun observeTickets() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            observePurchases()
                // Um erro do listener do Firestore (índice faltando, permissão negada etc.)
                // fecha o Flow — nunca derruba o app, mas também não fica escondido atrás de
                // uma lista vazia: vira um estado de erro visível, com "Tentar novamente"
                // reassinando o listener (ver TicketEvent.Retry).
                .catch { _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = AppError.Unknown().toUiText()) }
                .collect { purchases ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = null,
                        purchasedTickets = purchases.filter { it.status == PurchaseStatus.PURCHASED }.map { it.toUi() },
                        cancelledTickets = purchases.filter { it.status == PurchaseStatus.CANCELLED }.map { it.toUi() },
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

    private fun confirmCancel() {
        val ticketId = _uiState.value.ticketPendingCancelId ?: return
        _uiState.value = _uiState.value.copy(ticketPendingCancelId = null, cancellingTicketId = ticketId)
        viewModelScope.launch {
            val eventId = _uiState.value.purchasedTickets.firstOrNull { it.id == ticketId }?.eventId.orEmpty()
            when (val result = cancelTicket(ticketId)) {
                is Resource.Success -> {
                    analytics.logCancelTicket(ticketId, eventId)
                    _uiState.value = _uiState.value.copy(cancellingTicketId = null)
                }
                is Resource.Failure -> {
                    _uiState.value = _uiState.value.copy(cancellingTicketId = null)
                    emit(TicketEffect.ShowCancelError(result.error.toUiText()))
                }
            }
        }
    }

    private fun Purchase.toUi(): TicketUi = TicketUi(
        id = purchaseId,
        eventId = eventId,
        eventTitle = eventName,
        dateText = EventFormatter.fullDate(eventDate),
        venueText = venue,
        cityText = city,
        ticketTypeName = if (quantity == 1) "1 ingresso" else "$quantity ingressos",
        qrCodeContent = qrCode,
        isCancelled = status == PurchaseStatus.CANCELLED,
    )

    private fun emit(effect: TicketEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
