package com.eventickets.app.presentation.eventdetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.core.util.EventFormatter
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.TicketSelection
import com.eventickets.app.domain.model.TicketType
import com.eventickets.app.domain.usecase.GetEventDetailsUseCase
import com.eventickets.app.domain.usecase.StartCheckoutUseCase
import com.eventickets.app.presentation.navigation.Destinations
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * ViewModel de detalhes do evento. Além de carregar os dados, mantém o estado do "carrinho"
 * (quantidade por tipo de ingresso) e aplica TODAS as regras: limite por pedido, disponível,
 * cálculo de total. A tela apenas mostra o estado e envia eventos de +/-.
 *
 * O `eventId` chega por [SavedStateHandle] (argumento de rota) — a ViewModel não depende do
 * NavController nem de Compose.
 */
class EventDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val getEventDetails: GetEventDetailsUseCase,
    private val startCheckout: StartCheckoutUseCase,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val eventId: String =
        checkNotNull(savedStateHandle[Destinations.EVENT_ID_ARG]) { "eventId ausente na rota" }

    private val _uiState = MutableStateFlow(EventDetailsUiState())
    val uiState: StateFlow<EventDetailsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<EventDetailsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    /** Fonte da verdade do domínio + seleção corrente (ticketTypeId -> quantidade). */
    private var details: EventDetails? = null
    private val quantities = mutableMapOf<String, Int>()

    /** Garante que apenas o `load()` mais recente termine escrevendo em [_uiState]. */
    private var loadJob: Job? = null

    init {
        load()
    }

    fun onEvent(event: EventDetailsEvent) {
        when (event) {
            EventDetailsEvent.Retry -> load()
            EventDetailsEvent.BackClicked -> emit(EventDetailsEffect.NavigateBack)
            is EventDetailsEvent.IncrementTicket -> changeQuantity(event.ticketTypeId, +1)
            is EventDetailsEvent.DecrementTicket -> changeQuantity(event.ticketTypeId, -1)
            EventDetailsEvent.CheckoutClicked -> checkout()
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            // Mantém o `errorMessage` anterior durante o retry (só o sucesso ou uma nova falha
            // o substitui) para a tela continuar mostrando o ErrorView com o botão em loading.
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val result = getEventDetails(eventId)) {
                is Resource.Success -> {
                    details = result.data
                    quantities.clear()
                    render()
                    analytics.logViewEvent(
                        eventId = result.data.event.id,
                        category = result.data.event.category.name,
                        city = result.data.event.city.name,
                    )
                }
                is Resource.Failure -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.error.toUiText(),
                )
            }
        }
    }

    private fun changeQuantity(ticketTypeId: String, delta: Int) {
        val type = details?.ticketTypes?.firstOrNull { it.id == ticketTypeId } ?: return
        val current = quantities[ticketTypeId] ?: 0
        val next = (current + delta).coerceIn(0, type.maxSelectable())
        if (next == 0) quantities.remove(ticketTypeId) else quantities[ticketTypeId] = next
        render()
    }

    private fun checkout() {
        val current = details ?: return
        val selections = current.ticketTypes.mapNotNull { type ->
            quantities[type.id]?.takeIf { it > 0 }?.let { TicketSelection(type, it) }
        }
        if (selections.isEmpty()) return

        startCheckout(
            Cart(
                eventId = current.event.id,
                eventTitle = current.event.name,
                venue = current.event.venue,
                city = current.event.city.displayName,
                eventDateTime = current.event.dateTime,
                selections = selections,
            ),
        )
        emit(EventDetailsEffect.OpenPayment)
    }

    /** Deriva o [EventDetailsUiState] a partir do domínio + seleção. Fonte única de verdade da UI. */
    private fun render() {
        val current = details ?: return
        val rows = current.ticketTypes.map { type ->
            val quantity = quantities[type.id] ?: 0
            TicketRowUi(
                id = type.id,
                name = type.name,
                description = type.description,
                priceText = EventFormatter.price(type.price),
                quantity = quantity,
                canIncrement = !type.isSoldOut && quantity < type.maxSelectable(),
                canDecrement = quantity > 0,
                isSoldOut = type.isSoldOut,
                availabilityText = if (type.isSoldOut) "Esgotado" else "${type.available} disponíveis",
            )
        }

        val total = current.ticketTypes.fold(Money.ZERO) { acc, type ->
            acc + type.price * (quantities[type.id] ?: 0)
        }

        _uiState.value = EventDetailsUiState(
            isLoading = false,
            header = EventHeaderUi(
                title = current.event.name,
                imageUrl = current.event.imageUrl,
                dateText = EventFormatter.fullDate(current.event.dateTime),
                venueText = "${current.event.venue} · ${current.event.city.displayName}",
                description = current.event.description,
            ),
            ticketRows = rows,
            totalText = EventFormatter.price(total),
            totalItems = quantities.values.sum(),
        )
    }

    private fun TicketType.maxSelectable(): Int = min(available, maxPerOrder)

    private fun emit(effect: EventDetailsEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
