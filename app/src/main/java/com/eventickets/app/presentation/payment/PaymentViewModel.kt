package com.eventickets.app.presentation.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.core.util.EventFormatter
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentMethod
import com.eventickets.app.domain.usecase.ClearCheckoutUseCase
import com.eventickets.app.domain.usecase.GetCheckoutCartUseCase
import com.eventickets.app.domain.usecase.PurchaseTicketsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de pagamento. Lê o carrinho iniciado nos detalhes, valida os dados do comprador
 * e delega a compra ao [PurchaseTicketsUseCase]. Toda a regra (validação, cobrança, emissão)
 * está no use case; aqui só há orquestração de estado de UI.
 */
class PaymentViewModel(
    private val getCheckoutCart: GetCheckoutCartUseCase,
    private val purchaseTickets: PurchaseTicketsUseCase,
    private val clearCheckout: ClearCheckoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    private val _effects = Channel<PaymentEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val cart: Cart? = getCheckoutCart()

    init {
        renderCart()
    }

    fun onEvent(event: PaymentEvent) {
        when (event) {
            is PaymentEvent.EmailChanged ->
                _uiState.value = _uiState.value.copy(buyerEmail = event.email)

            is PaymentEvent.MethodSelected ->
                _uiState.value = _uiState.value.copy(selectedMethod = event.method)

            PaymentEvent.PayClicked -> pay()
            PaymentEvent.BackClicked -> emit(PaymentEffect.NavigateBack)
            PaymentEvent.ErrorDismissed ->
                _uiState.value = _uiState.value.copy(errorMessage = null)

            PaymentEvent.SuccessAcknowledged -> {
                clearCheckout()
                emit(PaymentEffect.OpenTickets)
            }
        }
    }

    private fun pay() {
        val currentCart = cart ?: return
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.value = state.copy(isProcessing = true, errorMessage = null)

            // Em produção, o token viria de um SDK de tokenização da adquirente; nunca o número
            // do cartão em si. Para PIX não há token de cartão.
            val cardToken = if (state.selectedMethod == PaymentMethod.CREDIT_CARD) "tok_mock" else null

            val result = purchaseTickets(
                cart = currentCart,
                method = state.selectedMethod,
                cardToken = cardToken,
                buyerEmail = state.buyerEmail.trim(),
            )

            _uiState.value = when (result) {
                is Resource.Success -> _uiState.value.copy(isProcessing = false, showSuccess = true)
                is Resource.Failure -> _uiState.value.copy(
                    isProcessing = false,
                    errorMessage = result.error.toUiText(),
                )
            }
        }
    }

    private fun renderCart() {
        val currentCart = cart ?: return
        _uiState.value = _uiState.value.copy(
            eventTitle = currentCart.eventTitle,
            lines = currentCart.selections.map { selection ->
                CartLineUi(
                    ticketTypeId = selection.ticketType.id,
                    name = selection.ticketType.name,
                    quantityText = "${selection.quantity}x",
                    subtotalText = EventFormatter.price(selection.subtotal),
                )
            },
            totalText = EventFormatter.price(currentCart.total),
        )
    }

    private fun emit(effect: PaymentEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
