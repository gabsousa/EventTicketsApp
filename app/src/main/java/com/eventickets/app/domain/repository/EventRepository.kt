package com.eventickets.app.domain.repository

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventDetails

/**
 * Porta (interface) da camada de domínio. A implementação concreta vive em `data`.
 *
 * Dependency Inversion (o "D" de SOLID): o domínio define o contrato; o detalhe de
 * infraestrutura (hoje, Cloud Firestore — ver [com.eventickets.app.data.repository.EventRepositoryImpl])
 * depende dele, e não o contrário.
 */
interface EventRepository {
    suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>>

    /** `cityId` nulo = todas as cidades ("Todos os lugares"). */
    suspend fun getEventsByCity(cityId: String?): Resource<List<Event>>
    suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>>
    suspend fun getEventDetails(eventId: String): Resource<EventDetails>
}
