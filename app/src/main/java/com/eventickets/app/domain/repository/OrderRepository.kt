package com.eventickets.app.domain.repository

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.Ticket
import kotlinx.coroutines.flow.Flow

/**
 * Responsável por materializar uma compra confirmada em ingressos e por expor os
 * ingressos já adquiridos (cache local via Room), observáveis como [Flow].
 */
interface OrderRepository {
    suspend fun confirmOrder(cart: Cart, payment: PaymentConfirmation): Resource<List<Ticket>>
    fun observeTickets(): Flow<List<Ticket>>
    suspend fun refreshTickets(): Resource<Unit>
}
