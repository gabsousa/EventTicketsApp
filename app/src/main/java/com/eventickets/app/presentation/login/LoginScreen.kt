package com.eventickets.app.presentation.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieConstants
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.AnimatedIllustration
import com.eventickets.app.core.designsystem.component.AppDialog
import com.eventickets.app.core.designsystem.component.PrimaryButton
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import org.koin.androidx.compose.koinViewModel

/**
 * Tela de login. Hoje é um login local/mock (não existe backend) — valida e-mail/senha contra
 * contas criadas em [com.eventickets.app.presentation.register.RegisterScreen]. Estrutural e
 * visualmente já preparada para a futura migração a Firebase Authentication: só o
 * [LoginViewModel]/[com.eventickets.app.domain.repository.AuthRepository] por trás precisam
 * mudar, não esta tela.
 */
@Composable
fun LoginRoute(
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToHome -> onNavigateToHome()
                LoginEffect.NavigateToRegister -> onNavigateToRegister()
            }
        }
    }

    LoginScreen(
        state = state,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLoginClicked = viewModel::onLoginClicked,
        onRegisterClicked = viewModel::onRegisterClicked,
        onErrorDismissed = viewModel::onErrorDismissed,
    )
}

/** Stateless: recebe estado + callbacks individuais por ação. Toda decisão fica na ViewModel. */
@Composable
fun LoginScreen(
    state: LoginUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLoginClicked: () -> Unit,
    onRegisterClicked: () -> Unit,
    onErrorDismissed: () -> Unit,
) {
    BackHandler(enabled = state.isLoading) {
        // Consome o back do sistema: não deixa sair do app com um login em andamento
        // (Login está no fundo da pilha — back aqui normalmente encerraria o app).
    }

    if (state.errorMessage != null) {
        AppDialog(
            title = stringResource(R.string.login_error_title),
            message = state.errorMessage.asString(),
            confirmText = stringResource(R.string.action_ok),
            onConfirm = onErrorDismissed,
            onDismiss = onErrorDismissed,
        )
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(MaterialTheme.spacing.space24),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AnimatedIllustration(
                animationRes = R.raw.login,
                size = 96.dp,
                iterations = LottieConstants.IterateForever,
                speed = 0.6f,
            )
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space16),
            )
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space8),
            )

            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChanged,
                label = { Text(stringResource(R.string.label_email)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.space32),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )

            OutlinedTextField(
                value = state.password,
                onValueChange = onPasswordChanged,
                label = { Text(stringResource(R.string.label_password)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.space16),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            )

            PrimaryButton(
                text = stringResource(R.string.action_login),
                onClick = onLoginClicked,
                enabled = state.canSubmit,
                loading = state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.space24),
            )

            TextButton(
                onClick = onRegisterClicked,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space8),
            ) {
                Text(stringResource(R.string.action_go_to_register))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    EventTicketsTheme {
        LoginScreen(
            state = LoginUiState(),
            onEmailChanged = {},
            onPasswordChanged = {},
            onLoginClicked = {},
            onRegisterClicked = {},
            onErrorDismissed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenLoadingPreview() {
    EventTicketsTheme {
        LoginScreen(
            state = LoginUiState(email = "ana@email.com", password = "123456", isLoading = true),
            onEmailChanged = {},
            onPasswordChanged = {},
            onLoginClicked = {},
            onRegisterClicked = {},
            onErrorDismissed = {},
        )
    }
}
