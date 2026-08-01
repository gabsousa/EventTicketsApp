package com.eventickets.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import com.eventickets.app.core.designsystem.component.BottomNavItem

/** Os três destinos fixos da Bottom Navigation, na ordem em que aparecem na barra. */
val bottomNavItems = listOf(
    BottomNavItem(route = Destinations.HOME, label = "Home", icon = Icons.Default.Home),
    BottomNavItem(route = Destinations.SEARCH, label = "Buscar", icon = Icons.Default.Search),
    BottomNavItem(route = Destinations.TICKETS, label = "Ingressos", icon = Icons.Default.ConfirmationNumber),
)
