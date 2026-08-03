package com.eventickets.app.presentation.purchasesuccess

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.AnimatedIllustration
import com.eventickets.app.core.designsystem.component.PrimaryButton
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import org.koin.androidx.compose.koinViewModel

/**
 * Tela terminal da compra. Sem TopAppBar/botão de voltar de propósito: o back stack de
 * checkout (EventDetails + Payment) já foi removido pela navegação ao chegar aqui — não há
 * para onde "voltar" dentro do fluxo de compra.
 */
@Composable
fun PurchaseSuccessRoute(
    onOpenTickets: () -> Unit,
    viewModel: PurchaseSuccessViewModel = koinViewModel(),
) {
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PurchaseSuccessEffect.OpenTickets -> onOpenTickets()
            }
        }
    }

    PurchaseSuccessScreen(onEvent = viewModel::onEvent)
}

@Composable
fun PurchaseSuccessScreen(
    onEvent: (PurchaseSuccessEvent) -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(MaterialTheme.spacing.space24),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(200)),
            ) {
                AnimatedIllustration(
                    animationRes = R.raw.purchase_success,
                    size = 140.dp,
                    iterations = 1,
                )
            }
            Text(
                text = stringResource(R.string.purchase_success_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space24),
            )
            Text(
                text = stringResource(R.string.purchase_success_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space8),
            )
            PrimaryButton(
                text = stringResource(R.string.action_view_ticket),
                onClick = { onEvent(PurchaseSuccessEvent.ViewTicketsClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.space32),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PurchaseSuccessScreenPreview() {
    EventTicketsTheme {
        PurchaseSuccessScreen(onEvent = {})
    }
}
