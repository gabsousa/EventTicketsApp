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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.AppDialog
import com.eventickets.app.core.designsystem.component.AppTopBar
import com.eventickets.app.core.designsystem.component.BuyerInfoCard
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.LoadingOverlay
import com.eventickets.app.core.designsystem.component.PrimaryButton
import com.eventickets.app.core.designsystem.component.SectionTitle
import com.eventickets.app.core.designsystem.component.SkeletonCard
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.UiText
import com.eventickets.app.core.ui.toErrorAnimationRes
import com.eventickets.app.domain.model.PaymentMethod
import org.koin.androidx.compose.koinViewModel

@Composable
fun PaymentRoute(
    onNavigateBack: () -> Unit,
    onOpenPurchaseSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: PaymentViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                PaymentEffect.OpenPurchaseSuccess -> onOpenPurchaseSuccess()
                PaymentEffect.NavigateBack -> onNavigateBack()
                PaymentEffect.NavigateToLogin -> onNavigateToLogin()
            }
        }
    }

    PaymentScreen(
        state = state,
        onMethodSelected = viewModel::onMethodSelected,
        onInstallmentsSelected = viewModel::onInstallmentsSelected,
        onPayClicked = viewModel::onPayClicked,
        onBackClicked = viewModel::onBackClicked,
        onErrorDismissed = viewModel::onErrorDismissed,
        onRetryLoadBuyer = viewModel::onRetryLoadBuyer,
        onReauthenticateClicked = viewModel::onReauthenticateClicked,
    )
}

/**
 * Stateless: recebe estado + callbacks individuais por ação.
 *
 * Enquanto [PaymentUiState.isProcessing] é verdadeiro: o botão de pagar fica desabilitado,
 * o back do sistema é ignorado ([BackHandler]) e um [LoadingOverlay] cobre a tela inteira —
 * nenhum elemento (topo, campos, botão) pode ser tocado até o resultado chegar.
 *
 * O comprador nunca é digitado: vem do usuário autenticado ([BuyerStatus]), exibido em um
 * [BuyerInfoCard] somente leitura. Enquanto carrega, mostra skeleton; se falhar, um
 * [ErrorView] com "Tentar novamente" — exceto quando a falha é sessão expirada/revogada
 * ([BuyerStatus.SessionExpired]), caso em que o botão vira "Logue novamente" e leva direto ao
 * Login (recarregar não adianta, a causa não é transiente). Sem usuário autenticado (sessão
 * simplesmente ausente), a navegação para o Login acontece automaticamente, sem passar por
 * nenhum desses estados de erro (ver [PaymentViewModel.loadBuyer]).
 */
@Composable
fun PaymentScreen(
    state: PaymentUiState,
    onMethodSelected: (PaymentMethod) -> Unit,
    onInstallmentsSelected: (Int) -> Unit,
    onPayClicked: () -> Unit,
    onBackClicked: () -> Unit,
    onErrorDismissed: () -> Unit,
    onRetryLoadBuyer: () -> Unit,
    onReauthenticateClicked: () -> Unit,
) {
    BackHandler(enabled = state.isProcessing) {
        // Consome o back do sistema: nenhuma interação é permitida durante o processamento.
    }

    val failure = state.status as? PaymentStatus.Failure
    if (failure != null) {
        AppDialog(
            title = stringResource(R.string.payment_error_title),
            message = failure.message.asString(),
            confirmText = stringResource(R.string.action_ok),
            onConfirm = onErrorDismissed,
            onDismiss = onErrorDismissed,
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                AppTopBar(
                    title = stringResource(R.string.payment_title_topbar),
                    onNavigateBack = onBackClicked)
            },
            bottomBar = {
                PrimaryButton(
                    text = stringResource(R.string.action_pay_cielo),
                    onClick = onPayClicked,
                    enabled = state.canPay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MaterialTheme.spacing.space16),
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(MaterialTheme.spacing.space16),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space16),
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(MaterialTheme.spacing.space16),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space16),
                    ) {
                        SectionTitle(text = state.eventTitle)
                        OrderSummary(state = state)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space8)) {
                    SectionTitle(text = stringResource(R.string.section_buyer), style = MaterialTheme.typography.titleMedium)
                    BuyerSection(
                        buyer = state.buyer,
                        onRetry = onRetryLoadBuyer,
                        onReauthenticate = onReauthenticateClicked,
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(MaterialTheme.spacing.space16),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space16),
                    ) {
                        SectionTitle(
                            text = stringResource(R.string.section_payment_method),
                            style = MaterialTheme.typography.titleMedium
                        )
                        PaymentMethodSelector(
                            selected = state.selectedMethod,
                            onSelected = onMethodSelected,
                        )
                        if (state.selectedMethod == PaymentMethod.CREDIT_CARD) {
                            InstallmentsDropdown(
                                selected = state.installments,
                                onSelected = onInstallmentsSelected,
                            )
                        }
                    }
                }
            }
        }

        if (state.isProcessing) {
            LoadingOverlay(message = stringResource(R.string.processing_payment_message))
        }
    }
}

