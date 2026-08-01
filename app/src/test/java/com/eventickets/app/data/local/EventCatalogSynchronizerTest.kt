package com.eventickets.app.data.local

import com.eventickets.app.core.result.AppError
import com.eventickets.app.data.local.dao.CityProjection
import com.eventickets.app.data.local.dao.EventDao
import com.eventickets.app.data.local.datasource.LocalAssetNotFoundException
import com.eventickets.app.data.local.datasource.LocalJsonDataSource
import com.eventickets.app.data.local.datasource.LocalJsonParseException
import com.eventickets.app.data.local.datasource.dto.EventJsonDto
import com.eventickets.app.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * Cobre a garantia central deste trabalho: falhas de leitura de `assets/events.json` (arquivo
 * ausente, JSON inválido) nunca são relatadas como [AppError.Network] — não há rede
 * envolvida em ler um asset local, e reaproveitar esse erro esconderia a causa real.
 */
class EventCatalogSynchronizerTest {

    @Test
    fun `asset ausente gera LocalFileNotFound, nunca Network`() = runTest {
        val dataSource = object : LocalJsonDataSource {
            override suspend fun loadEvents(): List<EventJsonDto> =
                throw LocalAssetNotFoundException("events.json", IOException("not found"))
        }
        val synchronizer = EventCatalogSynchronizer(dataSource, FakeEventDao())

        val failure = synchronizer.ensureSynced()

        assertEquals(AppError.LocalFileNotFound, failure?.error)
    }

    @Test
    fun `json invalido gera LocalDataCorrupted, nunca Network`() = runTest {
        val dataSource = object : LocalJsonDataSource {
            override suspend fun loadEvents(): List<EventJsonDto> =
                throw LocalJsonParseException("events.json", SerializationException("campo inválido"))
        }
        val synchronizer = EventCatalogSynchronizer(dataSource, FakeEventDao())

        val failure = synchronizer.ensureSynced()

        assertTrue(failure?.error is AppError.LocalDataCorrupted)
    }

    @Test
    fun `sincroniza apenas uma vez por processo mesmo com varias chamadas`() = runTest {
        var loadCount = 0
        val dataSource = object : LocalJsonDataSource {
            override suspend fun loadEvents(): List<EventJsonDto> {
                loadCount++
                return emptyList()
            }
        }
        val synchronizer = EventCatalogSynchronizer(dataSource, FakeEventDao())

        synchronizer.ensureSynced()
        synchronizer.ensureSynced()
        synchronizer.ensureSynced()

        assertEquals(1, loadCount)
    }

    @Test
    fun `sincronizacao bem sucedida nao retorna falha`() = runTest {
        val dataSource = object : LocalJsonDataSource {
            override suspend fun loadEvents(): List<EventJsonDto> = emptyList()
        }
        val synchronizer = EventCatalogSynchronizer(dataSource, FakeEventDao())

        val failure = synchronizer.ensureSynced()

        assertEquals(null, failure)
    }

    private class FakeEventDao : EventDao {
        override fun getEvents(): Flow<List<EventEntity>> = flowOf(emptyList())
        override fun getFeaturedEvents(): Flow<List<EventEntity>> = flowOf(emptyList())
        override fun getEventsByCity(city: String): Flow<List<EventEntity>> = flowOf(emptyList())
        override fun searchEvents(query: String, city: String?): Flow<List<EventEntity>> = flowOf(emptyList())
        override suspend fun getEventById(id: String): EventEntity? = null
        override fun getDistinctCities(): Flow<List<CityProjection>> = flowOf(emptyList())
        override suspend fun insertAll(events: List<EventEntity>) = Unit
        override suspend fun update(event: EventEntity) = Unit
        override suspend fun clear() = Unit
    }
}
