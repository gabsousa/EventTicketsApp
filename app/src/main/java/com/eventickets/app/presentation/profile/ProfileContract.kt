package com.eventickets.app.presentation.profile

import androidx.compose.runtime.Immutable
import com.eventickets.app.core.ui.UiText

@Immutable
data class ProfileUiState(
    val isLoading: Boolean = true,
    val name: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val createdAtText: String? = null,
    val showLogoutDialog: Boolean = false,
    val errorMessage: UiText? = null,
)

sealed interface ProfileEvent {
    data object Retry : ProfileEvent
    data object LogoutClicked : ProfileEvent
    data object LogoutConfirmed : ProfileEvent
    data object LogoutDismissed : ProfileEvent
}

sealed interface ProfileEffect {
    /** Disparado tanto quando não há sessão ativa quanto após um logout confirmado. */
    data object NavigateToLogin : ProfileEffect
}
