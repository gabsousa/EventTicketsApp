package com.eventickets.app.presentation.purchasesuccess

/** Efeito único (navegação), emitido pela ViewModel e consumido uma única vez pela tela. */
sealed interface PurchaseSuccessEffect {
    data object OpenTickets : PurchaseSuccessEffect
}
