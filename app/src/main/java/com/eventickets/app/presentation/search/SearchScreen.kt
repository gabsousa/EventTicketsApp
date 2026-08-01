package com.eventickets.app.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.core.designsystem.component.AppSearchBar
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.EventCard
import com.eventickets.app.core.designsystem.component.EventListSkeleton
import com.eventickets.app.core.designsystem.component.FilterHeader
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.presentation.model.EventUi
import org.koin.androidx.compose.koinViewModel

@Composable
fun SearchRoute(
    onOpenEvent: (String) -> Unit,
    onOpenCityPicker: () -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SearchEffect.OpenEventDetails -> onOpenEvent(effect.eventId)
                SearchEffect.OpenCityPicker -> onOpenCityPicker()
            }
        }
    }

    SearchScreen(state = state, onEvent = viewModel::onEvent)
}

/**
 * Stateless: recebe estado + um único callback de eventos. 100% previewável.
 * Sem TopAppBar — reutiliza o mesmo [FilterHeader] da Home, já que a Search também faz
 * parte da Bottom Navigation.
 */
@Composable
fun SearchScreen(
    state: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        FilterHeader(
            cityName = state.cityLabel,
            onClick = { onEvent(SearchEvent.CityClicked) },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppSearchBar(
                query = state.query,
                onQueryChange = { onEvent(SearchEvent.QueryChanged(it)) },
                modifier = Modifier.weight(1f),
            )
            SortButton(
                selected = state.sortOrder,
                onSelected = { onEvent(SearchEvent.SortOrderChanged(it)) },
            )
        }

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

/** Botão de ordenação: alterna entre A-Z e Z-A. Aplicado localmente, sem nova busca. */
@Composable
private fun SortButton(
    selected: SortOrder,
    onSelected: (SortOrder) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Ordenar resultados (${selected.label})")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SortOrder.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    },
                    leadingIcon = if (option == selected) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else {
                        null
                    },
                )
            }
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
            state = SearchUiState(
                query = "comedy",
                selectedCityName = "São Paulo, SP",
                results = listOf(sample),
                hasSearched = true,
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenEmptyPreview() {
    EventTicketsTheme {
        SearchScreen(
            state = SearchUiState(
                query = "xyz",
                selectedCityName = null,
                hasSearched = true,
            ),
            onEvent = {},
        )
    }
}
