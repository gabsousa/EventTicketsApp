package com.eventickets.app.presentation.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.eventickets.app.core.ui.UiText
import com.eventickets.app.core.ui.cityLabel
import com.eventickets.app.presentation.model.EventUi

/** Ordenação aplicada aos resultados, por nome do evento. */
enum class SortOrder(val label: String) {
    A_Z("A-Z"),
    Z_A("Z-A"),
}

@Immutable
data class SearchUiState(
    val query: String = "",
    val selectedCityName: String? = null,
    val isLoading: Boolean = false,
    val results: List<EventUi> = emptyList(),
    val sortOrder: SortOrder = SortOrder.A_Z,
    val hasSearched: Boolean = false,
    val errorMessage: UiText? = null,
) {
    val showEmpty: Boolean
        get() = hasSearched && !isLoading && errorMessage == null && results.isEmpty()

    /** Rótulo exibido no [FilterHeader][com.eventickets.app.core.designsystem.component.FilterHeader]. */
    val cityLabel: String
        @Composable get() = cityLabel(selectedCityName)
}

sealed interface SearchEvent {
    data class QueryChanged(val query: String) : SearchEvent
    data class SortOrderChanged(val sortOrder: SortOrder) : SearchEvent
    data object Retry : SearchEvent
    data object CityClicked : SearchEvent
    data class EventClicked(val eventId: String) : SearchEvent
}

sealed interface SearchEffect {
    data class OpenEventDetails(val eventId: String) : SearchEffect
    data object OpenCityPicker : SearchEffect
}
