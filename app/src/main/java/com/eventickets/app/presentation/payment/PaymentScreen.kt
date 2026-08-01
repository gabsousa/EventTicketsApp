package com.eventickets.app.presentation.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.core.designsystem.component.AppDialog
import com.eventickets.app.core.designsystem.component.AppTopBar
import com.eventickets.app.core.designsystem.component.PrimaryButton
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.domain.model.PaymentMethod
import org.koin.androidx.compose.koinViewModel

@Composable
fun PaymentRoute(
    onNavigateBack: () -> Unit,
    onOpenTickets: () -> Unit,
    viewModel: PaymentViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PaymentEffect.OpenTickets -> onOpenTickets()
                PaymentEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    PaymentScreen(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun PaymentScreen(
    state: PaymentUiState,
    onEvent: (PaymentEvent) -> Unit,
) {
    if (state.showSuccess) {
        AppDialog(
            title = "Pagamento aprovado",
            message = "Seus ingressos já estão disponíveis em Meus ingressos.",
            confirmText = "Ver ingressos",
            onConfirm = { onEvent(PaymentEvent.SuccessAcknowledged) },
            onDismiss = { onEvent(PaymentEvent.SuccessAcknowledged) },
        )
    }

    state.errorMessage?.let { message ->
        AppDialog(
            title = "Não foi possível concluir",
            message = message.asString(),
            confirmText = "Ok",
            onConfirm = { onEvent(PaymentEvent.ErrorDismissed) },
            onDismiss = { onEvent(PaymentEvent.ErrorDismissed) },
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "Pagamento", onNavigateBack = { onEvent(PaymentEvent.BackClicked) })
        },
        bottomBar = {
            PrimaryButton(
                text = "Pagar ${state.totalText}",
                onClick = { onEvent(PaymentEvent.PayClicked) },
                enabled = state.canPay,
                loading = state.isProcessing,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.md),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
        ) {
            Text(state.eventTitle, style = MaterialTheme.typography.titleLarge)

            OrderSummary(state = state)

            HorizontalDivider()

            Text("Dados do comprador", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.buyerEmail,
                onValueChange = { onEvent(PaymentEvent.EmailChanged(it)) },
                label = { Text("E-mail") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done,
                ),
            )

            Text("Forma de pagamento", style = MaterialTheme.typography.titleMedium)
            PaymentMethodSelector(
                selected = state.selectedMethod,
                onSelected = { onEvent(PaymentEvent.MethodSelected(it)) },
            )
        }
    }
}

@Composable
private fun OrderSummary(state: PaymentUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
        state.lines.forEach { line ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("${line.quantityText} ${line.name}", style = MaterialTheme.typography.bodyLarge)
                Text(line.subtotalText, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Total", style = MaterialTheme.typography.titleMedium)
            Text(state.totalText, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PaymentMethodSelector(
    selected: PaymentMethod,
    onSelected: (PaymentMethod) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.sm)) {
        FilterChip(
            selected = selected == PaymentMethod.CREDIT_CARD,
            onClick = { onSelected(PaymentMethod.CREDIT_CARD) },
            label = { Text("Cartão de crédito") },
        )
        FilterChip(
            selected = selected == PaymentMethod.PIX,
            onClick = { onSelected(PaymentMethod.PIX) },
            label = { Text("Pix") },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentScreenPreview() {
    EventTicketsTheme {
        PaymentScreen(
            state = PaymentUiState(
                eventTitle = "Festival de Verão",
                lines = listOf(
                    CartLineUi("1", "Pista", "2x", "R$ 240,00"),
                    CartLineUi("2", "VIP", "1x", "R$ 350,00"),
                ),
                totalText = "R$ 590,00",
                buyerEmail = "cliente@email.com",
            ),
            onEvent = {},
        )
    }
}
