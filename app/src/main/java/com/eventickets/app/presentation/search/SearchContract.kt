package com.eventickets.app.presentation.search

import com.eventickets.app.core.ui.UiText
import com.eventickets.app.presentation.model.EventUi

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<EventUi> = emptyList(),
    val hasSearched: Boolean = false,
    val errorMessage: UiText? = null,
) {
    val showEmpty: Boolean
        get() = hasSearched && !isLoading && errorMessage == null && results.isEmpty()
}

sealed interface SearchEvent {
    data class QueryChanged(val query: String) : SearchEvent
    data object Retry : SearchEvent
    data object BackClicked : SearchEvent
    data class EventClicked(val eventId: String) : SearchEvent
}

sealed interface SearchEffect {
    data class OpenEventDetails(val eventId: String) : SearchEffect
    data object NavigateBack : SearchEffect
}
