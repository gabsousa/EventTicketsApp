package com.eventickets.app.presentation.register

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.AppDialog
import com.eventickets.app.core.designsystem.component.AppTopBar
import com.eventickets.app.core.designsystem.component.PrimaryButton
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import org.koin.androidx.compose.koinViewModel

/**
 * Tela de cadastro. Local/mock (sem backend hoje) — cria a conta no Room e já efetua o login.
 * Preparada para a futura migração a Firebase Authentication como
 * [com.eventickets.app.presentation.login.LoginScreen]: só o
 * [RegisterViewModel]/[com.eventickets.app.domain.repository.AuthRepository] mudam.
 */
@Composable
fun RegisterRoute(
    onNavigateToHome: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RegisterViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                RegisterEffect.NavigateToHome -> onNavigateToHome()
                RegisterEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    RegisterScreen(
        state = state,
        onNameChanged = viewModel::onNameChanged,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onRegisterClicked = viewModel::onRegisterClicked,
        onBackClicked = viewModel::onBackClicked,
        onErrorDismissed = viewModel::onErrorDismissed,
    )
}

/** Stateless: recebe estado + callbacks individuais por ação. Toda decisão fica na ViewModel. */
@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onRegisterClicked: () -> Unit,
    onBackClicked: () -> Unit,
    onErrorDismissed: () -> Unit,
) {
    BackHandler(enabled = state.isLoading) {
        // Consome o back do sistema: não deixa interromper o cadastro em andamento.
    }

    if (state.errorMessage != null) {
        AppDialog(
            title = stringResource(R.string.register_error_title),
            message = state.errorMessage.asString(),
            confirmText = stringResource(R.string.action_ok),
            onConfirm = onErrorDismissed,
            onDismiss = onErrorDismissed,
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.register_title_topbar),
                onNavigateBack = onBackClicked,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(MaterialTheme.spacing.space24),
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChanged,
                label = { Text(stringResource(R.string.label_full_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                ),
            )

            OutlinedTextField(
                value = state.email,
                onValueChange = onEmailChanged,
                label = { Text(stringResource(R.string.label_email)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.space16),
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
                supportingText = { Text(stringResource(R.string.password_min_length_hint)) },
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
                text = stringResource(R.string.action_create_account),
                onClick = onRegisterClicked,
                enabled = state.canSubmit,
                loading = state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.space32),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    EventTicketsTheme {
        RegisterScreen(
            state = RegisterUiState(),
            onNameChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onRegisterClicked = {},
            onBackClicked = {},
            onErrorDismissed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenFilledPreview() {
    EventTicketsTheme {
        RegisterScreen(
            state = RegisterUiState(
                name = "Ana Beatriz Silva",
                email = "ana.silva@email.com",
                password = "123456",
            ),
            onNameChanged = {},
            onEmailChanged = {},
            onPasswordChanged = {},
            onRegisterClicked = {},
            onBackClicked = {},
            onErrorDismissed = {},
        )
    }
}
