package com.eventickets.app.data.repository

import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.repository.CheckoutRepository

/** Implementação em memória (singleton no Koin) do carrinho em andamento. */
class CheckoutRepositoryImpl : CheckoutRepository {

    private var cart: Cart? = null

    override fun startCheckout(cart: Cart) {
        this.cart = cart
    }

    override fun currentCart(): Cart? = cart

    override fun clear() {
        cart = null
    }
}
