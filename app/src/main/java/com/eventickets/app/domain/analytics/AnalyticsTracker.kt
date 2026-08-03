package com.eventickets.app.domain.analytics

/**
 * Porta (interface) de domínio para instrumentação de analytics. A implementação concreta
 * (Firebase Analytics) vive em `data` — nenhuma ViewModel/tela conhece `FirebaseAnalytics`
 * diretamente, só este contrato (Dependency Inversion, mesmo padrão de [
 * com.eventickets.app.domain.session.SessionManager]).
 *
 * Nunca recebe e-mail, senha ou qualquer dado sensível como parâmetro — apenas IDs,
 * categorias e cidades.
 */
interface AnalyticsTracker {

    // Autenticação
    fun logSignUp()
    fun logLogin()
    fun logLogout()
    fun logLoginFailed(reason: String)
    fun logSignupFailed(reason: String)

    // Eventos
    fun logViewEvent(eventId: String, category: String, city: String)
    fun logSearchEvent(query: String)
    fun logFilterEvent(filterType: String, value: String)
    fun logSelectEvent(eventId: String)

    // Compra
    fun logBeginCheckout(eventId: String, totalCents: Long)
    fun logPurchaseTicket(eventId: String, quantity: Int, totalCents: Long)
    fun logCancelTicket(ticketId: String, eventId: String)
    fun logPurchaseFailed(reason: String)

    // Navegação
    fun logOpenHome()
    fun logOpenProfile()
    fun logOpenMyTickets()
    fun logOpenPurchaseSuccess()
    fun logSelectCity(cityId: String?)

    // Erros de infraestrutura
    fun logFirestoreError(operation: String, errorType: String)
}
