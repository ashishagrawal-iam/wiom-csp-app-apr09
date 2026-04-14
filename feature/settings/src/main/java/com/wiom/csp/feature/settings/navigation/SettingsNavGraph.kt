package com.wiom.csp.feature.settings.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.core.common.navigation.AppRoutes
import com.wiom.csp.feature.settings.ui.SettingsHomeScreen

const val SETTINGS_GRAPH_ROUTE = "settings_graph"

fun NavGraphBuilder.settingsNavGraph(navController: NavController) {
    navigation(startDestination = SettingsRoutes.HOME, route = SETTINGS_GRAPH_ROUTE) {
        composable(route = SettingsRoutes.HOME) {
            SettingsHomeScreen(onBack = {
                navController.navigate(AppRoutes.HOME) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        }
    }
}
