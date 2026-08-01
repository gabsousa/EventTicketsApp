package com.eventickets.app.presentation.citypicker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.usecase.GetCitiesUseCase
import com.eventickets.app.domain.usecase.SelectCityUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel do seletor de cidade. Busca a lista uma única vez (remoto) e, a partir daí,
 * a busca por nome é um filtro local sobre essa lista em cache — instantâneo, sem nova
 * chamada de rede e sem loading. Selecionar uma cidade (ou "Todos os lugares") atualiza o
 * estado compartilhado via [SelectCityUseCase]; como Home e Search observam essa mesma
 * fonte ([com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase]), elas se
 * atualizam automaticamente — o CityPicker não precisa (nem deve) saber disso.
 */
class CityPickerViewModel(
    private val getCities: GetCitiesUseCase,
    private val selectCity: SelectCityUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CityPickerUiState())
    val uiState: StateFlow<CityPickerUiState> = _uiState.asStateFlow()

    private val _effects = Channel<CityPickerEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    /** Lista completa vinda da rede, sem filtro — permite filtrar localmente ao digitar. */
    private var allCities: List<City> = emptyList()

    init {
        load()
    }

    fun onEvent(event: CityPickerEvent) {
        when (event) {
            CityPickerEvent.Load, CityPickerEvent.Retry -> load()
            CityPickerEvent.BackClicked -> emit(CityPickerEffect.NavigateBack)
            is CityPickerEvent.QueryChanged -> onQueryChanged(event.query)
            is CityPickerEvent.CitySelected -> onCitySelected(event.city)
            CityPickerEvent.AllPlacesSelected -> onCitySelected(city = null)
        }
    }

    private fun onQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(
            query = query,
            cities = allCities.filterByQuery(query),
        )
    }

    private fun onCitySelected(city: City?) {
        viewModelScope.launch {
            selectCity(city)
            _effects.send(CityPickerEffect.NavigateBack)
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = getCities()) {
                is Resource.Success -> {
                    allCities = result.data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        cities = allCities.filterByQuery(_uiState.value.query),
                    )
                }
                is Resource.Failure -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.error.toUiText(),
                )
            }
        }
    }

    private fun List<City>.filterByQuery(query: String): List<City> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return this
        return filter { it.displayName.contains(normalized, ignoreCase = true) }
    }

    private fun emit(effect: CityPickerEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
