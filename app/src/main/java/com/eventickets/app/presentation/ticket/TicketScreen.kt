package com.eventickets.app.presentation.ticket

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.AppDialog
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.EventListSkeleton
import com.eventickets.app.core.designsystem.component.FilterHeader
import com.eventickets.app.core.designsystem.component.TicketCard
import com.eventickets.app.core.designsystem.component.TicketDialog
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.rememberSticky
import com.eventickets.app.core.ui.toErrorAnimationRes
import org.koin.androidx.compose.koinViewModel

@Composable
fun TicketRoute(
    onOpenCityPicker: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: TicketViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TicketEffect.OpenCityPicker -> onOpenCityPicker()
                is TicketEffect.ShowCancelError -> snackbarHostState.showSnackbar(effect.message.asString(context))
                TicketEffect.NavigateToLogin -> onNavigateToLogin()
            }
        }
    }

    TicketScreen(
        state = state,
        onRetry = viewModel::onRetry,
        onCityClicked = viewModel::onCityClicked,
        onTabSelected = viewModel::onTabSelected,
        onCancelClicked = viewModel::onCancelClicked,
        onCancelDismissed = viewModel::onCancelDismissed,
        onCancelConfirmed = viewModel::onCancelConfirmed,
        snackbarHostState = snackbarHostState,
    )
}

/**
 * Stateless: recebe estado + callbacks individuais por ação. Sem TopAppBar — reutiliza o
 * mesmo [FilterHeader] de Home/Search, centralizado, seguido do Segmented Button
 * Comprados/Cancelados.
 */
