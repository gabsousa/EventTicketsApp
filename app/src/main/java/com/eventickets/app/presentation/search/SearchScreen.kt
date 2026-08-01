package com.eventickets.app.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.core.designsystem.component.AppSearchBar
import com.eventickets.app.core.designsystem.component.AppTopBar
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.EventCard
import com.eventickets.app.core.designsystem.component.EventListSkeleton
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.presentation.model.EventUi
import org.koin.androidx.compose.koinViewModel

@Composable
fun SearchRoute(
    onOpenEvent: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SearchEffect.OpenEventDetails -> onOpenEvent(effect.eventId)
                SearchEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    SearchScreen(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun SearchScreen(
    state: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(title = "Buscar", onNavigateBack = { onEvent(SearchEvent.BackClicked) })

        AppSearchBar(
            query = state.query,
            onQueryChange = { onEvent(SearchEvent.QueryChanged(it)) },
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.md),
        )

        when {
            state.isLoading -> EventListSkeleton()
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage.asString(),
                onRetry = { onEvent(SearchEvent.Retry) },
            )
            state.showEmpty -> EmptyState(
                title = "Nenhum resultado",
                subtitle = "Tente outros termos de busca",
            )
            else -> SearchResults(state = state, onEvent = onEvent)
        }
    }
}

@Composable
private fun SearchResults(
    state: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(MaterialTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.md),
    ) {
        items(state.results, key = { it.id }) { event ->
            EventCard(
                title = event.title,
                imageUrl = event.imageUrl,
                dateText = event.dateText,
                venueText = event.venueText,
                priceText = event.priceText,
                onClick = { onEvent(SearchEvent.EventClicked(event.id)) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview() {
    val sample = EventUi(
        id = "1",
        title = "Stand-up Comedy Night",
        imageUrl = "",
        dateText = "sex, 18 ago · 20:00",
        venueText = "Teatro Municipal · São Paulo",
        priceText = "a partir de R$ 80,00",
    )
    EventTicketsTheme {
        SearchScreen(
            state = SearchUiState(query = "comedy", results = listOf(sample), hasSearched = true),
            onEvent = {},
        )
    }
}
