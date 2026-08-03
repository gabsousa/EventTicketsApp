package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing

/**
 * Card somente leitura com os dados do comprador (usuário autenticado): avatar, nome e
 * e-mail. Usado na tela de pagamento no lugar do antigo campo de e-mail digitável — a compra
 * é sempre vinculada ao usuário logado, nunca a um e-mail informado manualmente.
 */
@Composable
fun BuyerInfoCard(
    name: String,
    email: String,
    photoUrl: String?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.space16),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BuyerAvatar(name = name, photoUrl = photoUrl)
            Column(modifier = Modifier.padding(start = MaterialTheme.spacing.space16)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                BuyerInfoRow(
                    label = stringResource(R.string.label_email),
                    value = email,
                    modifier = Modifier.padding(top = MaterialTheme.spacing.space4),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BuyerInfoCardPreview() {
    EventTicketsTheme {
        BuyerInfoCard(
            name = "Ana Beatriz Silva",
            email = "ana.silva@email.com",
            photoUrl = null,
            modifier = Modifier.padding(MaterialTheme.spacing.space16),
        )
    }
}
