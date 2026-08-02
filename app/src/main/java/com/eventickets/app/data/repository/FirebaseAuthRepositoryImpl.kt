package com.eventickets.app.data.repository

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.data.firebase.toAppError
import com.eventickets.app.data.mapper.toDomain
import com.eventickets.app.data.remote.firebase.dto.UserDto
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import com.eventickets.app.domain.session.SessionManager
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Autenticação via Firebase: Firebase Authentication (e-mail/senha) cuida das credenciais;
 * Cloud Firestore (`users/{uid}`) guarda o perfil (nome, e-mail, datas de criação/atualização).
 * [SessionManager] responde "há alguém logado agora" sem custo de rede — esta classe cuida do
 * CRUD completo (login, cadastro, logout, leitura do perfil).
 */
class FirebaseAuthRepositoryImpl(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun getCurrentUser(): Resource<User?> {
        val uid = sessionManager.currentUserId() ?: return Resource.Success(null)
        return fetchUserDocument(uid)
    }

    override suspend fun login(email: String, password: String): Resource<User> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: return Resource.Failure(AppError.InvalidCredentials)
            when (val userResult = fetchUserDocument(uid)) {
                is Resource.Success -> userResult.data?.let { Resource.Success(it) }
                    ?: Resource.Failure(AppError.DocumentNotFound)
                is Resource.Failure -> userResult
            }
        } catch (e: Exception) {
            Resource.Failure(e.toAppError())
        }
    }

    override suspend fun register(name: String, email: String, password: String): Resource<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
                ?: return Resource.Failure(AppError.Unknown("Falha ao criar conta: uid ausente"))

            val now = Timestamp.now()
            val userDto = UserDto(uid = uid, name = name, email = email, createdAt = now, updatedAt = now)
            firestore.collection(USERS_COLLECTION).document(uid).set(userDto).await()
            Resource.Success(userDto.toDomain())
        } catch (e: Exception) {
            Resource.Failure(e.toAppError())
        }
    }

    override suspend fun logout(): Resource<Unit> {
        firebaseAuth.signOut()
        return Resource.Success(Unit)
    }

    private suspend fun fetchUserDocument(uid: String): Resource<User?> = try {
        val snapshot = firestore.collection(USERS_COLLECTION).document(uid).get().await()
        Resource.Success(snapshot.toObject(UserDto::class.java)?.toDomain())
    } catch (e: Exception) {
        Resource.Failure(e.toAppError())
    }

    private companion object {
        const val USERS_COLLECTION = "users"
    }
}
