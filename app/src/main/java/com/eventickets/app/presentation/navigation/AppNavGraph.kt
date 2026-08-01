package com.eventickets.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eventickets.app.core.designsystem.component.AppBottomNavigation
import com.eventickets.app.presentation.citypicker.CityPickerRoute
import com.eventickets.app.presentation.eventdetails.EventDetailsRoute
import com.eventickets.app.presentation.home.HomeRoute
import com.eventickets.app.presentation.payment.PaymentRoute
import com.eventickets.app.presentation.purchasesuccess.PurchaseSuccessRoute
import com.eventickets.app.presentation.search.SearchRoute
import com.eventickets.app.presentation.ticket.TicketRoute

/**
 * Grafo de navegação único do app. É o ÚNICO lugar que conhece o [NavHostController];
 * cada tela recebe apenas callbacks de navegação (ex.: `onOpenEvent`), permanecendo
 * desacoplada da biblioteca de navegação e facilmente testável/previewável.
 *
 * A Bottom Navigation também vive aqui: fica visível somente quando a rota atual é uma
 * das três abas ([bottomNavItems]) e é omitida nas telas secundárias (CityPicker,
 * EventDetails, Payment, PurchaseSuccess). Trocar de aba usa popUpTo/launchSingleTop/
 * restoreState para que Home, Search e Tickets preservem seu estado ao alternar entre si.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = bottomNavItems.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavigation(
                    items = bottomNavItems,
                    currentRoute = currentRoute,
                    onItemClick = { item ->
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.HOME,
            modifier = Modifier.padding(padding),
        ) {

            composable(Destinations.HOME) {
                HomeRoute(
                    onOpenEvent = { navController.navigate(Destinations.eventDetails(it)) },
                    onOpenCityPicker = { navController.navigate(Destinations.CITY_PICKER) },
                )
            }

            composable(Destinations.SEARCH) {
                SearchRoute(
                    onOpenEvent = { navController.navigate(Destinations.eventDetails(it)) },
                    onOpenCityPicker = { navController.navigate(Destinations.CITY_PICKER) },
                )
            }

            composable(Destinations.TICKETS) {
                TicketRoute(
                    onOpenCityPicker = { navController.navigate(Destinations.CITY_PICKER) },
                )
            }

            composable(Destinations.CITY_PICKER) {
                CityPickerRoute(onNavigateBack = navController::popBackStack)
            }

            composable(
                route = Destinations.EVENT_DETAILS_ROUTE,
                arguments = listOf(navArgument(Destinations.EVENT_ID_ARG) { type = NavType.StringType }),
            ) {
                EventDetailsRoute(
                    onNavigateBack = navController::popBackStack,
                    onOpenPayment = { navController.navigate(Destinations.PAYMENT) },
                )
            }

            composable(Destinations.PAYMENT) {
                PaymentRoute(
                    onNavigateBack = navController::popBackStack,
                    onOpenPurchaseSuccess = {
                        navController.navigate(Destinations.PURCHASE_SUCCESS) {
                            // Remove EventDetails e Payment do back stack: depois de uma
                            // compra concluída não faz sentido voltar para o fluxo de checkout.
                            popUpTo(Destinations.HOME)
                        }
                    },
                )
            }

            composable(Destinations.PURCHASE_SUCCESS) {
                PurchaseSuccessRoute(
                    onOpenTickets = {
                        navController.navigate(Destinations.TICKETS) {
                            popUpTo(Destinations.HOME)
                        }
                    },
                )
            }
        }
    }
}
