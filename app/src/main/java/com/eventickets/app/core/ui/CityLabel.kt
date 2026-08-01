package com.eventickets.app.core.ui

private const val ALL_CITIES_LABEL = "Todos os lugares"

/**
 * Rótulo padrão exibido no
 * [FilterHeader][com.eventickets.app.core.designsystem.component.FilterHeader]: nome da
 * cidade selecionada ou o texto de "sem filtro". Centralizado aqui porque Home, Search e
 * Tickets precisavam exatamente da mesma regra — evita três cópias do mesmo fallback.
 */
fun cityLabel(selectedCityName: String?): String = selectedCityName ?: ALL_CITIES_LABEL
