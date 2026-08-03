package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme

/**
 * Par rótulo/valor somente leitura, usado dentro de [BuyerInfoCard] (e reutilizável em
 * qualquer outro card de dados read-only do checkout).
 */
@Composable
fun BuyerInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BuyerInfoRowPreview() {
    EventTicketsTheme {
        BuyerInfoRow(label = "E-mail", value = "ana.silva@email.com")
    }
}
