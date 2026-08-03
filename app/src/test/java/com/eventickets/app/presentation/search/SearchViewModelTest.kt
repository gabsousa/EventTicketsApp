package com.eventickets.app.presentation.search

import com.eventickets.app.FakeAnalyticsTracker
import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventCategory
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.repository.CityRepository
import com.eventickets.app.domain.repository.EventRepository
import com.eventickets.app.domain.repository.PreferencesRepository
import com.eventickets.app.domain.usecase.ObserveSearchSortOrderUseCase
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import com.eventickets.app.domain.usecase.SearchEventsUseCase
import com.eventickets.app.domain.usecase.SetSearchSortOrderUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

/**
 * Cobre a correção de `runSearch` cancelar uma busca anterior ainda em voo: sem isso, uma
 * resposta antiga (que demorou mais para voltar) poderia chegar depois de uma mais nova e
 * sobrescrever o resultado correto na tela — um bug de condição de corrida real, já que
 * `runSearch` tem três gatilhos independentes (digitação, troca de cidade, Retry).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `busca mais recente cancela a anterior e resposta desatualizada nao sobrescreve o estado`() = runTest {
        val repo = ControllableEventRepository()
        val preferences = StaticPreferencesRepository()
        val viewModel = SearchViewModel(
            searchEvents = SearchEventsUseCase(repo),
            observeSelectedCity = ObserveSelectedCityUseCase(StaticCityRepository()),
            observeSearchSortOrder = ObserveSearchSortOrderUseCase(preferences),
            setSearchSortOrder = SetSearchSortOrderUseCase(preferences),
            analytics = FakeAnalyticsTracker,
        )

        // A própria criação da ViewModel já dispara uma busca inicial ("" = todos os eventos).
        assertEquals(1, repo.calls.size)

        // Retry chama runSearch diretamente (sem esperar debounce) — deve CANCELAR a 1ª busca.
        viewModel.onEvent(SearchEvent.QueryChanged("rock"))
        viewModel.onEvent(SearchEvent.Retry)
        assertEquals(2, repo.calls.size)

        // A 1ª chamada foi cancelada: seu canal não tem mais ninguém recebendo.
        val staleDelivery = repo.calls[0].trySend(Resource.Success(listOf(event("stale", "Evento antigo"))))
        assertTrue("resposta antiga não deveria ter um receptor ativo", staleDelivery.isFailure)

        // A 2ª chamada (a válida) responde normalmente.
        repo.calls[1].send(Resource.Success(listOf(event("fresh", "Evento atual"))))
        advanceUntilIdle()

        assertEquals(listOf("fresh"), viewModel.uiState.value.results.map { it.id })
    }

    private fun event(id: String, name: String) = Event(
        id = id,
        name = name,
        description = "",
        city = City("c1", "São Paulo", "SP"),
        venue = "Arena",
        address = "Rua Exemplo, 100",
        category = EventCategory.OTHER,
        dateTime = LocalDateTime.now(),
        endDateTime = LocalDateTime.now().plusHours(2),
        price = Money(1_000),
        currency = "BRL",
        imageUrl = "",
        featured = false,
        availableTickets = 100,
    )

    /** Cada chamada abre um canal próprio, permitindo controlar a ordem das respostas. */
    private class ControllableEventRepository : EventRepository {
        val calls = mutableListOf<Channel<Resource<List<Event>>>>()

        override suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>> {
            val channel = Channel<Resource<List<Event>>>()
            calls += channel
            return channel.receive()
        }

        override suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>> =
            Resource.Success(emptyList())
        override suspend fun getEventsByCity(cityId: String?): Resource<List<Event>> =
            Resource.Success(emptyList())
        override suspend fun getEventDetails(eventId: String): Resource<EventDetails> =
            Resource.Failure(AppError.NotFound)
    }

    private class StaticCityRepository : CityRepository {
        override suspend fun getCities(): Resource<List<City>> = Resource.Success(emptyList())
        override fun observeSelectedCity(): Flow<City?> = flowOf(null)
        override suspend fun selectCity(city: City?) = Unit
    }

    private class StaticPreferencesRepository : PreferencesRepository {
        override fun observeSearchSortAscending(): Flow<Boolean> = flowOf(true)
        override suspend fun setSearchSortAscending(ascending: Boolean) = Unit
    }
}
