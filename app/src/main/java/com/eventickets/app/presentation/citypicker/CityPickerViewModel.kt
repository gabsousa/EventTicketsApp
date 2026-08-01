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

class CityPickerViewModel(
    private val getCities: GetCitiesUseCase,
    private val selectCity: SelectCityUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CityPickerUiState())
    val uiState: StateFlow<CityPickerUiState> = _uiState.asStateFlow()

    private val _effects = Channel<CityPickerEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        load()
    }

    fun onEvent(event: CityPickerEvent) {
        when (event) {
            CityPickerEvent.Load, CityPickerEvent.Retry -> load()
            CityPickerEvent.BackClicked -> emit(CityPickerEffect.NavigateBack)
            is CityPickerEvent.CitySelected -> onCitySelected(event.city)
        }
    }

    private fun onCitySelected(city: City) {
        viewModelScope.launch {
            selectCity(city)
            _effects.send(CityPickerEffect.NavigateBack)
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = getCities()) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    cities = result.data,
                )
                is Resource.Failure -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.error.toUiText(),
                )
            }
        }
    }

    private fun emit(effect: CityPickerEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
