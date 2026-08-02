package com.eventickets.app.data.payment.dto

import kotlinx.serialization.Serializable

/**
 * Resposta de sucesso da Cielo Smart (decodificada do Base64 retornado em order://response).
 * Campos conforme a documentação oficial: https://docs.cielo.com.br/cielo-smart/docs/cancelamento
 * (a resposta de pagamento tem o mesmo envelope do cancelamento).
 */
@Serializable
data class CieloOrderResponseDto(
    val id: String,
    val status: String = "",
    val price: Long = 0,
    val payments: List<CieloPaymentResultDto> = emptyList(),
)

@Serializable
data class CieloPaymentResultDto(
    val id: String = "",
    val amount: Long = 0,
    val cieloCode: String = "",
    val authCode: String = "",
    val mask: String = "",
    val installments: Int = 0,
)
