package com.eventickets.app.core.ui

import com.eventickets.app.R
import com.eventickets.app.core.result.AppError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Cobre o ponto único de tradução de [AppError] -> [UiText]. Não resolve `asString()` (exigiria
 * um `Context`/Compose real) — só garante que cada [AppError] aponta para o recurso de string
 * certo, o que já protege contra a regressão mais comum: esquecer de mapear um novo caso do
 * `sealed interface` (o `when` deixaria de compilar) ou apontar para a string errada.
 */
class AppErrorExtTest {

    @Test
    fun `toUiText_shouldMapEachAppError_toItsOwnStringResource`() {
        assertEquals(UiText.Resource(R.string.error_network), AppError.Network.toUiText())
        assertEquals(UiText.Resource(R.string.error_server), AppError.Server.toUiText())
        assertEquals(UiText.Resource(R.string.error_not_found), AppError.NotFound.toUiText())
        assertEquals(UiText.Resource(R.string.error_unauthorized), AppError.Unauthorized.toUiText())
        assertEquals(UiText.Resource(R.string.error_invalid_credentials), AppError.InvalidCredentials.toUiText())
        assertEquals(UiText.Resource(R.string.error_email_already_in_use), AppError.EmailAlreadyInUse.toUiText())
        assertEquals(UiText.Resource(R.string.error_invalid_email), AppError.InvalidEmail.toUiText())
        assertEquals(UiText.Resource(R.string.error_weak_password), AppError.WeakPassword.toUiText())
        assertEquals(UiText.Resource(R.string.error_document_not_found), AppError.DocumentNotFound.toUiText())
        assertEquals(UiText.Resource(R.string.error_payment_cancelled), AppError.PaymentCancelled.toUiText())
        assertEquals(UiText.Resource(R.string.error_empty_cart), AppError.EmptyCart.toUiText())
        assertEquals(UiText.Resource(R.string.error_quantity_unavailable), AppError.QuantityUnavailable.toUiText())
        assertEquals(UiText.Resource(R.string.error_too_many_requests), AppError.TooManyRequests.toUiText())
        assertEquals(UiText.Resource(R.string.error_transaction_conflict), AppError.TransactionConflict.toUiText())
        assertEquals(UiText.Resource(R.string.error_unknown), AppError.Unknown("qualquer coisa").toUiText())
    }

    @Test
    fun `toUiText_paymentDeclinedWithReason_shouldUseDynamicMessage`() {
        val result = AppError.PaymentDeclined(reason = "saldo insuficiente").toUiText()

        assertEquals(UiText.Dynamic("saldo insuficiente"), result)
    }

    @Test
    fun `toUiText_paymentDeclinedWithoutReason_shouldFallBackToGenericResource`() {
        val result = AppError.PaymentDeclined(reason = null).toUiText()

        assertTrue(result is UiText.Resource)
        assertEquals(R.string.error_payment_declined, (result as UiText.Resource).resId)
    }
}
