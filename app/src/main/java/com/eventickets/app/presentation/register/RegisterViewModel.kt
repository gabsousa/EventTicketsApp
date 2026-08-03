package com.eventickets.app.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.domain.analytics.AnalyticsTracker
import com.eventickets.app.domain.usecase.RegisterUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Cadastro via Firebase Authentication — cria a conta através de [RegisterUseCase] →
 * [com.eventickets.app.domain.repository.AuthRepository] →
 * [com.eventickets.app.data.repository.FirebaseAuthRepositoryImpl], que já efetua o login em
 * seguida (mesmo comportamento esperado de um cadastro real).
 */
class RegisterViewModel(
    private val register: RegisterUseCase,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effects = Channel<RegisterEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.NameChanged -> _uiState.value = _uiState.value.copy(name = event.name)
            is RegisterEvent.EmailChanged -> _uiState.value = _uiState.value.copy(email = event.email)
            is RegisterEvent.PasswordChanged -> _uiState.value = _uiState.value.copy(password = event.password)
            RegisterEvent.RegisterClicked -> performRegister()
            RegisterEvent.ErrorDismissed -> _uiState.value = _uiState.value.copy(errorMessage = null)
            RegisterEvent.BackClicked -> onBackClicked()
        }
    }

    private fun onBackClicked() {
        // Enquanto o cadastro está em andamento, nem o botão voltar do topo nem o do sistema
        // (ver BackHandler em RegisterScreen) devem interromper a chamada em voo.
        if (_uiState.value.isLoading) return
        emit(RegisterEffect.NavigateBack)
    }

    private fun performRegister() {
        val current = _uiState.value
        if (!current.canSubmit) return
        viewModelScope.launch {
            _uiState.value = current.copy(isLoading = true, errorMessage = null)
            when (val result = register(current.name.trim(), current.email.trim(), current.password)) {
                is Resource.Success -> {
                    analytics.logSignUp()
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    emit(RegisterEffect.NavigateToHome)
                }
                is Resource.Failure -> {
                    analytics.logSignupFailed(result.error::class.simpleName.orEmpty())
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.error.toUiText(),
                    )
                }
            }
        }
    }

    private fun emit(effect: RegisterEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
