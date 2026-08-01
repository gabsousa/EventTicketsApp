package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing

/**
 * Card de ingresso do Design System. Recebe apenas dados já formatados (String) — sem
 * dependência do modelo de domínio/apresentação, reutilizável em qualquer lista de ingressos.
 *
 * `isEnded` alterna entre duas variantes SEM duplicar o layout: ativo mostra o QR Code;
 * encerrado fica acinzentado e troca o QR pelo aviso "Evento encerrado".
 */
@Composable
fun TicketCard(
    eventTitle: String,
    ticketTypeName: String,
    dateText: String,
    cityText: String,
    venueText: String,
    qrCodeContent: String,
    isEnded: Boolean,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (isEnded) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = if (isEnded) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        } else {
            CardDefaults.cardColors()
        },
    ) {
        Column(Modifier.padding(MaterialTheme.spacing.md)) {
            Text(eventTitle, style = MaterialTheme.typography.titleMedium, color = contentColor)
            Text(
                ticketTypeName,
                style = MaterialTheme.typography.labelLarge,
                color = if (isEnded) contentColor else MaterialTheme.colorScheme.primary,
            )
            Text(dateText, style = MaterialTheme.typography.bodyMedium, color = contentColor)
            Text(cityText, style = MaterialTheme.typography.bodyMedium, color = contentColor)
            Text(venueText, style = MaterialTheme.typography.bodySmall, color = contentColor)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (isEnded) {
                    Icon(
                        imageVector = Icons.Default.EventBusy,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.padding(bottom = MaterialTheme.spacing.xs),
                    )
                    Text(
                        text = "Evento encerrado",
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                    )
                } else {
                    // Placeholder do QR. Em produção, renderize um bitmap a partir de qrCodeContent.
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = "QR Code do ingresso",
                        modifier = Modifier.padding(bottom = MaterialTheme.spacing.xs),
                    )
                    Text(
                        qrCodeContent,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketCardActivePreview() {
    EventTicketsTheme {
        TicketCard(
            eventTitle = "Festival de Verão",
            ticketTypeName = "Pista",
            dateText = "sábado, 12 de agosto de 2025 · 21:00",
            cityText = "São Paulo, SP",
            venueText = "Allianz Parque",
            qrCodeContent = "TCKT:abc123:xyz",
            isEnded = false,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketCardEndedPreview() {
    EventTicketsTheme {
        TicketCard(
            eventTitle = "Stand-up Comedy Night",
            ticketTypeName = "Inteira",
            dateText = "sexta, 18 de julho de 2025 · 20:00",
            cityText = "São Paulo, SP",
            venueText = "Teatro Municipal",
            qrCodeContent = "TCKT:def456:xyz",
            isEnded = true,
            modifier = Modifier.padding(16.dp),
        )
    }
}
