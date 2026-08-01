package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.repository.CheckoutRepository

class StartCheckoutUseCase(
    private val repository: CheckoutRepository,
) {
    operator fun invoke(cart: Cart) = repository.startCheckout(cart)
}
