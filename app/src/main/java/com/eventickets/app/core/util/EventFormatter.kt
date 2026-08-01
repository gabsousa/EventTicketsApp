package com.eventickets.app.core.util

import com.eventickets.app.domain.model.Money
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Formatação de data/preço para exibição. Fica em `core` (puro Kotlin/JVM) para que as
 * ViewModels possam produzir Strings prontas sem depender de `Context`, mantendo-se testáveis.
 */
object EventFormatter {

    private val locale = Locale("pt", "BR")
    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, dd MMM · HH:mm", locale)
    private val fullDateFormatter = DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy · HH:mm", locale)

    fun shortDate(dateTime: LocalDateTime): String = dateFormatter.format(dateTime)

    fun fullDate(dateTime: LocalDateTime): String = fullDateFormatter.format(dateTime)

    fun price(money: Money): String = money.format(locale)

    fun fromPrice(money: Money): String = "a partir de ${money.format(locale)}"
}
