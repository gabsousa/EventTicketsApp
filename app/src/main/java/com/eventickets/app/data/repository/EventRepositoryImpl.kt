package com.eventickets.app.data.repository

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.firebase.toAppError
import com.eventickets.app.data.mapper.toDomain
import com.eventickets.app.data.remote.firebase.dto.EventDto
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.connectivity.NetworkMonitor
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.model.TicketType
import com.eventickets.app.domain.repository.EventRepository
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Implementação de [EventRepository] sobre Cloud Firestore (`events/{eventId}`). A UI/ViewModel
 * nunca vê `EventDto`/Firestore — só [Event].
 *
 * Checa [NetworkMonitor] antes de qualquer chamada: sem conexão, falha imediatamente com
 * [AppError.Network] em vez de esperar o Firestore tentar (e só então estourar timeout) —
 * mais rápido para o usuário e evita um resultado ambíguo vindo do cache offline do SDK.
 */
class EventRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val networkMonitor: NetworkMonitor,
    private val analytics: AnalyticsTracker,
    private val crashlytics: FirebaseCrashlytics,
) : EventRepository {

    override suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>> = fetch("getFeaturedEvents") {
        var query = eventsCollection().whereEqualTo(FIELD_FEATURED, true)
        if (cityId != null) query = query.whereEqualTo(FIELD_CITY, cityId)
        query.get().await().toObjects(EventDto::class.java).map { it.toDomain() }
    }

    override suspend fun getEventsByCity(cityId: String?): Resource<List<Event>> = fetch("getEventsByCity") {
        val query = if (cityId != null) {
            eventsCollection().whereEqualTo(FIELD_CITY, cityId)
        } else {
            eventsCollection()
        }
        query.get().await().toObjects(EventDto::class.java).map { it.toDomain() }
    }

    override suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>> =
        fetch("searchEvents") {
            val firestoreQuery = if (cityId != null) {
                eventsCollection().whereEqualTo(FIELD_CITY, cityId)
            } else {
                eventsCollection()
            }
            val normalizedQuery = query.trim()
            firestoreQuery.get().await().toObjects(EventDto::class.java)
                .map { it.toDomain() }
                .filter { it.name.contains(normalizedQuery, ignoreCase = true) }
        }

    override suspend fun getEventDetails(eventId: String): Resource<EventDetails> {
        if (!networkMonitor.isConnected()) return Resource.Failure(AppError.Network)
        return try {
            val snapshot = eventsCollection().document(eventId).get().await()
            val event = snapshot.toObject(EventDto::class.java)?.toDomain()
                ?: return Resource.Failure(AppError.NotFound)
            Resource.Success(EventDetails(event = event, ticketTypes = listOf(event.toGeneralAdmission())))
        } catch (e: Exception) {
            onFirestoreFailure("getEventDetails", e)
        }
    }

    private suspend fun fetch(operation: String, block: suspend () -> List<Event>): Resource<List<Event>> {
        if (!networkMonitor.isConnected()) return Resource.Failure(AppError.Network)
        return try {
            Resource.Success(block())
        } catch (e: Exception) {
            onFirestoreFailure(operation, e)
        }
    }

    private fun <T> onFirestoreFailure(operation: String, e: Exception): Resource<T> {
        val error = e.toAppError()
        analytics.logFirestoreError(operation, error::class.simpleName.orEmpty())
        crashlytics.recordException(e)
        return Resource.Failure(error)
    }

    private fun eventsCollection() = firestore.collection(EVENTS_COLLECTION)

    /**
     * O catálogo hoje não modela tipos/lotes de ingresso (só um preço e uma quantidade por
     * evento) — sintetiza um único [TicketType] "geral" a partir desses dois campos. Se o
     * catálogo evoluir para múltiplos lotes por evento, só este método precisa mudar.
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

    private companion object {
        const val EVENTS_COLLECTION = "events"
        const val FIELD_FEATURED = "featured"
        const val FIELD_CITY = "city"
        const val MAX_PER_ORDER_DEFAULT = 6
    }
}
