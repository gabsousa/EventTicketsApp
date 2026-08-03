package com.eventickets.app.data.payment.dto

import kotlinx.serialization.Serializable

/**
 * Resposta de erro/cancelamento da Cielo Smart.
 * Códigos conforme https://docs.cielo.com.br/cielo-smart/docs/codigos-de-erro:
 *   1 = Cancelado pelo usuário
 *   2 = Erro genérico
 *   3 = Erro no pagamento
 *   4 = Erro de autenticação
 */
@Serializable
data class CieloErrorResponseDto(
    val code: Int,
    val reason: String = "",
)
