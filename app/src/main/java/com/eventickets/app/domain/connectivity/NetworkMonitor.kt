package com.eventickets.app.domain.connectivity

import kotlinx.coroutines.flow.Flow

/**
 * Porta para verificar conectividade com a internet. Implementada sobre o `ConnectivityManager`
 * do Android — mesma ideia de [com.eventickets.app.domain.session.SessionManager]: uma
 * checagem síncrona e barata, sem tocar rede, para decidir ANTES de uma chamada ao Firestore
 * se vale a pena tentar (evita esperar um timeout longo só para descobrir que não há conexão).
 */
interface NetworkMonitor {
    fun isConnected(): Boolean

    /**
     * Emite o estado de conectividade a cada mudança (inclusive o valor atual ao coletar).
     * Usada por telas que ficam paradas exibindo dados já carregados — sem isso, a internet cair
     * enquanto o usuário olha uma lista já preenchida passaria despercebido até a próxima ação
     * (trocar de cidade, puxar para atualizar etc.), dando a falsa impressão de que os dados
     * ainda são válidos.
     */
    fun observe(): Flow<Boolean>
}
