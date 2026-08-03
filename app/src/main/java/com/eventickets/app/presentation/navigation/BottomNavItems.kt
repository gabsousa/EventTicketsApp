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
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.eventickets.app.R
import com.eventickets.app.core.designsystem.component.BottomNavItem

/** Os quatro destinos fixos da Bottom Navigation, na ordem em que aparecem na barra. */
@Composable
fun bottomNavItems() = listOf(
    BottomNavItem(
        route = Destinations.HOME,
        label = stringResource(R.string.nav_home),
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
    ),
    BottomNavItem(
        route = Destinations.SEARCH,
        label = stringResource(R.string.nav_search),
        icon = Icons.Outlined.Search,
        selectedIcon = Icons.Filled.Search,
    ),
    BottomNavItem(
        route = Destinations.TICKETS,
        label = stringResource(R.string.nav_tickets),
        icon = Icons.Outlined.ConfirmationNumber,
        selectedIcon = Icons.Filled.ConfirmationNumber,
    ),
    BottomNavItem(
        route = Destinations.PROFILE,
        label = stringResource(R.string.nav_profile),
        icon = Icons.Outlined.Person,
        selectedIcon = Icons.Filled.Person,
    ),
)
