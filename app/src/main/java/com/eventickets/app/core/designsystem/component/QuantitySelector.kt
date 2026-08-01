package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme

/**
 * Seletor de quantidade (stepper). Stateless: valor + limites vêm de fora; toda regra de
 * "pode incrementar/decrementar" é aplicada pela ViewModel via callbacks.
 */
@Composable
fun QuantitySelector(
    quantity: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    canIncrement: Boolean = true,
    canDecrement: Boolean = quantity > 0,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledIconButton(
            onClick = onDecrement,
            enabled = canDecrement,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(Icons.Default.Remove, contentDescription = "Remover um")
        }

        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 24.dp),
        )

        FilledIconButton(
            onClick = onIncrement,
            enabled = canIncrement,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Adicionar um")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuantitySelectorPreview() {
    EventTicketsTheme {
        QuantitySelector(quantity = 2, onIncrement = {}, onDecrement = {})
    }
}
