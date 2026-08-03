package com.eventickets.app.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.AppDialog
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.LogoutButton
import com.eventickets.app.core.designsystem.component.ProfileHeader
import com.eventickets.app.core.designsystem.component.ProfileInfoCard
import com.eventickets.app.core.designsystem.component.ProfileSkeleton
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.UiText
import com.eventickets.app.core.ui.toErrorAnimationRes
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfileRoute(
    onNavigateToLogin: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProfileEffect.NavigateToLogin -> onNavigateToLogin()
            }
        }
    }

    ProfileScreen(
        state = state,
        onRetry = viewModel::onRetry,
        onLogoutClicked = viewModel::onLogoutClicked,
        onLogoutConfirmed = viewModel::onLogoutConfirmed,
        onLogoutDismissed = viewModel::onLogoutDismissed,
    )
}

/**
 * Stateless: recebe estado + callbacks individuais por ação. Sem TopAppBar, seguindo o mesmo
 * estilo minimalista de [com.eventickets.app.presentation.purchasesuccess.PurchaseSuccessScreen].
 */
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onRetry: () -> Unit,
    onLogoutClicked: () -> Unit,
    onLogoutConfirmed: () -> Unit,
    onLogoutDismissed: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                state.errorMessage != null -> ErrorView(
                    message = state.errorMessage.asString(),
                    onRetry = onRetry,
                    retryLabel = if (state.sessionExpired) {
                        stringResource(R.string.action_retry_login)
                    } else {
                        stringResource(R.string.action_retry)
                    },
                    animationRes = state.errorMessage.toErrorAnimationRes(),
                    retryLoading = state.isLoading,
                )
                state.isLoading -> ProfileSkeleton()
                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MaterialTheme.spacing.space24),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        ProfileHeader(
                            name = state.name,
                            email = state.email,
                            photoUrl = state.photoUrl,
                            modifier = Modifier.padding(top = MaterialTheme.spacing.space16),
                        )
                        ProfileInfoCard(
                            name = state.name,
                            email = state.email,
                            createdAtText = state.createdAtText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = MaterialTheme.spacing.space32),
                        )
                    }

                    LogoutButton(
                        onClick = onLogoutClicked,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (state.showLogoutDialog) {
                AppDialog(
                    title = stringResource(R.string.logout_dialog_title),
                    message = stringResource(R.string.logout_dialog_message),
                    confirmText = stringResource(R.string.action_logout_confirm),
                    dismissText = stringResource(R.string.action_cancel),
                    onConfirm = onLogoutConfirmed,
                    onDismiss = onLogoutDismissed,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenContentPreview() {
    EventTicketsTheme {
        ProfileScreen(
            state = ProfileUiState(
                isLoading = false,
                name = "Ana Beatriz Silva",
                email = "ana.silva@email.com",
                createdAtText = "10 de março de 2024",
            ),
            onRetry = {},
            onLogoutClicked = {},
            onLogoutConfirmed = {},
            onLogoutDismissed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenLoadingPreview() {
    EventTicketsTheme {
        ProfileScreen(
            state = ProfileUiState(isLoading = true),
            onRetry = {},
            onLogoutClicked = {},
            onLogoutConfirmed = {},
            onLogoutDismissed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenErrorPreview() {
    EventTicketsTheme {
        ProfileScreen(
            state = ProfileUiState(
                isLoading = false,
                errorMessage = UiText.Dynamic("Não foi possível carregar seu perfil."),
            ),
            onRetry = {},
            onLogoutClicked = {},
            onLogoutConfirmed = {},
            onLogoutDismissed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenSessionExpiredPreview() {
    EventTicketsTheme {
        ProfileScreen(
            state = ProfileUiState(
                isLoading = false,
                errorMessage = UiText.Dynamic("Sua sessão expirou. Faça login novamente."),
                sessionExpired = true,
            ),
            onRetry = {},
            onLogoutClicked = {},
            onLogoutConfirmed = {},
            onLogoutDismissed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenLogoutDialogPreview() {
    EventTicketsTheme {
        ProfileScreen(
            state = ProfileUiState(
                isLoading = false,
                name = "Ana Beatriz Silva",
                email = "ana.silva@email.com",
                showLogoutDialog = true,
            ),
            onRetry = {},
            onLogoutClicked = {},
            onLogoutConfirmed = {},
            onLogoutDismissed = {},
        )
    }
}
