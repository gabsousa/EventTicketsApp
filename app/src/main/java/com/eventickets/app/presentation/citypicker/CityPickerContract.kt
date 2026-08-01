package com.eventickets.app.presentation.citypicker

import com.eventickets.app.core.ui.UiText
import com.eventickets.app.domain.model.City

data class CityPickerUiState(
    val isLoading: Boolean = false,
    val cities: List<City> = emptyList(),
    val errorMessage: UiText? = null,
)

sealed interface CityPickerEvent {
    data object Load : CityPickerEvent
    data object Retry : CityPickerEvent
    data object BackClicked : CityPickerEvent
    data class CitySelected(val city: City) : CityPickerEvent
}

sealed interface CityPickerEffect {
    data object NavigateBack : CityPickerEffect
}
