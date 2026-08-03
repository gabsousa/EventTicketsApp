package com.eventickets.app.data.repository

import app.cash.turbine.test
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.remote.firebase.dto.TicketDto
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.PaymentMethod
import com.eventickets.app.domain.model.PurchaseStatus
import com.eventickets.app.domain.model.TicketSelection
import com.eventickets.app.domain.model.TicketType
import com.eventickets.app.domain.session.SessionManager
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Timestamp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.EventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Transaction
import io.mockk.CapturingSlot
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

/**
 * A implementação real fala com [FirebaseFirestore] através de uma cadeia de chamadas
 * (`collection().document()`, `runTransaction { }`, `addSnapshotListener { }`) — os testes aqui
 * mockam essa cadeia com MockK para exercitar as regras de negócio (limite de estoque,
 * cancelamento idempotente, tradução de erro) sem precisar de um Firestore real ou emulador.
 */
class PurchaseRepositoryImplTest {

    private val firestore = mockk<FirebaseFirestore>()
    private val sessionManager = mockk<SessionManager>()
    private val analytics = mockk<AnalyticsTracker>(relaxed = true)
    private val crashlytics = mockk<FirebaseCrashlytics>(relaxed = true)

    private val repository = PurchaseRepositoryImpl(firestore, sessionManager, analytics, crashlytics)

    private val ticketType = TicketType(
        id = "tt1",
        eventId = "e1",
        name = "Pista",
        description = "",
        price = Money(10_000),
        available = 10,
        maxPerOrder = 4,
    )

    private fun cart(quantity: Int = 2) = Cart(
        eventId = "e1",
        eventTitle = "Show",
        venue = "Arena",
        city = "São Paulo",
        eventDateTime = LocalDateTime.now(),
        selections = listOf(TicketSelection(ticketType, quantity)),
    )

    /** Prepara `firestore.collection("events").document(eventId)` e `runTransaction { }`. */
    private fun stubTransaction(availableTickets: Long, eventExists: Boolean = true): Transaction {
        val eventsCollection = mockk<CollectionReference>()
        val eventRef = mockk<DocumentReference>(relaxed = true)
        val ticketsCollection = mockk<CollectionReference>()
        val ticketRef = mockk<DocumentReference>(relaxed = true)
        val eventSnapshot = mockk<DocumentSnapshot>()
        val transaction = mockk<Transaction>(relaxed = true)

        every { firestore.collection("events") } returns eventsCollection
        every { eventsCollection.document("e1") } returns eventRef
        every { firestore.collection("tickets") } returns ticketsCollection
        every { ticketsCollection.document() } returns ticketRef
        every { ticketRef.id } returns "generated-ticket-id"

        every { transaction.get(eventRef) } returns eventSnapshot
        every { eventSnapshot.exists() } returns eventExists
        every { eventSnapshot.getLong("availableTickets") } returns availableTickets

        every { firestore.runTransaction<Any>(any()) } answers {
            val function = firstArg<Transaction.Function<Any>>()
            try {
                Tasks.forResult(function.apply(transaction))
            } catch (e: Exception) {
                Tasks.forException(e)
            }
        }

        return transaction
    }

    @Test
    fun `confirmPurchase_shouldReturnSuccess_whenStockIsAvailable`() = runTest {
        stubTransaction(availableTickets = 10)

        val result = repository.confirmPurchase(
            cart = cart(quantity = 2),
            payment = PaymentConfirmation("tx1", PaymentMethod.PIX, Money(20_000)),
            userId = "u1",
        )

        assertTrue(result is Resource.Success)
        assertEquals(1, (result as Resource.Success).data.size)
        assertEquals(2, result.data.first().quantity)
    }

    @Test
    fun `confirmPurchase_shouldReturnQuantityUnavailable_whenStockIsInsufficient`() = runTest {
        stubTransaction(availableTickets = 1) // pedido de 2, só 1 disponível

        val result = repository.confirmPurchase(
            cart = cart(quantity = 2),
            payment = PaymentConfirmation("tx1", PaymentMethod.PIX, Money(20_000)),
            userId = "u1",
        )

        assertEquals(Resource.Failure(AppError.QuantityUnavailable), result)
    }