@Composable
fun TicketScreen(
    state: TicketUiState,
    onRetry: () -> Unit,
    onCityClicked: () -> Unit,
    onTabSelected: (TicketTab) -> Unit,
    onCancelClicked: (String) -> Unit,
    onCancelDismissed: () -> Unit,
    onCancelConfirmed: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    // Estado puramente de apresentação (qual ingresso está com o Dialog aberto) — não pertence
    // à ViewModel: não sobrevive a mudanças de configuração de propósito, e fechar o Dialog
    // nunca navega, então o scroll da lista abaixo nunca é afetado.
    var selectedTicket by remember { mutableStateOf<TicketUi?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding()),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = MaterialTheme.spacing.space12),
                contentAlignment = Alignment.TopCenter,
            ) {
                TicketTabRow(
                    selectedTab = state.selectedTab,
                    onTabSelected = onTabSelected,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.space16),
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                Crossfade(targetState = state.contentKind to state.selectedTab, label = "ticket-content") { (kind, tab) ->
                    when (kind) {
                        TicketContentKind.LOADING -> EventListSkeleton()
                        TicketContentKind.ERROR -> {
                            // Segura a última mensagem/ícone não nulos durante o fade-out do
                            // Crossfade — ver comentário equivalente em HomeScreen.
                            val errorMessage = rememberSticky(state.errorMessage)
                            ErrorView(
                                message = errorMessage?.asString().orEmpty(),
                                modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
                                onRetry = onRetry,
                                animationRes = errorMessage.toErrorAnimationRes(),
                                retryLoading = state.isLoading,
                            )
                        }
                        TicketContentKind.EMPTY -> EmptyState(
                            title = tab.emptyTitle,
                            subtitle = tab.emptySubtitle,
                            modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
                        )
                        TicketContentKind.CONTENT -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = MaterialTheme.spacing.space16,
                                end = MaterialTheme.spacing.space16,
                                top = MaterialTheme.spacing.space8,
                                bottom = padding.calculateBottomPadding() + MaterialTheme.spacing.space16,
                            ),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space16),
                        ) {
                            items(state.visibleTickets, key = { it.id }) { ticket ->
                                TicketCard(
                                    eventTitle = ticket.eventTitle,
                                    ticketTypeName = ticket.ticketTypeName,
                                    dateText = ticket.dateText,
                                    cityText = ticket.cityText,
                                    venueText = ticket.venueText,
                                    qrCodeContent = ticket.qrCodeContent,
                                    isCancelled = ticket.isCancelled,
                                    onViewTicketClick = { selectedTicket = ticket },
                                    onCancelClick = if (tab == TicketTab.PURCHASED) {
                                        { onCancelClicked(ticket.id) }
                                    } else {
                                        null
                                    },
                                    isCancelling = ticket.id == state.cancellingTicketId,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedTicket?.let { ticket ->
        TicketDialog(
            eventTitle = ticket.eventTitle,
            cityText = ticket.cityText,
            venueText = ticket.venueText,
            dateTimeText = ticket.dateText,
            quantityText = ticket.ticketTypeName,
            qrCodeContent = ticket.qrCodeContent,
            isCancelled = ticket.isCancelled,
            onDismiss = { selectedTicket = null },
        )
    }

    if (state.ticketPendingCancelId != null) {
        AppDialog(
            title = stringResource(R.string.ticket_dialog_cancel_title),
            message = stringResource(R.string.ticket_dialog_cancel_message),
            confirmText = stringResource(R.string.action_cancel_ticket),
            dismissText = stringResource(R.string.action_back),
            onConfirm = onCancelConfirmed,
            onDismiss = onCancelDismissed,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TicketTabRow(
    selectedTab: TicketTab,
    onTabSelected: (TicketTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        TicketTab.entries.forEachIndexed { index, tab ->
            SegmentedButton(
                selected = tab == selectedTab,
                onClick = { onTabSelected(tab) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = TicketTab.entries.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    activeContentColor = MaterialTheme.colorScheme.primary,
                ),
                label = { Text(stringResource(tab.labelRes)) },
            )
        }
    }
}

/** Só para o [Crossfade] entre estados — puramente de apresentação, não existe na ViewModel. */
private enum class TicketContentKind { LOADING, ERROR, EMPTY, CONTENT }

private val TicketUiState.contentKind: TicketContentKind
    get() = when {
        errorMessage != null -> TicketContentKind.ERROR
        isLoading -> TicketContentKind.LOADING
        isEmpty -> TicketContentKind.EMPTY
        else -> TicketContentKind.CONTENT
    }

private val TicketTab.emptyTitle: String
    @Composable get() = when (this) {
        TicketTab.PURCHASED -> stringResource(R.string.ticket_empty_purchased_title)
        TicketTab.CANCELLED -> stringResource(R.string.ticket_empty_cancelled_title)
    }

private val TicketTab.emptySubtitle: String
    @Composable get() = when (this) {
        TicketTab.PURCHASED -> stringResource(R.string.ticket_empty_purchased_subtitle)
        TicketTab.CANCELLED -> stringResource(R.string.ticket_empty_cancelled_subtitle)
    }

@Preview(showBackground = true)
@Composable
private fun TicketScreenPurchasedPreview() {
    EventTicketsTheme {
        TicketScreen(
            state = TicketUiState(
                purchasedTickets = listOf(sampleTicket),
                cancelledTickets = listOf(sampleTicket.copy(id = "2", isCancelled = true)),
            ),
            onRetry = {},
            onCityClicked = {},
            onTabSelected = {},
            onCancelClicked = {},
            onCancelDismissed = {},
            onCancelConfirmed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketScreenCancelledPreview() {
    EventTicketsTheme {
        TicketScreen(
            state = TicketUiState(
                selectedTab = TicketTab.CANCELLED,
                purchasedTickets = listOf(sampleTicket),
                cancelledTickets = listOf(sampleTicket.copy(id = "2", isCancelled = true)),
            ),
            onRetry = {},
            onCityClicked = {},
            onTabSelected = {},
            onCancelClicked = {},
            onCancelDismissed = {},
            onCancelConfirmed = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketScreenEmptyPreview() {
    EventTicketsTheme {
        TicketScreen(
            state = TicketUiState(),
            onRetry = {},
            onCityClicked = {},
            onTabSelected = {},
            onCancelClicked = {},
            onCancelDismissed = {},
            onCancelConfirmed = {},
        )
    }
}

private val sampleTicket = TicketUi(
    id = "1",
    eventId = "evt-001",
    eventTitle = "Festival de Verão",
    dateText = "sábado, 12 de agosto de 2025 · 21:00",
    venueText = "Allianz Parque",
    cityText = "São Paulo, SP",
    ticketTypeName = "Pista",
    qrCodeContent = "TCKT:abc123:xyz",
    isCancelled = false,
)
