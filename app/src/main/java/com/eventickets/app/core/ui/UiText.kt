package com.eventickets.app.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Texto pronto para exibição que pode ser resolvido tanto a partir de um recurso de string
 * (com argumentos) quanto de uma string dinâmica vinda do backend.
 *
 * A ViewModel produz [UiText] sem depender de `Context`, mantendo-se testável e livre de
 * Android framework; a resolução para `String` acontece somente no composable.
 */
sealed interface UiText {

    data class Dynamic(val value: String) : UiText

    class Resource(
        @StringRes val resId: Int,
        vararg val args: Any,
    ) : UiText

    @Composable
    fun asString(): String = when (this) {
        is Dynamic -> value
        is Resource -> stringResource(resId, *args)
    }
}
