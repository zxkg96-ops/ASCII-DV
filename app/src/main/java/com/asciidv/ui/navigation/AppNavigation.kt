package com.asciidv.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.asciidv.ui.screens.HomeScreen
import com.asciidv.ui.screens.PlaceholderScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onNavigate = { route ->
                    navController.navigate(route)
                }
            )
        }

        composable("image") {
            PlaceholderScreen("Image Studio")
        }

        composable("video") {
            PlaceholderScreen("Video Studio")
        }

        composable("projects") {
            PlaceholderScreen("Projects")
        }

        composable("settings") {
            PlaceholderScreen("Settings")
        }
    }
}
