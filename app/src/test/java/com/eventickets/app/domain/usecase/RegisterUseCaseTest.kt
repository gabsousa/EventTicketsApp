package com.eventickets.app.domain.usecase

import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RegisterUseCaseTest {

    @Test
    fun `register_shouldReturnInvalidEmail_whenEmailIsMalformed`() = runTest {
        val repository = CountingAuthRepository()
        val useCase = RegisterUseCase(repository)

        val result = useCase(name = "Alice", email = "not-an-email", password = "123456")

        assertEquals(Resource.Failure(AppError.InvalidEmail), result)
        assertEquals(0, repository.registerCount)
    }

    @Test
    fun `register_shouldReturnWeakPassword_whenPasswordIsTooShort`() = runTest {
        val repository = CountingAuthRepository()
        val useCase = RegisterUseCase(repository)

        val result = useCase(name = "Alice", email = "user@email.com", password = "123")

        assertEquals(Resource.Failure(AppError.WeakPassword), result)
        assertEquals(0, repository.registerCount)
    }

    @Test
    fun `register_shouldTrimNameAndEmail_beforeCallingRepository`() = runTest {
        val repository = CountingAuthRepository()
        val useCase = RegisterUseCase(repository)

        useCase(name = "  Alice  ", email = "  user@email.com  ", password = "123456")

        assertEquals("Alice", repository.lastName)
        assertEquals("user@email.com", repository.lastEmail)
    }

    @Test
    fun `register_shouldReturnEmailAlreadyInUse_whenRepositoryFails`() = runTest {
        val repository = FailingAuthRepository(AppError.EmailAlreadyInUse)
        val useCase = RegisterUseCase(repository)

        val result = useCase(name = "Alice", email = "user@email.com", password = "123456")

        assertEquals(Resource.Failure(AppError.EmailAlreadyInUse), result)
    }

    @Test
    fun `register_shouldReturnUser_whenDataIsValid`() = runTest {
        val user = User(id = "u1", name = "Alice", email = "user@email.com")
        val repository = SucceedingAuthRepository(user)
        val useCase = RegisterUseCase(repository)

        val result = useCase(name = "Alice", email = "user@email.com", password = "123456")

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
        var registerCount = 0
        var lastName: String? = null
        var lastEmail: String? = null
        override suspend fun register(name: String, email: String, password: String): Resource<User> {
            registerCount++
            lastName = name
            lastEmail = email
            return Resource.Success(User(id = "u1", name = name, email = email))
        }
    }

    private class FailingAuthRepository(private val error: AppError) : BaseFakeAuthRepository() {
        override suspend fun register(name: String, email: String, password: String): Resource<User> =
            Resource.Failure(error)
    }

    private class SucceedingAuthRepository(private val user: User) : BaseFakeAuthRepository() {
        override suspend fun register(name: String, email: String, password: String): Resource<User> =
            Resource.Success(user)
    }
}
