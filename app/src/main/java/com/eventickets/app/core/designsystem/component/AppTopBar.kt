package com.eventickets.app.core.designsystem.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.ui.accessibleButton
import com.eventickets.app.core.ui.accessibleHeading

/**
 * TopBar padrão. Recebe apenas dados + callbacks; não conhece navegação nem ViewModel.
 * `onNavigateBack` nulo esconde o botão de voltar (telas raiz).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    TopAppBar(
        modifier = modifier,
        title = { Text(text = title, modifier = Modifier.accessibleHeading()) },
        navigationIcon = {
            if (onNavigateBack != null) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.accessibleButton(stringResource(R.string.action_back)),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                    )
                }
            }
        },
        actions = { actions() },
    )
}

@Preview
@Composable
private fun AppTopBarPreview() {
    EventTicketsTheme {
        AppTopBar(title = "Detalhes", onNavigateBack = {})
    }
}
