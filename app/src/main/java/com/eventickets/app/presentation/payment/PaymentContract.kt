package com.eventickets.app.presentation.payment

import androidx.compose.runtime.Immutable
import com.eventickets.app.core.ui.UiText
import com.eventickets.app.domain.model.PaymentMethod

@Immutable
data class CartLineUi(
    val ticketTypeId: String,
    val name: String,
    val quantityText: String,
    val unitPriceText: String,
    val subtotalText: String,
)

/**
 * Estados possíveis do fluxo de pagamento.
 *
 * Substitui um conjunto de flags booleanas soltas (isProcessing/showSuccess/errorMessage)
 * por uma única fonte de verdade — impossível representar combinações inválidas (ex.:
 * loading e success ao mesmo tempo), e cada tela sabe exatamente o que renderizar a partir
 * de um único `when`.
 */
sealed interface PaymentStatus {
    data object Idle : PaymentStatus
    data object Loading : PaymentStatus
    data object Success : PaymentStatus
    data class Failure(val message: UiText) : PaymentStatus
}

/**
 * Dados do comprador (usuário autenticado), obtidos via [com.eventickets.app.domain.usecase.GetCurrentUserUseCase]
 * — nunca digitados pelo usuário. `Loaded` carrega o `userId`, necessário para vincular a
 * compra ao usuário ([com.eventickets.app.domain.model.Purchase.userId]) mas não exibido na UI.
 */
sealed interface BuyerStatus {
    data object Loading : BuyerStatus
    data class Loaded(
        val userId: String,
        val name: String,
        val email: String,
        val photoUrl: String?,
    ) : BuyerStatus
    data class Error(val message: UiText, val isRetrying: Boolean = false) : BuyerStatus
    /** Sessão expirada/revogada — recarregar não resolve, precisa logar de novo. */
    data class SessionExpired(val message: UiText) : BuyerStatus
}

@Immutable
data class PaymentUiState(
    val eventTitle: String = "",
    val lines: List<CartLineUi> = emptyList(),
    val totalText: String = "",
    val buyer: BuyerStatus = BuyerStatus.Loading,
    val selectedMethod: PaymentMethod = PaymentMethod.CREDIT_CARD,
    /** Só relevante para [PaymentMethod.CREDIT_CARD]: 1 (à vista) ou 3 (parcelado sem juros). */
    val installments: Int = 1,
    val status: PaymentStatus = PaymentStatus.Idle,
) {
    val isProcessing: Boolean
        get() = status is PaymentStatus.Loading

    /** Botão só habilita fora de processamento e com o comprador já carregado. */
    val canPay: Boolean
        get() = lines.isNotEmpty() && buyer is BuyerStatus.Loaded && !isProcessing
}

sealed interface PaymentEvent {
    data class MethodSelected(val method: PaymentMethod) : PaymentEvent
    data class InstallmentsSelected(val installments: Int) : PaymentEvent
    data object PayClicked : PaymentEvent
    data object BackClicked : PaymentEvent
    data object ErrorDismissed : PaymentEvent
    data object RetryLoadBuyer : PaymentEvent
    data object ReauthenticateClicked : PaymentEvent
}

sealed interface PaymentEffect {
    data object OpenPurchaseSuccess : PaymentEffect
    data object NavigateBack : PaymentEffect
    data object NavigateToLogin : PaymentEffect
}
