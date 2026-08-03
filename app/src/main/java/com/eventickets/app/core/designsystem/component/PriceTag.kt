package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing

/**
 * Selo de preço reutilizado em `EventCard`, `TicketCard` e no resumo do Payment — uma
 * "pílula" com tom de azul suave, para destacar o preço sem competir com o resto do texto.
 */
@Composable
fun PriceTag(
    priceText: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = priceText,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                shape = MaterialTheme.shapes.small,
            )
            .padding(horizontal = MaterialTheme.spacing.space12, vertical = MaterialTheme.spacing.space4),
    )
}

@Preview(showBackground = true)
@Composable
private fun PriceTagPreview() {
    EventTicketsTheme {
        PriceTag(priceText = "a partir de R$ 120,00")
    }
}
