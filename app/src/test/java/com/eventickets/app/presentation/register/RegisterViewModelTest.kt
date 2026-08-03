package com.eventickets.app.presentation.register

import app.cash.turbine.test
import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import com.eventickets.app.domain.usecase.RegisterUseCase
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(repository: AuthRepository, analytics: AnalyticsTracker = mockk(relaxed = true)) =
        RegisterViewModel(register = RegisterUseCase(repository), analytics = analytics)

    private fun fillValidForm(viewModel: RegisterViewModel) {
        viewModel.onEvent(RegisterEvent.NameChanged("Alice"))
        viewModel.onEvent(RegisterEvent.EmailChanged("user@email.com"))
        viewModel.onEvent(RegisterEvent.PasswordChanged("123456"))
    }

    @Test
    fun `register_shouldNavigateToHome_whenDataIsValid`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val user = User(id = "u1", name = "Alice", email = "user@email.com")
        val viewModel = viewModel(SucceedingAuthRepository(user), analytics)

        viewModel.effects.test {
            fillValidForm(viewModel)
            viewModel.onEvent(RegisterEvent.RegisterClicked)
            advanceUntilIdle()

            assertEquals(RegisterEffect.NavigateToHome, awaitItem())
        }
        verify { analytics.logSignUp() }
    }

    @Test
    fun `register_shouldEmitError_whenEmailAlreadyExists`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val viewModel = viewModel(FailingAuthRepository(AppError.EmailAlreadyInUse), analytics)

        fillValidForm(viewModel)
        viewModel.onEvent(RegisterEvent.RegisterClicked)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.errorMessage != null)
        assertEquals(false, viewModel.uiState.value.isLoading)
        verify { analytics.logSignupFailed("EmailAlreadyInUse") }
        verify(exactly = 0) { analytics.logSignUp() }
    }

    @Test
    fun `backClicked_shouldEmitNavigateBack_whenNotLoading`() = runTest {
        val viewModel = viewModel(FailingAuthRepository(AppError.WeakPassword))

        viewModel.effects.test {
            viewModel.onEvent(RegisterEvent.BackClicked)
            assertEquals(RegisterEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `backClicked_shouldBeIgnored_whileRegisterIsInFlight`() = runTest {
        val repository = ControllableAuthRepository()
        val viewModel = viewModel(repository)

        fillValidForm(viewModel)
        viewModel.onEvent(RegisterEvent.RegisterClicked)
        assertEquals(true, viewModel.uiState.value.isLoading)

        viewModel.effects.test {
            viewModel.onEvent(RegisterEvent.BackClicked)
            expectNoEvents()
        }

        repository.resultChannel.send(Resource.Success(User("u1", "Alice", "user@email.com")))
    }
}

private class ControllableAuthRepository : AuthRepository {
    val resultChannel = kotlinx.coroutines.channels.Channel<Resource<User>>()
    override suspend fun getCurrentUser(): Resource<User?> = error("não utilizado neste teste")
    override suspend fun login(email: String, password: String): Resource<User> =
        error("não utilizado neste teste")
    override suspend fun register(name: String, email: String, password: String): Resource<User> =
        resultChannel.receive()
    override suspend fun logout(): Resource<Unit> = error("não utilizado neste teste")
}

private class SucceedingAuthRepository(private val user: User) : AuthRepository {
    override suspend fun getCurrentUser(): Resource<User?> = error("não utilizado neste teste")
    override suspend fun login(email: String, password: String): Resource<User> =
        error("não utilizado neste teste")
    override suspend fun register(name: String, email: String, password: String): Resource<User> =
        Resource.Success(user)
    override suspend fun logout(): Resource<Unit> = error("não utilizado neste teste")
}

private class FailingAuthRepository(private val failure: AppError) : AuthRepository {
    override suspend fun getCurrentUser(): Resource<User?> = error("não utilizado neste teste")
    override suspend fun login(email: String, password: String): Resource<User> =
        error("não utilizado neste teste")
    override suspend fun register(name: String, email: String, password: String): Resource<User> =
        Resource.Failure(failure)
    override suspend fun logout(): Resource<Unit> = error("não utilizado neste teste")
}
