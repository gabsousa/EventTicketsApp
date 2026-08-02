package com.eventickets.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import com.eventickets.app.core.designsystem.component.BottomNavItem

/** Os quatro destinos fixos da Bottom Navigation, na ordem em que aparecem na barra. */
val bottomNavItems = listOf(
    BottomNavItem(
        route = Destinations.HOME,
        label = "Home",
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
    ),
    BottomNavItem(
        route = Destinations.SEARCH,
        label = "Buscar",
        icon = Icons.Outlined.Search,
        selectedIcon = Icons.Filled.Search,
    ),
    BottomNavItem(
        route = Destinations.TICKETS,
        label = "Ingressos",
        icon = Icons.Outlined.ConfirmationNumber,
        selectedIcon = Icons.Filled.ConfirmationNumber,
    ),
    BottomNavItem(
        route = Destinations.PROFILE,
        label = "Perfil",
        icon = Icons.Outlined.Person,
        selectedIcon = Icons.Filled.Person,
    ),
)
