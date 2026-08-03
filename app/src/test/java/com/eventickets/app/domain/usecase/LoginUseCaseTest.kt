package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LoginUseCaseTest {

    @Test
    fun `login_shouldReturnInvalidEmail_whenEmailIsMalformed`() = runTest {
        val repository = CountingAuthRepository()
        val useCase = LoginUseCase(repository)

        val result = useCase(email = "not-an-email", password = "123456")

        assertEquals(Resource.Failure(AppError.InvalidEmail), result)
        assertEquals(0, repository.loginCount) // curto-circuito: nunca chega ao repositório
    }

    @Test
    fun `login_shouldTrimEmail_beforeCallingRepository`() = runTest {
        val repository = CountingAuthRepository()
        val useCase = LoginUseCase(repository)

        useCase(email = "  user@email.com  ", password = "123456")

        assertEquals("user@email.com", repository.lastEmail)
    }

    @Test
    fun `login_shouldEmitError_whenCredentialsAreInvalid`() = runTest {
        val repository = FailingAuthRepository(AppError.InvalidCredentials)
        val useCase = LoginUseCase(repository)

        val result = useCase(email = "user@email.com", password = "wrong")

        assertEquals(Resource.Failure(AppError.InvalidCredentials), result)
    }

    @Test
    fun `login_shouldReturnUser_whenCredentialsAreValid`() = runTest {
        val user = User(id = "u1", name = "Alice", email = "user@email.com")
        val repository = SucceedingAuthRepository(user)
        val useCase = LoginUseCase(repository)

        val result = useCase(email = "user@email.com", password = "123456")

        assertEquals(Resource.Success(user), result)
    }

    private open class BaseFakeAuthRepository : AuthRepository {
        override suspend fun getCurrentUser(): Resource<User?> = error("não utilizado neste teste")
        override suspend fun login(email: String, password: String): Resource<User> =
            error("não utilizado neste teste")
        override suspend fun register(name: String, email: String, password: String): Resource<User> =
            error("não utilizado neste teste")
        override suspend fun logout(): Resource<Unit> = error("não utilizado neste teste")
    }

    private class CountingAuthRepository : BaseFakeAuthRepository() {
        var loginCount = 0
        var lastEmail: String? = null
        override suspend fun login(email: String, password: String): Resource<User> {
            loginCount++
            lastEmail = email
            return Resource.Success(User(id = "u1", name = "Alice", email = email))
        }
    }

    private class FailingAuthRepository(private val error: AppError) : BaseFakeAuthRepository() {
        override suspend fun login(email: String, password: String): Resource<User> = Resource.Failure(error)
    }

    private class SucceedingAuthRepository(private val user: User) : BaseFakeAuthRepository() {
        override suspend fun login(email: String, password: String): Resource<User> = Resource.Success(user)
    }
}
