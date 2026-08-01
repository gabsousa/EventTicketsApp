package com.eventickets.app.data.remote.api

import com.eventickets.app.data.remote.dto.ChargeRequestDto
import com.eventickets.app.data.remote.dto.ChargeResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Contrato HTTP remanescente para pagamento (gateway) — eventos, cidades e ingressos agora
 * vêm de `assets/events.json` + Room, não desta API. Ver `docs/ARCHITECTURE.md`.
 *
 * Mantido apenas porque [com.eventickets.app.data.payment.RemotePaymentGateway] ainda
 * depende dele; a integração real com a Cielo Smart (fora do escopo desta mudança) deve
 * substituir esse gateway, e provavelmente esta interface também deixará de ser necessária.
 */
interface EventTicketsApi {
    @POST("v1/charges")
    suspend fun charge(@Body body: ChargeRequestDto): ChargeResponseDto
}
