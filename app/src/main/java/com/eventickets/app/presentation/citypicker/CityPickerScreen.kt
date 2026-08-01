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
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.core.designsystem.component.AppTopBar
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.LoadingIndicator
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

        when {
            state.isLoading -> LoadingIndicator()
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage.asString(),
                onRetry = { onEvent(CityPickerEvent.Retry) },
            )
            else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.cities, key = { it.id }) { city ->
                    Text(
                        text = city.displayName,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEvent(CityPickerEvent.CitySelected(city)) }
                            .padding(
                                horizontal = MaterialTheme.spacing.md,
                                vertical = MaterialTheme.spacing.md,
                            ),
                    )
                    HorizontalDivider()
                }
            }
        }
    }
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
