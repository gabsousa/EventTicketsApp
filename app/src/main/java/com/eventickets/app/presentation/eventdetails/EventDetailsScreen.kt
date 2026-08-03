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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.ErrorView
import com.eventickets.app.core.designsystem.component.EventDetailsSkeleton
import com.eventickets.app.core.designsystem.component.PriceTag
import com.eventickets.app.core.designsystem.component.PrimaryButton
import com.eventickets.app.core.designsystem.component.QuantitySelector
import com.eventickets.app.core.designsystem.component.SectionTitle
import com.eventickets.app.core.designsystem.theme.CardImageTopShape
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.UiText
import com.eventickets.app.core.ui.accessibleButton
import com.eventickets.app.core.ui.toErrorAnimationRes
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

    EventDetailsScreen(
        state = state,
        onRetry = viewModel::onRetry,
        onBackClicked = viewModel::onBackClicked,
        onIncrementTicket = viewModel::onIncrementTicket,
        onDecrementTicket = viewModel::onDecrementTicket,
        onCheckoutClicked = viewModel::onCheckoutClicked,
    )
}

/**
 * Sem TopAppBar: o botão de voltar "flutua" sobre a imagem de destaque (ver
 * [FloatingBackButton]), e o cartão branco com os detalhes é desenhado logo abaixo dela, com
 * cantos superiores arredondados "cortando" a imagem — o efeito de sobreposição vem do
 * contraste de forma/cor, sem precisar de nenhum truque de offset/clipping.
 */
@Composable
fun EventDetailsScreen(
    state: EventDetailsUiState,
    onRetry: () -> Unit,
    onBackClicked: () -> Unit,
    onIncrementTicket: (String) -> Unit,
    onDecrementTicket: (String) -> Unit,
    onCheckoutClicked: () -> Unit,
) {
    Scaffold(
        bottomBar = {
            // AnimatedVisibility fica sempre presente na árvore (só alterna `visible`) para
            // que a transição de entrada realmente seja animada quando os dados chegarem.
            AnimatedVisibility(
                visible = state.header != null,
                enter = fadeIn(tween(DURATION_MS)) + expandVertically(tween(DURATION_MS)),
            ) {
                CheckoutBar(state = state, onCheckoutClicked = onCheckoutClicked)
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            when {
                state.errorMessage != null -> ErrorView(
                    message = state.errorMessage.asString(),
                    onRetry = onRetry,
                    animationRes = state.errorMessage.toErrorAnimationRes(),
                    retryLoading = state.isLoading,
                )
                state.isLoading -> EventDetailsSkeleton()
            }

            AnimatedVisibility(
                visible = state.header != null,
                enter = fadeIn(tween(DURATION_MS)) +
                    slideInVertically(tween(DURATION_MS)) { it / 12 },
            ) {
                DetailsContent(
                    state = state,
                    onIncrementTicket = onIncrementTicket,
                    onDecrementTicket = onDecrementTicket,
                )
            }

            // Sempre visível — inclusive em loading/erro, quando ainda não há imagem de destaque
            // por trás dele: sem isso, um erro no carregamento (ex.: sem conexão) prendia o
            // usuário na tela, sem nenhuma forma visível de voltar.
            FloatingBackButton(
                onClick = onBackClicked,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(MaterialTheme.spacing.space16),
            )
        }
    }
}

private const val DURATION_MS = 300

/** Botão circular semitransparente sobre a imagem de destaque — substitui o AppTopBar aqui. */
@Composable
private fun FloatingBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .accessibleButton(stringResource(R.string.action_back)),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        shadowElevation = 2.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun DetailsContent(
    state: EventDetailsUiState,
    onIncrementTicket: (String) -> Unit,
    onDecrementTicket: (String) -> Unit,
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
                    .height(260.dp),
            )
            Surface(
                shape = CardImageTopShape,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(MaterialTheme.spacing.space16)) {
                    Text(header.title, style = MaterialTheme.typography.headlineSmall)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.space12),
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            header.venueText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = MaterialTheme.spacing.space8),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.space8),
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            header.dateText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = MaterialTheme.spacing.space8),
                        )
                    }
                    Text(
                        header.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.space16),
                    )
                    SectionTitle(
                        text = stringResource(R.string.section_tickets),
                        modifier = Modifier.padding(top = MaterialTheme.spacing.space24),
                    )
                }
            }
        }

        items(state.ticketRows, key = { it.id }) { row ->
            TicketTypeRow(
                row = row,
                onIncrementTicket = onIncrementTicket,
                onDecrementTicket = onDecrementTicket,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun TicketTypeRow(
    row: TicketRowUi,
    onIncrementTicket: (String) -> Unit,
    onDecrementTicket: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.space16, vertical = MaterialTheme.spacing.space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(row.name, style = MaterialTheme.typography.titleMedium)
            if (row.description.isNotBlank()) {
                Text(
                    row.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PriceTag(
                priceText = row.priceText,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space8),
            )
            Text(
                row.availabilityText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space4),
            )
        }
        QuantitySelector(
            quantity = row.quantity,
            onIncrement = { onIncrementTicket(row.id) },
            onDecrement = { onDecrementTicket(row.id) },
            canIncrement = row.canIncrement,
            canDecrement = row.canDecrement,
        )
    }
}

@Composable
private fun CheckoutBar(
    state: EventDetailsUiState,
    onCheckoutClicked: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.space16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    stringResource(R.string.label_total),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(state.totalText, style = MaterialTheme.typography.titleLarge)
            }
            PrimaryButton(
                text = stringResource(R.string.action_buy_now),
                onClick = onCheckoutClicked,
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
            onRetry = {},
            onBackClicked = {},
            onIncrementTicket = {},
            onDecrementTicket = {},
            onCheckoutClicked = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EventDetailsScreenLoadingPreview() {
    EventTicketsTheme {
        EventDetailsScreen(
            state = EventDetailsUiState(isLoading = true),
            onRetry = {},
            onBackClicked = {},
            onIncrementTicket = {},
            onDecrementTicket = {},
            onCheckoutClicked = {},
        )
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
            onRetry = {},
            onBackClicked = {},
            onIncrementTicket = {},
            onDecrementTicket = {},
            onCheckoutClicked = {},
        )
    }
}
