package com.eventickets.app.presentation.home

import com.eventickets.app.core.ui.UiText
import com.eventickets.app.presentation.model.EventUi

/**
 * Contrato da tela Home (padrão MVI):
 *  - [HomeUiState]: estado imutável renderizável;
 *  - [HomeEvent]: intenções do usuário enviadas à ViewModel;
 *  - [HomeEffect]: efeitos únicos (navegação) emitidos pela ViewModel.
 *
 * Toda comunicação tela <-> ViewModel passa por Event/Effect — a tela nunca chama
 * diretamente casos de uso nem navega por conta própria.
 */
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
        get() = selectedCityName ?: "Todos os lugares"
}

sealed interface HomeEvent {
    data object Load : HomeEvent
    data object Retry : HomeEvent
    data object CityClicked : HomeEvent
    data class EventClicked(val eventId: String) : HomeEvent
}

sealed interface HomeEffect {
    data class OpenEventDetails(val eventId: String) : HomeEffect
    data object OpenCityPicker : HomeEffect
}
