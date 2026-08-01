package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.gateway.PaymentGateway
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentMethod
import com.eventickets.app.domain.model.PaymentRequest
import com.eventickets.app.domain.model.Ticket
import com.eventickets.app.domain.repository.OrderRepository

/**
 * Orquestra a compra ponta a ponta. É o coração da regra de negócio do app e por isso
 * mora no domínio — a tela de pagamento apenas dispara a intenção e observa o estado.
 *
 * Fluxo:
 *  1. valida o carrinho (não vazio + quantidades dentro do disponível/limite);
 *  2. cobra via [PaymentGateway] (porta — provedor plugável);
 *  3. só após confirmação de pagamento, materializa os ingressos no [OrderRepository].
 *
 * Cada passo curto-circuita em falha, retornando um [AppError] tratado centralmente.
 */
class PurchaseTicketsUseCase(
    private val paymentGateway: PaymentGateway,
    private val orderRepository: OrderRepository,
) {
    suspend operator fun invoke(
        cart: Cart,
        method: PaymentMethod,
        cardToken: String?,
        buyerEmail: String,
    ): Resource<List<Ticket>> {

        if (cart.isEmpty) return Resource.Failure(AppError.EmptyCart)

        val invalidQuantity = cart.selections.any { selection ->
            selection.quantity > selection.ticketType.available ||
                selection.quantity > selection.ticketType.maxPerOrder
        }
        if (invalidQuantity) return Resource.Failure(AppError.QuantityUnavailable)

        val request = PaymentRequest(
            cart = cart,
            method = method,
            cardToken = cardToken,
            buyerEmail = buyerEmail,
        )

        return when (val payment = paymentGateway.charge(request)) {
            is Resource.Failure -> payment
            is Resource.Success -> orderRepository.confirmOrder(cart, payment.data)
        }
    }
}
