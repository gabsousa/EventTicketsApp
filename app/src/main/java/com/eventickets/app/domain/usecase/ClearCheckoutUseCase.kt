package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.repository.CheckoutRepository

class ClearCheckoutUseCase(
    private val repository: CheckoutRepository,
) {
    operator fun invoke() = repository.clear()
}
