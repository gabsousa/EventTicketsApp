package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.gateway.PaymentGateway
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.PaymentMethod
import com.eventickets.app.domain.model.PaymentRequest
import com.eventickets.app.domain.model.Ticket
import com.eventickets.app.domain.model.TicketSelection
import com.eventickets.app.domain.model.TicketType
import com.eventickets.app.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

/**
 * Testes do coração da regra de negócio. Não precisam de Android nem de rede — apenas fakes
 * das portas, o que só é possível graças à Inversão de Dependência.
 */
class PurchaseTicketsUseCaseTest {

    private val ticketType = TicketType(
        id = "tt1",
        eventId = "e1",
        name = "Pista",
        description = "",
        price = Money(10_000),
        available = 10,
        maxPerOrder = 4,
    )

    private fun cart(quantity: Int) = Cart(
        eventId = "e1",
        eventTitle = "Show",
        venue = "Arena",
        eventDateTime = LocalDateTime.now(),
        selections = listOf(TicketSelection(ticketType, quantity)),
    )

    @Test
    fun `retorna EmptyCart quando o carrinho esta vazio`() = runTest {
        val useCase = PurchaseTicketsUseCase(ApprovingGateway, RecordingOrderRepository())

        val result = useCase(
            cart = cart(quantity = 0).copy(selections = emptyList()),
            method = PaymentMethod.PIX,
            cardToken = null,
            buyerEmail = "a@b.com",
        )

        assertEquals(Resource.Failure(AppError.EmptyCart), result)
    }

    @Test
    fun `retorna QuantityUnavailable quando excede o limite por pedido`() = runTest {
        val useCase = PurchaseTicketsUseCase(ApprovingGateway, RecordingOrderRepository())

        val result = useCase(
            cart = cart(quantity = 5), // maxPerOrder = 4
            method = PaymentMethod.PIX,
            cardToken = null,
            buyerEmail = "a@b.com",
        )

        assertEquals(Resource.Failure(AppError.QuantityUnavailable), result)
    }

    @Test
    fun `nao confirma pedido quando o pagamento e recusado`() = runTest {
        val orderRepo = RecordingOrderRepository()
        val useCase = PurchaseTicketsUseCase(DecliningGateway, orderRepo)

        val result = useCase(cart(2), PaymentMethod.CREDIT_CARD, "tok", "a@b.com")

        assertTrue(result is Resource.Failure)
        assertEquals(0, orderRepo.confirmCount)
    }

    @Test
    fun `confirma pedido e emite ingressos quando o pagamento e aprovado`() = runTest {
        val orderRepo = RecordingOrderRepository()
        val useCase = PurchaseTicketsUseCase(ApprovingGateway, orderRepo)

        val result = useCase(cart(2), PaymentMethod.CREDIT_CARD, "tok", "a@b.com")

        assertTrue(result is Resource.Success)
        assertEquals(1, orderRepo.confirmCount)
    }

    // ---- Fakes ----

    private object ApprovingGateway : PaymentGateway {
        override suspend fun charge(request: PaymentRequest): Resource<PaymentConfirmation> =
            Resource.Success(PaymentConfirmation("tx1", request.method, request.cart.total))
    }

    private object DecliningGateway : PaymentGateway {
        override suspend fun charge(request: PaymentRequest): Resource<PaymentConfirmation> =
            Resource.Failure(AppError.PaymentDeclined("saldo insuficiente"))
    }

    private class RecordingOrderRepository : OrderRepository {
        var confirmCount = 0
        override suspend fun confirmOrder(cart: Cart, payment: PaymentConfirmation): Resource<List<Ticket>> {
            confirmCount++
            return Resource.Success(emptyList())
        }
        override fun observeTickets(): Flow<List<Ticket>> = flowOf(emptyList())
        override suspend fun refreshTickets(): Resource<Unit> = Resource.Success(Unit)
    }
}
