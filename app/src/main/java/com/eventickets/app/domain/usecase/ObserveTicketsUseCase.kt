package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.model.Ticket
import com.eventickets.app.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow

class ObserveTicketsUseCase(
    private val repository: OrderRepository,
) {
    operator fun invoke(): Flow<List<Ticket>> = repository.observeTickets()
}
