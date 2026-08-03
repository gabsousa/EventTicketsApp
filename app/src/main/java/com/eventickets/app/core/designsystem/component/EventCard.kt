package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.CardImageTopShape
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.eventickets.app.core.ui.accessibleButton

/**
 * Card de evento do Design System. Recebe apenas dados JÁ formatados (String) e callbacks
 * de clique — sem dependência do modelo de domínio. Isso o torna reutilizável e testável em
 * isolamento; a formatação (data, preço) é responsabilidade da ViewModel.
 *
 * `onBuyClick` por padrão dispara a mesma ação de `onClick` (abrir o evento) — hoje o app
 * não tem compra direta pelo card, então o botão "Comprar" é apenas um atalho visual para
 * a mesma navegação do card inteiro.
 */
@Composable
fun EventCard(
    title: String,
    imageUrl: String,
    dateText: String,
    venueText: String,
    priceText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBuyClick: () -> Unit = onClick,
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .accessibleButton(
                label = stringResource(R.string.content_desc_open_event, title),
            ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(CardImageTopShape),
            )
            Column(Modifier.padding(MaterialTheme.spacing.space16)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = venueText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.space4),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.space8),
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = MaterialTheme.spacing.space4),
                    )
                }
                PriceTag(
                    priceText = priceText,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.space12),
                )
                PrimaryButton(
                    text = stringResource(R.string.action_buy),
                    onClick = onBuyClick,
                    accessibilityLabel = stringResource(R.string.content_desc_buy_ticket_for, title),
                    // O card inteiro já é uma accessibleButton com a mesma ação (ver doc do
                    // composable); este botão é só um atalho visual, então é removido da
                    // árvore de acessibilidade para não duplicar o foco do TalkBack.
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = MaterialTheme.spacing.space12)
                        .clearAndSetSemantics {},
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EventCardPreview() {
    EventTicketsTheme {
        EventCard(
            title = "Show da Banda X",
            imageUrl = "",
            dateText = "sáb, 12 ago · 21:00",
            venueText = "Allianz Parque · São Paulo",
            priceText = "a partir de R$ 120,00",
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
