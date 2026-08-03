package com.eventickets.app.domain.connectivity

/**
 * Porta para verificar conectividade com a internet. Implementada sobre o `ConnectivityManager`
 * do Android — mesma ideia de [com.eventickets.app.domain.session.SessionManager]: uma
 * checagem síncrona e barata, sem tocar rede, para decidir ANTES de uma chamada ao Firestore
 * se vale a pena tentar (evita esperar um timeout longo só para descobrir que não há conexão).
 */
interface NetworkMonitor {
    fun isConnected(): Boolean
}
