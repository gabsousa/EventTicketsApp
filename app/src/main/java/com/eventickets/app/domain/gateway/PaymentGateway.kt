package com.eventickets.app.domain.gateway

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.PaymentConfirmation
import com.eventickets.app.domain.model.PaymentRequest

/**
 * Porta de saída para processamento de pagamento.
 *
 * O domínio fala apenas com esta abstração; a implementação pode ser um gateway próprio,
 * Cielo, Stripe, PagSeguro etc. Trocar de provedor é trocar a implementação no módulo Koin,
 * sem tocar em use cases ou telas (Open/Closed).
 */
interface PaymentGateway {
    suspend fun charge(request: PaymentRequest): Resource<PaymentConfirmation>
}
