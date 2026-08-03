package com.eventickets.app.presentation.search

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.AppSearchBar
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.EventCard
import com.eventickets.app.core.designsystem.component.EventListSkeleton
import com.eventickets.app.core.designsystem.component.FilterHeader
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.rememberSticky
import com.eventickets.app.core.ui.toErrorAnimationRes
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

    SearchScreen(
        state = state,
        onQueryChanged = viewModel::onQueryChanged,
        onSortOrderChanged = viewModel::onSortOrderChanged,
        onRetry = viewModel::onRetry,
        onCityClicked = viewModel::onCityClicked,
        onEventClicked = viewModel::onEventClicked,
    )
}

/**
 * Stateless: recebe estado + callbacks individuais por ação. 100% previewável.
 * Sem TopAppBar — reutiliza o mesmo [FilterHeader] da Home, já que a Search também faz
 * parte da Bottom Navigation.
 */
@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChanged: (String) -> Unit,
    onSortOrderChanged: (SortOrder) -> Unit,
    onRetry: () -> Unit,
    onCityClicked: () -> Unit,
    onEventClicked: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MaterialTheme.spacing.space12),
            contentAlignment = Alignment.TopCenter,
        ) {
            FilterHeader(
                cityName = state.cityLabel,
                onClick = onCityClicked,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.spacing.space16)
                .padding(bottom = MaterialTheme.spacing.space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space8),
        ) {
            AppSearchBar(
                query = state.query,
                onQueryChange = onQueryChanged,
                modifier = Modifier.weight(1f),
            )
            SortButton(
                selected = state.sortOrder,
                onSelected = onSortOrderChanged,
            )
        }

        Crossfade(targetState = state.contentKind, label = "search-content") { kind ->
            when (kind) {
                SearchContentKind.LOADING -> EventListSkeleton()
                SearchContentKind.ERROR -> {
                    // Segura a última mensagem/ícone não nulos durante o fade-out do Crossfade
                    // — ver comentário equivalente em HomeScreen.
                    val errorMessage = rememberSticky(state.errorMessage)
                    ErrorView(
                        message = errorMessage?.asString().orEmpty(),
                        onRetry = onRetry,
                        animationRes = errorMessage.toErrorAnimationRes(),
                        retryLoading = state.isLoading,
                    )
                }
                SearchContentKind.EMPTY -> EmptyState(
                    title = stringResource(R.string.search_empty_title),
                    subtitle = stringResource(R.string.search_empty_subtitle),
                )
                SearchContentKind.RESULTS -> SearchResults(state = state, onEventClicked = onEventClicked)
            }
        }
    }
}

/** Só para o [Crossfade] entre estados — puramente de apresentação, não existe na ViewModel. */
private enum class SearchContentKind { LOADING, ERROR, EMPTY, RESULTS }

private val SearchUiState.contentKind: SearchContentKind
    get() = when {
        errorMessage != null -> SearchContentKind.ERROR
        isLoading -> SearchContentKind.LOADING
        showEmpty -> SearchContentKind.EMPTY
        else -> SearchContentKind.RESULTS
    }

/** Botão de ordenação: alterna entre A-Z e Z-A. Aplicado localmente, sem nova busca. */
@Composable
private fun SortButton(
    selected: SortOrder,
    onSelected: (SortOrder) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val expandedLabel = stringResource(R.string.content_desc_sort_expanded)
    val collapsedLabel = stringResource(R.string.content_desc_sort_collapsed)

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier
                .size(56.dp)
                .semantics {
                    stateDescription = if (expanded) {
                        expandedLabel
                    } else {
                        collapsedLabel
                    }
                },
            colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = MaterialTheme.shapes.medium,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Sort,
                    contentDescription = stringResource(R.string.content_desc_sort_results, selected.label),
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SortOrder.entries.forEach { option ->
                val isOptionSelected = option == selected
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    },
                    leadingIcon = if (isOptionSelected) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else {
                        null
                    },
                    modifier = Modifier.semantics { this.selected = isOptionSelected },
                )
            }
        }
    }
}

@Composable
private fun SearchResults(
    state: SearchUiState,
    onEventClicked: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(MaterialTheme.spacing.space16),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space16),
    ) {
        items(state.results, key = { it.id }) { event ->
            EventCard(
                title = event.title,
                imageUrl = event.imageUrl,
                dateText = event.dateText,
                venueText = event.venueText,
                priceText = event.priceText,
                onClick = { onEventClicked(event.id) },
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
            onQueryChanged = {},
            onSortOrderChanged = {},
            onRetry = {},
            onCityClicked = {},
            onEventClicked = {},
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
            onQueryChanged = {},
            onSortOrderChanged = {},
            onRetry = {},
            onCityClicked = {},
            onEventClicked = {},
        )
    }
}
