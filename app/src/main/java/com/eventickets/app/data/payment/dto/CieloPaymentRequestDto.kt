package com.eventickets.app.data.payment.dto

import kotlinx.serialization.Serializable

/** JSON enviado à Cielo Smart (codificado em Base64) para iniciar um pagamento. */
@Serializable
data class CieloPaymentRequestDto(
    val accessToken: String,
    val clientID: String,
    val reference: String? = null,
    val email: String? = null,
    val installments: Int = 0,
    val items: List<CieloItemDto>,
    val paymentCode: String? = null,
    val value: String,
)

@Serializable
data class CieloItemDto(
    val name: String,
    val quantity: Int,
    val sku: String,
    val unitOfMeasure: String,
    val unitPrice: Int,
)
