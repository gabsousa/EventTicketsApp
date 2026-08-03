package com.eventickets.app.presentation.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.BannerCarousel
import com.eventickets.app.core.designsystem.component.BannerItem
import com.eventickets.app.core.designsystem.component.EmptyState
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.EventCard
import com.eventickets.app.core.designsystem.component.FilterHeader
import com.eventickets.app.core.designsystem.component.HomeSkeleton
import com.eventickets.app.core.designsystem.component.SectionTitle
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.rememberSticky
import com.eventickets.app.core.ui.toErrorAnimationRes
import com.eventickets.app.presentation.model.EventUi
import org.koin.androidx.compose.koinViewModel

/**
 * Route/stateful: liga a ViewModel à UI e transforma efeitos em navegação.
 * Não contém regra de negócio — apenas coleta estado/efeitos e repassa eventos.
 */
@Composable
fun HomeRoute(
    onOpenEvent: (String) -> Unit,
    onOpenCityPicker: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.OpenEventDetails -> onOpenEvent(effect.eventId)
                HomeEffect.OpenCityPicker -> onOpenCityPicker()
            }
        }
    }

    HomeScreen(
        state = state,
        onRetry = viewModel::onRetry,
        onCityClicked = viewModel::onCityClicked,
        onEventClicked = viewModel::onEventClicked,
    )
}

/**
 * Stateless: recebe estado + callbacks individuais por ação. 100% previewável.
 * Sem TopAppBar — o topo é só o [FilterHeader] centralizado como uma pílula, já que a Home
 * faz parte da Bottom Navigation.
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onRetry: () -> Unit,
    onCityClicked: () -> Unit,
    onEventClicked: (String) -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding()),
        ) {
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

            Box(modifier = Modifier.weight(1f)) {
                Crossfade(
                    targetState = state.contentKind,
                    label = "home-content"
                )
                { kind ->
                    when (kind) {
                        HomeContentKind.LOADING -> HomeSkeleton(
                            modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
                        )

                        HomeContentKind.ERROR -> {
                            // Segura a última mensagem/ícone não nulos: o sucesso zera
                            // `errorMessage` no mesmo instante em que troca de estado, mas o
                            // Crossfade mantém este composable vivo durante o fade-out — sem o
                            // valor "congelado" ele piscaria pro ícone padrão nesse meio-tempo.
                            val errorMessage = rememberSticky(state.errorMessage)
                            ErrorView(
                                message = errorMessage?.asString().orEmpty(),
                                modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
                                onRetry = onRetry,
                                animationRes = errorMessage.toErrorAnimationRes(),
                                retryLoading = state.isLoading,
                            )
                        }

                        HomeContentKind.EMPTY -> EmptyState(
                            title = stringResource(R.string.home_empty_title),
                            subtitle = stringResource(R.string.home_empty_subtitle),
                            modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
                        )

                        HomeContentKind.CONTENT -> HomeContent(
                            state = state,
                            onEventClicked = onEventClicked,
                            contentPadding = PaddingValues(bottom = padding.calculateBottomPadding()),
                        )
                    }
                }
            }
        }
    }
}

/** Só para o [Crossfade] entre estados — puramente de apresentação, não existe na ViewModel. */
private enum class HomeContentKind { LOADING, ERROR, EMPTY, CONTENT }

private val HomeUiState.contentKind: HomeContentKind
    get() = when {
        errorMessage != null -> HomeContentKind.ERROR
        isLoading -> HomeContentKind.LOADING
        isEmpty -> HomeContentKind.EMPTY
        else -> HomeContentKind.CONTENT
    }

/**
 * Conteúdo principal: banner de destaques + grid de 2 colunas com os próximos eventos.
 * Um único [LazyVerticalGrid] é usado para os dois (o carrossel ocupa a linha inteira via
 * `GridItemSpan`), pois grids preguiçosos não podem ser aninhados dentro de outra lista
 * preguiçosa com scroll na mesma direção.
 */
@Composable
private fun HomeContent(
    state: HomeUiState,
    onEventClicked: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + MaterialTheme.spacing.space8,
            start = MaterialTheme.spacing.space16,
            end = MaterialTheme.spacing.space16,
            bottom = MaterialTheme.spacing.space24,
        ),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space16),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space16),
    ) {
        if (state.featured.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionTitle(stringResource(R.string.section_featured))
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                BannerCarousel(
                    banners = state.featured.map {
                        BannerItem(
                            id = it.id,
                            title = it.title,
                            imageUrl = it.imageUrl,
                            priceText = it.priceText
                        )
                    },
                    onBannerClick = onEventClicked,
                )
            }
        }

        if (state.events.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionTitle(text = stringResource(R.string.section_upcoming_events))
            }
            items(state.events, key = { it.id }) { event ->
                EventCard(
                    title = event.title,
                    imageUrl = event.imageUrl,
                    dateText = event.dateText,
                    venueText = event.venueText,
                    priceText = event.priceText,
                    onClick = { onEventClicked(event.id) },
                )
            }
        }
    }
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
            onRetry = {},
            onCityClicked = {},
            onEventClicked = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenAllCitiesPreview() {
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
                selectedCityName = null,
                featured = listOf(sample),
                events = listOf(sample.copy(id = "2"), sample.copy(id = "3")),
            ),
            onRetry = {},
            onCityClicked = {},
            onEventClicked = {},
        )
    }
}
