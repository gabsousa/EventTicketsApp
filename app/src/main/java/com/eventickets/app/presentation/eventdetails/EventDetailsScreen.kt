package com.eventickets.app.presentation.eventdetails

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.eventickets.app.core.designsystem.component.AppTopBar
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.EventDetailsSkeleton
import com.eventickets.app.core.designsystem.component.PrimaryButton
import com.eventickets.app.core.designsystem.component.QuantitySelector
import com.eventickets.app.core.designsystem.component.SectionTitle
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.UiText
import org.koin.androidx.compose.koinViewModel

@Composable
fun EventDetailsRoute(
    onNavigateBack: () -> Unit,
    onOpenPayment: () -> Unit,
    viewModel: EventDetailsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                EventDetailsEffect.OpenPayment -> onOpenPayment()
                EventDetailsEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    EventDetailsScreen(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun EventDetailsScreen(
    state: EventDetailsUiState,
    onEvent: (EventDetailsEvent) -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = state.header?.title ?: "Detalhes",
                onNavigateBack = { onEvent(EventDetailsEvent.BackClicked) },
            )
        },
        bottomBar = {
            // AnimatedVisibility fica sempre presente na árvore (só alterna `visible`) para
            // que a transição de entrada realmente seja animada quando os dados chegarem.
            AnimatedVisibility(
                visible = state.header != null,
                enter = fadeIn(tween(DURATION_MS)) + expandVertically(tween(DURATION_MS)),
            ) {
                CheckoutBar(state = state, onEvent = onEvent)
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            when {
                state.isLoading -> EventDetailsSkeleton()
                state.errorMessage != null -> ErrorView(
                    message = state.errorMessage.asString(),
                    onRetry = { onEvent(EventDetailsEvent.Retry) },
                )
            }

            AnimatedVisibility(
                visible = state.header != null,
                enter = fadeIn(tween(DURATION_MS)) +
                    slideInVertically(tween(DURATION_MS)) { it / 12 },
            ) {
                DetailsContent(state = state, onEvent = onEvent)
            }
        }
    }
}

private const val DURATION_MS = 300

@Composable
private fun DetailsContent(
    state: EventDetailsUiState,
    onEvent: (EventDetailsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val header = state.header ?: return
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            AsyncImage(
                model = header.imageUrl,
                contentDescription = header.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            )
            Column(Modifier.padding(MaterialTheme.spacing.md)) {
                Text(header.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    header.dateText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.sm),
                )
                Text(header.venueText, style = MaterialTheme.typography.bodyMedium)
                Text(
                    header.description,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.md),
                )
                SectionTitle(
                    text = "Ingressos",
                    modifier = Modifier.padding(top = MaterialTheme.spacing.lg),
                )
            }
        }

        items(state.ticketRows, key = { it.id }) { row ->
            TicketTypeRow(row = row, onEvent = onEvent)
            HorizontalDivider()
        }
    }
}

@Composable
private fun TicketTypeRow(
    row: TicketRowUi,
    onEvent: (EventDetailsEvent) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(row.name, style = MaterialTheme.typography.titleMedium)
            if (row.description.isNotBlank()) {
                Text(row.description, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                row.priceText,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = MaterialTheme.spacing.xs),
            )
            Text(
                row.availabilityText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        QuantitySelector(
            quantity = row.quantity,
            onIncrement = { onEvent(EventDetailsEvent.IncrementTicket(row.id)) },
            onDecrement = { onEvent(EventDetailsEvent.DecrementTicket(row.id)) },
            canIncrement = row.canIncrement,
            canDecrement = row.canDecrement,
        )
    }
}

@Composable
private fun CheckoutBar(
    state: EventDetailsUiState,
    onEvent: (EventDetailsEvent) -> Unit,
) {
    Surface(tonalElevation = 3.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Total", style = MaterialTheme.typography.labelSmall)
                Text(state.totalText, style = MaterialTheme.typography.titleLarge)
            }
            PrimaryButton(
                text = "Comprar",
                onClick = { onEvent(EventDetailsEvent.CheckoutClicked) },
                enabled = state.canCheckout,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EventDetailsScreenPreview() {
    EventTicketsTheme {
        EventDetailsScreen(
            state = EventDetailsUiState(
                header = EventHeaderUi(
                    title = "Festival de Verão",
                    imageUrl = "",
                    dateText = "sábado, 12 de agosto de 2025 · 21:00",
                    venueText = "Allianz Parque · São Paulo, SP",
                    description = "Uma noite inesquecível com os maiores nomes da música.",
                ),
                ticketRows = listOf(
                    TicketRowUi("1", "Pista", "Acesso à área comum", "R$ 120,00", 2, true, true, false, "340 disponíveis"),
                    TicketRowUi("2", "VIP", "Área exclusiva + open bar", "R$ 350,00", 0, true, false, false, "50 disponíveis"),
                ),
                totalText = "R$ 240,00",
                totalItems = 2,
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EventDetailsScreenLoadingPreview() {
    EventTicketsTheme {
        EventDetailsScreen(state = EventDetailsUiState(isLoading = true), onEvent = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun EventDetailsScreenErrorPreview() {
    EventTicketsTheme {
        EventDetailsScreen(
            state = EventDetailsUiState(
                errorMessage = UiText.Dynamic("Não foi possível carregar o evento."),
            ),
            onEvent = {},
        )
    }
}
