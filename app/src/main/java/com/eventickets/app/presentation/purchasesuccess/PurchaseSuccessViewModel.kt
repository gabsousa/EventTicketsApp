package com.eventickets.app.presentation.purchasesuccess

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Sem estado próprio: a tela é uma confirmação estática. Ainda assim a navegação passa
 * pela ViewModel (e não é decidida na tela) para manter o mesmo padrão do resto do app.
 */
class PurchaseSuccessViewModel : ViewModel() {

    private val _effects = Channel<PurchaseSuccessEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: PurchaseSuccessEvent) {
        when (event) {
            PurchaseSuccessEvent.ViewTicketsClicked -> emit(PurchaseSuccessEffect.OpenTickets)
        }
    }

    private fun emit(effect: PurchaseSuccessEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
