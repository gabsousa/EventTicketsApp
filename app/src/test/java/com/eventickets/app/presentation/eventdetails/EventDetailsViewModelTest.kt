package com.eventickets.app.presentation.eventdetails

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.repository.CheckoutRepositoryImpl
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.model.Event
import com.eventickets.app.domain.model.EventCategory
import com.eventickets.app.domain.model.EventDetails
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.TicketType
import com.eventickets.app.domain.repository.EventRepository
import com.eventickets.app.domain.usecase.GetEventDetailsUseCase
import com.eventickets.app.domain.usecase.StartCheckoutUseCase
import com.eventickets.app.presentation.navigation.Destinations
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class EventDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val ticketType = TicketType(
        id = "tt1",
        eventId = "e1",
        name = "Pista",
        description = "Entrada geral",
        price = Money(10_000),
        available = 3,
        maxPerOrder = 2,
    )

    private fun details() = EventDetails(
        event = Event(
            id = "e1",
            name = "Show",
            description = "",
            city = City("sp", "São Paulo", "SP"),
            venue = "Arena",
            address = "Rua Exemplo",
            category = EventCategory.MUSIC,
            dateTime = LocalDateTime.now(),
            endDateTime = LocalDateTime.now().plusHours(2),
            price = Money(10_000),
            currency = "BRL",
            imageUrl = "",
            featured = false,
            availableTickets = 3,
        ),
        ticketTypes = listOf(ticketType),
    )

    private fun viewModel(
        repository: EventRepository,
        checkoutRepository: CheckoutRepositoryImpl = CheckoutRepositoryImpl(),
        analytics: AnalyticsTracker = mockk(relaxed = true),
    ) = EventDetailsViewModel(
        savedStateHandle = SavedStateHandle(mapOf(Destinations.EVENT_ID_ARG to "e1")),
        getEventDetails = GetEventDetailsUseCase(repository),
        startCheckout = StartCheckoutUseCase(checkoutRepository),
        analytics = analytics,
    )

    @Test
    fun `load_shouldRenderTicketRows_andLogViewEvent_onSuccess`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val viewModel = viewModel(FakeEventRepository(Resource.Success(details())), analytics = analytics)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertEquals(1, state.ticketRows.size)
        assertEquals(0, state.ticketRows.first().quantity)
        verify { analytics.logViewEvent("e1", "MUSIC", "São Paulo") }
    }

    @Test
    fun `load_shouldShowError_whenEventDoesNotExist`() = runTest {
        val viewModel = viewModel(FakeEventRepository(Resource.Failure(AppError.NotFound)))

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.errorMessage != null)
    }

    @Test
    fun `incrementTicket_shouldIncreaseQuantity_upToMaxPerOrder`() = runTest {
        val viewModel = viewModel(FakeEventRepository(Resource.Success(details())))
        advanceUntilIdle()

        repeat(3) { viewModel.onEvent(EventDetailsEvent.IncrementTicket("tt1")) } // maxPerOrder = 2

        assertEquals(2, viewModel.uiState.value.ticketRows.first().quantity)
        assertEquals(2, viewModel.uiState.value.totalItems)
    }

    @Test
    fun `decrementTicket_shouldNotGoBelowZero`() = runTest {
        val viewModel = viewModel(FakeEventRepository(Resource.Success(details())))
        advanceUntilIdle()

        viewModel.onEvent(EventDetailsEvent.DecrementTicket("tt1"))

        assertEquals(0, viewModel.uiState.value.ticketRows.first().quantity)
    }

    @Test
    fun `checkoutClicked_shouldBeIgnored_whenNoTicketsSelected`() = runTest {
        val viewModel = viewModel(FakeEventRepository(Resource.Success(details())))
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onEvent(EventDetailsEvent.CheckoutClicked)
            expectNoEvents()
        }
    }

    @Test
    fun `checkoutClicked_shouldStartCheckoutAndOpenPayment_whenTicketsAreSelected`() = runTest {
        val checkoutRepository = CheckoutRepositoryImpl()
        val viewModel = viewModel(FakeEventRepository(Resource.Success(details())), checkoutRepository)
        advanceUntilIdle()
        viewModel.onEvent(EventDetailsEvent.IncrementTicket("tt1"))

        viewModel.effects.test {
            viewModel.onEvent(EventDetailsEvent.CheckoutClicked)
            assertEquals(EventDetailsEffect.OpenPayment, awaitItem())
        }
        assertEquals("e1", checkoutRepository.currentCart()?.eventId)
        assertEquals(1, checkoutRepository.currentCart()?.totalItems)
    }

    @Test
    fun `backClicked_shouldEmitNavigateBack`() = runTest {
        val viewModel = viewModel(FakeEventRepository(Resource.Success(details())))
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onEvent(EventDetailsEvent.BackClicked)
            assertEquals(EventDetailsEffect.NavigateBack, awaitItem())
        }
    }

    private class FakeEventRepository(private val detailsResult: Resource<EventDetails>) : EventRepository {
        override suspend fun getFeaturedEvents(cityId: String?): Resource<List<Event>> = Resource.Success(emptyList())
        override suspend fun getEventsByCity(cityId: String?): Resource<List<Event>> = Resource.Success(emptyList())
        override suspend fun searchEvents(query: String, cityId: String?): Resource<List<Event>> =
            Resource.Success(emptyList())
        override suspend fun getEventDetails(eventId: String): Resource<EventDetails> = detailsResult
    }
}
