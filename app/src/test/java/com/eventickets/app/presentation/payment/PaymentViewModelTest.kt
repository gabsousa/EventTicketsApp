package com.eventickets.app.presentation.payment

import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.repository.CheckoutRepositoryImpl
import com.eventickets.app.domain.gateway.PaymentGateway
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.PaymentMethod
import com.eventickets.app.domain.model.PaymentRequest
import com.eventickets.app.domain.model.Purchase
import com.eventickets.app.domain.model.TicketSelection
import com.eventickets.app.domain.model.TicketType
import com.eventickets.app.domain.repository.PurchaseRepository
import com.eventickets.app.domain.usecase.ClearCheckoutUseCase
import com.eventickets.app.domain.usecase.GetCheckoutCartUseCase
import com.eventickets.app.domain.usecase.PurchaseTicketsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

/**
 * Cobre especificamente a garantia de "nunca permitir múltiplos cliques": um segundo
 * `PayClicked` disparado enquanto o primeiro pagamento ainda está em voo (status Loading)
 * deve ser completamente ignorado pela ViewModel, sem gerar uma segunda cobrança no gateway.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PaymentViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val ticketType = TicketType(
        id = "tt1",
        eventId = "e1",
        name = "Pista",
        description = "",
        price = Money(10_000),
        available = 10,
        maxPerOrder = 4,
    )

    private fun cart() = Cart(
        eventId = "e1",
        eventTitle = "Show",
        venue = "Arena",
        city = "São Paulo",
        eventDateTime = LocalDateTime.now(),
        selections = listOf(TicketSelection(ticketType, 1)),
    )

    private fun viewModel(gateway: PaymentGateway, checkoutRepository: CheckoutRepositoryImpl) =
        PaymentViewModel(
            getCheckoutCart = GetCheckoutCartUseCase(checkoutRepository),
            purchaseTickets = PurchaseTicketsUseCase(gateway, RecordingPurchaseRepository()),
            clearCheckout = ClearCheckoutUseCase(checkoutRepository),
        )

    @Test
    fun `segundo PayClicked durante o processamento nao gera segunda cobranca`() = runTest {
        val checkoutRepository = CheckoutRepositoryImpl().apply { startCheckout(cart()) }
        val gateway = ControllableGateway()
        val viewModel = viewModel(gateway, checkoutRepository)
        viewModel.onEvent(PaymentEvent.EmailChanged("comprador@email.com"))

        // Primeiro clique: dispara a corrotina, que fica suspensa aguardando o gateway.
        viewModel.onEvent(PaymentEvent.PayClicked)
        assertEquals(PaymentStatus.Loading, viewModel.uiState.value.status)
        assertEquals(1, gateway.chargeCount)

        // Cliques repetidos enquanto ainda está em "Loading" — devem ser ignorados.
        viewModel.onEvent(PaymentEvent.PayClicked)
        viewModel.onEvent(PaymentEvent.PayClicked)
        assertEquals(1, gateway.chargeCount)

        // Libera o resultado do gateway e conclui o pagamento.
        gateway.resultChannel.send(
            Resource.Success(PaymentConfirmation("tx1", PaymentMethod.CREDIT_CARD, Money(10_000))),
        )
        advanceUntilIdle()

        assertEquals(PaymentStatus.Success, viewModel.uiState.value.status)
        assertEquals(1, gateway.chargeCount) // continua 1 mesmo após concluir
    }

    @Test
    fun `apos uma falha o botao libera um novo pagamento`() = runTest {
        val checkoutRepository = CheckoutRepositoryImpl().apply { startCheckout(cart()) }
        val gateway = ControllableGateway()
        val viewModel = viewModel(gateway, checkoutRepository)
        viewModel.onEvent(PaymentEvent.EmailChanged("comprador@email.com"))

        viewModel.onEvent(PaymentEvent.PayClicked)
        gateway.resultChannel.send(Resource.Failure(AppError.PaymentDeclined("saldo insuficiente")))
        advanceUntilIdle()

        assertEquals(1, gateway.chargeCount)
        assertEquals(true, viewModel.uiState.value.status is PaymentStatus.Failure)

        // Uma nova tentativa, após a falha, é uma cobrança legítima (não é duplicidade).
        viewModel.onEvent(PaymentEvent.PayClicked)
        assertEquals(2, gateway.chargeCount)
    }

    private class ControllableGateway : PaymentGateway {
        var chargeCount = 0
        val resultChannel = Channel<Resource<PaymentConfirmation>>()

        override suspend fun charge(request: PaymentRequest): Resource<PaymentConfirmation> {
            chargeCount++
            return resultChannel.receive()
        }
    }

    private class RecordingPurchaseRepository : PurchaseRepository {
        override suspend fun confirmPurchase(cart: Cart, payment: PaymentConfirmation): Resource<List<Purchase>> =
            Resource.Success(emptyList())
        override fun observeActivePurchases(): Flow<List<Purchase>> = flowOf(emptyList())
        override fun observeFinishedPurchases(): Flow<List<Purchase>> = flowOf(emptyList())
    }
}
