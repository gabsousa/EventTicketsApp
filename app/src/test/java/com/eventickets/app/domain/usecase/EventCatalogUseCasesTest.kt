package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventCategory
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.TicketType
import com.eventickets.app.domain.repository.CityRepository
import com.eventickets.app.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

/**
 * Cobre as finas delegações do catálogo: [GetFeaturedEventsUseCase], [GetEventsByCityUseCase],
 * [GetEventDetailsUseCase], [GetCitiesUseCase], [ObserveSelectedCityUseCase] e [SelectCityUseCase].
 * Nenhuma tem regra de negócio própria — o valor do teste é garantir que o parâmetro certo chega
 * ao repositório e que sucesso/erro passam intactos, contra regressão de assinatura.
 */
class EventCatalogUseCasesTest {

    private fun event(id: String) = Event(
        id = id,
        name = "Show",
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

    @Test
    fun `getFeaturedEvents_shouldForwardCityId_andReturnRepositoryResult`() = runTest {
        val expected = event("e1")
        val repository = RecordingEventRepository(featuredResult = Resource.Success(listOf(expected)))
        val useCase = GetFeaturedEventsUseCase(repository)

        val result = useCase("sp")

        assertEquals(Resource.Success(listOf(expected)), result)
        assertEquals("sp", repository.lastCityIdForFeatured)
    }

    @Test
    fun `getEventsByCity_shouldPropagateNetworkFailure`() = runTest {
        val repository = RecordingEventRepository(byCityResult = Resource.Failure(AppError.Network))
        val useCase = GetEventsByCityUseCase(repository)

        val result = useCase(cityId = null)

        assertEquals(Resource.Failure(AppError.Network), result)
    }

    @Test
    fun `getEventDetails_shouldReturnNotFound_whenEventDoesNotExist`() = runTest {
        val repository = RecordingEventRepository(detailsResult = Resource.Failure(AppError.NotFound))
        val useCase = GetEventDetailsUseCase(repository)

        val result = useCase("missing")

        assertEquals(Resource.Failure(AppError.NotFound), result)
    }

    @Test
    fun `getEventDetails_shouldReturnEventDetails_whenEventExists`() = runTest {
        val details = EventDetails(event = event("e1"), ticketTypes = emptyList<TicketType>())
        val repository = RecordingEventRepository(detailsResult = Resource.Success(details))
        val useCase = GetEventDetailsUseCase(repository)

        val result = useCase("e1")

        assertEquals(Resource.Success(details), result)
    }

    @Test
    fun `getCities_shouldReturnEmptyList_whenCatalogHasNoCities`() = runTest {
        val repository = FakeCityRepository(citiesResult = Resource.Success(emptyList()))
        val useCase = GetCitiesUseCase(repository)

        val result = useCase()

        assertEquals(Resource.Success(emptyList<City>()), result)
    }

    @Test
    fun `observeSelectedCity_shouldReturnFlowFromRepository`() = runTest {
        val city = City("sp", "São Paulo", "SP")
        val repository = FakeCityRepository(selectedCity = flowOf(city))
        val useCase = ObserveSelectedCityUseCase(repository)

        assertEquals(city, useCase().let { flow -> var last: City? = null; flow.collect { last = it }; last })
    }

    @Test
    fun `selectCity_shouldForwardCityToRepository`() = runTest {
        val repository = FakeCityRepository()
        val useCase = SelectCityUseCase(repository)
        val city = City("sp", "São Paulo", "SP")

        useCase(city)

        assertEquals(city, repository.lastSelected)
    }

    @Test
    fun `selectCity_withNull_shouldClearSelection`() = runTest {
        val repository = FakeCityRepository()
        val useCase = SelectCityUseCase(repository)

        useCase(null)

        assertEquals(null, repository.lastSelected)
        assertEquals(1, repository.selectCount)
    }

    private class RecordingEventRepository(
        private val featuredResult: Resource<List<Event>> = Resource.Success(emptyList()),
        private val byCityResult: Resource<List<Event>> = Resource.Success(emptyList()),
        private val detailsResult: Resource<EventDetails> = Resource.Failure(AppError.NotFound),
    ) : EventRepository {
        var lastCityIdForFeatured: String? = null

        override suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>> {
            lastCityIdForFeatured = cityId
            return featuredResult
        }
        override suspend fun getEventsByCity(cityId: String?): Resource<List<Event>> = byCityResult
        override suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>> =
            Resource.Success(emptyList())
        override suspend fun getEventDetails(eventId: String): Resource<EventDetails> = detailsResult
    }

    private class FakeCityRepository(
        private val citiesResult: Resource<List<City>> = Resource.Success(emptyList()),
        private val selectedCity: Flow<City?> = flowOf(null),
    ) : CityRepository {
        var lastSelected: City? = null
        var selectCount = 0

        override suspend fun getCities(): Resource<List<City>> = citiesResult
        override fun observeSelectedCity(): Flow<City?> = selectedCity
        override suspend fun selectCity(city: City?) {
            selectCount++
            lastSelected = city
        }
    }
}
