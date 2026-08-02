package com.eventickets.app.domain.repository

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.User

/**
 * Porta de autenticação. Hoje implementada localmente
 * ([com.eventickets.app.data.repository.LocalAuthRepositoryImpl], Room + DataStore); a futura
 * migração para Firebase Authentication troca apenas a implementação (FirebaseAuthRepositoryImpl)
 * — nenhuma ViewModel ou caso de uso muda.
 */
interface AuthRepository {

    /** `Success(null)` significa "ninguém autenticado" — não é um erro. */
    suspend fun getCurrentUser(): Resource<User?>

    /**
     * Login local/mock (valida e-mail/senha contra o que foi cadastrado via [register]) —
     * será substituído pelo fluxo real do provedor (ex.: Firebase Authentication).
     */
    suspend fun login(email: String, password: String): Resource<User>

    /** Cria uma nova conta local. Falha com [com.eventickets.app.core.result.AppError.EmailAlreadyInUse]
     * se o e-mail já estiver cadastrado. */
    suspend fun register(name: String, email: String, password: String): Resource<User>

    suspend fun logout(): Resource<Unit>
}
