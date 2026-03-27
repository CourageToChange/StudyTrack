package com.studytrack.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.studytrack.app.ui.screens.history.HistoryScreen
import com.studytrack.app.ui.screens.home.HomeScreen
import com.studytrack.app.ui.screens.paste.PasteScreen
import com.studytrack.app.ui.screens.settings.SettingsScreen
import com.studytrack.app.ui.screens.today.TodayScreen

sealed class Screen(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Today : Screen("today", "Today", Icons.Filled.Today, Icons.Outlined.Today)
    object Week : Screen("week", "Week", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth)
    object History : Screen("history", "History", Icons.Filled.History, Icons.Outlined.History)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
    object Paste : Screen("paste", "Add Plan", Icons.Filled.Add, Icons.Filled.Add)
}

val bottomNavScreens = listOf(Screen.Today, Screen.Week, Screen.History, Screen.Settings)

@Composable
fun StudyTrackNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = Screen.Today.route, modifier = modifier) {
        composable(Screen.Today.route) { TodayScreen(navController) }
        composable(Screen.Week.route) { HomeScreen(navController) }
        composable(Screen.History.route) { HistoryScreen(navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController) }
        composable(Screen.Paste.route) { PasteScreen(navController) }
    }
}

@Composable
fun StudyTrackBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBar = bottomNavScreens.any { it.route == currentDestination?.route }

    if (!showBar) return

    NavigationBar {
        bottomNavScreens.forEach { screen ->
            val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                        contentDescription = screen.label
                    )
                },
                label = { Text(screen.label) },
                selected = selected,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
