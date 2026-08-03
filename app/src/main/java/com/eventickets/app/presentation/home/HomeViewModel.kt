package com.eventickets.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.connectivity.NetworkMonitor
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.usecase.GetEventsByCityUseCase
import com.eventickets.app.domain.usecase.GetFeaturedEventsUseCase
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import com.eventickets.app.presentation.model.toUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel da Home. Detém TODA a lógica: carrega dados, observa a cidade, mapeia domínio->UI
 * e traduz erros. Expõe estado por [StateFlow] (nunca LiveData) e efeitos por um canal.
 */
class HomeViewModel(
    private val getFeaturedEvents: GetFeaturedEventsUseCase,
    private val getEventsByCity: GetEventsByCityUseCase,
    private val observeSelectedCity: ObserveSelectedCityUseCase,
    private val networkMonitor: NetworkMonitor,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    // Começa em loading: até a primeira emissão de observeSelectedCity() (DataStore) chegar e
    // disparar load(), o estado padrão teria isLoading=false + listas vazias, o que renderiria
    // como EmptyState ("Nenhum evento por aqui") por um instante em vez do skeleton.
    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var selectedCity: City? = null

    /** Garante que apenas o `load()` mais recente termine escrevendo em [_uiState] — ver [load]. */
    private var loadJob: Job? = null

    init {
        analytics.logOpenHome()
        observeCity()
        observeConnectivity()
    }

    /** Ponto único de entrada de intenções da UI. */
    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.Retry -> load()
            HomeEvent.CityClicked -> emit(HomeEffect.OpenCityPicker)
            is HomeEvent.EventClicked -> {
                analytics.logSelectEvent(event.eventId)
                emit(HomeEffect.OpenEventDetails(event.eventId))
            }
        }
    }

    private fun observeCity() {
        viewModelScope.launch {
            observeSelectedCity().collect { city ->
                selectedCity = city
                _uiState.value = _uiState.value.copy(selectedCityName = city?.displayName)
                load()
            }
        }
    }

    /**
     * Cancela um `load()` anterior ainda em voo antes de iniciar um novo. Sem isso, trocar
     * de cidade rapidamente (ou clicar Retry mais de uma vez) poderia deixar uma resposta
     * antiga, que demorou mais para chegar, sobrescrever o resultado mais recente na tela.
     */
    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            // Mantém o `errorMessage` anterior durante o retry (só o sucesso ou uma nova falha
            // o substitui) para a tela continuar mostrando o ErrorView com o botão em loading,
            // em vez de trocar para o skeleton — dá feedback visível de que o clique teve efeito.
            _uiState.value = _uiState.value.copy(isLoading = true)

            val cityId = selectedCity?.id
            val featuredResult = getFeaturedEvents(cityId)
            val eventsResult = getEventsByCity(cityId)

            when {
                featuredResult is Resource.Failure ->
                    showError(featuredResult)

                eventsResult is Resource.Failure ->
                    showError(eventsResult)

                featuredResult is Resource.Success && eventsResult is Resource.Success ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = null,
                        featured = featuredResult.data.map { it.toUi() },
                        events = eventsResult.data.map { it.toUi() },
                    )
            }
        }
    }

    private fun showError(failure: Resource.Failure) {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            errorMessage = failure.error.toUiText(),
        )
    }

    /**
     * A internet cair enquanto o usuário está parado na Home, olhando eventos já carregados,
     * não dispara nenhuma chamada de rede sozinha — sem observar a conectividade, os eventos
     * (em memória, possivelmente já desatualizados) continuariam na tela indefinidamente, dando
     * a falsa impressão de que ainda são válidos. Assim que a conexão cai, cancela um load em
     * andamento e troca para o ErrorView na hora, sem esperar a próxima ação do usuário.
     */
    private fun observeConnectivity() {
        viewModelScope.launch {
            networkMonitor.observe().collect { connected ->
                if (!connected) handleDisconnected()
            }
        }
    }

    private fun handleDisconnected() {
        val current = _uiState.value
        if (current.featured.isEmpty() && current.events.isEmpty() && current.errorMessage == null) return

        loadJob?.cancel()
        _uiState.value = current.copy(
            isLoading = false,
            featured = emptyList(),
            events = emptyList(),
            errorMessage = AppError.Network.toUiText(),
        )
    }

    private fun emit(effect: HomeEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
