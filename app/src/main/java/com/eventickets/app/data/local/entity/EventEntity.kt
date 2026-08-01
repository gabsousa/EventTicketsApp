package com.eventickets.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Representação persistida de um evento. Espelha o [com.eventickets.app.domain.model.Event]
 * de forma achatada (tipos primitivos, sem [com.eventickets.app.domain.model.City] nem
 * [com.eventickets.app.domain.model.Money]) — Room não deve conhecer tipos de domínio, e o
 * domínio não deve conhecer Room. A conversão vive só no mapper.
 *
 * `city`/`state` guardados separadamente (em vez de só o nome da cidade) para permitir a
 * consulta [com.eventickets.app.data.local.dao.EventDao.getDistinctCities] montar
 * [com.eventickets.app.domain.model.City] completo sem depender de nenhuma tabela adicional.
 *
 * Índices em `city`, `category` e `featured`: são exatamente os campos usados nos filtros de
 * Home/Search (`getEventsByCity`, `getFeaturedEvents`).
 */
@Entity(
    tableName = "events",
    indices = [Index("city"), Index("category"), Index("featured")],
)
data class EventEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val city: String,
    val state: String,
    val venue: String,
    val address: String,
    val category: String,
    val dateEpoch: Long,
    val endDateEpoch: Long,
    val priceCents: Long,
    val currency: String,
    val imageUrl: String,
    val featured: Boolean,
    val availableTickets: Int,
)
