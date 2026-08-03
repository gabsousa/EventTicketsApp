package com.eventickets.app.core.ui

import com.eventickets.app.R
import com.eventickets.app.core.result.AppError

/**
 * Ponto único de tradução de [AppError] -> mensagem apresentável ([UiText]).
 *
 * Fica na camada de apresentação (não no domínio) porque textos de UI são preocupação de UI.
 * Centralizar aqui evita `when (error)` espalhado pelas telas (DRY) e garante mensagens
 * consistentes em todo o app.
 */
fun AppError.toUiText(): UiText = when (this) {
    AppError.Network -> UiText.Resource(R.string.error_network)
    AppError.Server -> UiText.Resource(R.string.error_server)
    AppError.NotFound -> UiText.Resource(R.string.error_not_found)
    AppError.Unauthorized -> UiText.Resource(R.string.error_unauthorized)
    AppError.InvalidCredentials -> UiText.Resource(R.string.error_invalid_credentials)
    AppError.EmailAlreadyInUse -> UiText.Resource(R.string.error_email_already_in_use)
    AppError.InvalidEmail -> UiText.Resource(R.string.error_invalid_email)
    AppError.WeakPassword -> UiText.Resource(R.string.error_weak_password)
    AppError.DocumentNotFound -> UiText.Resource(R.string.error_document_not_found)
    is AppError.PaymentDeclined -> reason?.let { UiText.Dynamic(it) } ?: UiText.Resource(R.string.error_payment_declined)
    AppError.PaymentCancelled -> UiText.Resource(R.string.error_payment_cancelled)
    AppError.EmptyCart -> UiText.Resource(R.string.error_empty_cart)
    AppError.QuantityUnavailable -> UiText.Resource(R.string.error_quantity_unavailable)
    AppError.TooManyRequests -> UiText.Resource(R.string.error_too_many_requests)
    AppError.TransactionConflict -> UiText.Resource(R.string.error_transaction_conflict)
    is AppError.Unknown -> UiText.Resource(R.string.error_unknown)
}

/** Ícone animado a exibir no [com.eventickets.app.core.designsystem.component.ErrorView] para este [UiText] — troca a ilustração genérica pela de "sem conexão" quando aplicável. */
fun UiText?.toErrorAnimationRes(): Int =
    if (this is UiText.Resource && resId == R.string.error_network) {
        R.raw.no_connection
    } else {
        R.raw.error
    }
