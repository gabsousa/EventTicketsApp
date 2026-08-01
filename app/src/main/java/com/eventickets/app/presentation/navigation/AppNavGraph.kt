package com.eventickets.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eventickets.app.presentation.citypicker.CityPickerRoute
import com.eventickets.app.presentation.eventdetails.EventDetailsRoute
import com.eventickets.app.presentation.home.HomeRoute
import com.eventickets.app.presentation.payment.PaymentRoute
import com.eventickets.app.presentation.search.SearchRoute
import com.eventickets.app.presentation.ticket.TicketRoute

/**
 * Grafo de navegação único do app. É o ÚNICO lugar que conhece o [NavHostController];
 * cada tela recebe apenas callbacks de navegação (ex.: `onOpenEvent`), permanecendo
 * desacoplada da biblioteca de navegação e facilmente testável/previewável.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = Destinations.HOME) {

        composable(Destinations.HOME) {
            HomeRoute(
                onOpenEvent = { navController.navigate(Destinations.eventDetails(it)) },
                onOpenSearch = { navController.navigate(Destinations.SEARCH) },
                onOpenCityPicker = { navController.navigate(Destinations.CITY_PICKER) },
                onOpenTickets = { navController.navigate(Destinations.TICKETS) },
            )
        }

        composable(Destinations.SEARCH) {
            SearchRoute(
                onOpenEvent = { navController.navigate(Destinations.eventDetails(it)) },
                onNavigateBack = navController::popBackStack,
            )
        }

        composable(Destinations.CITY_PICKER) {
            CityPickerRoute(onNavigateBack = navController::popBackStack)
        }

        composable(Destinations.TICKETS) {
            TicketRoute(onNavigateBack = navController::popBackStack)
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
                onOpenTickets = {
                    navController.navigate(Destinations.TICKETS) {
                        // Após comprar, volta à Home ao sair de "Meus ingressos".
                        popUpTo(Destinations.HOME)
                    }
                },
            )
        }
    }
}
