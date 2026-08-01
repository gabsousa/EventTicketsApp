package com.eventickets.app.domain.repository

import com.eventickets.app.domain.model.Cart

/**
 * Guarda o carrinho em andamento entre as telas de detalhes e pagamento.
 *
 * Modelado como estado de aplicação (não navegação) para não trafegar objetos complexos
 * como argumentos de rota — a navegação carrega apenas IDs; o estado vive aqui.
 */
interface CheckoutRepository {
    fun startCheckout(cart: Cart)
    fun currentCart(): Cart?
    fun clear()
}
