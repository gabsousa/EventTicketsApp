package com.eventickets.app.presentation.citypicker

import androidx.compose.runtime.Immutable
import com.eventickets.app.core.ui.UiText

/**
 * Cidade já formatada para exibição — o contrato desta tela não expõe o modelo de domínio
 * [com.eventickets.app.domain.model.City] diretamente, mesmo padrão usado por
 * [com.eventickets.app.presentation.model.EventUi] em Home/Search.
 */
@Immutable
data class CityUi(
    val id: String,
    val displayName: String,
)

@Immutable
data class CityPickerUiState(
    val isLoading: Boolean = false,
    val query: String = "",
    val cities: List<CityUi> = emptyList(),
    val errorMessage: UiText? = null,
) {
    val showEmpty: Boolean
        get() = !isLoading && errorMessage == null && cities.isEmpty()
}

sealed interface CityPickerEvent {
    data object Retry : CityPickerEvent
    data object BackClicked : CityPickerEvent
    data class QueryChanged(val query: String) : CityPickerEvent
    data class CitySelected(val cityId: String) : CityPickerEvent
    data object AllPlacesSelected : CityPickerEvent
}

sealed interface CityPickerEffect {
    data object NavigateBack : CityPickerEffect
}
