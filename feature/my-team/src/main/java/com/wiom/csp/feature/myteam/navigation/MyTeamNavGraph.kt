package com.wiom.csp.feature.myteam.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.wiom.csp.core.common.navigation.AppRoutes
import com.wiom.csp.feature.myteam.ui.MyTeamHomeScreen

const val MYTEAM_GRAPH_ROUTE = "myteam_graph"

fun NavGraphBuilder.myTeamNavGraph(navController: NavController) {
    navigation(startDestination = MyTeamRoutes.HOME, route = MYTEAM_GRAPH_ROUTE) {
        composable(route = MyTeamRoutes.HOME) {
            MyTeamHomeScreen(onBack = {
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
