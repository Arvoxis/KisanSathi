package com.kisansathi.app.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object CropSuggestion : Screen("crop_suggestion")
    data object Weather : Screen("weather")
    data object Market : Screen("market")
    data object GovtSchemes : Screen("govt_schemes")
    data object CropRisk : Screen("crop_risk")
    data object FasalPlanner : Screen("fasal_planner")
    data object FasalDoc : Screen("fasal_doc")
    data object Chatbot : Screen("chatbot")
    data object Settings : Screen("settings")
}
