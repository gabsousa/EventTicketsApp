package com.eventickets.app.core.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    modifier: Modifier = Modifier,
    dismissText: String? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmText, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = dismissText?.let {
            { TextButton(onClick = onDismiss) { Text(it, style = MaterialTheme.typography.labelLarge) } }
        },
    )
}

@Preview(showBackground = true)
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
