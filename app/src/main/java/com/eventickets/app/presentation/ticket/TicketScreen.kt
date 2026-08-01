package com.eventickets.app.presentation.ticket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.FilterHeader
import com.eventickets.app.core.designsystem.component.LoadingIndicator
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

@Composable
fun TicketScreen(
    state: TicketUiState,
    onEvent: (TicketEvent) -> Unit,
) {
    Scaffold(
        topBar = {
            FilterHeader(
                cityName = state.selectedCityName ?: "Escolher cidade",
                onClick = { onEvent(TicketEvent.CityClicked) },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingIndicator(Modifier.padding(padding))
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage.asString(),
                modifier = Modifier.padding(padding),
                onRetry = { onEvent(TicketEvent.Retry) },
            )
            state.isEmpty -> EmptyState(
                title = "Você ainda não tem ingressos",
                subtitle = "Suas compras aparecerão aqui",
                icon = Icons.Default.ConfirmationNumber,
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(MaterialTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
            ) {
                items(state.tickets, key = { it.id }) { ticket ->
                    TicketCard(ticket)
                }
            }
        }
    }
}

@Composable
private fun TicketCard(ticket: TicketUi) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(MaterialTheme.spacing.md)) {
            Text(ticket.eventTitle, style = MaterialTheme.typography.titleMedium)
            Text(
                ticket.ticketTypeName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(ticket.dateText, style = MaterialTheme.typography.bodyMedium)
            Text(ticket.venueText, style = MaterialTheme.typography.bodyMedium)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Placeholder do QR. Em produção, renderize um bitmap a partir de qrCodeContent.
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = "QR Code do ingresso",
                    modifier = Modifier.padding(bottom = MaterialTheme.spacing.xs),
                )
                Text(
                    ticket.qrCodeContent,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketScreenPreview() {
    EventTicketsTheme {
        TicketScreen(
            state = TicketUiState(
                tickets = listOf(
                    TicketUi(
                        id = "1",
                        eventTitle = "Festival de Verão",
                        dateText = "sábado, 12 de agosto de 2025 · 21:00",
                        venueText = "Allianz Parque",
                        ticketTypeName = "Pista",
                        qrCodeContent = "TCKT:abc123:xyz",
                    ),
                ),
            ),
            onEvent = {},
        )
    }
}
