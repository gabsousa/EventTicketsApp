package com.eventickets.app.presentation.profile

import app.cash.turbine.test
import com.eventickets.app.MainDispatcherRule
import com.eventickets.app.core.result.AppError
import com.eventickets.app.core.result.Resource
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.repository.AuthRepository
import com.eventickets.app.domain.usecase.GetCurrentUserUseCase
import com.eventickets.app.domain.usecase.LogoutUseCase
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(repository: AuthRepository, analytics: AnalyticsTracker = mockk(relaxed = true)) =
        ProfileViewModel(
            getCurrentUser = GetCurrentUserUseCase(repository),
            logout = LogoutUseCase(repository),
            analytics = analytics,
        )

    @Test
    fun `loadUser_shouldPopulateProfile_onSuccess`() = runTest {
        val user = User(id = "u1", name = "Alice", email = "alice@email.com")
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val viewModel = viewModel(FakeAuthRepository(currentUser = Resource.Success(user)), analytics)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertEquals("Alice", state.name)
        assertEquals("alice@email.com", state.email)
        verify { analytics.logOpenProfile() }
    }

    @Test
    fun `loadUser_shouldNavigateToLogin_whenNoUserIsAuthenticated`() = runTest {
        val viewModel = viewModel(FakeAuthRepository(currentUser = Resource.Success(null)))

        viewModel.effects.test {
            assertEquals(ProfileEffect.NavigateToLogin, awaitItem())
        }
    }

    @Test
    fun `loadUser_shouldMarkSessionExpired_whenUnauthorized`() = runTest {
        val viewModel = viewModel(FakeAuthRepository(currentUser = Resource.Failure(AppError.Unauthorized)))

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(true, state.sessionExpired)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun `loadUser_shouldNotMarkSessionExpired_forOtherErrors`() = runTest {
        val viewModel = viewModel(FakeAuthRepository(currentUser = Resource.Failure(AppError.Network)))

        advanceUntilIdle()

        assertEquals(false, viewModel.uiState.value.sessionExpired)
    }

    @Test
    fun `retry_shouldNavigateToLogin_whenSessionExpired_insteadOfReloading`() = runTest {
        val repository = CountingAuthRepository(currentUser = Resource.Failure(AppError.Unauthorized))
        val viewModel = viewModel(repository)
        advanceUntilIdle()
        val loadsBeforeRetry = repository.getCurrentUserCount

        viewModel.effects.test {
            viewModel.onEvent(ProfileEvent.Retry)
            assertEquals(ProfileEffect.NavigateToLogin, awaitItem())
        }
        assertEquals(loadsBeforeRetry, repository.getCurrentUserCount) // não recarregou
    }

    @Test
    fun `logoutConfirmed_shouldCallLogout_logEvent_andNavigateToLogin`() = runTest {
        val analytics = mockk<AnalyticsTracker>(relaxed = true)
        val user = User(id = "u1", name = "Alice", email = "alice@email.com")
        val repository = CountingAuthRepository(currentUser = Resource.Success(user))
        val viewModel = viewModel(repository, analytics)
        advanceUntilIdle()
        viewModel.onEvent(ProfileEvent.LogoutClicked)
        assertEquals(true, viewModel.uiState.value.showLogoutDialog)

        viewModel.effects.test {
            viewModel.onEvent(ProfileEvent.LogoutConfirmed)
            assertEquals(ProfileEffect.NavigateToLogin, awaitItem())
        }
        assertEquals(1, repository.logoutCount)
        assertEquals(false, viewModel.uiState.value.showLogoutDialog)
        verify { analytics.logLogout() }
    }

    @Test
    fun `logoutDismissed_shouldHideDialog_withoutLoggingOut`() = runTest {
        val user = User(id = "u1", name = "Alice", email = "alice@email.com")
        val repository = CountingAuthRepository(currentUser = Resource.Success(user))
        val viewModel = viewModel(repository)
        advanceUntilIdle()
        viewModel.onEvent(ProfileEvent.LogoutClicked)

        viewModel.onEvent(ProfileEvent.LogoutDismissed)

        assertEquals(false, viewModel.uiState.value.showLogoutDialog)
        assertEquals(0, repository.logoutCount)
    }

    private open class FakeAuthRepository(private val currentUser: Resource<User?>) : AuthRepository {
        override suspend fun getCurrentUser(): Resource<User?> = currentUser
        override suspend fun login(email: String, password: String): Resource<User> =
            error("não utilizado neste teste")
        override suspend fun register(name: String, email: String, password: String): Resource<User> =
            error("não utilizado neste teste")
        override suspend fun logout(): Resource<Unit> = Resource.Success(Unit)
    }

    private class CountingAuthRepository(currentUser: Resource<User?>) : FakeAuthRepository(currentUser) {
        var getCurrentUserCount = 0
        var logoutCount = 0
        override suspend fun getCurrentUser(): Resource<User?> {
            getCurrentUserCount++
            return super.getCurrentUser()
        }
        override suspend fun logout(): Resource<Unit> {
            logoutCount++
            return super.logout()
        }
    }
}
