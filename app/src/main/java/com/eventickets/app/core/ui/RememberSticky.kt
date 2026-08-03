package com.eventickets.app.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Mantém o último valor não nulo de [value] enquanto ele fica `null`.
 *
 * Feito para o branch de erro dentro de um `Crossfade`: quando o estado muda pra sucesso
 * (ex.: `errorMessage` vira `null`), o `Crossfade` mantém o composable antigo vivo só pra
 * animar o fade-out — mas ele continua recompondo com o estado mais atual, então lia o
 * `errorMessage` já nulo e piscava pro ícone/mensagem padrão bem no meio da saída. Aqui ele
 * segura o último valor visto até esse composable ser efetivamente descartado.
 */
@Composable
fun <T> rememberSticky(value: T?): T? {
    var last by remember { mutableStateOf(value) }
    if (value != null) last = value
    return last
}
