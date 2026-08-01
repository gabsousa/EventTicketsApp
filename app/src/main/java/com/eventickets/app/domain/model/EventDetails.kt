package com.eventickets.app.domain.model

/**
 * Agregado retornado pela tela de detalhes: o evento e seus tipos de ingresso.
 * Modelar como um agregado evita duas chamadas separadas na apresentação.
 */
data class EventDetails(
    val event: Event,
    val ticketTypes: List<TicketType>,
)
