package com.eventickets.app.presentation.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.core.util.EventFormatter
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentMethod
import com.eventickets.app.domain.usecase.ClearCheckoutUseCase
import com.eventickets.app.domain.usecase.GetCheckoutCartUseCase
import com.eventickets.app.domain.usecase.GetCurrentUserUseCase
import com.eventickets.app.domain.usecase.PurchaseTicketsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de pagamento. Lê o carrinho iniciado nos detalhes, carrega o comprador (usuário
 * autenticado, via [GetCurrentUserUseCase] — nunca Room diretamente) e delega a compra ao
 * [PurchaseTicketsUseCase]. Toda a regra (validação, cobrança, emissão, transição de estado)
 * está aqui — a tela só renderiza [PaymentUiState] e envia eventos.
 *
 * Robustez contra pagamento duplicado: [pay] verifica o status ATUAL antes de fazer qualquer
 * coisa e ignora silenciosamente uma nova tentativa enquanto [PaymentStatus.Loading] estiver
 * ativo. Isso não depende de o botão estar desabilitado a tempo na UI (que é só a primeira
 * linha de defesa) — mesmo dois cliques quase simultâneos, antes de qualquer recomposição,
 * resultam em uma única chamada ao gateway.
 */
class PaymentViewModel(
    private val getCheckoutCart: GetCheckoutCartUseCase,
    private val purchaseTickets: PurchaseTicketsUseCase,
    private val clearCheckout: ClearCheckoutUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    private val _effects = Channel<PaymentEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val cart: Cart? = getCheckoutCart()

    init {
        renderCart()
        loadBuyer()
    }

    fun onEvent(event: PaymentEvent) {
        when (event) {
            is PaymentEvent.MethodSelected ->
                _uiState.value = _uiState.value.copy(
                    selectedMethod = event.method,
                    // Parcelamento só existe para crédito; trocar de método reseta para à vista.
                    installments = if (event.method == PaymentMethod.CREDIT_CARD) {
                        _uiState.value.installments
                    } else {
                        1
                    },
                )

            is PaymentEvent.InstallmentsSelected ->
                _uiState.value = _uiState.value.copy(installments = event.installments)

            PaymentEvent.PayClicked -> pay()
            PaymentEvent.BackClicked -> onBackClicked()
            PaymentEvent.RetryLoadBuyer -> loadBuyer()
            PaymentEvent.ReauthenticateClicked -> emit(PaymentEffect.NavigateToLogin)

            PaymentEvent.ErrorDismissed ->
                _uiState.value = _uiState.value.copy(status = PaymentStatus.Idle)
        }
    }

    private fun onBackClicked() {
        // Enquanto o pagamento está em andamento, nenhuma interação é permitida — nem voltar.
        if (_uiState.value.status is PaymentStatus.Loading) return
        emit(PaymentEffect.NavigateBack)
    }

    private fun loadBuyer() {
        // Retry a partir de um erro: mantém a mensagem anterior e só liga `isRetrying`, para a
        // tela continuar mostrando o ErrorView com o botão em loading em vez de trocar para o
        // skeleton. Só o primeiro carregamento (sem erro prévio) usa o estado Loading puro.
        val current = _uiState.value.buyer
        _uiState.value = _uiState.value.copy(
            buyer = if (current is BuyerStatus.Error) current.copy(isRetrying = true) else BuyerStatus.Loading,
        )
        viewModelScope.launch {
            when (val result = getCurrentUser()) {
                is Resource.Success -> {
                    val user = result.data
                    if (user == null) {
                        // O usuário nunca deve conseguir iniciar uma compra sem estar autenticado.
                        emit(PaymentEffect.NavigateToLogin)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            buyer = BuyerStatus.Loaded(
                                userId = user.id,
                                name = user.name,
                                email = user.email,
                                photoUrl = user.photoUrl,
                            ),
                        )
                    }
                }
                is Resource.Failure -> _uiState.value = _uiState.value.copy(
                    buyer = if (result.error == AppError.Unauthorized) {
                        BuyerStatus.SessionExpired(result.error.toUiText())
                    } else {
                        BuyerStatus.Error(result.error.toUiText())
                    },
                )
            }
        }
    }

    private fun pay() {
        val currentCart = cart ?: return
        val current = _uiState.value

        // Trava de reentrância: um segundo PayClicked enquanto já há um pagamento em voo
        // (mesmo antes da UI recompor o botão desabilitado) é completamente ignorado.
        if (current.status is PaymentStatus.Loading) return
        if (!current.canPay) return
        val buyer = current.buyer as? BuyerStatus.Loaded ?: return

        viewModelScope.launch {
            _uiState.value = current.copy(status = PaymentStatus.Loading)
            analytics.logBeginCheckout(currentCart.eventId, currentCart.total.cents)

            // Em produção, o token viria de um SDK de tokenização da adquirente; nunca o número
            // do cartão em si. Para PIX não há token de cartão.
            val cardToken = when (current.selectedMethod) {
                PaymentMethod.CREDIT_CARD, PaymentMethod.DEBIT_CARD -> "tok_mock"
                PaymentMethod.PIX -> null
            }

            val result = purchaseTickets(
                cart = currentCart,
                method = current.selectedMethod,
                cardToken = cardToken,
                buyerEmail = buyer.email,
                userId = buyer.userId,
                installments = current.installments,
            )

            when (result) {
                is Resource.Success -> {
                    analytics.logPurchaseTicket(currentCart.eventId, currentCart.totalItems, currentCart.total.cents)
                    _uiState.value = _uiState.value.copy(status = PaymentStatus.Success)
                    clearCheckout()
                    emit(PaymentEffect.OpenPurchaseSuccess)
                }
                is Resource.Failure -> onPaymentFailed(result.error)
            }
        }
    }

    private fun onPaymentFailed(error: AppError) {
        analytics.logPurchaseFailed(error::class.simpleName.orEmpty())
        // Cancelamento no simulador/terminal também fica na tela de pagamento — mostra o diálogo
        // de erro ("Pagamento não finalizado. Tente novamente.") em vez de voltar automaticamente.
        _uiState.value = _uiState.value.copy(status = PaymentStatus.Failure(error.toUiText()))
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
                    unitPriceText = EventFormatter.price(selection.ticketType.price),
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
