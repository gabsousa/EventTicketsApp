package com.eventickets.app.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import com.eventickets.app.domain.usecase.SearchEventsUseCase
import com.eventickets.app.presentation.model.toUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * ViewModel de busca. A digitação é debounced (via Flow) para não disparar uma requisição
 * a cada tecla — a regra de "quando buscar" fica aqui, longe do composable.
 */
class SearchViewModel(
    private val searchEvents: SearchEventsUseCase,
    private val observeSelectedCity: ObserveSelectedCityUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _effects = Channel<SearchEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val queryFlow = MutableStateFlow("")

    init {
        observeQuery()
    }

    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.QueryChanged -> onQueryChanged(event.query)
            SearchEvent.Retry -> runSearch(queryFlow.value)
            SearchEvent.BackClicked -> emit(SearchEffect.NavigateBack)
            is SearchEvent.EventClicked -> emit(SearchEffect.OpenEventDetails(event.eventId))
        }
    }

    private fun onQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        queryFlow.value = query
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    private fun observeQuery() {
        viewModelScope.launch {
            queryFlow
                .debounce(DEBOUNCE_MS)
                .distinctUntilChanged()
                .collect { runSearch(it) }
        }
    }

    private fun runSearch(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    results = emptyList(),
                    hasSearched = false,
                    errorMessage = null,
                )
                return@launch
            }
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val cityId = observeSelectedCity().first()?.id
            when (val result = searchEvents(query, cityId)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    hasSearched = true,
                    results = result.data.map { it.toUi() },
                )
                is Resource.Failure -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    hasSearched = true,
                    errorMessage = result.error.toUiText(),
                )
            }
        }
    }

    private fun emit(effect: SearchEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val DEBOUNCE_MS = 350L
    }
}
