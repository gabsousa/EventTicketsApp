package com.eventickets.app.domain.repository

import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.User

/**
 * Porta de autenticação. Implementada sobre Firebase Authentication + Cloud Firestore
 * ([com.eventickets.app.data.repository.FirebaseAuthRepositoryImpl]) — trocar de provedor no
 * futuro significa apenas substituir essa implementação; nenhuma ViewModel ou caso de uso muda.
 */
interface AuthRepository {

    /** `Success(null)` significa "ninguém autenticado" — não é um erro. */
    suspend fun getCurrentUser(): Resource<User?>

    /** Autentica por e-mail/senha e busca o perfil em `users/{uid}` no Firestore. */
    suspend fun login(email: String, password: String): Resource<User>

    /**
     * Cria a conta no provedor de autenticação e o documento de perfil em `users/{uid}`.
     * Falha com [com.eventickets.app.core.result.AppError.EmailAlreadyInUse] se o e-mail já
     * estiver cadastrado.
     */
    suspend fun register(name: String, email: String, password: String): Resource<User>

    suspend fun logout(): Resource<Unit>
}
