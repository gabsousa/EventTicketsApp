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

/** Efeito único (navegação), emitido pela ViewModel e consumido uma única vez pela tela. */
sealed interface RegisterEffect {
    data object NavigateToHome : RegisterEffect
    data object NavigateBack : RegisterEffect
}
