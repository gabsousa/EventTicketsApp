package com.eventickets.app.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.eventickets.app.R

/**
 * Rótulo padrão exibido no
 * [FilterHeader][com.eventickets.app.core.designsystem.component.FilterHeader]: nome da
 * cidade selecionada ou o texto de "sem filtro". Centralizado aqui porque Home, Search e
 * Tickets precisavam exatamente da mesma regra — evita três cópias do mesmo fallback.
 */
@Composable
fun cityLabel(selectedCityName: String?): String =
    selectedCityName ?: stringResource(R.string.all_places)
