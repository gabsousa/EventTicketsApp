package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.ui.accessibleHeading

/** Cabeçalho do [TicketDialog]: apenas o título "Ingresso". */
@Composable
fun TicketDialogHeader(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.ticket_dialog_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.accessibleHeading(),
    )
}

@Preview(showBackground = true)
@Composable
private fun TicketDialogHeaderPreview() {
    EventTicketsTheme {
        TicketDialogHeader(modifier = Modifier.fillMaxWidth())
    }
}
