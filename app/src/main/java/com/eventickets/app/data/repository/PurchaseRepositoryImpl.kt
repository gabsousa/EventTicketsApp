package com.eventickets.app.data.repository

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.firebase.toAppError
import com.eventickets.app.data.mapper.toDomain
import com.eventickets.app.data.mapper.toDto
import com.eventickets.app.data.remote.firebase.dto.TicketDto
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.Purchase
import com.eventickets.app.domain.model.PurchaseStatus
import com.eventickets.app.domain.repository.PurchaseRepository
import com.eventickets.app.domain.session.SessionManager
import com.google.firebase.Timestamp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import java.time.LocalDateTime
import java.util.UUID

/**
 * Cloud Firestore (`tickets/{ticketId}`) é a única fonte de ingressos — sem cache local
 * próprio. Uma linha de carrinho ([com.eventickets.app.domain.model.TicketSelection]) vira UM
 * documento: "2x Pista" gera um ticket com `quantity = 2`, não dois documentos separados.
 *
 * Compra e cancelamento usam [FirebaseFirestore.runTransaction] sobre o documento do evento
 * (`availableTickets`) para nunca vender/devolver mais ingressos do que existem, mesmo com
 * duas compras concorrentes.
 */
class PurchaseRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager,
    private val analytics: AnalyticsTracker,
    private val crashlytics: FirebaseCrashlytics,
) : PurchaseRepository {

    override suspend fun confirmPurchase(
        cart: Cart,
        payment: PaymentConfirmation,
        userId: String,
    ): Resource<List<Purchase>> {
        val eventRef = firestore.collection(EVENTS_COLLECTION).document(cart.eventId)
        val ticketRefs = cart.selections.map { firestore.collection(TICKETS_COLLECTION).document() }
        val now = LocalDateTime.now()

        val purchases = cart.selections.mapIndexed { index, selection ->
            Purchase(
                purchaseId = ticketRefs[index].id,
                userId = userId,
                eventId = cart.eventId,
                eventName = cart.eventTitle,
                city = cart.city,
                venue = cart.venue,
                eventDate = cart.eventDateTime,
                quantity = selection.quantity,
                unitPrice = selection.ticketType.price,
                totalPrice = selection.subtotal,
                purchaseDate = now,
                status = PurchaseStatus.PURCHASED,
                qrCode = "PURCHASE:${payment.transactionId}:${UUID.randomUUID()}",
            )
        }

        return try {
            firestore.runTransaction { transaction ->
                val eventSnapshot = transaction.get(eventRef)
                val available = eventSnapshot.getLong(FIELD_AVAILABLE_TICKETS) ?: 0L
                val requested = cart.totalItems
                if (available < requested) throw QuantityUnavailableException()

                transaction.update(eventRef, FIELD_AVAILABLE_TICKETS, available - requested)
                purchases.forEachIndexed { index, purchase ->
                    transaction.set(ticketRefs[index], purchase.toDto())
                }
            }.await()
            Resource.Success(purchases)
        } catch (e: QuantityUnavailableException) {
            Resource.Failure(AppError.QuantityUnavailable)
        } catch (e: Exception) {
            onFirestoreFailure("confirmPurchase", e)
        }
    }

    override fun observePurchases(): Flow<List<Purchase>> {
        val uid = sessionManager.currentUserId() ?: return flowOf(emptyList())
        return callbackFlow {
            val registration = firestore.collection(TICKETS_COLLECTION)
                .whereEqualTo(FIELD_USER_ID, uid)
                .orderBy(FIELD_PURCHASE_DATE, Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        // Propaga como exceção do Flow — erros aqui são reais (índice composto
                        // faltando, permissão negada, sessão morta) e esconder atrás de uma
                        // lista vazia é enganoso ("você não tem ingressos" quando na verdade a
                        // consulta falhou). O coletor (ver TicketViewModel) trata essa exceção
                        // com um estado de erro visível — não derruba mais o app, então não há
                        // motivo para esconder o erro em vez de mostrá-lo.
                        analytics.logFirestoreError("observePurchases", error.toAppError()::class.simpleName.orEmpty())
                        crashlytics.recordException(error)
                        close(error)
                        return@addSnapshotListener
                    }
                    // toObjects() desserializa via reflexão e pode lançar (ex.: um campo com
                    // tipo incompatível num documento editado manualmente no Console) — dentro
                    // de um callback do Firestore isso não pode escapar sem tratamento, senão
                    // derruba o app do mesmo jeito que um erro de rede não tratado derrubaria.
                    val purchases = try {
                        snapshot?.toObjects(TicketDto::class.java)?.map { it.toDomain() }.orEmpty()
                    } catch (e: Exception) {
                        analytics.logFirestoreError("observePurchases", "DeserializationError")
                        crashlytics.recordException(e)
                        emptyList()
                    }
                    trySend(purchases)
                }
            awaitClose { registration.remove() }
        }
    }

    override suspend fun cancelPurchase(purchaseId: String): Resource<Unit> {
        val uid = sessionManager.currentUserId() ?: return Resource.Failure(AppError.Unauthorized)
        val ticketRef = firestore.collection(TICKETS_COLLECTION).document(purchaseId)

        return try {
            firestore.runTransaction { transaction ->
                val ticketSnapshot = transaction.get(ticketRef)
                val ticket = ticketSnapshot.toObject(TicketDto::class.java)
                    ?: throw TicketNotFoundException()
                if (ticket.userId != uid) throw TicketNotFoundException()
                if (ticket.status != PurchaseStatus.PURCHASED.name) throw TicketNotFoundException()

                val eventRef = firestore.collection(EVENTS_COLLECTION).document(ticket.eventId)
                val eventSnapshot = transaction.get(eventRef)
                if (eventSnapshot.exists()) {
                    val available = eventSnapshot.getLong(FIELD_AVAILABLE_TICKETS) ?: 0L
                    transaction.update(eventRef, FIELD_AVAILABLE_TICKETS, available + ticket.quantity)
                }

                transaction.update(
                    ticketRef,
                    mapOf(
                        FIELD_STATUS to PurchaseStatus.CANCELLED.name,
                        FIELD_CANCELLED_AT to Timestamp.now(),
                    ),
                )
            }.await()
            Resource.Success(Unit)
        } catch (e: TicketNotFoundException) {
            Resource.Failure(AppError.NotFound)
        } catch (e: Exception) {
            onFirestoreFailure("cancelPurchase", e)
        }
    }

    private fun <T> onFirestoreFailure(operation: String, e: Exception): Resource<T> {
        val error = e.toAppError()
        analytics.logFirestoreError(operation, error::class.simpleName.orEmpty())
        crashlytics.recordException(e)
        return Resource.Failure(error)
    }

    private class QuantityUnavailableException : Exception()
    private class TicketNotFoundException : Exception()

    private companion object {
        const val EVENTS_COLLECTION = "events"
        const val TICKETS_COLLECTION = "tickets"
        const val FIELD_AVAILABLE_TICKETS = "availableTickets"
        const val FIELD_USER_ID = "userId"
        const val FIELD_PURCHASE_DATE = "purchaseDate"
        const val FIELD_STATUS = "status"
        const val FIELD_CANCELLED_AT = "cancelledAt"
    }
}
