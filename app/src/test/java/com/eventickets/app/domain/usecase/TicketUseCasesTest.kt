package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.Purchase
import com.eventickets.app.domain.repository.PurchaseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Cobre [CancelTicketUseCase] e [ObservePurchasesUseCase] — ambos finas delegações a [PurchaseRepository]. */
class TicketUseCasesTest {

    @Test
    fun `cancelTicket_shouldReturnSuccess_whenTransactionSucceeds`() = runTest {
        val repository = FakePurchaseRepository(cancelResult = Resource.Success(Unit))
        val useCase = CancelTicketUseCase(repository)

        val result = useCase("ticket-1")

        assertEquals(Resource.Success(Unit), result)
        assertEquals("ticket-1", repository.lastCancelledId)
    }

    @Test
    fun `cancelTicket_shouldReturnNotFound_whenTicketIsAlreadyCancelled`() = runTest {
        val repository = FakePurchaseRepository(cancelResult = Resource.Failure(AppError.NotFound))
        val useCase = CancelTicketUseCase(repository)

        val result = useCase("ticket-1")

        assertEquals(Resource.Failure(AppError.NotFound), result)
    }

    @Test
    fun `observePurchases_shouldReturnFlowFromRepository`() = runTest {
        val purchases = listOf(purchase("p1"))
        val repository = FakePurchaseRepository(purchasesFlow = flowOf(purchases))
        val useCase = ObservePurchasesUseCase(repository)

        val emitted = useCase().toList()

        assertEquals(listOf(purchases), emitted)
    }

    private fun purchase(id: String) = Purchase(
        purchaseId = id,
        userId = "u1",
        eventId = "e1",
        eventName = "Show",
        city = "São Paulo",
        venue = "Arena",
        eventDate = java.time.LocalDateTime.now(),
        quantity = 1,
        unitPrice = com.eventickets.app.domain.model.Money(1_000),
        totalPrice = com.eventickets.app.domain.model.Money(1_000),
        purchaseDate = java.time.LocalDateTime.now(),
        status = com.eventickets.app.domain.model.PurchaseStatus.PURCHASED,
        qrCode = "qr",
    )

    private class FakePurchaseRepository(
        private val cancelResult: Resource<Unit> = Resource.Success(Unit),
        private val purchasesFlow: Flow<List<Purchase>> = flowOf(emptyList()),
    ) : PurchaseRepository {
        var lastCancelledId: String? = null

        override suspend fun confirmPurchase(
            cart: Cart,
            payment: PaymentConfirmation,
            userId: String,
        ): Resource<List<Purchase>> = error("não utilizado neste teste")

        override fun observePurchases(): Flow<List<Purchase>> = purchasesFlow

        override suspend fun cancelPurchase(purchaseId: String): Resource<Unit> {
            lastCancelledId = purchaseId
            return cancelResult
        }
    }
}
