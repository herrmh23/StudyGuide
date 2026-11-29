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


enum class Screen(val route: String, val title: String, val icon: Int) {
    HOME("home", "Home", R.drawable.ic_home),
    FILES("files", "Files", R.drawable.ic_folder),
    AI_TOOLS("ai_tools", "AI Tools", R.drawable.ic_ai)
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
                                contentDescription = screen.title
                            )
                        },

                        label = {
                            Text(screen.title)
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
        }
    }
}