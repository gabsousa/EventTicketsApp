package com.eventickets.app.data.repository

import android.database.sqlite.SQLiteException
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.util.PasswordHasher
import com.eventickets.app.data.local.dao.UserDao
import com.eventickets.app.data.local.datastore.UserPreferencesDataSource
import com.eventickets.app.data.local.entity.UserEntity
import com.eventickets.app.data.mapper.toDomain
import com.eventickets.app.data.mapper.toEpoch
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import java.util.UUID

/**
 * Autenticação local: a sessão (qual usuário está logado) fica no DataStore, os dados do
 * usuário (incluindo o hash da senha — nunca texto plano, ver [PasswordHasher]) ficam no Room.
 * Não existe backend hoje: [register] cria a conta, [login] valida e-mail/senha contra ela.
 *
 * Para migrar para Firebase Authentication: crie `FirebaseAuthRepositoryImpl` implementando
 * este mesmo [AuthRepository] e troque o binding em
 * [com.eventickets.app.di.RepositoryModule]. Nenhuma ViewModel ou caso de uso muda.
 */
class LocalAuthRepositoryImpl(
    private val userDao: UserDao,
    private val preferences: UserPreferencesDataSource,
) : AuthRepository {

    override suspend fun getCurrentUser(): Resource<User?> = try {
        val userId = preferences.currentUserId.first()
        val user = userId?.let { userDao.getById(it) }?.toDomain()
        Resource.Success(user)
    } catch (e: SQLiteException) {
        Resource.Failure(AppError.LocalDatabaseError)
    }

    override suspend fun login(email: String, password: String): Resource<User> = try {
        val user = userDao.getByEmail(email.normalizedEmail())
        if (user == null || user.passwordHash != PasswordHasher.hash(password)) {
            Resource.Failure(AppError.InvalidCredentials)
        } else {
            preferences.setCurrentUserId(user.id)
            Resource.Success(user.toDomain())
        }
    } catch (e: SQLiteException) {
        Resource.Failure(AppError.LocalDatabaseError)
    }

    override suspend fun register(name: String, email: String, password: String): Resource<User> = try {
        val normalizedEmail = email.normalizedEmail()
        if (userDao.getByEmail(normalizedEmail) != null) {
            Resource.Failure(AppError.EmailAlreadyInUse)
        } else {
            val user = UserEntity(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                email = normalizedEmail,
                photoUrl = null,
                createdAtEpoch = LocalDateTime.now().toEpoch(),
                passwordHash = PasswordHasher.hash(password),
            )
            userDao.insert(user)
            preferences.setCurrentUserId(user.id)
            Resource.Success(user.toDomain())
        }
    } catch (e: SQLiteException) {
        Resource.Failure(AppError.LocalDatabaseError)
    }

    override suspend fun logout(): Resource<Unit> = try {
        preferences.setCurrentUserId(null)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Failure(AppError.LocalDatabaseError)
    }

    private fun String.normalizedEmail(): String = trim().lowercase()
}
