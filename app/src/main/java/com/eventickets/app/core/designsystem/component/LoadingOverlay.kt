package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieConstants
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.accessibleStatus

/**
 * Overlay de carregamento que cobre toda a tela e BLOQUEIA qualquer interação com o que
 * está por baixo (o `clickable` sem indicação visual consome o toque em vez de deixá-lo
 * passar). Use para operações críticas que não podem sofrer cliques duplicados ou navegação
 * durante o processamento — nunca um [CircularProgressIndicator] solto na tela.
 */
@Composable
fun LoadingOverlay(
    modifier: Modifier = Modifier,
    message: String? = null,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .accessibleStatus(message ?: stringResource(R.string.state_loading)),
        contentAlignment = Alignment.Center,
    ) {
        // Camada só para bloquear o toque abaixo — sem semântica própria, para não virar um
        // elemento "tocável" fantasma para o TalkBack (ela mesma não executa nenhuma ação).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {}, // consome o toque: nada abaixo recebe o clique
                )
                .clearAndSetSemantics {},
        )
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(MaterialTheme.spacing.space24),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedIllustration(
                    animationRes = R.raw.loading,
                    size = 72.dp,
                    iterations = LottieConstants.IterateForever,
                )
                if (message != null) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.space16),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingOverlayPreview() {
    EventTicketsTheme {
        LoadingOverlay(message = "Processando pagamento…")
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingOverlayNoMessagePreview() {
    EventTicketsTheme {
        LoadingOverlay()
    }
}
