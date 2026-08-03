package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.PillShape
import com.eventickets.app.core.designsystem.theme.spacing
import com.eventickets.app.core.ui.accessibleButton

/**
 * Cabeçalho reutilizável usado no topo das abas (Home/Search/Tickets) no lugar de uma
 * TopAppBar. Exibe apenas a cidade selecionada e notifica o clique — quem decide o que
 * fazer (abrir o CityPicker) é a tela/ViewModel, nunca este componente.
 *
 * Larguras: só o conteúdo (pílula) — quem chama é responsável por centralizar
 * horizontalmente (ex.: dentro de um `Box(contentAlignment = Alignment.TopCenter)`).
 */
@Composable
fun FilterHeader(
    cityName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.accessibleButton(stringResource(R.string.content_desc_select_city, cityName)),
        shape = PillShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.space16,
                vertical = MaterialTheme.spacing.space12,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.space8),
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = cityName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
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
