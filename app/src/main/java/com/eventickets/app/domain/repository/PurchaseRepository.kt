package com.eventickets.app.domain.repository

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.Purchase
import kotlinx.coroutines.flow.Flow

/**
 * Responsável por materializar uma compra confirmada e por expor os ingressos do usuário
 * autenticado. Cloud Firestore (`tickets/{ticketId}`) é a única fonte — não existe cache local
 * próprio, o offline é o do próprio SDK do Firestore.
 *
 * [observePurchases] traz TODOS os ingressos (comprados + cancelados) ordenados por data de
 * compra; a separação por aba é uma simples filtragem por `status`, feita pela ViewModel — não
 * há regra de negócio nessa separação (ao contrário do antigo corte por data "ativo/encerrado"),
 * então não precisa de uma consulta própria.
 */
interface PurchaseRepository {
    suspend fun confirmPurchase(cart: Cart, payment: PaymentConfirmation, userId: String): Resource<List<Purchase>>
    fun observePurchases(): Flow<List<Purchase>>
    suspend fun cancelPurchase(purchaseId: String): Resource<Unit>
}
