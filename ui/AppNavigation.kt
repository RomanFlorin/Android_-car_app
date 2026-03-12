package com.example.exam26a.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class Screen(val route: String) {
    object LogList : Screen("list")
    object LogDetail : Screen("detail/{id}") {
        fun createRoute(id: Int) = "detail/$id"
    }
    object AddLog : Screen("add")
    object Analytics : Screen("analytics")
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    mainViewModel: MainViewModel,
    analyticsViewModel: AnalyticsViewModel
) {
    NavHost(navController = navController, startDestination = Screen.LogList.route) {
        composable(Screen.LogList.route) {
            LogListScreen(
                viewModel = mainViewModel,
                onLogClick = { id -> navController.navigate(Screen.LogDetail.createRoute(id)) },
                onAddClick = { navController.navigate(Screen.AddLog.route) },
                onAnalyticsClick = { navController.navigate(Screen.Analytics.route) }
            )
        }
        composable(
            route = Screen.LogDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            LogDetailScreen(
                id = id,
                viewModel = mainViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.AddLog.route) {
            AddLogScreen(
                viewModel = mainViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                viewModel = analyticsViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