    /**
     * Usa uma exceção genérica (não [com.google.firebase.firestore.FirebaseFirestoreException])
     * para exercitar o caminho de erro: o `<clinit>` de `FirebaseFirestoreException.Code` chama
     * `android.util.SparseArray`, que o android.jar de teste (não-Robolectric) não suporta — só
     * REFERENCIAR aquele enum já derruba a JVM de teste. Ver nota no relatório final.
     */
    @Test
    fun `confirmPurchase_shouldMapGenericFailure_toUnknown_andRecordCrashlytics`() = runTest {
        val eventsCollection = mockk<CollectionReference>()
        val eventRef = mockk<DocumentReference>(relaxed = true)
        val ticketsCollection = mockk<CollectionReference>()
        every { firestore.collection("events") } returns eventsCollection
        every { eventsCollection.document("e1") } returns eventRef
        every { firestore.collection("tickets") } returns ticketsCollection
        every { ticketsCollection.document() } returns mockk(relaxed = true)
        every { firestore.runTransaction<Any>(any()) } returns Tasks.forException(RuntimeException("indisponível"))

        val result = repository.confirmPurchase(
            cart = cart(),
            payment = PaymentConfirmation("tx1", PaymentMethod.PIX, Money(20_000)),
            userId = "u1",
        )

        assertEquals(Resource.Failure(AppError.Unknown("indisponível")), result)
        verify { crashlytics.recordException(any()) }
        verify { analytics.logFirestoreError("confirmPurchase", "Unknown") }
    }

