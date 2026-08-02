package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.repository.EventRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchEventsUseCaseTest {

    @Test
    fun `nao chama o repositorio para consultas curtas`() = runTest {
        val repo = CountingEventRepository()
        val useCase = SearchEventsUseCase(repo)

        val result = useCase(query = "a", cityId = null)

        assertTrue(result is Resource.Success)
        assertEquals(0, repo.searchCount) // curto-circuito: não bateu no repositório
    }

    @Test
    fun `busca no repositorio para consultas validas`() = runTest {
        val repo = CountingEventRepository()
        val useCase = SearchEventsUseCase(repo)

        useCase(query = "rock", cityId = "sp")

        assertEquals(1, repo.searchCount)
    }

    @Test
    fun `consulta vazia busca todos os eventos no repositorio`() = runTest {
        val repo = CountingEventRepository()
        val useCase = SearchEventsUseCase(repo)

        val result = useCase(query = "", cityId = null)

        assertTrue(result is Resource.Success)
        assertEquals(1, repo.searchCount) // vazio = "sem filtro", não é curto-circuito
    }

    private class CountingEventRepository : EventRepository {
        var searchCount = 0
        override suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>> =
            Resource.Success(emptyList())
        override suspend fun getEventsByCity(cityId: String?): Resource<List<Event>> =
            Resource.Success(emptyList())
        override suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>> {
            searchCount++
            return Resource.Success(emptyList())
        }
        override suspend fun getEventDetails(eventId: String): Resource<EventDetails> =
            Resource.Failure(com.eventickets.app.core.result.AppError.NotFound)
    }
}
