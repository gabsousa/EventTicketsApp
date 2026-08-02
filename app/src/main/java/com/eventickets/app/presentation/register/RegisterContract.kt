package com.eventickets.app.presentation.register

import androidx.compose.runtime.Immutable
import com.eventickets.app.core.ui.UiText

@Immutable
data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
) {
    val canSubmit: Boolean
        get() = name.isNotBlank() && email.isNotBlank() && password.length >= MIN_PASSWORD_LENGTH && !isLoading

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}

sealed interface RegisterEvent {
    data class NameChanged(val name: String) : RegisterEvent
    data class EmailChanged(val email: String) : RegisterEvent
    data class PasswordChanged(val password: String) : RegisterEvent
    data object RegisterClicked : RegisterEvent
    data object ErrorDismissed : RegisterEvent
    data object BackClicked : RegisterEvent
}

sealed interface RegisterEffect {
    data object NavigateToHome : RegisterEffect
    data object NavigateBack : RegisterEffect
}
