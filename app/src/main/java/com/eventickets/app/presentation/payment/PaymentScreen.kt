package com.eventickets.app.presentation.payment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.core.designsystem.component.AppDialog
import com.eventickets.app.core.designsystem.component.AppTopBar
import com.eventickets.app.core.designsystem.component.LoadingOverlay
import com.eventickets.app.core.designsystem.component.PrimaryButton
import com.eventickets.app.core.designsystem.component.SectionTitle
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.UiText
import com.eventickets.app.domain.model.PaymentMethod
import org.koin.androidx.compose.koinViewModel

@Composable
fun PaymentRoute(
    onNavigateBack: () -> Unit,
    onOpenPurchaseSuccess: () -> Unit,
    viewModel: PaymentViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PaymentEffect.OpenPurchaseSuccess -> onOpenPurchaseSuccess()
                PaymentEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    PaymentScreen(state = state, onEvent = viewModel::onEvent)
}

/**
 * Stateless: recebe estado + um único callback de eventos.
 *
 * Enquanto [PaymentUiState.isProcessing] é verdadeiro: o botão de pagar fica desabilitado,
 * o back do sistema é ignorado ([BackHandler]) e um [LoadingOverlay] cobre a tela inteira —
 * nenhum elemento (topo, campos, botão) pode ser tocado até o resultado chegar.
 */
@Composable
fun PaymentScreen(
    state: PaymentUiState,
    onEvent: (PaymentEvent) -> Unit,
) {
    BackHandler(enabled = state.isProcessing) {
        // Consome o back do sistema: nenhuma interação é permitida durante o processamento.
    }

    val failure = state.status as? PaymentStatus.Failure
    if (failure != null) {
        AppDialog(
            title = "Não foi possível concluir",
            message = failure.message.asString(),
            confirmText = "Ok",
            onConfirm = { onEvent(PaymentEvent.ErrorDismissed) },
            onDismiss = { onEvent(PaymentEvent.ErrorDismissed) },
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                AppTopBar(title = "Pagamento", onNavigateBack = { onEvent(PaymentEvent.BackClicked) })
            },
            bottomBar = {
                PrimaryButton(
                    text = "Pagar com Cielo",
                    onClick = { onEvent(PaymentEvent.PayClicked) },
                    enabled = state.canPay,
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
                SectionTitle(text = state.eventTitle)

                OrderSummary(state = state)

                HorizontalDivider()

                SectionTitle(text = "Dados do comprador", style = MaterialTheme.typography.titleMedium)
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

                SectionTitle(text = "Forma de pagamento", style = MaterialTheme.typography.titleMedium)
                PaymentMethodSelector(
                    selected = state.selectedMethod,
                    onSelected = { onEvent(PaymentEvent.MethodSelected(it)) },
                )
            }
        }

        if (state.isProcessing) {
            LoadingOverlay(message = "Processando pagamento…")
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
                Column {
                    Text(line.name, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "${line.quantityText} · ${line.unitPriceText} cada",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
                    CartLineUi("1", "Pista", "2x", "R$ 120,00", "R$ 240,00"),
                    CartLineUi("2", "VIP", "1x", "R$ 350,00", "R$ 350,00"),
                ),
                totalText = "R$ 590,00",
                buyerEmail = "cliente@email.com",
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentScreenProcessingPreview() {
    EventTicketsTheme {
        PaymentScreen(
            state = PaymentUiState(
                eventTitle = "Festival de Verão",
                lines = listOf(CartLineUi("1", "Pista", "2x", "R$ 120,00", "R$ 240,00")),
                totalText = "R$ 240,00",
                buyerEmail = "cliente@email.com",
                status = PaymentStatus.Loading,
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentScreenErrorPreview() {
    EventTicketsTheme {
        PaymentScreen(
            state = PaymentUiState(
                eventTitle = "Festival de Verão",
                lines = listOf(CartLineUi("1", "Pista", "2x", "R$ 120,00", "R$ 240,00")),
                totalText = "R$ 240,00",
                buyerEmail = "cliente@email.com",
                status = PaymentStatus.Failure(
                    UiText.Dynamic("Pagamento recusado. Tente outro método."),
                ),
            ),
            onEvent = {},
        )
    }
}
