package com.kisansathi.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kisansathi.app.ui.screens.chatbot.ChatbotScreen
import com.kisansathi.app.ui.screens.croprisk.CropRiskScreen
import com.kisansathi.app.ui.screens.cropsuggestion.CropSuggestionScreen
import com.kisansathi.app.ui.screens.fasaldoc.FasalDocScreen
import com.kisansathi.app.ui.screens.fasalplanner.FasalPlannerScreen
import com.kisansathi.app.ui.screens.govtschemes.GovtSchemesScreen
import com.kisansathi.app.ui.screens.home.HomeScreen
import com.kisansathi.app.ui.screens.market.MarketScreen
import com.kisansathi.app.ui.screens.settings.SettingsScreen
import com.kisansathi.app.ui.screens.weather.WeatherScreen

@Composable
fun KisanSathiNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable(Screen.CropSuggestion.route) {
            CropSuggestionScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Weather.route) {
            WeatherScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Market.route) {
            MarketScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.GovtSchemes.route) {
            GovtSchemesScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.CropRisk.route) {
            CropRiskScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.FasalPlanner.route) {
            FasalPlannerScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.FasalDoc.route) {
            FasalDocScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Chatbot.route) {
            ChatbotScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
