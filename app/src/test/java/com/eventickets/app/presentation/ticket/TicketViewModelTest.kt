package com.eventickets.app.presentation.ticket

import app.cash.turbine.test
import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.City
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.Purchase
import com.eventickets.app.domain.model.PurchaseStatus
import com.eventickets.app.domain.repository.CityRepository
import com.eventickets.app.domain.repository.PurchaseRepository
import com.eventickets.app.domain.session.SessionManager
import com.eventickets.app.domain.usecase.CancelTicketUseCase
import com.eventickets.app.domain.usecase.IsUserAuthenticatedUseCase
import com.eventickets.app.domain.usecase.ObservePurchasesUseCase
import com.eventickets.app.domain.usecase.ObserveSelectedCityUseCase
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class TicketViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun purchase(id: String, status: PurchaseStatus = PurchaseStatus.PURCHASED) = Purchase(
        purchaseId = id,
        userId = "u1",
        eventId = "e1",
        eventName = "Show",
        city = "São Paulo",
        venue = "Arena",
        eventDate = LocalDateTime.now(),
        quantity = 1,
        unitPrice = Money(1_000),
        totalPrice = Money(1_000),
        purchaseDate = LocalDateTime.now(),
        status = status,
        qrCode = "qr",
    )

    private fun viewModel(
        purchaseRepository: PurchaseRepository,
        authenticated: Boolean = true,
        analytics: AnalyticsTracker = mockk(relaxed = true),
    ) = TicketViewModel(
        observePurchases = ObservePurchasesUseCase(purchaseRepository),
        cancelTicket = CancelTicketUseCase(purchaseRepository),
        observeSelectedCity = ObserveSelectedCityUseCase(FakeCityRepository()),
        isUserAuthenticated = IsUserAuthenticatedUseCase(FakeSessionManager(authenticated)),
        analytics = analytics,
    )

    @Test
    fun `init_shouldNavigateToLogin_whenUserIsNotAuthenticated`() = runTest {
        val viewModel = viewModel(FakePurchaseRepository(flowOf(emptyList())), authenticated = false)

        viewModel.effects.test {
            assertEquals(TicketEffect.NavigateToLogin, awaitItem())
        }
    }

    @Test
    fun `init_shouldSplitPurchasedAndCancelledTickets`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val purchases = listOf(purchase("p1"), purchase("p2", PurchaseStatus.CANCELLED))
        val viewModel = viewModel(FakePurchaseRepository(flowOf(purchases)), analytics = analytics)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf("p1"), state.purchasedTickets.map { it.id })
        assertEquals(listOf("p2"), state.cancelledTickets.map { it.id })
        assertEquals(false, state.isLoading)
        verify { analytics.logOpenMyTickets() }
    }

    @Test
    fun `observeTickets_shouldShowError_whenFirestoreListenerThrows`() = runTest {
        val erroringFlow = flow<List<Purchase>> { throw RuntimeException("índice ausente") }
        val viewModel = viewModel(FakePurchaseRepository(erroringFlow))

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertTrue(state.errorMessage != null)
    }

    @Test
    fun `cancelConfirmed_shouldRemoveDialog_andLogCancelTicket_onSuccess`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val repository = FakePurchaseRepository(flowOf(listOf(purchase("p1"))), cancelResult = Resource.Success(Unit))
        val viewModel = viewModel(repository, analytics = analytics)
        advanceUntilIdle()

        viewModel.onEvent(TicketEvent.CancelClicked("p1"))
        assertEquals("p1", viewModel.uiState.value.ticketPendingCancelId)

        viewModel.onEvent(TicketEvent.CancelConfirmed)
        advanceUntilIdle()

        assertEquals(null, viewModel.uiState.value.ticketPendingCancelId)
        assertEquals(null, viewModel.uiState.value.cancellingTicketId)
        verify { analytics.logCancelTicket("p1", "e1") }
    }

    @Test
    fun `cancelConfirmed_shouldEmitShowCancelError_onFailure`() = runTest {
        val repository = FakePurchaseRepository(
            flowOf(listOf(purchase("p1"))),
            cancelResult = Resource.Failure(AppError.Unauthorized),
        )
        val viewModel = viewModel(repository)
        advanceUntilIdle()
        viewModel.onEvent(TicketEvent.CancelClicked("p1"))

        viewModel.effects.test {
            viewModel.onEvent(TicketEvent.CancelConfirmed)
            val effect = awaitItem()
            assertTrue(effect is TicketEffect.ShowCancelError)
        }
    }

    @Test
    fun `cancelDismissed_shouldClearPendingDialog_withoutCallingRepository`() = runTest {
        val repository = FakePurchaseRepository(flowOf(listOf(purchase("p1"))))
        val viewModel = viewModel(repository)
        advanceUntilIdle()
        viewModel.onEvent(TicketEvent.CancelClicked("p1"))

        viewModel.onEvent(TicketEvent.CancelDismissed)

        assertEquals(null, viewModel.uiState.value.ticketPendingCancelId)
        assertEquals(0, repository.cancelCount)
    }

    @Test
    fun `tabSelected_shouldChangeVisibleTickets`() = runTest {
        val purchases = listOf(purchase("p1"), purchase("p2", PurchaseStatus.CANCELLED))
        val viewModel = viewModel(FakePurchaseRepository(flowOf(purchases)))
        advanceUntilIdle()

        viewModel.onEvent(TicketEvent.TabSelected(TicketTab.CANCELLED))

        assertEquals(listOf("p2"), viewModel.uiState.value.visibleTickets.map { it.id })
    }

    private class FakePurchaseRepository(
        private val purchasesFlow: Flow<List<Purchase>>,
        private val cancelResult: Resource<Unit> = Resource.Success(Unit),
    ) : PurchaseRepository {
        var cancelCount = 0
        override suspend fun confirmPurchase(
            cart: Cart,
            payment: PaymentConfirmation,
            userId: String,
        ): Resource<List<Purchase>> = error("não utilizado neste teste")
        override fun observePurchases(): Flow<List<Purchase>> = purchasesFlow
        override suspend fun cancelPurchase(purchaseId: String): Resource<Unit> {
            cancelCount++
            return cancelResult
        }
    }

    private class FakeCityRepository : CityRepository {
        override suspend fun getCities(): Resource<List<City>> = Resource.Success(emptyList())
        override fun observeSelectedCity() = MutableStateFlow<City?>(null)
        override suspend fun selectCity(city: City?) = Unit
    }

    private class FakeSessionManager(private val authenticated: Boolean) : SessionManager {
        override fun isUserAuthenticated(): Boolean = authenticated
        override fun currentUserId(): String? = if (authenticated) "u1" else null
        override fun observeAuthState(): Flow<Boolean> = flowOf(authenticated)
    }
}
