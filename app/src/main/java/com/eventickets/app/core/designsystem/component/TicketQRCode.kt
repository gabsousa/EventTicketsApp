package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing

/**
 * QR Code do ingresso, o principal destaque visual do [TicketDialog]. Reaproveita exatamente
 * o `qrCodeContent` já salvo na [com.eventickets.app.domain.model.Purchase] — nunca gera um
 * código novo. Três estados: carregando (skeleton), conteúdo ausente/inválido (erro amigável)
 * ou o QR Code com a legenda de apresentação na entrada do evento.
 */
@Composable
fun TicketQRCode(
    qrCodeContent: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    size: Dp = 220.dp,
) {
    when {
        isLoading -> SkeletonBox(modifier = modifier.size(size), cornerRadius = 16.dp)

        qrCodeContent.isBlank() -> ErrorView(
            message = "QR Code indisponível para este ingresso.",
            modifier = modifier.size(size),
        )

        else -> Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = "QR Code do ingresso",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(size * 0.6f),
                )
            }
            Text(
                text = qrCodeContent,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = MaterialTheme.spacing.space8),
            )
            Text(
                text = "Apresente este QR Code na entrada do evento.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = MaterialTheme.spacing.space8)
                    .fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketQRCodePreview() {
    EventTicketsTheme {
        TicketQRCode(
            qrCodeContent = "PURCHASE:abc123:xyz",
            modifier = Modifier.padding(MaterialTheme.spacing.space16),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketQRCodeLoadingPreview() {
    EventTicketsTheme {
        TicketQRCode(
            qrCodeContent = "",
            isLoading = true,
            modifier = Modifier.padding(MaterialTheme.spacing.space16),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TicketQRCodeInvalidPreview() {
    EventTicketsTheme {
        TicketQRCode(
            qrCodeContent = "",
            modifier = Modifier.padding(MaterialTheme.spacing.space16),
        )
    }
}
