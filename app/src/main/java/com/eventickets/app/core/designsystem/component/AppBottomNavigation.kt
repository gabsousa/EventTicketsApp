package com.eventickets.app.core.designsystem.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.theme.BottomNavigationShape
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme
import com.eventickets.app.core.ui.accessibleSelection

/**
 * Um item do rodapé de navegação: rota (usada para destacar seleção), rótulo e os dois
 * ícones exigidos por um Bottom Nav "moderno" — `icon` (outline) para o estado não
 * selecionado e `selectedIcon` (preenchido) para o estado selecionado.
 */
data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

/**
 * Bottom Navigation do Design System. Stateless: recebe os itens, a rota atual e um
 * callback de clique — não conhece NavController nem telas específicas.
 *
 * Visual: fundo branco com cantos superiores arredondados (24dp) "flutuando" sobre uma
 * sombra leve, ícone outline quando não selecionado / preenchido quando selecionado, e uma
 * pílula azul (o indicador padrão do Material 3 [NavigationBarItem], que já anima sozinho ao
 * trocar de aba) atrás do item selecionado.
 */
@Composable
fun AppBottomNavigation(
    items: List<BottomNavItem>,
    currentRoute: String?,
    onItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = BottomNavigationShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            tonalElevation = 0.dp,
            windowInsets = NavigationBarDefaults.windowInsets,
        ) {
            items.forEach { item ->
                val selected = item.route == currentRoute
                NavigationBarItem(
                    selected = selected,
                    onClick = { onItemClick(item) },
                    modifier = Modifier.accessibleSelection(
                        label = stringResource(R.string.content_desc_tab, item.label),
                        isSelected = selected,
                    ),
                    icon = {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.icon,
                            contentDescription = null,
                        )
                    },
                    label = { Text(item.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppBottomNavigationPreview() {
    val items = listOf(
        BottomNavItem("home", "Home", icon = Icons.Outlined.Home, selectedIcon = Icons.Filled.Home),
        BottomNavItem("search", "Buscar", icon = Icons.Outlined.Search, selectedIcon = Icons.Filled.Search),
        BottomNavItem(
            "tickets",
            "Ingressos",
            icon = Icons.Outlined.ConfirmationNumber,
            selectedIcon = Icons.Filled.ConfirmationNumber,
        ),
    )
    EventTicketsTheme {
        AppBottomNavigation(items = items, currentRoute = "home", onItemClick = {})
    }
}