@Composable
private fun BuyerSection(
    buyer: BuyerStatus,
    onRetry: () -> Unit,
    onReauthenticate: () -> Unit,
) {
    when (buyer) {
        BuyerStatus.Loading -> SkeletonCard(showImage = false, lineCount = 2)
        is BuyerStatus.Loaded -> BuyerInfoCard(
            name = buyer.name,
            email = buyer.email,
            photoUrl = buyer.photoUrl,
        )

        is BuyerStatus.Error -> ErrorView(
            message = buyer.message.asString(),
            onRetry = onRetry,
            animationRes = buyer.message.toErrorAnimationRes(),
            retryLoading = buyer.isRetrying,
        )

        is BuyerStatus.SessionExpired -> ErrorView(
            message = buyer.message.asString(),
            onRetry = onReauthenticate,
            retryLabel = stringResource(R.string.action_retry_login),
            animationRes = buyer.message.toErrorAnimationRes(),
        )
    }
}

@Composable
private fun OrderSummary(state: PaymentUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space8)) {
        state.lines.forEach { line ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(line.name, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = stringResource(R.string.order_line_summary, line.quantityText, line.unitPriceText),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(line.subtotalText, style = MaterialTheme.typography.bodyLarge)
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.label_total), style = MaterialTheme.typography.titleMedium)
            Text(
                text = state.totalText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun PaymentMethodSelector(
    selected: PaymentMethod,
    onSelected: (PaymentMethod) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.SpaceBetween) {
        FilterChip(
            selected = selected == PaymentMethod.CREDIT_CARD,
            onClick = { onSelected(PaymentMethod.CREDIT_CARD) },
            label = { Text(stringResource(R.string.payment_method_credit_card)) },
            shape = MaterialTheme.shapes.medium,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                selectedLabelColor = MaterialTheme.colorScheme.primary,
            ),
        )
        FilterChip(
            selected = selected == PaymentMethod.DEBIT_CARD,
            onClick = { onSelected(PaymentMethod.DEBIT_CARD) },
            label = { Text(stringResource(R.string.payment_method_debit_card)) },
            shape = MaterialTheme.shapes.medium,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                selectedLabelColor = MaterialTheme.colorScheme.primary,
            ),
        )
        FilterChip(
            selected = selected == PaymentMethod.PIX,
            onClick = { onSelected(PaymentMethod.PIX) },
            label = { Text(stringResource(R.string.payment_method_pix)) },
            shape = MaterialTheme.shapes.medium,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                selectedLabelColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}

@Composable
private fun installmentsOptions() = listOf(
    stringResource(R.string.installments_single) to 1,
    "2x" to 2,
    "3x" to 3,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstallmentsDropdown(
    selected: Int,
    onSelected: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val installmentsOptions = installmentsOptions()
    // Índice local (não só o valor) porque "À vista" e "1x" mapeiam para o mesmo installments=1
    // — o texto exibido precisa lembrar qual dos dois foi clicado, não só o valor numérico.
    var selectedIndex by remember(selected) {
        mutableStateOf(installmentsOptions.indexOfFirst { it.second == selected }.coerceAtLeast(0))
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = installmentsOptions[selectedIndex].first,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.label_installments)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            installmentsOptions.forEachIndexed { index, (label, value) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        selectedIndex = index
                        expanded = false
                        onSelected(value)
                    },
                )
            }
        }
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
                buyer = BuyerStatus.Loaded(
                    userId = "u1",
                    name = "Ana Beatriz Silva",
                    email = "ana.silva@email.com",
                    photoUrl = null,
                ),
            ),
            onMethodSelected = {},
            onInstallmentsSelected = {},
            onPayClicked = {},
            onBackClicked = {},
            onErrorDismissed = {},
            onRetryLoadBuyer = {},
            onReauthenticateClicked = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentScreenBuyerLoadingPreview() {
    EventTicketsTheme {
        PaymentScreen(
            state = PaymentUiState(
                eventTitle = "Festival de Verão",
                lines = listOf(CartLineUi("1", "Pista", "2x", "R$ 120,00", "R$ 240,00")),
                totalText = "R$ 240,00",
                buyer = BuyerStatus.Loading,
            ),
            onMethodSelected = {},
            onInstallmentsSelected = {},
            onPayClicked = {},
            onBackClicked = {},
            onErrorDismissed = {},
            onRetryLoadBuyer = {},
            onReauthenticateClicked = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentScreenBuyerErrorPreview() {
    EventTicketsTheme {
        PaymentScreen(
            state = PaymentUiState(
                eventTitle = "Festival de Verão",
                lines = listOf(CartLineUi("1", "Pista", "2x", "R$ 120,00", "R$ 240,00")),
                totalText = "R$ 240,00",
                buyer = BuyerStatus.Error(UiText.Dynamic("Não foi possível carregar seus dados.")),
            ),
            onMethodSelected = {},
            onInstallmentsSelected = {},
            onPayClicked = {},
            onBackClicked = {},
            onErrorDismissed = {},
            onRetryLoadBuyer = {},
            onReauthenticateClicked = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentScreenBuyerSessionExpiredPreview() {
    EventTicketsTheme {
        PaymentScreen(
            state = PaymentUiState(
                eventTitle = "Festival de Verão",
                lines = listOf(CartLineUi("1", "Pista", "2x", "R$ 120,00", "R$ 240,00")),
                totalText = "R$ 240,00",
                buyer = BuyerStatus.SessionExpired(UiText.Dynamic("Sua sessão expirou. Faça login novamente.")),
            ),
            onMethodSelected = {},
            onInstallmentsSelected = {},
            onPayClicked = {},
            onBackClicked = {},
            onErrorDismissed = {},
            onRetryLoadBuyer = {},
            onReauthenticateClicked = {},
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
                buyer = BuyerStatus.Loaded(
                    userId = "u1",
                    name = "Ana Beatriz Silva",
                    email = "ana.silva@email.com",
                    photoUrl = null,
                ),
                status = PaymentStatus.Loading,
            ),
            onMethodSelected = {},
            onInstallmentsSelected = {},
            onPayClicked = {},
            onBackClicked = {},
            onErrorDismissed = {},
            onRetryLoadBuyer = {},
            onReauthenticateClicked = {},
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
                buyer = BuyerStatus.Loaded(
                    userId = "u1",
                    name = "Ana Beatriz Silva",
                    email = "ana.silva@email.com",
                    photoUrl = null,
                ),
                status = PaymentStatus.Failure(
                    UiText.Dynamic("Pagamento recusado. Tente outro método."),
                ),
            ),
            onMethodSelected = {},
            onInstallmentsSelected = {},
            onPayClicked = {},
            onBackClicked = {},
            onErrorDismissed = {},
            onRetryLoadBuyer = {},
            onReauthenticateClicked = {},
        )
    }
}
