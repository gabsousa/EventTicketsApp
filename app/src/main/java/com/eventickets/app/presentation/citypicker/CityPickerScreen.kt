package com.eventickets.app.presentation.citypicker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.AppSearchBar
import com.eventickets.app.core.designsystem.component.AppTopBar
import com.eventickets.app.core.designsystem.component.CityPickerSkeleton
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.toErrorAnimationRes
import org.koin.androidx.compose.koinViewModel

@Composable
fun CityPickerRoute(
    onNavigateBack: () -> Unit,
    viewModel: CityPickerViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CityPickerEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    CityPickerScreen(
        state = state,
        onQueryChanged = viewModel::onQueryChanged,
        onCitySelected = viewModel::onCitySelected,
        onAllPlacesSelected = viewModel::onAllPlacesSelected,
        onRetry = viewModel::onRetry,
        onBackClicked = viewModel::onBackClicked,
    )
}

/**
 * Stateless: recebe estado + callbacks individuais por ação. Toda decisão (o que buscar,
 * o que selecionar, quando voltar) é resolvida pela ViewModel — aqui só há renderização.
 */
@Composable
fun CityPickerScreen(
    state: CityPickerUiState,
    onQueryChanged: (String) -> Unit,
    onCitySelected: (String) -> Unit,
    onAllPlacesSelected: () -> Unit,
    onRetry: () -> Unit,
    onBackClicked: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.city_picker_title),
            onNavigateBack = onBackClicked,
        )

        AppSearchBar(
            query = state.query,
            onQueryChange = onQueryChanged,
            placeholder = stringResource(R.string.city_picker_search_placeholder),
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.space16,
                vertical = MaterialTheme.spacing.space8,
            ),
        )

        CityRow(
            text = stringResource(R.string.all_places),
            emphasized = true,
            onClick = onAllPlacesSelected,
        )
        HorizontalDivider()

        when {
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage.asString(),
                onRetry = onRetry,
                animationRes = state.errorMessage.toErrorAnimationRes(),
                retryLoading = state.isLoading,
            )
            state.isLoading -> CityPickerSkeleton()
            state.showEmpty -> EmptyState(
                title = stringResource(R.string.city_picker_empty_title),
                subtitle = stringResource(R.string.city_picker_empty_subtitle),
            )
            else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.cities, key = { it.id }) { city ->
                    CityRow(
                        text = city.displayName,
                        onClick = { onCitySelected(city.id) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

/** Linha reutilizada tanto para "Todos os lugares" quanto para cada cidade — evita duplicação. */
@Composable
private fun CityRow(
    text: String,
    onClick: () -> Unit,
    emphasized: Boolean = false,
) {
    val contentColor = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = text, role = Role.Button, onClick = onClick)
            .padding(
                horizontal = MaterialTheme.spacing.space16,
                vertical = MaterialTheme.spacing.space16,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (emphasized) Icons.Default.Public else Icons.Default.LocationOn,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
            color = contentColor,
            modifier = Modifier.padding(start = MaterialTheme.spacing.space12),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CityPickerScreenPreview() {
    EventTicketsTheme {
        CityPickerScreen(
            state = CityPickerUiState(
                cities = listOf(
                    CityUi("1", "São Paulo, SP"),
                    CityUi("2", "Rio de Janeiro, RJ"),
                    CityUi("3", "Belo Horizonte, MG"),
                ),
            ),
            onQueryChanged = {},
            onCitySelected = {},
            onAllPlacesSelected = {},
            onRetry = {},
            onBackClicked = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CityPickerScreenEmptyPreview() {
    EventTicketsTheme {
        CityPickerScreen(
            state = CityPickerUiState(query = "Zzz"),
            onQueryChanged = {},
            onCitySelected = {},
            onAllPlacesSelected = {},
            onRetry = {},
            onBackClicked = {},
        )
    }
}
