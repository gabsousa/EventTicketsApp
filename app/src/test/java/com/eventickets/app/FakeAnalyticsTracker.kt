package com.eventickets.app

import com.eventickets.app.domain.analytics.AnalyticsTracker

/** No-op [AnalyticsTracker] para testes que não verificam instrumentação. */
object FakeAnalyticsTracker : AnalyticsTracker {
    override fun logSignUp() = Unit
    override fun logLogin() = Unit
    override fun logLogout() = Unit
    override fun logLoginFailed(reason: String) = Unit
    override fun logSignupFailed(reason: String) = Unit
    override fun logViewEvent(eventId: String, category: String, city: String) = Unit
    override fun logSearchEvent(query: String) = Unit
    override fun logFilterEvent(filterType: String, value: String) = Unit
    override fun logSelectEvent(eventId: String) = Unit
    override fun logBeginCheckout(eventId: String, totalCents: Long) = Unit
    override fun logPurchaseTicket(eventId: String, quantity: Int, totalCents: Long) = Unit
    override fun logCancelTicket(ticketId: String, eventId: String) = Unit
    override fun logPurchaseFailed(reason: String) = Unit
    override fun logOpenHome() = Unit
    override fun logOpenProfile() = Unit
    override fun logOpenMyTickets() = Unit
    override fun logOpenPurchaseSuccess() = Unit
    override fun logSelectCity(cityId: String?) = Unit
    override fun logFirestoreError(operation: String, errorType: String) = Unit
}
