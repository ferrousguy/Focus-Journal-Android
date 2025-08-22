package io.adapty.focusjournal.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.adapty.focusjournal.ui.screen.*
import io.adapty.focusjournal.viewmodel.ProfileManager

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object History : Screen("history")
    object Paywall : Screen("paywall")
}

@Composable
fun FocusJournalNavigation(
    profileManager: ProfileManager,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                profileManager = profileManager,
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                },
                onShowPaywall = {
                    navController.navigate(Screen.Paywall.route)
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                profileManager = profileManager,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Paywall.route) {
            PaywallScreen(
                profileManager = profileManager,
                onDismiss = {
                    navController.popBackStack()
                },
                onPurchaseSuccess = {
                    navController.popBackStack()
                    navController.navigate("history")
                }
            )
        }
    }
}