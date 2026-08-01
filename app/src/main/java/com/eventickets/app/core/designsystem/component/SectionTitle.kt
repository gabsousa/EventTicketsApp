package com.eventickets.app.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme

/**
 * Título de seção reutilizado em qualquer tela que precise de um cabeçalho de bloco
 * ("Em destaque", "Ingressos", "Dados do comprador"...). `style` tem `titleLarge` como
 * padrão (título de tela), mas aceita `titleMedium` para subseções — evita cada tela
 * reimplementar o mesmo `Text(..., style = MaterialTheme.typography.title*)`.
 */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
) {
    Text(text = text, style = style, modifier = modifier)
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
private fun SectionTitleMediumPreview() {
    EventTicketsTheme {
        SectionTitle(text = "Dados do comprador", style = MaterialTheme.typography.titleMedium)
    }
}
