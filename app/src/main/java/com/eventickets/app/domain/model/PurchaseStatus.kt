package com.eventickets.app.domain.model

/** Status do ingresso no Firestore (`tickets/{ticketId}.status`). */
enum class PurchaseStatus {
    PURCHASED,
    CANCELLED,
}
