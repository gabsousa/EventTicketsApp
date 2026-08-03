package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieConstants
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.accessibleStatus

/**
 * Visão de erro reutilizável com ação opcional de "tentar novamente" — um card branco
 * amigável, nunca uma tela vermelha alarmante. Recebe a mensagem já resolvida (String) —
 * não conhece `AppError` nem recursos.
 */
@Composable
fun ErrorView(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    retryLabel: String = stringResource(R.string.action_retry),
    animationRes: Int = R.raw.error,
    retryLoading: Boolean = false,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.space24)
            .accessibleStatus(stringResource(R.string.content_desc_error_prefix, message)),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.space24),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedIllustration(
                    animationRes = animationRes,
                    size = 200.dp,
                    iterations = LottieConstants.IterateForever,
                    modifier = Modifier.padding(bottom = MaterialTheme.spacing.space4),
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (onRetry != null) {
                    PrimaryButton(
                        text = retryLabel,
                        onClick = onRetry,
                        loading = retryLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = MaterialTheme.spacing.space24),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorViewPreview() {
    EventTicketsTheme {
        ErrorView(message = "Não foi possível carregar os eventos.", onRetry = {})
    }
}
