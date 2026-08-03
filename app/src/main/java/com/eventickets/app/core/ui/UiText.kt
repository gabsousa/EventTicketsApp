package com.eventickets.app.core.ui

import android.content.Context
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

    /**
     * `args` é `List`, não `vararg`/`Array`: `data class` só gera `equals`/`hashCode`
     * estruturais de verdade para propriedades cujo tipo já tem igualdade por conteúdo —
     * um `Array` não tem (mesmo dentro de uma `data class`), o que quebrava a comparação de
     * estados que carregam a mesma mensagem de erro (afeta a deduplicação do [StateFlow] e a
     * capacidade do Compose de pular recomposição).
     */
    data class Resource(
        @StringRes val resId: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    @Composable
    fun asString(): String = when (this) {
        is Dynamic -> value
        is Resource -> stringResource(resId, *args.toTypedArray())
    }

    /** Variante não-composable — para resolver fora de árvore (ex.: dentro de um `LaunchedEffect`, antes de mostrar um Snackbar). */
    fun asString(context: Context): String = when (this) {
        is Dynamic -> value
        is Resource -> context.getString(resId, *args.toTypedArray())
    }
}
