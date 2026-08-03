package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.accessibleButton
import com.eventickets.app.core.ui.accessibleStatus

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
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space12),
    ) {
        FilledIconButton(
            onClick = onDecrement,
            enabled = canDecrement,
            modifier = Modifier
                .size(48.dp)
                .accessibleButton(
                    label = stringResource(R.string.content_desc_remove_ticket),
                    enabled = canDecrement,
                    state = if (canDecrement) null else stringResource(R.string.state_disabled),
                ),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                contentColor = MaterialTheme.colorScheme.primary,
            ),
        ) {
            Icon(Icons.Default.Remove, contentDescription = null)
        }

        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(min = 32.dp)
                .accessibleStatus(stringResource(R.string.content_desc_selected_quantity, quantity)),
        )

        FilledIconButton(
            onClick = onIncrement,
            enabled = canIncrement,
            modifier = Modifier
                .size(48.dp)
                .accessibleButton(
                    label = stringResource(R.string.content_desc_add_ticket),
                    enabled = canIncrement,
                    state = if (canIncrement) null else stringResource(R.string.state_disabled),
                ),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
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
