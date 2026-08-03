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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.accessibleStatus

/**
 * QR Code do ingresso, o principal destaque visual do [TicketDialog]. Reaproveita exatamente
 * o `qrCodeContent` já salvo na [com.eventickets.app.domain.model.Purchase] — nunca gera um
 * código novo. Três estados: carregando (skeleton), conteúdo ausente/inválido (erro amigável)
 * ou o QR Code com a legenda de apresentação na entrada do evento. Quando o ingresso está
 * cancelado ([isCancelled]), o QR Code permanece visível porém desativado — acinzentado, com
 * um selo "Cancelado" sobreposto — em vez de gerar um código que não seria mais aceito na entrada.
 */
@Composable
fun TicketQRCode(
    qrCodeContent: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    isCancelled: Boolean = false,
    size: Dp = 220.dp,
    eventTitle: String? = null,
) {
    val qrDescription = if (eventTitle != null) {
        stringResource(R.string.content_desc_qr_for_event, eventTitle)
    } else {
        stringResource(R.string.content_desc_qr_generic)
    }
    when {
        isLoading -> SkeletonBox(
            modifier = modifier
                .size(size)
                .accessibleStatus(stringResource(R.string.content_desc_loading_qr)),
            cornerRadius = 16.dp,
        )

        qrCodeContent.isBlank() -> ErrorView(
            message = stringResource(R.string.ticket_qr_unavailable),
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
                    contentDescription = qrDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(size * 0.6f)
                        .alpha(if (isCancelled) 0.25f else 1f),
                )
                if (isCancelled) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.error,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = MaterialTheme.spacing.space12, vertical = MaterialTheme.spacing.space4),
                    ) {
                        Text(
                            text = stringResource(R.string.ticket_cancelled_badge),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
            Text(
                text = qrCodeContent,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = MaterialTheme.spacing.space8)
                    .alpha(if (isCancelled) 0.4f else 1f),
            )
            Text(
                text = if (isCancelled) {
                    stringResource(R.string.ticket_qr_cancelled_notice)
                } else {
                    stringResource(R.string.ticket_qr_present_notice)
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (isCancelled) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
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

@Preview(showBackground = true)
@Composable
private fun TicketQRCodeCancelledPreview() {
    EventTicketsTheme {
        TicketQRCode(
            qrCodeContent = "PURCHASE:abc123:xyz",
            isCancelled = true,
            modifier = Modifier.padding(MaterialTheme.spacing.space16),
        )
    }
}
