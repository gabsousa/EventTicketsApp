package com.eventickets.app.presentation.citypicker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.core.designsystem.component.AppSearchBar
import com.eventickets.app.core.designsystem.component.AppTopBar
import com.eventickets.app.core.designsystem.component.CityPickerSkeleton
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.domain.model.City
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

    CityPickerScreen(state = state, onEvent = viewModel::onEvent)
}

/**
 * Stateless: recebe estado + um único callback de eventos. Toda decisão (o que buscar,
 * o que selecionar, quando voltar) é resolvida pela ViewModel — aqui só há renderização.
 */
@Composable
fun CityPickerScreen(
    state: CityPickerUiState,
    onEvent: (CityPickerEvent) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Escolha sua cidade",
            onNavigateBack = { onEvent(CityPickerEvent.BackClicked) },
        )

        AppSearchBar(
            query = state.query,
            onQueryChange = { onEvent(CityPickerEvent.QueryChanged(it)) },
            placeholder = "Buscar cidade",
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.md,
                vertical = MaterialTheme.spacing.sm,
            ),
        )

        CityRow(
            text = "Todos os lugares",
            emphasized = true,
            onClick = { onEvent(CityPickerEvent.AllPlacesSelected) },
        )
        HorizontalDivider()

        when {
            state.isLoading -> CityPickerSkeleton()
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage.asString(),
                onRetry = { onEvent(CityPickerEvent.Retry) },
            )
            state.showEmpty -> EmptyState(
                title = "Nenhuma cidade encontrada",
                subtitle = "Tente buscar por outro nome",
            )
            else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.cities, key = { it.id }) { city ->
                    CityRow(
                        text = city.displayName,
                        onClick = { onEvent(CityPickerEvent.CitySelected(city)) },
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
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = MaterialTheme.spacing.md,
                vertical = MaterialTheme.spacing.md,
            ),
    )
}

@Preview(showBackground = true)
@Composable
private fun CityPickerScreenPreview() {
    EventTicketsTheme {
        CityPickerScreen(
            state = CityPickerUiState(
                cities = listOf(
                    City("1", "São Paulo", "SP"),
                    City("2", "Rio de Janeiro", "RJ"),
                    City("3", "Belo Horizonte", "MG"),
                ),
            ),
            onEvent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CityPickerScreenEmptyPreview() {
    EventTicketsTheme {
        CityPickerScreen(
            state = CityPickerUiState(query = "Zzz"),
            onEvent = {},
        )
    }
}
