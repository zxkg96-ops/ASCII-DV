package com.asciidv.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.asciidv.glass.GlassScene
import com.asciidv.ui.hig.GlassIconButton
import com.asciidv.ui.hig.GlassIcons
import com.asciidv.ui.hig.GlassNavigationBar
import com.asciidv.ui.hig.GlassTab
import com.asciidv.ui.hig.GlassTabBar
import com.asciidv.ui.screens.GlassHomeScreen
import com.asciidv.ui.screens.GlassPlaceholderScreen
import com.asciidv.ui.theme.LocalAsciiDVColors

/**
 * The routes of the app.
 *
 * The values match the routes of the current build, so the bottom tab bar
 * keeps working with the existing navigation.
 */
object GlassRoutes {
    const val HOME = "home"
    const val IMAGE = "image"
    const val VIDEO = "video"
    const val PROJECTS = "projects"
    const val SETTINGS = "settings"
}

private data class GlassNavEntry(
    val title: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

private val GlassNavEntries = listOf(
    GlassNavEntry("Home", GlassRoutes.HOME, GlassIcons.Home),
    GlassNavEntry("Image", GlassRoutes.IMAGE, GlassIcons.Image),
    GlassNavEntry("Video", GlassRoutes.VIDEO, GlassIcons.Video),
    GlassNavEntry("Projects", GlassRoutes.PROJECTS, GlassIcons.Projects),
    GlassNavEntry("Settings", GlassRoutes.SETTINGS, GlassIcons.Settings),
)

/**
 * The shell of the app: it owns the navigation and draws the glass chrome.
 *
 * The chrome lives in the overlay of the [GlassScene] on purpose: the scene
 * records everything in the background into a layer, and the glass refracts
 * that layer. A glass surface placed in the background would refract itself.
 */
@Composable
fun GlassAppShell() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: GlassRoutes.HOME
    val listState = rememberLazyListState()
    val colors = LocalAsciiDVColors.current

    // The navigation bar only folds away on the home screen, the other
    // screens have no scrolling content.
    val collapsed by remember {
        derivedStateOf {
            currentRoute == GlassRoutes.HOME &&
                (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 4)
        }
    }

    val currentTitle = GlassNavEntries.firstOrNull { it.route == currentRoute }?.title ?: "ASCII DV"

    GlassScene(
        modifier = Modifier.fillMaxSize(),
        background = {
            NavHost(
                navController = navController,
                startDestination = GlassRoutes.HOME,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(GlassRoutes.HOME) {
                    GlassHomeScreen(listState = listState, onNavigate = { navController.navigate(it) })
                }
                composable(GlassRoutes.IMAGE) {
                    GlassPlaceholderScreen("Image Studio")
                }
                composable(GlassRoutes.VIDEO) {
                    GlassPlaceholderScreen("Video Studio")
                }
                composable(GlassRoutes.PROJECTS) {
                    GlassPlaceholderScreen("Projects")
                }
                composable(GlassRoutes.SETTINGS) {
                    GlassPlaceholderScreen("Settings")
                }
            }
        },
        overlay = {
            GlassNavigationBar(
                title = currentTitle,
                collapsed = collapsed,
                scrim = colors.background,
                trailing = {
                    GlassIconButton(
                        icon = GlassIcons.Plus,
                        contentDescription = "New project",
                        onClick = {},
                        modifier = Modifier.padding(end = 4.dp),
                    )
                },
            )

            GlassTabBar(
                tabs = GlassNavEntries.map { GlassTab(it.title, it.icon) },
                selectedIndex = GlassNavEntries.indexOfFirst { it.route == currentRoute }
                    .coerceAtLeast(0),
                onSelect = { index ->
                    val route = GlassNavEntries[index].route
                    if (route != currentRoute) {
                        navController.navigate(route) {
                            launchSingleTop = true
                            restoreState = true
                            popUpTo(GlassRoutes.HOME) { saveState = true }
                        }
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        },
    )
}
