package com.eventickets.app.presentation.login

import androidx.compose.runtime.Immutable
import com.eventickets.app.core.ui.UiText

@Immutable
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
) {
    val canSubmit: Boolean
        get() = email.isNotBlank() && password.isNotBlank() && !isLoading
}

/** Efeito único (navegação), emitido pela ViewModel e consumido uma única vez pela tela. */
sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data object NavigateToRegister : LoginEffect
}
