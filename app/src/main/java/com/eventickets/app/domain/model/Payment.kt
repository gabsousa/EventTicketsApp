package com.eventickets.app.domain.model

enum class PaymentMethod { CREDIT_CARD, DEBIT_CARD, PIX }

/**
 * Dados necessários para cobrar uma compra. Modelado no domínio para que o
 * PaymentGateway (porta) não dependa de DTOs de rede.
 *
 * OBS.: em produção, dados sensíveis de cartão NÃO trafegam pelo app — usa-se
 * tokenização (ex.: gateway/adquirente). Aqui guardamos apenas o token.
 *
 * [installments] só se aplica a [PaymentMethod.CREDIT_CARD] (parcelamento sem juros, 1 ou 3x);
 * para débito e PIX é sempre 1.
 */
data class PaymentRequest(
    val cart: Cart,
    val method: PaymentMethod,
    val cardToken: String?,
    val buyerEmail: String,
    val installments: Int = 1,
)

data class PaymentConfirmation(
    val transactionId: String,
    val method: PaymentMethod,
    val paidAmount: Money,
)
