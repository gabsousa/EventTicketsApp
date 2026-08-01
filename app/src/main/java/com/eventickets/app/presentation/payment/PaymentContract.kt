package com.eventickets.app.presentation.payment

import com.eventickets.app.core.ui.UiText
import com.eventickets.app.domain.model.PaymentMethod

data class CartLineUi(
    val ticketTypeId: String,
    val name: String,
    val quantityText: String,
    val subtotalText: String,
)

data class PaymentUiState(
    val eventTitle: String = "",
    val lines: List<CartLineUi> = emptyList(),
    val totalText: String = "",
    val buyerEmail: String = "",
    val selectedMethod: PaymentMethod = PaymentMethod.CREDIT_CARD,
    val isProcessing: Boolean = false,
    val errorMessage: UiText? = null,
    val showSuccess: Boolean = false,
) {
    private val isEmailValid: Boolean
        get() = buyerEmail.contains("@") && buyerEmail.contains(".")

    val canPay: Boolean
        get() = lines.isNotEmpty() && isEmailValid && !isProcessing
}

sealed interface PaymentEvent {
    data class EmailChanged(val email: String) : PaymentEvent
    data class MethodSelected(val method: PaymentMethod) : PaymentEvent
    data object PayClicked : PaymentEvent
    data object BackClicked : PaymentEvent
    data object SuccessAcknowledged : PaymentEvent
    data object ErrorDismissed : PaymentEvent
}

sealed interface PaymentEffect {
    data object OpenTickets : PaymentEffect
    data object NavigateBack : PaymentEffect
}
