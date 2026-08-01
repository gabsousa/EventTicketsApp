package com.eventickets.app.presentation.ticket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.EventListSkeleton
import com.eventickets.app.core.designsystem.component.FilterHeader
import com.eventickets.app.core.designsystem.component.TicketCard
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun TicketRoute(
    onOpenCityPicker: () -> Unit,
    viewModel: TicketViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TicketEffect.OpenCityPicker -> onOpenCityPicker()
            }
        }
    }

    TicketScreen(state = state, onEvent = viewModel::onEvent)
}

/**
 * Stateless: recebe estado + um único callback de eventos. Sem TopAppBar — reutiliza o
 * mesmo [FilterHeader] de Home/Search, seguido do [TabRow] Ativos/Encerrados.
 */
@Composable
fun TicketScreen(
    state: TicketUiState,
    onEvent: (TicketEvent) -> Unit,
) {
    Scaffold(
        topBar = {
            Column {
                FilterHeader(
                    cityName = state.cityLabel,
                    onClick = { onEvent(TicketEvent.CityClicked) },
                )
                TicketTabRow(
                    selectedTab = state.selectedTab,
                    onTabSelected = { onEvent(TicketEvent.TabSelected(it)) },
                )
            }
        },
    ) { padding ->
        when {
            state.isLoading -> EventListSkeleton(Modifier.padding(padding))
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage.asString(),
                modifier = Modifier.padding(padding),
                onRetry = { onEvent(TicketEvent.Retry) },
            )
            state.isEmpty -> EmptyState(
                title = state.selectedTab.emptyTitle,
                subtitle = state.selectedTab.emptySubtitle,
                icon = Icons.Default.ConfirmationNumber,
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(MaterialTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
            ) {
                items(state.visibleTickets, key = { it.id }) { ticket ->
                    TicketCard(
                        eventTitle = ticket.eventTitle,
                        ticketTypeName = ticket.ticketTypeName,
                        dateText = ticket.dateText,
                        cityText = ticket.cityText,
                        venueText = ticket.venueText,
                        qrCodeContent = ticket.qrCodeContent,
                        isEnded = state.selectedTab == TicketTab.ENDED,
                    )
                }
            }
        }
    }
}

@Composable
private fun TicketTabRow(
    selectedTab: TicketTab,
    onTabSelected: (TicketTab) -> Unit,
) {
    TabRow(selectedTabIndex = selectedTab.ordinal) {
        TicketTab.entries.forEach { tab ->
            Tab(
                selected = tab == selectedTab,
                onClick = { onTabSelected(tab) },
                text = { Text(tab.label) },
            )
        }
    }
}

private val TicketTab.emptyTitle: String
    get() = when (this) {
        TicketTab.ACTIVE -> "Você ainda não tem ingressos ativos"
        TicketTab.ENDED -> "Nenhum evento encerrado"
    }

private val TicketTab.emptySubtitle: String
    get() = when (this) {
        TicketTab.ACTIVE -> "Suas compras aparecerão aqui"
        TicketTab.ENDED -> "Ingressos de eventos que já aconteceram aparecerão aqui"
    }

@Preview(showBackground = true)
@Composable
private fun TicketScreenActivePreview() {
    EventTicketsTheme {
        TicketScreen(
            state = TicketUiState(
                activeTickets = listOf(sampleTicket),
                endedTickets = listOf(sampleTicket.copy(id = "2")),
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketScreenEndedPreview() {
    EventTicketsTheme {
        TicketScreen(
            state = TicketUiState(
                selectedTab = TicketTab.ENDED,
                activeTickets = listOf(sampleTicket),
                endedTickets = listOf(sampleTicket.copy(id = "2")),
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketScreenEmptyPreview() {
    EventTicketsTheme {
        TicketScreen(state = TicketUiState(), onEvent = {})
    }
}

private val sampleTicket = TicketUi(
    id = "1",
    eventTitle = "Festival de Verão",
    dateText = "sábado, 12 de agosto de 2025 · 21:00",
    venueText = "Allianz Parque",
    cityText = "São Paulo, SP",
    ticketTypeName = "Pista",
    qrCodeContent = "TCKT:abc123:xyz",
)
