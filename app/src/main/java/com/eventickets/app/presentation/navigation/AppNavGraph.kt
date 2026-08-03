package com.eventickets.app.presentation.navigation

import android.os.SystemClock
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.eventickets.app.domain.session.SessionManager
import com.eventickets.app.presentation.citypicker.CityPickerRoute
import com.eventickets.app.presentation.eventdetails.EventDetailsRoute
import com.eventickets.app.presentation.home.HomeRoute
import com.eventickets.app.presentation.login.LoginRoute
import com.eventickets.app.presentation.payment.PaymentRoute
import com.eventickets.app.presentation.profile.ProfileRoute
import com.eventickets.app.presentation.purchasesuccess.PurchaseSuccessRoute
import com.eventickets.app.presentation.register.RegisterRoute
import com.eventickets.app.presentation.search.SearchRoute
import com.eventickets.app.presentation.ticket.TicketRoute
import org.koin.compose.koinInject

/**
 * Grafo de navegação único do app. É o ÚNICO lugar que conhece o [NavHostController];
 * cada tela recebe apenas callbacks de navegação (ex.: `onOpenEvent`), permanecendo
 * desacoplada da biblioteca de navegação e facilmente testável/previewável.
 *
 * A Bottom Navigation também vive aqui: fica visível somente quando a rota atual é uma
 * das quatro abas ([bottomNavItems]: Home, Search, Tickets, Profile) e é omitida nas telas
 * secundárias (CityPicker, EventDetails, Payment, PurchaseSuccess, Login). Trocar de aba usa
 * popUpTo(startDestination, inclusive=false) + launchSingleTop para sempre voltar a uma
 * pilha [Home, aba] limpa — sem saveState/restoreState, que dependem de sub-grafos por aba
 * (não é o caso aqui: todas as rotas, incluindo as secundárias, vivem no mesmo grafo flat).
 *
 * Login não é uma aba: só é alcançado quando o Profile detecta ausência de sessão ou após um
 * logout confirmado, sempre limpando o grafo inteiro (`popUpTo(graph.id) { inclusive = true }`)
 * para que o botão voltar não retorne ao app. Um login bem-sucedido faz o caminho inverso,
 * removendo o Login da pilha ao empurrar Home.
 *
 * Toda navegação "para frente" usa `launchSingleTop` (quando empilha uma aba/tela já
 * conhecida) — dois toques rápidos no mesmo botão não empilham a mesma tela duas vezes.
 * `popBackStack()` é diferente: dois `popBackStack()` disparados em sequência muito rápida
 * (duplo toque no botão voltar) são uma condição de corrida real da Navigation Compose — o
 * segundo pode rodar sobre um snapshot do back stack anterior ao primeiro e remover UMA
 * ENTRADA A MAIS (inclusive o próprio Home). Por isso só as chamadas de voltar passam por
 * [guardedPop], que ignora um segundo pop disparado a menos de 500ms do anterior.
 *
 * IMPORTANTE: [guardedPop] NÃO deve envolver `navigate()` — uma troca de aba seguida de um
 * redirecionamento automático (ex.: Profile → Login quando não há sessão) são duas navegações
 * legítimas e distintas que podem acontecer a poucos milissegundos uma da outra; debounce-las
 * juntas com o mesmo cronômetro do pop já causou uma regressão real (o redirecionamento para
 * Login era descartado silenciosamente).
 *
 * Sessão revogada por fora do app (ex.: conta apagada direto no Firebase Console): o próprio
 * Firebase Authentication detecta isso numa tentativa de renovar o token e faz um logout local
 * automático — sem isso, o app continuaria "logado" mostrando telas vazias indefinidamente. O
 * [SessionManager.observeAuthState] é observado aqui, no topo do grafo, e uma transição de
 * autenticado -> não-autenticado (nunca o estado inicial, que é navegação normal para
 * Home/Search sem sessão) redireciona para Login do mesmo jeito que um logout manual.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    sessionManager: SessionManager = koinInject(),
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val bottomNavItems = bottomNavItems()
    val showBottomBar = bottomNavItems.any { it.route == currentRoute }
    val lastPopAtMs = remember { LongArray(1) }
    var wasAuthenticated by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(Unit) {
        sessionManager.observeAuthState().collect { isAuthenticated ->
            val previous = wasAuthenticated
            wasAuthenticated = isAuthenticated
            val sessionJustDied = previous == true && !isAuthenticated
            val alreadyOnAuthScreen = currentRoute == Destinations.LOGIN || currentRoute == Destinations.REGISTER
            if (sessionJustDied && !alreadyOnAuthScreen) {
                navController.navigate(Destinations.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    fun guardedPop() {
        val now = SystemClock.uptimeMillis()
        if (now - lastPopAtMs[0] < POP_DEBOUNCE_MS) return
        lastPopAtMs[0] = now
        navController.popBackStack()
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavigation(
                    items = bottomNavItems,
                    currentRoute = currentRoute,
                    onItemClick = { item ->
                        if (item.route != currentRoute) {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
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
                    onOpenEvent = { id ->
                        navController.navigate(Destinations.eventDetails(id)) { launchSingleTop = true }
                    },
                    onOpenCityPicker = {
                        navController.navigate(Destinations.CITY_PICKER) { launchSingleTop = true }
                    },
                )
            }

            composable(Destinations.SEARCH) {
                SearchRoute(
                    onOpenEvent = { id ->
                        navController.navigate(Destinations.eventDetails(id)) { launchSingleTop = true }
                    },
                    onOpenCityPicker = {
                        navController.navigate(Destinations.CITY_PICKER) { launchSingleTop = true }
                    },
                )
            }

            composable(Destinations.TICKETS) {
                TicketRoute(
                    onOpenCityPicker = {
                        navController.navigate(Destinations.CITY_PICKER) { launchSingleTop = true }
                    },
                    onNavigateToLogin = {
                        // Sem sessão: mesmo padrão do Profile/Payment — limpa todo o grafo, o
                        // botão voltar não deve retornar a uma aba que exige login.
                        navController.navigate(Destinations.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                )
            }

            composable(Destinations.CITY_PICKER) {
                CityPickerRoute(onNavigateBack = ::guardedPop)
            }

            composable(
                route = Destinations.EVENT_DETAILS_ROUTE,
                arguments = listOf(navArgument(Destinations.EVENT_ID_ARG) { type = NavType.StringType }),
            ) {
                EventDetailsRoute(
                    onNavigateBack = ::guardedPop,
                    onOpenPayment = {
                        navController.navigate(Destinations.PAYMENT) { launchSingleTop = true }
                    },
                )
            }

            composable(Destinations.PAYMENT) {
                PaymentRoute(
                    onNavigateBack = ::guardedPop,
                    onOpenPurchaseSuccess = {
                        navController.navigate(Destinations.PURCHASE_SUCCESS) {
                            // Remove EventDetails e Payment do back stack: depois de uma
                            // compra concluída não faz sentido voltar para o fluxo de checkout.
                            popUpTo(Destinations.HOME)
                        }
                    },
                    onNavigateToLogin = {
                        // Sem sessão: nunca permitir iniciar uma compra sem estar autenticado.
                        // Limpa TODO o grafo, igual ao Profile — o botão voltar não deve
                        // retornar ao fluxo de checkout.
                        navController.navigate(Destinations.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                )
            }

            composable(Destinations.PURCHASE_SUCCESS) {
                PurchaseSuccessRoute(
                    onOpenTickets = {
                        navController.navigate(Destinations.TICKETS) {
                            popUpTo(Destinations.HOME)
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(Destinations.PROFILE) {
                ProfileRoute(
                    onNavigateToLogin = {
                        // Sem sessão (ou logout confirmado): limpa TODO o grafo — Home,
                        // Search, Tickets, Profile inclusive — e o Login vira a única tela
                        // na pilha. O usuário não deve conseguir voltar para dentro do app.
                        navController.navigate(Destinations.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                )
            }

            composable(Destinations.LOGIN) {
                LoginRoute(
                    onNavigateToHome = {
                        navController.navigate(Destinations.HOME) {
                            popUpTo(Destinations.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Destinations.REGISTER) { launchSingleTop = true }
                    },
                )
            }

            composable(Destinations.REGISTER) {
                RegisterRoute(
                    onNavigateToHome = {
                        // Limpa Login + Register da pilha (cadastro concluído = sessão iniciada).
                        navController.navigate(Destinations.HOME) {
                            popUpTo(Destinations.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateBack = ::guardedPop,
                )
            }
        }
    }
}

/** Janela mínima entre dois `popBackStack()` — descarta o segundo toque de um duplo clique. */
private const val POP_DEBOUNCE_MS = 500L
