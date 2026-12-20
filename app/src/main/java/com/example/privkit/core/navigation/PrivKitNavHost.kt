package com.example.privkit.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.privkit.feature_media_cleanup.ui.screens.MediaCleanerRoute
import com.example.privkit.feature_media_cleanup.ui.screens.MediaCleanerScreen

@Composable
fun PrivKitNavHost() {
    val navController = rememberNavController()
//    val currentState by navController.currentBackStackEntryAsState()

    Scaffold(
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.MediaCleanerRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Screen.MediaCleanerRoute> {
                MediaCleanerRoute()
            }
        }
    }
}