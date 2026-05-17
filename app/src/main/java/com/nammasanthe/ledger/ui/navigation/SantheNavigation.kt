package com.nammasanthe.ledger.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nammasanthe.ledger.ui.screens.home.HomeScreen
import com.nammasanthe.ledger.ui.screens.customer.CustomerDetailScreen
import com.nammasanthe.ledger.ui.screens.summary.DailySummaryScreen
import com.nammasanthe.ledger.ui.screens.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object CustomerDetail : Screen("customer/{customerId}") {
        fun createRoute(customerId: Int) = "customer/$customerId"
    }
    object DailySummary : Screen("summary")
    object Settings : Screen("settings")
}

@Composable
fun SantheNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onCustomerClick = { customerId ->
                    navController.navigate(Screen.CustomerDetail.createRoute(customerId))
                },
                onSummaryClick = {
                    navController.navigate(Screen.DailySummary.route)
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        composable(
            route = Screen.CustomerDetail.route,
            arguments = listOf(navArgument("customerId") { type = NavType.IntType })
        ) {
            CustomerDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.DailySummary.route) {
            DailySummaryScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
