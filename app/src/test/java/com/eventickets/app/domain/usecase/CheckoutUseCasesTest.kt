package com.eventickets.app.domain.usecase

import com.eventickets.app.data.repository.CheckoutRepositoryImpl
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.Money
import com.eventickets.app.domain.model.TicketSelection
import com.eventickets.app.domain.model.TicketType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

/**
 * Cobre [StartCheckoutUseCase], [GetCheckoutCartUseCase] e [ClearCheckoutUseCase] juntos porque
 * os três só delegam para o mesmo [CheckoutRepositoryImpl] (o "carrinho" em memória entre as
 * telas de detalhes e pagamento) — testá-los isoladamente duplicaria o mesmo cenário três vezes.
 */
class CheckoutUseCasesTest {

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
        selections = listOf(TicketSelection(ticketType, 2)),
    )

    @Test
    fun `getCheckoutCart_shouldReturnNull_whenNoCheckoutWasStarted`() {
        val repository = CheckoutRepositoryImpl()
        val getCheckoutCart = GetCheckoutCartUseCase(repository)

        assertNull(getCheckoutCart())
    }

    @Test
    fun `getCheckoutCart_shouldReturnCart_afterStartCheckout`() {
        val repository = CheckoutRepositoryImpl()
        val startCheckout = StartCheckoutUseCase(repository)
        val getCheckoutCart = GetCheckoutCartUseCase(repository)
        val cart = cart()

        startCheckout(cart)

        assertEquals(cart, getCheckoutCart())
    }

    @Test
    fun `clearCheckout_shouldRemoveCart_afterStartCheckout`() {
        val repository = CheckoutRepositoryImpl()
        val startCheckout = StartCheckoutUseCase(repository)
        val getCheckoutCart = GetCheckoutCartUseCase(repository)
        val clearCheckout = ClearCheckoutUseCase(repository)
        startCheckout(cart())

        clearCheckout()

        assertNull(getCheckoutCart())
    }
}
