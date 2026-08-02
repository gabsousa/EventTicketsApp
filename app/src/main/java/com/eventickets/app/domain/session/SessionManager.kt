package com.eventickets.app.domain.session

/**
 * Porta para verificar a sessão atual sem passar pelo fluxo completo de
 * [com.eventickets.app.domain.repository.AuthRepository] (que busca o perfil no Firestore).
 * Implementada sobre o próprio Firebase Authentication — ele já persiste a sessão localmente,
 * então nenhum estado próprio precisa ser guardado aqui.
 */
interface SessionManager {
    fun isUserAuthenticated(): Boolean
    fun currentUserId(): String?
}
