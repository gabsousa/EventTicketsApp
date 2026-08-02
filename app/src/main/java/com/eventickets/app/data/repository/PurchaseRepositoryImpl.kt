package com.eventickets.app.data.repository

import android.database.sqlite.SQLiteException
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.local.dao.PurchaseDao
import com.eventickets.app.data.local.entity.PurchaseEntity
import com.eventickets.app.data.mapper.toDomain
import com.eventickets.app.data.mapper.toEntity
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.Purchase
import com.eventickets.app.domain.model.PurchaseStatus
import com.eventickets.app.domain.repository.PurchaseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.util.UUID

/**
 * Room é a única fonte de compras — não existe backend para sincronizar (elas nascem no
 * próprio aparelho, no momento em que o pagamento é confirmado). Uma linha de carrinho
 * ([com.eventickets.app.domain.model.TicketSelection]) vira uma [Purchase]: "2x Pista"
 * gera UMA compra com `quantity = 2`, não duas linhas separadas.
 */
class PurchaseRepositoryImpl(
    private val purchaseDao: PurchaseDao,
) : PurchaseRepository {

    override suspend fun confirmPurchase(
        cart: Cart,
        payment: PaymentConfirmation,
        userId: String,
    ): Resource<List<Purchase>> {
        val now = LocalDateTime.now()
        val purchases = cart.selections.map { selection ->
            Purchase(
                purchaseId = UUID.randomUUID().toString(),
                userId = userId,
                eventId = cart.eventId,
                eventName = cart.eventTitle,
                city = cart.city,
                venue = cart.venue,
                eventDate = cart.eventDateTime,
                quantity = selection.quantity,
                unitPrice = selection.ticketType.price,
                totalPrice = selection.subtotal,
                purchaseDate = now,
                status = PurchaseStatus.APPROVED,
                qrCode = "PURCHASE:${payment.transactionId}:${UUID.randomUUID()}",
            )
        }
        return try {
            purchases.forEach { purchaseDao.insert(it.toEntity()) }
            Resource.Success(purchases)
        } catch (e: SQLiteException) {
            Resource.Failure(AppError.LocalDatabaseError)
        }
    }

    override fun observeActivePurchases(): Flow<List<Purchase>> =
        purchaseDao.getActivePurchases().map { list -> list.map(PurchaseEntity::toDomain) }

    override fun observeFinishedPurchases(): Flow<List<Purchase>> =
        purchaseDao.getFinishedPurchases().map { list -> list.map(PurchaseEntity::toDomain) }
}
