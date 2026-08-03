package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.designsystem.theme.spacing

/**
 * Card branco com os dados do usuário (nome, e-mail e, opcionalmente, data de criação da
 * conta). `createdAtText` nulo omite essa linha por completo — nem todo provedor de
 * autenticação garante essa informação.
 */
@Composable
fun ProfileInfoCard(
    name: String,
    email: String,
    createdAtText: String?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.space24),
        ) {
            ProfileInfoRow(icon = Icons.Default.Person, label = stringResource(R.string.label_name), value = name)
            Spacer(Modifier.height(MaterialTheme.spacing.space24))
            ProfileInfoRow(icon = Icons.Default.Email, label = stringResource(R.string.label_email), value = email)
            if (createdAtText != null) {
                Spacer(Modifier.height(MaterialTheme.spacing.space24))
                ProfileInfoRow(
                    icon = Icons.Default.CalendarMonth,
                    label = stringResource(R.string.label_created_at),
                    value = createdAtText,
                )
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.padding(start = MaterialTheme.spacing.space16)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileInfoCardPreview() {
    EventTicketsTheme {
        ProfileInfoCard(
            name = "Ana Beatriz Silva",
            email = "ana.silva@email.com",
            createdAtText = "10 de março de 2024",
            modifier = Modifier.padding(MaterialTheme.spacing.space16),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileInfoCardNoDatePreview() {
    EventTicketsTheme {
        ProfileInfoCard(
            name = "Ana Beatriz Silva",
            email = "ana.silva@email.com",
            createdAtText = null,
            modifier = Modifier.padding(MaterialTheme.spacing.space16),
        )
    }
}
