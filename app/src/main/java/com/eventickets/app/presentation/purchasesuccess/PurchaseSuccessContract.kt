package com.eventickets.app.presentation.purchasesuccess

/** Tela terminal e estática — a única comunicação possível é "ver meus ingressos". */
sealed interface PurchaseSuccessEvent {
    data object ViewTicketsClicked : PurchaseSuccessEvent
}

sealed interface PurchaseSuccessEffect {
    data object OpenTickets : PurchaseSuccessEffect
}
