package com.eventickets.app.data.repository

import com.eventickets.app.core.network.safeApiCall
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.result.map
import com.eventickets.app.data.local.dao.TicketDao
import com.eventickets.app.data.local.entity.TicketEntity
import com.eventickets.app.data.mapper.toDomain
import com.eventickets.app.data.mapper.toEntity
import com.eventickets.app.data.mapper.toEpoch
import com.eventickets.app.data.remote.api.EventTicketsApi
import com.eventickets.app.domain.model.Cart
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.Ticket
import com.eventickets.app.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.util.UUID

/**
 * Room é a fonte da verdade dos ingressos: a UI observa o DAO e reage a qualquer inserção
 * (offline-first). O backend confirma pagamento; os ingressos são materializados e cacheados.
 */
class OrderRepositoryImpl(
    private val api: EventTicketsApi,
    private val ticketDao: TicketDao,
) : OrderRepository {

    override suspend fun confirmOrder(
        cart: Cart,
        payment: PaymentConfirmation,
    ): Resource<List<Ticket>> {
        // Em produção, os ingressos autoritativos vêm do backend na resposta da cobrança.
        // Aqui eles são emitidos a partir do carrinho + confirmação e cacheados no Room.
        val now = LocalDateTime.now()
        val entities = cart.selections.flatMap { selection ->
            List(selection.quantity) {
                TicketEntity(
                    id = UUID.randomUUID().toString(),
                    orderId = payment.transactionId,
                    eventTitle = cart.eventTitle,
                    eventDateTimeEpoch = cart.eventDateTime.toEpoch(),
                    venue = cart.venue,
                    ticketTypeName = selection.ticketType.name,
                    qrCodeContent = "TCKT:${payment.transactionId}:${UUID.randomUUID()}",
                    purchasedAtEpoch = now.toEpoch(),
                )
            }
        }
        ticketDao.upsertAll(entities)
        return Resource.Success(entities.map(TicketEntity::toDomain))
    }

    override fun observeTickets(): Flow<List<Ticket>> =
        ticketDao.observeTickets().map { list -> list.map(TicketEntity::toDomain) }

    override suspend fun refreshTickets(): Resource<Unit> =
        safeApiCall { api.getTickets() }
            .map { dtos -> ticketDao.upsertAll(dtos.map { it.toEntity() }) }
}
