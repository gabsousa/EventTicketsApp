package com.eventickets.app.domain.repository

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.Purchase
import kotlinx.coroutines.flow.Flow

/**
 * Responsável por materializar uma compra confirmada e por expor as compras já realizadas
 * (Room é a única fonte — não existe backend para sincronizar compras, elas nascem no
 * próprio aparelho no momento da confirmação de pagamento).
 *
 * Ativos/encerrados são duas consultas [Flow] separadas (a data de corte é decidida em SQL,
 * em [com.eventickets.app.data.local.dao.PurchaseDao]) — Single Source of Truth: só um lugar
 * decide o que é "ativo".
 */
interface PurchaseRepository {
    suspend fun confirmPurchase(cart: Cart, payment: PaymentConfirmation, userId: String): Resource<List<Purchase>>
    fun observeActivePurchases(): Flow<List<Purchase>>
    fun observeFinishedPurchases(): Flow<List<Purchase>>
}
