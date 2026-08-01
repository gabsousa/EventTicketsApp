package com.eventickets.app.core.designsystem.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.eventickets.app.core.designsystem.theme.EventTicketsTheme

/** Um item do rodapé de navegação: rota (usada para destacar seleção), rótulo e ícone. */
data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

/**
 * Bottom Navigation do Design System. Stateless: recebe os itens, a rota atual e um
 * callback de clique — não conhece NavController nem telas específicas.
 */
@Composable
fun AppBottomNavigation(
    items: List<BottomNavItem>,
    currentRoute: String?,
    onItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        items.forEach { item ->
            NavigationBarItem(
                selected = item.route == currentRoute,
                onClick = { onItemClick(item) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppBottomNavigationPreview() {
    val items = listOf(
        BottomNavItem("home", "Home", Icons.Default.Home),
        BottomNavItem("search", "Buscar", Icons.Default.Search),
        BottomNavItem("tickets", "Ingressos", Icons.Default.ConfirmationNumber),
    )
    EventTicketsTheme {
        AppBottomNavigation(items = items, currentRoute = "home", onItemClick = {})
    }
}
