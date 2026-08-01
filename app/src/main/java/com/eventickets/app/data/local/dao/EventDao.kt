package com.eventickets.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.eventickets.app.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow

/** Projeção de `SELECT DISTINCT city, state` — nunca um `Entity` completo para isso. */
data class CityProjection(val city: String, val state: String)

@Dao
interface EventDao {

    @Query("SELECT * FROM events ORDER BY dateEpoch ASC")
    fun getEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE featured = 1 ORDER BY dateEpoch ASC")
    fun getFeaturedEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE city = :city ORDER BY dateEpoch ASC")
    fun getEventsByCity(city: String): Flow<List<EventEntity>>

    /** `query` vazia = sem filtro de nome; `city` nula = todas as cidades. */
    @Query(
        """
        SELECT * FROM events
        WHERE (:city IS NULL OR city = :city)
          AND (:query = '' OR name LIKE '%' || :query || '%')
        ORDER BY name ASC
        """,
    )
    fun searchEvents(query: String, city: String?): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getEventById(id: String): EventEntity?

    @Query("SELECT DISTINCT city, state FROM events ORDER BY city ASC")
    fun getDistinctCities(): Flow<List<CityProjection>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<EventEntity>)

    @Update
    suspend fun update(event: EventEntity)

    @Query("DELETE FROM events")
    suspend fun clear()
}
