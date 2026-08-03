package com.eventickets.app.presentation.home

import app.cash.turbine.test
import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.connectivity.NetworkMonitor
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventCategory
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.repository.EventRepository
import com.eventickets.app.domain.usecase.GetEventsByCityUseCase
import com.eventickets.app.domain.usecase.GetFeaturedEventsUseCase
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun event(id: String) = Event(
        id = id,
        name = "Show $id",
        description = "",
        city = City("sp", "São Paulo", "SP"),
        venue = "Arena",
        address = "Rua Exemplo",
        category = EventCategory.MUSIC,
        dateTime = LocalDateTime.now(),
        endDateTime = LocalDateTime.now().plusHours(2),
        price = Money(1_000),
        currency = "BRL",
        imageUrl = "",
        featured = true,
        availableTickets = 10,
    )

    private fun viewModel(
        repository: EventRepository,
        analytics: AnalyticsTracker = mockk(relaxed = true),
        networkMonitor: NetworkMonitor = FakeNetworkMonitor(),
    ) = HomeViewModel(
        getFeaturedEvents = GetFeaturedEventsUseCase(repository),
        getEventsByCity = GetEventsByCityUseCase(repository),
        observeSelectedCity = ObserveSelectedCityUseCase(FakeCityRepository()),
        networkMonitor = networkMonitor,
        analytics = analytics,
    )

    @Test
    fun `initial state starts in loading`() = runTest {
        // Repositório controlável: a 1ª chamada de load() (disparada no init) fica suspensa
        // aguardando resposta, então isLoading continua true até ela ser respondida.
        val viewModel = viewModel(ControllableEventRepository())

        assertEquals(true, viewModel.uiState.value.isLoading)
    }

    @Test
    fun `load_shouldPopulateFeaturedAndEvents_onSuccess`() = runTest {
        val repository = StaticEventRepository(
            featured = Resource.Success(listOf(event("f1"))),
            byCity = Resource.Success(listOf(event("e1"), event("e2"))),
        )
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val viewModel = viewModel(repository, analytics)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertEquals(listOf("f1"), state.featured.map { it.id })
        assertEquals(listOf("e1", "e2"), state.events.map { it.id })
        verify { analytics.logOpenHome() }
    }

    @Test
    fun `load_shouldShowError_whenFeaturedEventsFail`() = runTest {
        val repository = StaticEventRepository(featured = Resource.Failure(AppError.Network))
        val viewModel = viewModel(repository)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertTrue(state.errorMessage != null)
    }

    @Test
    fun `retry_shouldCancelPreviousLoad_andOnlyLatestResponseWins`() = runTest {
        val repository = ControllableEventRepository()
        val viewModel = viewModel(repository)
        advanceUntilIdle() // consome a 1ª carga disparada por observeCity()

        // A construção da própria ViewModel já dispara um load() inicial (índice 0), que fica
        // suspenso aguardando resposta. O 1º Retry cancela esse load inicial e dispara o de
        // índice 1; o 2º Retry cancela o de índice 1 e dispara o de índice 2 (o único "vivo").
        viewModel.onEvent(HomeEvent.Retry)
        viewModel.onEvent(HomeEvent.Retry)
        assertEquals(3, repository.featuredCalls.size)

        // Resposta do load cancelado pelo 2º Retry não deveria ter receptor.
        val staleDelivery = repository.featuredCalls[1].trySend(Resource.Success(emptyList()))
        assertTrue("resposta antiga não deveria ter um receptor ativo", staleDelivery.isFailure)

        repository.featuredCalls[2].send(Resource.Success(listOf(event("fresh"))))
        advanceUntilIdle()

        assertEquals(listOf("fresh"), viewModel.uiState.value.featured.map { it.id })
    }

    @Test
    fun `connectivity_shouldClearContentAndShowNetworkError_whenInternetDrops`() = runTest {
        val repository = StaticEventRepository(
            featured = Resource.Success(listOf(event("f1"))),
            byCity = Resource.Success(listOf(event("e1"))),
        )
        val connectivity = MutableSharedFlow<Boolean>(replay = 1)
        connectivity.tryEmit(true)
        val viewModel = viewModel(repository, networkMonitor = FakeNetworkMonitor(updates = connectivity))
        advanceUntilIdle()
        assertEquals(listOf("f1"), viewModel.uiState.value.featured.map { it.id })

        connectivity.emit(false)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.featured.isEmpty())
        assertTrue(state.events.isEmpty())
        assertTrue(state.errorMessage != null)
    }

    @Test
    fun `eventClicked_shouldEmitOpenEventDetails_andLogSelectEvent`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val viewModel = viewModel(StaticEventRepository(), analytics)

        viewModel.effects.test {
            viewModel.onEvent(HomeEvent.EventClicked("e1"))
            assertEquals(HomeEffect.OpenEventDetails("e1"), awaitItem())
        }
        verify { analytics.logSelectEvent("e1") }
    }

    @Test
    fun `cityClicked_shouldEmitOpenCityPicker`() = runTest {
        val viewModel = viewModel(StaticEventRepository())

        viewModel.effects.test {
            viewModel.onEvent(HomeEvent.CityClicked)
            assertEquals(HomeEffect.OpenCityPicker, awaitItem())
        }
    }

    private class StaticEventRepository(
        private val featured: Resource<List<Event>> = Resource.Success(emptyList()),
        private val byCity: Resource<List<Event>> = Resource.Success(emptyList()),
    ) : EventRepository {
        override suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>> = featured
        override suspend fun getEventsByCity(cityId: String?): Resource<List<Event>> = byCity
        override suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>> =
            Resource.Success(emptyList())
        override suspend fun getEventDetails(eventId: String): Resource<EventDetails> =
            Resource.Failure(AppError.NotFound)
    }

    /**
     * Controla apenas a resposta de [getFeaturedEvents] via canais (cada chamada abre um canal
     * próprio) — [getEventsByCity] responde sincronamente pois `load()` só a invoca depois que
     * a primeira já resolveu, então ela não participa da corrida sendo testada.
     */
    private class ControllableEventRepository : EventRepository {
        val featuredCalls = mutableListOf<kotlinx.coroutines.channels.Channel<Resource<List<Event>>>>()

        override suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>> {
            val channel = kotlinx.coroutines.channels.Channel<Resource<List<Event>>>()
            featuredCalls += channel
            return channel.receive()
        }

        override suspend fun getEventsByCity(cityId: String?): Resource<List<Event>> = Resource.Success(emptyList())

        override suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>> =
            Resource.Success(emptyList())
        override suspend fun getEventDetails(eventId: String): Resource<EventDetails> =
            Resource.Failure(AppError.NotFound)
    }

    private class FakeCityRepository : com.eventickets.app.domain.repository.CityRepository {
        override suspend fun getCities(): Resource<List<City>> = Resource.Success(emptyList())
        override fun observeSelectedCity() = MutableStateFlow<City?>(null)
        override suspend fun selectCity(city: City?) = Unit
    }

    private class FakeNetworkMonitor(
        connected: Boolean = true,
        private val updates: Flow<Boolean> = flowOf(connected),
    ) : NetworkMonitor {
        override fun isConnected(): Boolean = true
        override fun observe(): Flow<Boolean> = updates
    }
}
