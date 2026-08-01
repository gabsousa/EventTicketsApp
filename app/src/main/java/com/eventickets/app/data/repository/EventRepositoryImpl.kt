package com.eventickets.app.data.repository

import com.eventickets.app.core.network.safeApiCall
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.result.map
import com.eventickets.app.data.remote.api.EventTicketsApi
import com.eventickets.app.data.remote.dto.EventDto
import com.eventickets.app.data.remote.mapper.toDomain
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.repository.EventRepository

/**
 * Implementação de [EventRepository]. É "burra" de propósito: fala HTTP, traduz DTO->domínio
 * e trata erros via [safeApiCall]. Nenhuma regra de negócio aqui (isso é dos use cases).
 */
class EventRepositoryImpl(
    private val api: EventTicketsApi,
) : EventRepository {

    override suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>> =
        safeApiCall { api.getFeaturedEvents(cityId) }.map { it.toDomainList() }

    override suspend fun getEventsByCity(cityId: String): Resource<List<Event>> =
        safeApiCall { api.getEventsByCity(cityId) }.map { it.toDomainList() }

    override suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>> =
        safeApiCall { api.searchEvents(query, cityId) }.map { it.toDomainList() }

    override suspend fun getEventDetails(eventId: String): Resource<EventDetails> =
        safeApiCall { api.getEventDetails(eventId) }.map { it.toDomain() }

    private fun List<EventDto>.toDomainList(): List<Event> = map(EventDto::toDomain)
}
