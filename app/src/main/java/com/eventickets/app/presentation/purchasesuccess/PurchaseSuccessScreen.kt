package com.eventickets.app.presentation.purchasesuccess

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(MaterialTheme.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(96.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Compra confirmada!",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = MaterialTheme.spacing.lg),
            )
            Text(
                text = "Seus ingressos já estão disponíveis em Meus ingressos.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = MaterialTheme.spacing.sm),
            )
            PrimaryButton(
                text = "Ver meus ingressos",
                onClick = { onEvent(PurchaseSuccessEvent.ViewTicketsClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.xl),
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
