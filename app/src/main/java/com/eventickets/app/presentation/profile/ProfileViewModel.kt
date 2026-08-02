package com.eventickets.app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventickets.app.core.result.Resource
import com.eventickets.app.core.ui.toUiText
import com.eventickets.app.core.util.EventFormatter
import com.eventickets.app.domain.model.User
import com.eventickets.app.domain.usecase.GetCurrentUserUseCase
import com.eventickets.app.domain.usecase.LogoutUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * ViewModel da tela de perfil. Nunca acessa Room diretamente — só conhece os casos de uso,
 * que por sua vez só conhecem [com.eventickets.app.domain.repository.AuthRepository]. Trocar
 * a implementação local por Firebase Authentication não exige nenhuma mudança aqui.
 */
class ProfileViewModel(
    private val getCurrentUser: GetCurrentUserUseCase,
    private val logout: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ProfileEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        loadUser()
    }

    fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.Retry -> loadUser()
            ProfileEvent.LogoutClicked -> _uiState.value = _uiState.value.copy(showLogoutDialog = true)
            ProfileEvent.LogoutDismissed -> _uiState.value = _uiState.value.copy(showLogoutDialog = false)
            ProfileEvent.LogoutConfirmed -> performLogout()
        }
    }

    private fun loadUser() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = getCurrentUser()) {
                is Resource.Success -> {
                    val user = result.data
                    if (user == null) {
                        emit(ProfileEffect.NavigateToLogin)
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = null).withUser(user)
                    }
                }
                is Resource.Failure -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.error.toUiText(),
                )
            }
        }
    }

    private fun performLogout() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(showLogoutDialog = false)
            logout()
            emit(ProfileEffect.NavigateToLogin)
        }
    }

    private fun ProfileUiState.withUser(user: User): ProfileUiState = copy(
        name = user.name,
        email = user.email,
        photoUrl = user.photoUrl,
        createdAtText = user.createdAt?.let { EventFormatter.fullDate(it) },
    )

    private fun emit(effect: ProfileEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}
