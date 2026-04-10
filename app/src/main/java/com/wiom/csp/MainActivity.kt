package com.wiom.csp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.wiom.csp.core.common.theme.WiomCspTheme
import com.wiom.csp.core.data.session.SessionManager
import com.wiom.csp.navigation.AppNavGraph
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WiomCspTheme {
                val navController = rememberNavController()
                AppNavGraph(
                    navController = navController,
                    isLoggedIn = sessionManager.authToken != null,
                )
            }
        }
    }
}
