package com.eventickets.app.core.designsystem.component

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.set
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.accessibleStatus
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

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
    val qrImageSizePx = with(LocalDensity.current) { (size * 0.85f).roundToPx() }
    val qrBitmap = remember(qrCodeContent, qrImageSizePx) {
        qrCodeContent.takeIf { it.isNotBlank() }
            ?.let { content -> runCatching { generateQrBitmap(content, qrImageSizePx) }.getOrNull() }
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
                val bitmap = qrBitmap
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = qrDescription,
                        modifier = Modifier
                            .size(size * 0.85f)
                            .alpha(if (isCancelled) 0.25f else 1f),
                    )
                } else {
                    // Fallback raríssimo (falha da geração do QR) — mantém alguma indicação
                    // visual de "ingresso"; o texto abaixo já mostra o código para apresentação
                    // manual na entrada mesmo sem o QR renderizado.
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = qrDescription,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(size * 0.6f)
                            .alpha(if (isCancelled) 0.25f else 1f),
                    )
                }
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

/**
 * Gera a matriz de módulos do QR via ZXing e converte para [Bitmap] pixel a pixel — não existe
 * um Composable de QR nativo, então exibir em Compose exige uma imagem já rasterizada.
 * Preto/branco puro (RGB_565, sem alpha) é suficiente para leitura por qualquer leitor de QR.
 */
private fun generateQrBitmap(content: String, sizePx: Int): Bitmap {
    val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
    return Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565).apply {
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                this[x, y] = if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE
            }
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
