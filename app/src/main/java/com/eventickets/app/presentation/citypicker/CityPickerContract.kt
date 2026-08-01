package com.eventickets.app.presentation.citypicker

import com.eventickets.app.core.ui.UiText
import com.eventickets.app.domain.model.City

data class CityPickerUiState(
    val isLoading: Boolean = false,
    val query: String = "",
    val cities: List<City> = emptyList(),
    val errorMessage: UiText? = null,
) {
    val showEmpty: Boolean
        get() = !isLoading && errorMessage == null && cities.isEmpty()
}

sealed interface CityPickerEvent {
    data object Load : CityPickerEvent
    data object Retry : CityPickerEvent
    data object BackClicked : CityPickerEvent
    data class QueryChanged(val query: String) : CityPickerEvent
    data class CitySelected(val city: City) : CityPickerEvent
    data object AllPlacesSelected : CityPickerEvent
}

sealed interface CityPickerEffect {
    data object NavigateBack : CityPickerEffect
}
