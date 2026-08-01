package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing

/**
 * Cabeçalho reutilizável usado no topo das abas (Home/Search/Tickets) no lugar de uma
 * TopAppBar. Exibe apenas a cidade selecionada e notifica o clique — quem decide o que
 * fazer (abrir o CityPicker) é a tela/ViewModel, nunca este componente.
 */
@Composable
fun FilterHeader(
    cityName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = MaterialTheme.spacing.md, vertical = MaterialTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.LocationOn, contentDescription = null)
            Text(
                text = cityName,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = MaterialTheme.spacing.xs),
            )
            Icon(Icons.Default.ArrowDropDown, contentDescription = "Selecionar cidade")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterHeaderPreview() {
    EventTicketsTheme {
        FilterHeader(cityName = "São Paulo, SP", onClick = {})
    }
}
