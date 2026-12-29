package com.antcashmanager.android.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.NavHostController
import com.antcashmanager.android.ui.screen.importWithAI.ImportWithAIRoute
import com.antcashmanager.android.ui.screen.settings.dataManagement.SettingsDataRoute
import com.antcashmanager.android.ui.screen.settings.displaySettings.DisplayRoute
import com.antcashmanager.android.ui.screen.settings.profiles.ProfilesRoute
import com.antcashmanager.android.ui.screen.settings.view.SettingsRoute

/**
 * Grafo annidato delle impostazioni e delle sue sotto-schermate.
 * Le route restano quelle di [AppRoute.SettingsRoute]; il grafo non cambia comportamento.
 */
internal fun NavGraphBuilder.settingsNavGraph(navController: NavHostController) {
// Nested navigation graph per Settings e sub-screens
navigation(
    startDestination = AppRoute.SettingsRoute.Main.route,
    route = AppRoute.SettingsRoute.Graph.route,
) {
    composable(AppRoute.SettingsRoute.Main.route) {
        SettingsRoute(navController = navController)
    }
    composable(AppRoute.SettingsRoute.Display.route) {
        DisplayRoute(navController = navController)
    }
    composable(AppRoute.SettingsRoute.DataManagement.route) {
        SettingsDataRoute(navController = navController)
    }
    composable(AppRoute.SettingsRoute.ImportWithAI.route) {
        ImportWithAIRoute(navController = navController)
    }
    composable(AppRoute.SettingsRoute.Profiles.route) {
        ProfilesRoute(
            navController = navController,
        )
    }
}
}
