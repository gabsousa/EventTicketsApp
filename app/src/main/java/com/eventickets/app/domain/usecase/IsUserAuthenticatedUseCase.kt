package com.eventickets.app.domain.usecase

import com.eventickets.app.domain.session.SessionManager

/**
 * Checagem barata de sessão (sem tocar Firestore) — usada por telas que só precisam saber
 * "há alguém logado?" antes de decidir se mostram conteúdo ou redirecionam para o Login
 * (ex.: aba Ingressos), diferente de [GetCurrentUserUseCase], que busca o perfil completo.
 */
class IsUserAuthenticatedUseCase(
    private val sessionManager: SessionManager,
) {
    operator fun invoke(): Boolean = sessionManager.isUserAuthenticated()
}
