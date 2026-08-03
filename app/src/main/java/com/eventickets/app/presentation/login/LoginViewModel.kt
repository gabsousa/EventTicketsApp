package com.eventickets.app.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.usecase.LoginUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Login via Firebase Authentication (e-mail/senha), através de [LoginUseCase] →
 * [com.eventickets.app.domain.repository.AuthRepository] →
 * [com.eventickets.app.data.repository.FirebaseAuthRepositoryImpl]. Esta ViewModel não conhece
 * Firebase diretamente — só a porta de domínio, então trocar de provedor de autenticação no
 * futuro não exige mudar nada aqui, só a implementação do repositório.
 */
class LoginViewModel(
    private val login: LoginUseCase,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEmailChanged(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
    }

    fun onPasswordChanged(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }

    fun onRegisterClicked() {
        emit(LoginEffect.NavigateToRegister)
    }

    fun onErrorDismissed() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun onLoginClicked() {
        val current = _uiState.value
        if (!current.canSubmit) return
        viewModelScope.launch {
            _uiState.value = current.copy(isLoading = true, errorMessage = null)
            when (val result = login(current.email.trim(), current.password)) {
                is Resource.Success -> {
                    analytics.logLogin()
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    emit(LoginEffect.NavigateToHome)
                }
                is Resource.Failure -> {
                    analytics.logLoginFailed(result.error::class.simpleName.orEmpty())
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.error.toUiText(),
                    )
                }
            }
        }
    }

    private fun emit(effect: LoginEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
