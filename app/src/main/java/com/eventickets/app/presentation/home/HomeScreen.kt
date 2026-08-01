package com.eventickets.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.core.designsystem.component.EventCard
import com.eventickets.app.core.designsystem.component.EventListSkeleton
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.presentation.model.EventUi
import org.koin.androidx.compose.koinViewModel

/**
 * Route/stateful: liga a ViewModel à UI e transforma efeitos em navegação.
 * Não contém regra de negócio — apenas coleta estado/efeitos e repassa eventos.
 */
@Composable
fun HomeRoute(
    onOpenEvent: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onOpenTickets: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.OpenEventDetails -> onOpenEvent(effect.eventId)
                HomeEffect.OpenSearch -> onOpenSearch()
                HomeEffect.OpenCityPicker -> onOpenCityPicker()
                HomeEffect.OpenTickets -> onOpenTickets()
            }
        }
    }

    HomeScreen(state = state, onEvent = viewModel::onEvent)
}

/** Stateless: recebe estado + um único callback de eventos. 100% previewável. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier,
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Text(
                            text = state.selectedCityName ?: "Escolher cidade",
                            modifier = Modifier.padding(start = MaterialTheme.spacing.xs),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onEvent(HomeEvent.CityClicked) }) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Trocar cidade")
                    }
                    IconButton(onClick = { onEvent(HomeEvent.SearchClicked) }) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    }
                    IconButton(onClick = { onEvent(HomeEvent.TicketsClicked) }) {
                        Icon(Icons.Default.ConfirmationNumber, contentDescription = "Meus ingressos")
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> EventListSkeleton(Modifier.padding(padding))
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage.asString(),
                modifier = Modifier.padding(padding),
                onRetry = { onEvent(HomeEvent.Retry) },
            )
            state.isEmpty -> EmptyState(
                title = "Nenhum evento por aqui",
                subtitle = "Tente selecionar outra cidade",
                modifier = Modifier.padding(padding),
            )
            else -> HomeContent(
                state = state,
                onEvent = onEvent,
                contentPadding = padding,
            )
        }
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + MaterialTheme.spacing.sm,
            bottom = MaterialTheme.spacing.lg,
        ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
    ) {
        if (state.featured.isNotEmpty()) {
            item {
                SectionTitle("Em destaque")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
                ) {
                    items(state.featured, key = { it.id }) { event ->
                        EventCard(
                            title = event.title,
                            imageUrl = event.imageUrl,
                            dateText = event.dateText,
                            venueText = event.venueText,
                            priceText = event.priceText,
                            onClick = { onEvent(HomeEvent.EventClicked(event.id)) },
                            modifier = Modifier.width(280.dp),
                        )
                    }
                }
            }
        }

        if (state.events.isNotEmpty()) {
            item { SectionTitle("Próximos eventos") }
            items(state.events, key = { it.id }) { event ->
                EventCard(
                    title = event.title,
                    imageUrl = event.imageUrl,
                    dateText = event.dateText,
                    venueText = event.venueText,
                    priceText = event.priceText,
                    onClick = { onEvent(HomeEvent.EventClicked(event.id)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.spacing.md),
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(horizontal = MaterialTheme.spacing.md),
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    val sample = EventUi(
        id = "1",
        title = "Festival de Verão",
        imageUrl = "",
        dateText = "sáb, 12 ago · 21:00",
        venueText = "Allianz Parque · São Paulo",
        priceText = "a partir de R$ 120,00",
    )
    EventTicketsTheme {
        HomeScreen(
            state = HomeUiState(
                selectedCityName = "São Paulo, SP",
                featured = listOf(sample, sample.copy(id = "2")),
                events = listOf(sample.copy(id = "3"), sample.copy(id = "4")),
            ),
            onEvent = {},
        )
    }
}
