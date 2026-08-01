package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.repository.OrderRepository

class RefreshTicketsUseCase(
    private val repository: OrderRepository,
) {
    suspend operator fun invoke(): Resource<Unit> = repository.refreshTickets()
}
