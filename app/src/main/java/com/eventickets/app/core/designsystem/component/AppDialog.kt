package com.eventickets.app.core.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme

/**
 * Diálogo padrão do app. Confirmação opcional + ação de dispensar.
 * Totalmente controlado por parâmetros/callbacks.
 */
@Composable
fun AppDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmText) }
        },
        dismissButton = dismissText?.let {
            { TextButton(onClick = onDismiss) { Text(it) } }
        },
    )
}

@Preview
@Composable
private fun AppDialogPreview() {
    EventTicketsTheme {
        AppDialog(
            title = "Pagamento aprovado",
            message = "Seus ingressos já estão disponíveis em Meus ingressos.",
            confirmText = "Ver ingressos",
            dismissText = "Fechar",
            onConfirm = {},
            onDismiss = {},
        )
    }
}
