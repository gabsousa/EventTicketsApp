package com.eventickets.app.data.firebase

import android.os.Bundle
import android.util.Log
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Implementação de [AnalyticsTracker] sobre o SDK do Firebase Analytics. Centraliza todo
 * `logEvent` do app — nenhuma outra classe deve chamar [FirebaseAnalytics] diretamente.
 */
class FirebaseAnalyticsTracker(
    private val firebaseAnalytics: FirebaseAnalytics,
) : AnalyticsTracker {

    override fun logSignUp() = log("sign_up")
    override fun logLogin() = log("login")
    override fun logLogout() = log("logout")
    override fun logLoginFailed(reason: String) = log("login_failed") { putString("reason", reason) }
    override fun logSignupFailed(reason: String) = log("signup_failed") { putString("reason", reason) }

    override fun logViewEvent(eventId: String, category: String, city: String) = log("view_event") {
        putString("event_id", eventId)
        putString("category", category)
        putString("city", city)
    }

    override fun logSearchEvent(query: String) = log("search_event") { putString("query", query) }

    override fun logFilterEvent(filterType: String, value: String) = log("filter_event") {
        putString("filter_type", filterType)
        putString("value", value)
    }

    override fun logSelectEvent(eventId: String) = log("select_event") { putString("event_id", eventId) }

    override fun logBeginCheckout(eventId: String, totalCents: Long) = log("begin_checkout") {
        putString("event_id", eventId)
        putLong("total_cents", totalCents)
    }

    override fun logPurchaseTicket(eventId: String, quantity: Int, totalCents: Long) = log("purchase_ticket") {
        putString("event_id", eventId)
        putInt("quantity", quantity)
        putLong("total_cents", totalCents)
    }

    override fun logCancelTicket(ticketId: String, eventId: String) = log("cancel_ticket") {
        putString("ticket_id", ticketId)
        putString("event_id", eventId)
    }

    override fun logPurchaseFailed(reason: String) = log("purchase_failed") { putString("reason", reason) }

    override fun logOpenHome() = log("open_home")
    override fun logOpenProfile() = log("open_profile")
    override fun logOpenMyTickets() = log("open_my_tickets")
    override fun logOpenPurchaseSuccess() = log("purchase_success")

    override fun logSelectCity(cityId: String?) = log("select_city") {
        putString("city_id", cityId ?: "all")
    }

    override fun logFirestoreError(operation: String, errorType: String) = log("firestore_error") {
        putString("operation", operation)
        putString("error_type", errorType)
    }

    private inline fun log(name: String, params: Bundle.() -> Unit = {}) {
        firebaseAnalytics.logEvent(name, Bundle().apply(params))
        Log.d("FirebaseAnalyticsTracker", "Logged event: $name with params: ${Bundle().apply(params)}")
    }
}
