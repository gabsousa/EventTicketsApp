package com.eventickets.app.domain.model

import java.text.NumberFormat
import java.util.Locale

/**
 * Valor monetário representado em centavos para evitar erros de ponto flutuante.
 *
 * É um `value class`: custo zero em runtime, mas dá segurança de tipo (não se soma
 * um Money a um Int qualquer por engano) — Clean Code + KISS.
 */
@JvmInline
value class Money(val cents: Long) {

    operator fun plus(other: Money) = Money(cents + other.cents)
    operator fun times(quantity: Int) = Money(cents * quantity)

    fun format(locale: Locale = Locale("pt", "BR")): String =
        NumberFormat.getCurrencyInstance(locale).format(cents / 100.0)

    companion object {
        val ZERO = Money(0)
    }
}
