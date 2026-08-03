package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.ui.accessibleHeading

/**
 * Título de seção reutilizado em qualquer tela que precise de um cabeçalho de bloco
 * ("Em destaque", "Ingressos", "Dados do comprador"...). `style` tem `titleLarge` como
 * padrão (título de tela), mas aceita `titleMedium` para subseções — evita cada tela
 * reimplementar o mesmo `Text(..., style = MaterialTheme.typography.title*)`.
 *
 * `trailingText` (opcional) adiciona um link à direita, como "Ver todos" — continua sendo
 * o mesmo componente, apenas com um slot a mais, então nenhuma tela precisa de um novo
 * composable só para esse link.
 */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    trailingText: String? = null,
    onTrailingClick: () -> Unit = {},
) {
    if (trailingText == null) {
        Text(text = text, style = style, modifier = modifier.accessibleHeading())
        return
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = text, style = style, modifier = Modifier.accessibleHeading())
        Text(
            text = trailingText,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .wrapContentWidth()
                .clickable(
                    onClickLabel = trailingText,
                    role = Role.Button,
                    onClick = onTrailingClick,
                ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SectionTitlePreview() {
    EventTicketsTheme {
        SectionTitle(text = "Em destaque")
    }
}

@Preview(showBackground = true)
@Composable
private fun SectionTitleWithTrailingPreview() {
    EventTicketsTheme {
        SectionTitle(text = "Próximos eventos", trailingText = "Ver todos", onTrailingClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SectionTitleMediumPreview() {
    EventTicketsTheme {
        SectionTitle(text = "Dados do comprador", style = MaterialTheme.typography.titleMedium)
    }
}
