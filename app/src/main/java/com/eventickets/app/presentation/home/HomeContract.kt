package com.eventickets.app.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.eventickets.app.core.ui.UiText
import com.eventickets.app.core.ui.cityLabel
import com.eventickets.app.presentation.model.EventUi

/**
 * Contrato da tela Home (MVVM):
 *  - [HomeUiState]: estado imutável renderizável, exposto via `StateFlow`;
 *  - [HomeEffect]: efeitos únicos (navegação), emitidos pela ViewModel e consumidos uma
 *    única vez pela tela.
 *
 * A tela nunca chama diretamente casos de uso nem navega por conta própria — só invoca os
 * métodos públicos da ViewModel e observa `uiState`/`effects`.
 */
@Immutable
data class HomeUiState(
    val isLoading: Boolean = false,
    val selectedCityName: String? = null,
    val featured: List<EventUi> = emptyList(),
    val events: List<EventUi> = emptyList(),
    val errorMessage: UiText? = null,
) {
    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && featured.isEmpty() && events.isEmpty()

    /** Rótulo exibido no [FilterHeader][com.eventickets.app.core.designsystem.component.FilterHeader]. */
    val cityLabel: String
        @Composable get() = cityLabel(selectedCityName)
}

sealed interface HomeEffect {
    data class OpenEventDetails(val eventId: String) : HomeEffect
    data object OpenCityPicker : HomeEffect
}
