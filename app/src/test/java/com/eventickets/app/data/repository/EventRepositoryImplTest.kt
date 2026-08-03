package com.eventickets.app.data.repository

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.remote.firebase.dto.EventDto
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.connectivity.NetworkMonitor
import com.google.android.gms.tasks.Tasks
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventRepositoryImplTest {

    private val firestore = mockk<FirebaseFirestore>()
    private val networkMonitor = mockk<NetworkMonitor>()
    private val analytics = mockk<AnalyticsTracker>(relaxed = true)
    private val crashlytics = mockk<FirebaseCrashlytics>(relaxed = true)

    private val repository = EventRepositoryImpl(firestore, networkMonitor, analytics, crashlytics)

    private val eventsCollection = mockk<CollectionReference>()

    init {
        every { firestore.collection("events") } returns eventsCollection
    }

    @Test
    fun `getFeaturedEvents_shouldReturnNetworkError_whenOffline`() = runTest {
        every { networkMonitor.isConnected() } returns false

        val result = repository.getFeaturedEvents(cityId = null)

        assertEquals(Resource.Failure(AppError.Network), result)
    }

    @Test
    fun `getFeaturedEvents_shouldReturnEmptyList_whenCatalogHasNoFeaturedEvents`() = runTest {
        every { networkMonitor.isConnected() } returns true
        val query = mockk<Query>()
        val snapshot = mockk<QuerySnapshot>()
        every { eventsCollection.whereEqualTo("featured", true) } returns query
        every { query.get() } returns Tasks.forResult(snapshot)
        every { snapshot.toObjects(EventDto::class.java) } returns emptyList()

        val result = repository.getFeaturedEvents(cityId = null)

        assertEquals(Resource.Success(emptyList<Any>()), result)
    }

    @Test
    fun `getFeaturedEvents_shouldFilterByCity_whenCityIdIsProvided`() = runTest {
        every { networkMonitor.isConnected() } returns true
        val featuredQuery = mockk<Query>()
        val cityQuery = mockk<Query>()
        val snapshot = mockk<QuerySnapshot>()
        every { eventsCollection.whereEqualTo("featured", true) } returns featuredQuery
        every { featuredQuery.whereEqualTo("city", "sp") } returns cityQuery
        every { cityQuery.get() } returns Tasks.forResult(snapshot)
        every { snapshot.toObjects(EventDto::class.java) } returns
            listOf(EventDto(id = "e1", title = "Show", city = "sp", category = "MUSIC"))

        val result = repository.getFeaturedEvents(cityId = "sp")

        assertTrue(result is Resource.Success)
        assertEquals(listOf("e1"), (result as Resource.Success).data.map { it.id })
    }

    /**
     * Usa uma exceção genérica (não [com.google.firebase.firestore.FirebaseFirestoreException])
     * para exercitar o caminho de erro: o `<clinit>` de `FirebaseFirestoreException.Code` chama
     * `android.util.SparseArray`, que o android.jar de teste (não-Robolectric) não suporta — só
     * REFERENCIAR aquele enum já derruba a JVM de teste. Ver nota no relatório final.
     */
    @Test
    fun `getFeaturedEvents_shouldMapGenericFailure_toUnknown_andRecordCrashlytics`() = runTest {
        every { networkMonitor.isConnected() } returns true
        val query = mockk<Query>()
        every { eventsCollection.whereEqualTo("featured", true) } returns query
        every { query.get() } returns Tasks.forException(RuntimeException("falha inesperada"))

        val result = repository.getFeaturedEvents(cityId = null)

        assertEquals(Resource.Failure(AppError.Unknown("falha inesperada")), result)
        verify { crashlytics.recordException(any()) }
        verify { analytics.logFirestoreError("getFeaturedEvents", "Unknown") }
    }

    @Test
    fun `getEventsByCity_shouldReturnAllEvents_whenCityIdIsNull`() = runTest {
        every { networkMonitor.isConnected() } returns true
        val snapshot = mockk<QuerySnapshot>()
        every { eventsCollection.get() } returns Tasks.forResult(snapshot)
        every { snapshot.toObjects(EventDto::class.java) } returns
            listOf(EventDto(id = "e1", title = "Show 1"), EventDto(id = "e2", title = "Show 2"))

        val result = repository.getEventsByCity(cityId = null)

        assertTrue(result is Resource.Success)
        assertEquals(2, (result as Resource.Success).data.size)
    }

    @Test
    fun `getEventDetails_shouldReturnNotFound_whenEventDoesNotExist`() = runTest {
        every { networkMonitor.isConnected() } returns true
        val docRef = mockk<DocumentReference>(relaxed = true)
        val snapshot = mockk<DocumentSnapshot>()
        every { eventsCollection.document("missing") } returns docRef
        every { docRef.get() } returns Tasks.forResult(snapshot)
        every { snapshot.toObject(EventDto::class.java) } returns null

        val result = repository.getEventDetails("missing")

        assertEquals(Resource.Failure(AppError.NotFound), result)
    }

    @Test
    fun `getEventDetails_shouldSynthesizeGeneralAdmissionTicketType_whenEventExists`() = runTest {
        every { networkMonitor.isConnected() } returns true
        val docRef = mockk<DocumentReference>(relaxed = true)
        val snapshot = mockk<DocumentSnapshot>()
        every { eventsCollection.document("e1") } returns docRef
        every { docRef.get() } returns Tasks.forResult(snapshot)
        every { snapshot.toObject(EventDto::class.java) } returns
            EventDto(id = "e1", title = "Show", priceCents = 5_000, availableTickets = 8)

        val result = repository.getEventDetails("e1")

        assertTrue(result is Resource.Success)
        val details = (result as Resource.Success).data
        assertEquals(1, details.ticketTypes.size)
        assertEquals(8, details.ticketTypes.first().available)
    }

    @Test
    fun `getEventDetails_shouldReturnNetworkError_whenOffline`() = runTest {
        every { networkMonitor.isConnected() } returns false

        val result = repository.getEventDetails("e1")

        assertEquals(Resource.Failure(AppError.Network), result)
    }
}
