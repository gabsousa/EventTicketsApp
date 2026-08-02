package com.eventickets.app.data.repository

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.local.EventCatalogSynchronizer
import com.eventickets.app.data.local.dao.EventDao
import com.eventickets.app.data.local.entity.EventEntity
import com.eventickets.app.data.mapper.toDomain
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.model.TicketType
import com.eventickets.app.domain.repository.EventRepository
import kotlinx.coroutines.flow.first

/**
 * Implementação de [EventRepository]. Fluxo: `assets/events.json` -> Room (via [EventDao])
 * -> domínio. A UI/ViewModel nunca vê JSON nem Room — só [Event].
 *
 * A sincronização JSON->Room em si é responsabilidade de [EventCatalogSynchronizer]
 * (compartilhada com [CityRepositoryImpl], já que cidades derivam dos eventos). Esta classe
 * só orquestra: garante que sincronizou, lê do Room, mapeia para domínio.
 *
 * Offline-first: se o Room já tem dados, eles são retornados mesmo que a sincronização mais
 * recente tenha falhado — o app continua funcionando com o que já tinha. Só propaga
 * [AppError] quando o Room está REALMENTE vazio E a sincronização falhou (aí sim a causa
 * real é mostrada: arquivo não encontrado, JSON inválido, ou erro de banco — nunca
 * [AppError.Network], que não faz sentido para um arquivo local).
 */
class EventRepositoryImpl(
    private val synchronizer: EventCatalogSynchronizer,
    private val eventDao: EventDao,
) : EventRepository {

    override suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>> {
        val syncFailure = synchronizer.ensureSynced()
        val events = eventDao.getFeaturedEvents().first()
            .map(EventEntity::toDomain)
            .let { list -> cityId?.let { id -> list.filter { it.city.id == id } } ?: list }
        return events.orFailureFrom(syncFailure)
    }

    override suspend fun getEventsByCity(cityId: String?): Resource<List<Event>> {
        val syncFailure = synchronizer.ensureSynced()
        val entities = if (cityId != null) {
            eventDao.getEventsByCity(cityId).first()
        } else {
            eventDao.getEvents().first()
        }
        val events = entities.map(EventEntity::toDomain)
        return events.orFailureFrom(syncFailure)
    }

    override suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>> {
        val syncFailure = synchronizer.ensureSynced()
        val events = eventDao.searchEvents(query.trim(), cityId).first().map(EventEntity::toDomain)
        return events.orFailureFrom(syncFailure)
    }

    override suspend fun getEventDetails(eventId: String): Resource<EventDetails> {
        synchronizer.ensureSynced()
        val entity = eventDao.getEventById(eventId) ?: return Resource.Failure(AppError.NotFound)
        val event = entity.toDomain()
        return Resource.Success(EventDetails(event = event, ticketTypes = listOf(event.toGeneralAdmission())))
    }

    /**
     * O JSON local não modela tipos/lotes de ingresso (só um preço e uma quantidade por
     * evento) — sintetiza um único [TicketType] "geral" a partir desses dois campos. Isso
     * mantém EventDetails/checkout (que já trabalham com `List<TicketType>`) funcionando sem
     * nenhuma mudança em ViewModel/UseCase/tela; se o catálogo evoluir para múltiplos lotes
     * por evento, só este método precisa mudar.
     */
    private fun Event.toGeneralAdmission(): TicketType = TicketType(
        id = "$id-general",
        eventId = id,
        name = "Ingresso",
        description = "Entrada geral",
        price = price,
        available = availableTickets,
        maxPerOrder = minOf(availableTickets, MAX_PER_ORDER_DEFAULT),
    )

    /** Room vazio + sync falhou = mostra a causa real; Room vazio + sync ok = lista vazia é resultado válido. */
    private fun List<Event>.orFailureFrom(syncFailure: Resource.Failure?): Resource<List<Event>> =
        if (isEmpty() && syncFailure != null) syncFailure else Resource.Success(this)

    private companion object {
        const val MAX_PER_ORDER_DEFAULT = 6
    }
}
