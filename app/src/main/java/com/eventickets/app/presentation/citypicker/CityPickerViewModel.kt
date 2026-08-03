package com.eventickets.app.presentation.citypicker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.usecase.GetCitiesUseCase
import com.eventickets.app.domain.usecase.SelectCityUseCase
import kotlinx.coroutines.Job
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
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CityPickerUiState())
    val uiState: StateFlow<CityPickerUiState> = _uiState.asStateFlow()

    private val _effects = Channel<CityPickerEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    /** Lista completa vinda da rede, sem filtro — permite filtrar localmente ao digitar. */
    private var allCities: List<City> = emptyList()

    /** Garante que apenas o `load()` mais recente termine escrevendo em [_uiState]. */
    private var loadJob: Job? = null

    init {
        load()
    }

    fun onEvent(event: CityPickerEvent) {
        when (event) {
            CityPickerEvent.Retry -> load()
            CityPickerEvent.BackClicked -> emit(CityPickerEffect.NavigateBack)
            is CityPickerEvent.QueryChanged -> onQueryChanged(event.query)
            is CityPickerEvent.CitySelected -> onCitySelected(event.cityId)
            CityPickerEvent.AllPlacesSelected -> onCitySelected(cityId = null)
        }
    }

    private fun onQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(
            query = query,
            cities = allCities.filterByQuery(query).map { it.toUi() },
        )
    }

    /**
     * O evento carrega só o id (como em `HomeEvent.EventClicked`) — a tela não deveria
     * precisar conhecer o modelo de domínio [City] para disparar uma seleção.
     */
    private fun onCitySelected(cityId: String?) {
        viewModelScope.launch {
            val city = cityId?.let { id -> allCities.firstOrNull { it.id == id } }
            analytics.logSelectCity(cityId)
            selectCity(city)
            _effects.send(CityPickerEffect.NavigateBack)
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            // Mantém o `errorMessage` anterior durante o retry (só o sucesso ou uma nova falha
            // o substitui) para a tela continuar mostrando o ErrorView com o botão em loading.
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val result = getCities()) {
                is Resource.Success -> {
                    allCities = result.data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = null,
                        cities = allCities.filterByQuery(_uiState.value.query).map { it.toUi() },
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

    private fun City.toUi(): CityUi = CityUi(id = id, displayName = displayName)

    private fun emit(effect: CityPickerEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
