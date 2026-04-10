package com.storyforge.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.storyforge.app.ui.generate.GenerateScreen
import com.storyforge.app.ui.history.HistoryScreen
import com.storyforge.app.ui.home.HomeScreen
import com.storyforge.app.ui.reader.ReaderScreen
import com.storyforge.app.ui.settings.SettingsScreen

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Generate : Screen("generate")
    data object Reader : Screen("reader/{storyId}") {
        fun createRoute(storyId: Long) = "reader/$storyId"
    }
    data object History : Screen("history")
    data object Settings : Screen("settings")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onGenerateClick = { navController.navigate(Screen.Generate.route) },
                onStoryClick = { storyId ->
                    navController.navigate(Screen.Reader.createRoute(storyId))
                },
                onHistoryClick = { navController.navigate(Screen.History.route) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.Generate.route) {
            GenerateScreen(
                onStoryGenerated = { storyId ->
                    navController.navigate(Screen.Reader.createRoute(storyId)) {
                        popUpTo(Screen.Generate.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Reader.route,
            arguments = listOf(
                navArgument("storyId") { type = NavType.LongType }
            )
        ) {
            ReaderScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onStoryClick = { storyId ->
                    navController.navigate(Screen.Reader.createRoute(storyId))
                },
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
