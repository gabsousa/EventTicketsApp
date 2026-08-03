package com.eventickets.app.presentation.login

import app.cash.turbine.test
import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import com.eventickets.app.domain.usecase.LoginUseCase
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(repository: AuthRepository, analytics: AnalyticsTracker = mockk(relaxed = true)) =
        LoginViewModel(login = LoginUseCase(repository), analytics = analytics)

    @Test
    fun `initial state is empty and cannot submit`() {
        val viewModel = viewModel(FakeAuthRepository())

        val state = viewModel.uiState.value

        assertEquals("", state.email)
        assertEquals("", state.password)
        assertFalseIsLoading(state.isLoading)
        assertTrue(!state.canSubmit)
    }

    private fun assertFalseIsLoading(isLoading: Boolean) = assertEquals(false, isLoading)

    @Test
    fun `login_shouldEmitError_whenCredentialsAreInvalid`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val viewModel = viewModel(FailingAuthRepository(AppError.InvalidCredentials), analytics)

        viewModel.onEvent(LoginEvent.EmailChanged("user@email.com"))
        viewModel.onEvent(LoginEvent.PasswordChanged("wrong"))
        viewModel.onEvent(LoginEvent.LoginClicked)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertTrue(state.errorMessage != null)
        verify { analytics.logLoginFailed("InvalidCredentials") }
        verify(exactly = 0) { analytics.logLogin() }
    }

    @Test
    fun `login_shouldNavigateToHome_whenCredentialsAreValid`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val user = User(id = "u1", name = "Alice", email = "user@email.com")
        val viewModel = viewModel(SucceedingAuthRepository(user), analytics)

        viewModel.effects.test {
            viewModel.onEvent(LoginEvent.EmailChanged("user@email.com"))
            viewModel.onEvent(LoginEvent.PasswordChanged("123456"))
            viewModel.onEvent(LoginEvent.LoginClicked)
            advanceUntilIdle()

            assertEquals(LoginEffect.NavigateToHome, awaitItem())
        }
        assertEquals(false, viewModel.uiState.value.isLoading)
        verify { analytics.logLogin() }
    }

    @Test
    fun `segundo LoginClicked durante o processamento nao dispara segunda chamada`() = runTest {
        val repository = ControllableAuthRepository()
        val viewModel = viewModel(repository)

        viewModel.onEvent(LoginEvent.EmailChanged("user@email.com"))
        viewModel.onEvent(LoginEvent.PasswordChanged("123456"))
        viewModel.onEvent(LoginEvent.LoginClicked)
        assertEquals(true, viewModel.uiState.value.isLoading)
        assertEquals(1, repository.loginCount)

        viewModel.onEvent(LoginEvent.LoginClicked)
        assertEquals(1, repository.loginCount) // ignorado: canSubmit é falso durante o loading

        repository.resultChannel.send(Resource.Success(User("u1", "Alice", "user@email.com")))
        advanceUntilIdle()
        assertEquals(1, repository.loginCount)
    }

    @Test
    fun `registerClicked_shouldEmitNavigateToRegister`() = runTest {
        val viewModel = viewModel(FakeAuthRepository())

        viewModel.effects.test {
            viewModel.onEvent(LoginEvent.RegisterClicked)
            assertEquals(LoginEffect.NavigateToRegister, awaitItem())
        }
    }

    @Test
    fun `errorDismissed_shouldClearErrorMessage`() = runTest {
        val viewModel = viewModel(FailingAuthRepository(AppError.InvalidCredentials))
        viewModel.onEvent(LoginEvent.EmailChanged("user@email.com"))
        viewModel.onEvent(LoginEvent.PasswordChanged("wrong"))
        viewModel.onEvent(LoginEvent.LoginClicked)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.errorMessage != null)

        viewModel.onEvent(LoginEvent.ErrorDismissed)

        assertNull(viewModel.uiState.value.errorMessage)
    }

    private open class BaseFakeAuthRepository : AuthRepository {
        override suspend fun getCurrentUser(): Resource<User?> = error("não utilizado neste teste")
        override suspend fun login(email: String, password: String): Resource<User> =
            error("não utilizado neste teste")
        override suspend fun register(name: String, email: String, password: String): Resource<User> =
            error("não utilizado neste teste")
        override suspend fun logout(): Resource<Unit> = error("não utilizado neste teste")
    }

    private class FakeAuthRepository : BaseFakeAuthRepository() {
        override suspend fun login(email: String, password: String): Resource<User> =
            Resource.Success(User("u1", "Alice", email))
    }

    private class FailingAuthRepository(private val error: AppError) : BaseFakeAuthRepository() {
        override suspend fun login(email: String, password: String): Resource<User> = Resource.Failure(error)
    }

    private class SucceedingAuthRepository(private val user: User) : BaseFakeAuthRepository() {
        override suspend fun login(email: String, password: String): Resource<User> = Resource.Success(user)
    }

    private class ControllableAuthRepository : BaseFakeAuthRepository() {
        var loginCount = 0
        val resultChannel = Channel<Resource<User>>()
        override suspend fun login(email: String, password: String): Resource<User> {
            loginCount++
            return resultChannel.receive()
        }
    }
}
