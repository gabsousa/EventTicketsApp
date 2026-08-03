package com.eventickets.app.domain.session

import kotlinx.coroutines.flow.Flow

/**
 * Porta para verificar a sessão atual sem passar pelo fluxo completo de
 * [com.eventickets.app.domain.repository.AuthRepository] (que busca o perfil no Firestore).
 * Implementada sobre o próprio Firebase Authentication — ele já persiste a sessão localmente,
 * então nenhum estado próprio precisa ser guardado aqui.
 */
interface SessionManager {
    fun isUserAuthenticated(): Boolean
    fun currentUserId(): String?

    /**
     * Reflete a sessão em tempo real — inclusive o logout AUTOMÁTICO que o próprio Firebase
     * Authentication faz quando descobre, numa tentativa de renovar o token, que a conta não
     * existe mais no servidor (ex.: apagada direto no Console). É esse sinal que permite ao app
     * reagir a uma sessão que morreu "por fora" (não por um logout explícito do usuário).
     */
    fun observeAuthState(): Flow<Boolean>
}
