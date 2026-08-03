package com.eventickets.app.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import kotlinx.coroutines.delay

/**
 * Dialog customizado com o ingresso completo, aberto sobre a tela "Meus ingressos" (nunca uma
 * navegação — fechar sempre retorna exatamente para a lista, preservando o scroll). Compõe
 * [TicketDialogHeader], [TicketInfoSection] e [TicketQRCode] — o QR Code é sempre o
 * `qrCodeContent` já salvo na compra, nunca gerado de novo.
 *
 * Fecha ao tocar fora, ao pressionar voltar (comportamento padrão de [Dialog]) ou ao tocar em
 * "Fechar" — os três caminhos passam por [dismiss], que anima a saída antes de chamar
 * [onDismiss] (é [onDismiss] quem efetivamente remove o Dialog da composição, no chamador).
 */
@Composable
fun TicketDialog(
    eventTitle: String,
    cityText: String,
    venueText: String,
    dateTimeText: String,
    quantityText: String,
    qrCodeContent: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isCancelled: Boolean = false,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    LaunchedEffect(visible) {
        if (!visible) {
            delay(EXIT_ANIMATION_MS)
            onDismiss()
        }
    }

    fun dismiss() {
        visible = false
    }

    Dialog(
        onDismissRequest = ::dismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(ENTER_ANIMATION_MS.toInt())) +
                scaleIn(tween(ENTER_ANIMATION_MS.toInt()), initialScale = 0.9f),
            exit = fadeOut(tween(EXIT_ANIMATION_MS.toInt())) +
                scaleOut(tween(EXIT_ANIMATION_MS.toInt()), targetScale = 0.9f),
        ) {
            Surface(
                modifier = modifier.fillMaxWidth(0.9f),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TicketDialogHeader(modifier = Modifier.fillMaxWidth())
                    TicketInfoSection(
                        eventTitle = eventTitle,
                        cityText = cityText,
                        venueText = venueText,
                        dateTimeText = dateTimeText,
                        quantityText = quantityText,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.space24),
                    )
                    TicketQRCode(
                        qrCodeContent = qrCodeContent,
                        eventTitle = eventTitle,
                        isCancelled = isCancelled,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.space24),
                    )
                    PrimaryButton(
                        text = stringResource(R.string.action_close),
                        onClick = ::dismiss,
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .padding(top = MaterialTheme.spacing.space24),
                    )
                }
            }
        }
    }
}

private const val ENTER_ANIMATION_MS = 220L
private const val EXIT_ANIMATION_MS = 160L

@Preview(showBackground = true)
@Composable
private fun TicketDialogPreview() {
    EventTicketsTheme {
        TicketDialog(
            eventTitle = "Festival de Verão",
            cityText = "São Paulo, SP",
            venueText = "Allianz Parque",
            dateTimeText = "sábado, 12 de agosto de 2026 · 21:00",
            quantityText = "2 ingressos",
            qrCodeContent = "PURCHASE:abc123:xyz",
            onDismiss = {},
        )
    }
}
