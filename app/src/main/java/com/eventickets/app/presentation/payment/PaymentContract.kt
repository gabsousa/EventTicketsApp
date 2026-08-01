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
    data object Cancelled : PaymentStatus
}

@Immutable
data class PaymentUiState(
    val eventTitle: String = "",
    val lines: List<CartLineUi> = emptyList(),
    val totalText: String = "",
    val buyerEmail: String = "",
    val selectedMethod: PaymentMethod = PaymentMethod.CREDIT_CARD,
    val status: PaymentStatus = PaymentStatus.Idle,
) {
    private val isEmailValid: Boolean
        get() = buyerEmail.contains("@") && buyerEmail.contains(".")

    val isProcessing: Boolean
        get() = status is PaymentStatus.Loading

    /** Botão só habilita fora de processamento — nunca permite iniciar um segundo pagamento. */
    val canPay: Boolean
        get() = lines.isNotEmpty() && isEmailValid && !isProcessing
}

sealed interface PaymentEvent {
    data class EmailChanged(val email: String) : PaymentEvent
    data class MethodSelected(val method: PaymentMethod) : PaymentEvent
    data object PayClicked : PaymentEvent
    data object BackClicked : PaymentEvent
    data object ErrorDismissed : PaymentEvent
}

sealed interface PaymentEffect {
    data object OpenPurchaseSuccess : PaymentEffect
    data object NavigateBack : PaymentEffect
}
