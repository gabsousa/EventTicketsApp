package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.CardImageTopShape
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription

/**
 * Card de ingresso do Design System, com a linguagem visual de um canhoto de ingresso real
 * (faixa superior + picote + QR Code). Recebe apenas dados já formatados (String) — sem
 * dependência do modelo de domínio/apresentação, reutilizável em qualquer lista de ingressos.
 *
 * `isCancelled` alterna entre duas variantes SEM duplicar o layout: comprado mostra a faixa em
 * azul e o QR Code; cancelado fica acinzentado, com um selo "CANCELADO" sobre a faixa.
 */
@Composable
fun TicketCard(
    eventTitle: String,
    ticketTypeName: String,
    dateText: String,
    cityText: String,
    venueText: String,
    qrCodeContent: String,
    isCancelled: Boolean,
    onViewTicketClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCancelClick: (() -> Unit)? = null,
    isCancelling: Boolean = false,
) {
    val contentColor = if (isCancelled) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val bannerBrush = if (isCancelled) {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.outline,
                MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
    } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary,
            ),
        )
    }
    val cardDescription = stringResource(R.string.content_desc_ticket_for_event, eventTitle, ticketTypeName)
    val cancelledLabel = stringResource(R.string.ticket_cancelled_label)
    val purchasedLabel = stringResource(R.string.ticket_purchased_state)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = cardDescription
                stateDescription = if (isCancelled) cancelledLabel else purchasedLabel
            },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .clip(CardImageTopShape)
                    .background(bannerBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.LocalActivity,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(32.dp),
                )
                if (isCancelled) {
                    Text(
                        text = stringResource(R.string.ticket_cancelled_badge_caps),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .graphicsLayer(rotationZ = -12f)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.extraSmall,
                            )
                            .padding(horizontal = MaterialTheme.spacing.space8, vertical = MaterialTheme.spacing.space4),
                    )
                }
            }

            Column(
                Modifier
                    .padding(MaterialTheme.spacing.space16)
                    .semantics(mergeDescendants = true) {},
            ) {
                Text(
                    text = eventTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                TicketInfoRow(
                    icon = Icons.Default.LocationOn,
                    text = cityText,
                    tint = contentColor,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.space8),
                )
                TicketInfoRow(
                    icon = Icons.Default.CalendarMonth,
                    text = dateText,
                    tint = contentColor,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.space4),
                )
                Text(
                    text = venueText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.space4, start = 24.dp),
                )
                TicketInfoRow(
                    icon = Icons.Default.ConfirmationNumber,
                    text = ticketTypeName,
                    tint = if (isCancelled) contentColor else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.space12),
                )
            }

            TicketPerforation()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.space16),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (isCancelled) {
                    Icon(
                        imageVector = Icons.Default.EventBusy,
                        contentDescription = cancelledLabel,
                        tint = contentColor,
                        modifier = Modifier.padding(bottom = MaterialTheme.spacing.space4),
                    )
                    Text(
                        text = cancelledLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                    )
                } else {
                    // Placeholder do QR. Em produção, renderize um bitmap a partir de qrCodeContent.
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = stringResource(R.string.content_desc_qr_for_event, eventTitle),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(56.dp)
                            .padding(bottom = MaterialTheme.spacing.space4),
                    )
                    Text(
                        text = qrCodeContent,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                SecondaryButton(
                    text = stringResource(R.string.action_view_ticket_card),
                    onClick = onViewTicketClick,
                    icon = Icons.Default.QrCode2,
                    accessibilityLabel = stringResource(R.string.content_desc_view_ticket_for, eventTitle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = MaterialTheme.spacing.space16),
                )

                if (!isCancelled && onCancelClick != null) {
                    SecondaryButton(
                        text = stringResource(R.string.action_cancel_ticket),
                        onClick = onCancelClick,
                        icon = Icons.Default.Cancel,
                        loading = isCancelling,
                        accessibilityLabel = stringResource(R.string.content_desc_cancel_ticket_for, eventTitle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = MaterialTheme.spacing.space8),
                    )
                }
            }
        }
    }
}

@Composable
private fun TicketInfoRow(
    icon: ImageVector,
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = MaterialTheme.spacing.space8),
        )
    }
}

/**
 * Picote do canhoto: notches circulares nas bordas (cor de fundo do Scaffold, "recortando"
 * visualmente o card) + linha tracejada — o detalhe que faz o card parecer um ingresso real.
 */
@Composable
private fun TicketPerforation(modifier: Modifier = Modifier) {
    val scaffoldBackground = MaterialTheme.colorScheme.background
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    Box(modifier = modifier.fillMaxWidth().height(16.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
        ) {
            drawLine(
                color = lineColor,
                start = Offset(20.dp.toPx(), size.height / 2f),
                end = Offset(size.width - 20.dp.toPx(), size.height / 2f),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(16.dp)
                .clip(CircleShape)
                .background(scaffoldBackground),
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(16.dp)
                .clip(CircleShape)
                .background(scaffoldBackground),
        )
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
            isCancelled = false,
            onViewTicketClick = {},
            onCancelClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketCardCancelledPreview() {
    EventTicketsTheme {
        TicketCard(
            eventTitle = "Stand-up Comedy Night",
            ticketTypeName = "Inteira",
            dateText = "sexta, 18 de julho de 2025 · 20:00",
            cityText = "São Paulo, SP",
            venueText = "Teatro Municipal",
            qrCodeContent = "TCKT:def456:xyz",
            isCancelled = true,
            onViewTicketClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
