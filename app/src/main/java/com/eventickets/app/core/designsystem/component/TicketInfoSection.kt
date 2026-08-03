package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing

/**
 * Bloco de informações do ingresso exibido no [TicketDialog]: nome do evento em destaque,
 * seguido de cidade, local, data/horário e quantidade — cada par rótulo/valor reaproveita
 * [BuyerInfoRow], já usado no card do comprador do checkout (mesma linguagem visual).
 */
@Composable
fun TicketInfoSection(
    eventTitle: String,
    cityText: String,
    venueText: String,
    dateTimeText: String,
    quantityText: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = eventTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = MaterialTheme.spacing.space16),
        ) {
            BuyerInfoRow(label = stringResource(R.string.label_city), value = cityText)
            BuyerInfoRow(
                label = stringResource(R.string.label_venue),
                value = venueText,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space12),
            )
            BuyerInfoRow(
                label = stringResource(R.string.label_datetime),
                value = dateTimeText,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space12),
            )
            BuyerInfoRow(
                label = stringResource(R.string.label_quantity),
                value = quantityText,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space12),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketInfoSectionPreview() {
    EventTicketsTheme {
        TicketInfoSection(
            eventTitle = "Festival de Verão",
            cityText = "São Paulo, SP",
            venueText = "Allianz Parque",
            dateTimeText = "sábado, 12 de agosto de 2026 · 21:00",
            quantityText = "2 ingressos",
            modifier = Modifier.padding(MaterialTheme.spacing.space16),
        )
    }
}
