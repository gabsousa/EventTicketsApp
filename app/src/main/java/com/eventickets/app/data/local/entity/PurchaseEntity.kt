package com.eventickets.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.eventickets.app.domain.model.PurchaseStatus

/**
 * Representação persistida de uma compra. Contém SOMENTE dados que pertencem ao aplicativo —
 * nenhum campo de gateway de pagamento (NSU, TID, código de autorização, adquirente,
 * terminal). Ver [com.eventickets.app.domain.model.PaymentInfo] para onde esses dados
 * deverão viver quando a integração com a Cielo Smart acontecer.
 *
 * Índices em `status` e `eventDateEpoch`: são a base das consultas de "ativos" (evento no
 * futuro) e "encerrados" (evento no passado) em
 * [com.eventickets.app.data.local.dao.PurchaseDao].
 */
@Entity(
    tableName = "purchases",
    indices = [Index("status"), Index("eventDateEpoch")],
)
data class PurchaseEntity(
    @PrimaryKey val purchaseId: String,
    val userId: String,
    val eventId: String,
    val eventName: String,
    val city: String,
    val venue: String,
    val eventDateEpoch: Long,
    val quantity: Int,
    val unitPriceCents: Long,
    val totalPriceCents: Long,
    val purchaseDateEpoch: Long,
    val status: PurchaseStatus,
    val qrCode: String,
)