    @Test
    fun `observePurchases_shouldReturnEmptyList_whenNoUserIsAuthenticated`() = runTest {
        every { sessionManager.currentUserId() } returns null

        repository.observePurchases().test {
            assertEquals(emptyList<Any>(), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `observePurchases_shouldEmitMappedPurchases_fromSnapshot`() = runTest {
        every { sessionManager.currentUserId() } returns "u1"
        val listenerSlot: CapturingSlot<EventListener<QuerySnapshot>> = slot()
        val (_, registration) = stubSnapshotListenerChain(listenerSlot)

        val ticketDto = TicketDto(
            ticketId = "p1",
            userId = "u1",
            eventId = "e1",
            eventTitle = "Show",
            city = "São Paulo",
            venue = "Arena",
            eventDate = Timestamp.now(),
            quantity = 1,
            unitPriceCents = 1_000,
            totalPriceCents = 1_000,
            currency = "BRL",
            purchaseDate = Timestamp.now(),
            status = PurchaseStatus.PURCHASED.name,
            qrCode = "qr",
        )
        val snapshot = mockk<QuerySnapshot>()
        every { snapshot.toObjects(TicketDto::class.java) } returns listOf(ticketDto)

        repository.observePurchases().test {
            listenerSlot.captured.onEvent(snapshot, null)
            val purchases = awaitItem()
            assertEquals(listOf("p1"), purchases.map { it.purchaseId })
            cancelAndIgnoreRemainingEvents()
        }
        verify { registration.remove() }
    }

    // NOTA: um teste para "observePurchases fecha o Flow com erro quando o listener do Firestore
    // reporta uma falha" foi tentado, mas o parâmetro de erro do listener é tipado como
    // FirebaseFirestoreException, e tanto instanciar quanto mockar essa classe e configurar seu
    // `code` exige referenciar `FirebaseFirestoreException.Code`, cujo `<clinit>` chama
    // `android.util.SparseArray` — indisponível no android.jar de teste (não-Robolectric). Esse
    // cenário específico não pôde ser coberto sem subir Robolectric; ver relatório final.

    private fun stubSnapshotListenerChain(
        listenerSlot: CapturingSlot<EventListener<QuerySnapshot>>,
    ): Pair<CollectionReference, ListenerRegistration> {
        val collection = mockk<CollectionReference>()
        val query = mockk<Query>()
        val registration = mockk<ListenerRegistration>(relaxed = true)
        every { firestore.collection("tickets") } returns collection
        every { collection.whereEqualTo("userId", "u1") } returns query
        every { query.orderBy("purchaseDate", Query.Direction.DESCENDING) } returns query
        every { query.addSnapshotListener(capture(listenerSlot)) } returns registration
        return collection to registration
    }

    @Test
    fun `cancelPurchase_shouldReturnUnauthorized_whenNoUserIsAuthenticated`() = runTest {
        every { sessionManager.currentUserId() } returns null

        val result = repository.cancelPurchase("p1")

        assertEquals(Resource.Failure(AppError.Unauthorized), result)
    }

    @Test
    fun `cancelPurchase_shouldReturnNotFound_whenTicketBelongsToAnotherUser`() = runTest {
        every { sessionManager.currentUserId() } returns "u1"
        val ticketsCollection = mockk<CollectionReference>()
        val ticketRef = mockk<DocumentReference>(relaxed = true)
        val transaction = mockk<Transaction>(relaxed = true)
        val ticketSnapshot = mockk<DocumentSnapshot>()
        every { firestore.collection("tickets") } returns ticketsCollection
        every { ticketsCollection.document("p1") } returns ticketRef
        every { transaction.get(ticketRef) } returns ticketSnapshot
        every { ticketSnapshot.toObject(TicketDto::class.java) } returns
            TicketDto(ticketId = "p1", userId = "outro-usuario", status = PurchaseStatus.PURCHASED.name)
        every { firestore.runTransaction<Any>(any()) } answers {
            val function = firstArg<Transaction.Function<Any>>()
            try {
                Tasks.forResult(function.apply(transaction))
            } catch (e: Exception) {
                Tasks.forException(e)
            }
        }

        val result = repository.cancelPurchase("p1")

        assertEquals(Resource.Failure(AppError.NotFound), result)
    }

    @Test
    fun `cancelPurchase_shouldReturnNotFound_whenTicketAlreadyCancelled`() = runTest {
        every { sessionManager.currentUserId() } returns "u1"
        val ticketsCollection = mockk<CollectionReference>()
        val ticketRef = mockk<DocumentReference>(relaxed = true)
        val transaction = mockk<Transaction>(relaxed = true)
        val ticketSnapshot = mockk<DocumentSnapshot>()
        every { firestore.collection("tickets") } returns ticketsCollection
        every { ticketsCollection.document("p1") } returns ticketRef
        every { transaction.get(ticketRef) } returns ticketSnapshot
        every { ticketSnapshot.toObject(TicketDto::class.java) } returns
            TicketDto(ticketId = "p1", userId = "u1", status = PurchaseStatus.CANCELLED.name)
        every { firestore.runTransaction<Any>(any()) } answers {
            val function = firstArg<Transaction.Function<Any>>()
            try {
                Tasks.forResult(function.apply(transaction))
            } catch (e: Exception) {
                Tasks.forException(e)
            }
        }

        val result = repository.cancelPurchase("p1")

        assertEquals(Resource.Failure(AppError.NotFound), result)
    }

    @Test
    fun `cancelPurchase_shouldReturnSuccess_andRestoreAvailability_whenTransactionSucceeds`() = runTest {
        every { sessionManager.currentUserId() } returns "u1"
        val ticketsCollection = mockk<CollectionReference>()
        val ticketRef = mockk<DocumentReference>(relaxed = true)
        val eventsCollection = mockk<CollectionReference>()
        val eventRef = mockk<DocumentReference>(relaxed = true)
        val transaction = mockk<Transaction>(relaxed = true)
        val ticketSnapshot = mockk<DocumentSnapshot>()
        val eventSnapshot = mockk<DocumentSnapshot>()

        every { firestore.collection("tickets") } returns ticketsCollection
        every { ticketsCollection.document("p1") } returns ticketRef
        every { firestore.collection("events") } returns eventsCollection
        every { eventsCollection.document("e1") } returns eventRef
        every { transaction.get(ticketRef) } returns ticketSnapshot
        every { transaction.get(eventRef) } returns eventSnapshot
        every { ticketSnapshot.toObject(TicketDto::class.java) } returns
            TicketDto(ticketId = "p1", userId = "u1", eventId = "e1", quantity = 2, status = PurchaseStatus.PURCHASED.name)
        every { eventSnapshot.exists() } returns true
        every { eventSnapshot.getLong("availableTickets") } returns 3L
        every { firestore.runTransaction<Any>(any()) } answers {
            val function = firstArg<Transaction.Function<Any>>()
            Tasks.forResult(function.apply(transaction))
        }

        val result = repository.cancelPurchase("p1")

        assertEquals(Resource.Success(Unit), result)
        verify { transaction.update(eventRef, "availableTickets", 5L) }
    }
}
