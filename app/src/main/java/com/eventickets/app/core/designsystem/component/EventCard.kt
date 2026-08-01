package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing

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
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
            )
            Column(Modifier.padding(MaterialTheme.spacing.md)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.xs),
                )
                Text(
                    text = venueText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.sm),
                )
                PrimaryButton(
                    text = "Comprar",
                    onClick = onBuyClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = MaterialTheme.spacing.sm),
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
            venueText = "Allianz Parque",
            priceText = "a partir de R$ 120,00",
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
