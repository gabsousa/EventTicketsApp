package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import com.eventickets.app.domain.session.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Cobre [GetCurrentUserUseCase], [LogoutUseCase] e [IsUserAuthenticatedUseCase]. */
class AuthSessionUseCasesTest {

    @Test
    fun `getCurrentUser_shouldReturnNull_whenNoUserIsAuthenticated`() = runTest {
        val repository = FakeAuthRepository(currentUser = Resource.Success(null))
        val useCase = GetCurrentUserUseCase(repository)

        val result = useCase()

        assertEquals(Resource.Success(null), result)
    }

    @Test
    fun `getCurrentUser_shouldReturnUnauthorized_whenSessionIsRevoked`() = runTest {
        val repository = FakeAuthRepository(currentUser = Resource.Failure(AppError.Unauthorized))
        val useCase = GetCurrentUserUseCase(repository)

        val result = useCase()

        assertEquals(Resource.Failure(AppError.Unauthorized), result)
    }

    @Test
    fun `getCurrentUser_shouldReturnUser_whenAuthenticated`() = runTest {
        val user = User(id = "u1", name = "Alice", email = "user@email.com")
        val repository = FakeAuthRepository(currentUser = Resource.Success(user))
        val useCase = GetCurrentUserUseCase(repository)

        assertEquals(Resource.Success(user), useCase())
    }

    @Test
    fun `logout_shouldReturnSuccess_whenRepositorySucceeds`() = runTest {
        val repository = FakeAuthRepository(logoutResult = Resource.Success(Unit))
        val useCase = LogoutUseCase(repository)

        assertEquals(Resource.Success(Unit), useCase())
    }

    @Test
    fun `isUserAuthenticated_shouldReturnTrue_whenSessionManagerHasUser`() {
        val useCase = IsUserAuthenticatedUseCase(FakeSessionManager(authenticated = true))

        assertTrue(useCase())
    }

    @Test
    fun `isUserAuthenticated_shouldReturnFalse_whenLoggedOut`() {
        val useCase = IsUserAuthenticatedUseCase(FakeSessionManager(authenticated = false))

        assertFalse(useCase())
    }

    private class FakeAuthRepository(
        private val currentUser: Resource<User?> = Resource.Success(null),
        private val logoutResult: Resource<Unit> = Resource.Success(Unit),
    ) : AuthRepository {
        override suspend fun getCurrentUser(): Resource<User?> = currentUser
        override suspend fun login(email: String, password: String): Resource<User> =
            error("não utilizado neste teste")
        override suspend fun register(name: String, email: String, password: String): Resource<User> =
            error("não utilizado neste teste")
        override suspend fun logout(): Resource<Unit> = logoutResult
    }

    private class FakeSessionManager(private val authenticated: Boolean) : SessionManager {
        override fun isUserAuthenticated(): Boolean = authenticated
        override fun currentUserId(): String? = if (authenticated) "u1" else null
        override fun observeAuthState(): Flow<Boolean> = flowOf(authenticated)
    }
}
