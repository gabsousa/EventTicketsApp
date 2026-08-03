package com.eventickets.app.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.ui.accessibleButton

/**
 * Botões do Design System. Encapsulam altura, forma (16dp — "Botões" na identidade
 * visual), estado de carregamento e desabilitação, para que nenhuma tela precise
 * reimplementar isso (DRY).
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    accessibilityLabel: String = text,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(52.dp)
            .accessibleButton(
                label = accessibilityLabel,
                enabled = enabled && !loading,
                state = when {
                    loading -> stringResource(R.string.state_loading)
                    !enabled -> stringResource(R.string.state_disabled)
                    else -> null
                },
            ),
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.medium,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 1.dp),
    ) {
        ButtonContent(text = text, loading = loading)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
    accessibilityLabel: String = text,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .height(52.dp)
            .accessibleButton(
                label = accessibilityLabel,
                enabled = enabled && !loading,
                state = when {
                    loading -> stringResource(R.string.state_loading)
                    !enabled -> stringResource(R.string.state_disabled)
                    else -> null
                },
            ),
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.medium,
    ) {
        ButtonContent(text = text, loading = loading, icon = icon)
    }
}

@Composable
private fun ButtonContent(text: String, loading: Boolean, icon: ImageVector? = null) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrimaryButtonPreview() {
    EventTicketsTheme {
        PrimaryButton(text = "Comprar", onClick = {}, modifier = Modifier.fillMaxWidth())
    }
}

@Preview(showBackground = true)
@Composable
private fun SecondaryButtonPreview() {
    EventTicketsTheme {
        SecondaryButton(text = "Continuar", onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SecondaryButtonWithIconPreview() {
    EventTicketsTheme {
        SecondaryButton(
            text = "Visualizar ingresso",
            onClick = {},
            icon = Icons.Default.QrCode2,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SecondaryButtonLoadingPreview() {
    EventTicketsTheme {
        SecondaryButton(text = "Continuar", onClick = {}, loading = true)
    }
}
