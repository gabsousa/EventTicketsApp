package com.eventickets.app.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import com.eventickets.app.domain.usecase.SearchEventsUseCase
import com.eventickets.app.presentation.model.EventUi
import com.eventickets.app.presentation.model.toUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de busca. A digitação é debounced (via Flow) para não disparar uma requisição
 * a cada tecla — a regra de "quando buscar" fica aqui, longe do composable.
 *
 * Consulta vazia (texto apagado) busca todos os eventos novamente — não é um atalho local,
 * é uma busca remota como qualquer outra (por isso mostra loading). Já a ordenação (A-Z/Z-A)
 * é aplicada localmente sobre o último resultado buscado, sem nova chamada de rede.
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
    private var selectedCityId: String? = null

    /** Último resultado vindo da rede, sem ordenação aplicada — permite reordenar sem novo fetch. */
    private var lastResults: List<EventUi> = emptyList()

    init {
        observeCity()
        observeQuery()
    }

    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.QueryChanged -> onQueryChanged(event.query)
            is SearchEvent.SortOrderChanged -> onSortOrderChanged(event.sortOrder)
            SearchEvent.Retry -> runSearch(queryFlow.value)
            SearchEvent.CityClicked -> emit(SearchEffect.OpenCityPicker)
            is SearchEvent.EventClicked -> emit(SearchEffect.OpenEventDetails(event.eventId))
        }
    }

    private fun onQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        queryFlow.value = query
    }

    private fun onSortOrderChanged(order: SortOrder) {
        _uiState.value = _uiState.value.copy(
            sortOrder = order,
            results = lastResults.sortedFor(order),
        )
    }

    private fun observeCity() {
        viewModelScope.launch {
            observeSelectedCity().collect { city ->
                selectedCityId = city?.id
                _uiState.value = _uiState.value.copy(selectedCityName = city?.displayName)
                runSearch(queryFlow.value)
            }
        }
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
            val normalized = query.trim()

            // Consulta curta demais (1 caractere): regra local, não bate na rede — sem loading.
            if (normalized.isNotEmpty() && normalized.length < SearchEventsUseCase.MIN_QUERY_LENGTH) {
                lastResults = emptyList()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    results = emptyList(),
                    hasSearched = false,
                    errorMessage = null,
                )
                return@launch
            }

            // Daqui em diante é sempre uma busca remota (inclusive com texto vazio == "todos").
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            when (val result = searchEvents(normalized, selectedCityId)) {
                is Resource.Success -> {
                    lastResults = result.data.map { it.toUi() }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        hasSearched = true,
                        results = lastResults.sortedFor(_uiState.value.sortOrder),
                    )
                }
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

    private fun List<EventUi>.sortedFor(order: SortOrder): List<EventUi> = when (order) {
        SortOrder.A_Z -> sortedBy { it.title.lowercase() }
        SortOrder.Z_A -> sortedByDescending { it.title.lowercase() }
    }

    private companion object {
        const val DEBOUNCE_MS = 350L
    }
}
