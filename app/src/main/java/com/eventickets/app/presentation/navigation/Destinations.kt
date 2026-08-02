package com.eventickets.app.presentation.navigation

/**
 * Rotas de navegação centralizadas e tipadas por helpers.
 * Concentrar as rotas aqui evita strings mágicas espalhadas (DRY) e erros de digitação.
 */
object Destinations {
    const val HOME = "home"
    const val SEARCH = "search"
    const val TICKETS = "tickets"
    const val CITY_PICKER = "city_picker"

    const val EVENT_DETAILS = "event_details"
    const val EVENT_ID_ARG = "eventId"
    const val EVENT_DETAILS_ROUTE = "$EVENT_DETAILS/{$EVENT_ID_ARG}"
    fun eventDetails(eventId: String) = "$EVENT_DETAILS/$eventId"

    const val PAYMENT = "payment"
    const val PURCHASE_SUCCESS = "purchase_success"

    const val PROFILE = "profile"
    const val LOGIN = "login"
    const val REGISTER = "register"
}
