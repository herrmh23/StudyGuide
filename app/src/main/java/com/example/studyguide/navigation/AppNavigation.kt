package com.example.studyguide.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.rememberNavController
import com.example.studyguide.screens.HomeScreen
import com.example.studyguide.screens.FileScreen
import com.example.studyguide.screens.AIStudyToolsScreen
import com.example.studyguide.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.studyguide.SettingsScreen


enum class Screen(val route: String, val title: Int, val icon: Int) {
    HOME("home", R.string.home, R.drawable.ic_home),
    FILES("files", R.string.navigation_files, R.drawable.ic_folder),
    AI_TOOLS("ai_tools", R.string.navigation_ai_tools, R.drawable.ic_ai),
    SETTINGS("settings", R.string.settings, R.drawable.ic_settings)
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { screen ->

                    NavigationBarItem(
                        selected = currentRoute == screen.route,

                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(
                                    navController.graph.findStartDestination().id
                                ) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        },

                        icon = {
                            Icon(
                                painter = painterResource(screen.icon),
                                contentDescription = null
                            )
                        },

                        label = {
                            Text(stringResource(screen.title))
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Screen.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.HOME.route) {
                HomeScreen()
            }

            composable(Screen.FILES.route) {
                FileScreen()
            }

            composable(Screen.AI_TOOLS.route) {
                AIStudyToolsScreen()
            }

            composable(Screen.SETTINGS.route) {
                SettingsScreen()
            }
        }
    }
}
