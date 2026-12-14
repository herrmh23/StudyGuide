package com.example.studyguide.navigation

import android.graphics.Paint
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.rememberNavController
import com.example.studyguide.screens.HomeScreen
import com.example.studyguide.screens.FileScreen
import com.example.studyguide.screens.AIStudyToolsScreen
import com.example.studyguide.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.studyguide.models.QuizSource
import com.example.studyguide.screens.AIToolScreens.QuizQuestionScreen
import com.example.studyguide.screens.SettingsScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.studyguide.models.UserProfile
import com.example.studyguide.screens.ProfessorDashboardScreen
import com.example.studyguide.screens.QuizResultsScreen
import com.example.studyguide.viewModels.LibraryViewModel
import com.example.studyguide.viewModels.ProfileViewModel
import com.example.studyguide.viewModels.QuizResultsViewModel
import com.example.studyguide.viewModels.StudyToolsViewModel
import com.example.studyguide.screens.FileViewerScreen
import com.example.studyguide.screens.AIToolScreens.FlashcardScreen



enum class Screen(val route: String, val title: Int, val icon: Int) {
    HOME("home", R.string.home, R.drawable.ic_home),
    FILES("files", R.string.navigation_files, R.drawable.ic_folder),
    AI_TOOLS("ai_tools", R.string.navigation_ai_tools, R.drawable.ic_ai),
    PROFFESSOR_DASHBOARD("professor_dashboard", R.string.professor_dashboard, R.drawable.ic_professor),
    SETTINGS("settings", R.string.settings, R.drawable.ic_settings),



    //excluded from the bottom bar
    QUIZ("quiz", R.string.settings, R.drawable.ic_chevron),

    QUIZ_RESULTS("quiz_results", R.string.quiz_results,R.drawable.ic_professor ),

    FILE_VIEWER("file_viewer", R.string.navigation_files, R.drawable.ic_document),

    FLASHCARDS("flashcards", R.string.navigation_ai_tools, R.drawable.ic_ai)
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val profileViewModel: ProfileViewModel = viewModel()
    val libraryViewModel: LibraryViewModel = viewModel()
    val studyToolsViewModel: StudyToolsViewModel = viewModel()
    val quizResultsViewModel: QuizResultsViewModel = viewModel()

    val savedProfile by profileViewModel.savedProfile.collectAsState()
    val userProfile = savedProfile?.getOrNull()


    Scaffold(
        bottomBar = {
            //hides bottom bar in certain screens
            if (currentRoute != "${Screen.FILE_VIEWER.route}/{fileId}" &&
                currentRoute != Screen.FLASHCARDS.route) {
                NavigationBar {
                    Screen.entries
                        .filter {
                            it != Screen.QUIZ &&
                                    it != Screen.QUIZ_RESULTS &&
                                    it != Screen.FILE_VIEWER &&
                                    it != Screen.FLASHCARDS
                        }
                        .forEach { screen ->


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
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Screen.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.HOME.route) {
                HomeScreen(libraryViewModel = libraryViewModel)
            }

            composable(Screen.FILES.route) {
                FileScreen(
                    libraryViewModel = libraryViewModel,
                    onFileSelected = { fileId ->
                        navController.navigate(
                        "${Screen.FILE_VIEWER.route}/${Uri.encode(fileId)}"
                        )
                    }
                )
            }

            composable(Screen.AI_TOOLS.route) {
                AIStudyToolsScreen(
                    libraryViewModel = libraryViewModel,
                    studyToolsViewModel = studyToolsViewModel,

                    onQuizGenerated = {
                        navController.navigate(Screen.QUIZ.route) {
                            launchSingleTop = true
                        }
                    },

                    onFlashcardsGenerated = {
                        navController.navigate(Screen.FLASHCARDS.route) {
                            launchSingleTop = true
                        }
                    }

                )
            }

            composable(Screen.SETTINGS.route) {
                SettingsScreen(profileViewModel = profileViewModel)
            }

            composable(Screen.QUIZ.route) {
                val quiz = studyToolsViewModel.generatedQuiz

                Column(modifier = Modifier.fillMaxSize()) {
                    TextButton(
                        onClick = {
                            navController.popBackStack(
                                Screen.AI_TOOLS.route,
                                inclusive = false
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(stringResource(R.string.exit_quiz))
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        val profile = userProfile

                        when {
                            quiz == null -> {
                                Text("No quiz has been generated.")
                            }

                            savedProfile == null -> {
                                CircularProgressIndicator()
                            }

                            profile == null -> {
                                Text("Unable to laod user profile.")
                            }

                            else -> {
                                QuizQuestionScreen(
                                    quiz = quiz,
                                    userProfile = profile,
                                    canExport = studyToolsViewModel.quizSource ==
                                            QuizSource.GENERATED
                                )
                            }
                        }
                    }
                }
            }

            composable(Screen.FLASHCARDS.route) {

                val deck = studyToolsViewModel.generatedFlashcards

                val exitFlashcards: () -> Unit = {
                    navController.popBackStack(
                        Screen.AI_TOOLS.route,
                        inclusive = false
                    )
                }

                if (deck != null) {

                    FlashcardScreen(
                        deck = deck,
                        onExit = exitFlashcards
                    )

                } else {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text("No flashcards have been generated.")

                        TextButton(onClick = exitFlashcards) {
                            Text("Back")
                        }
                    }
                }
            }

            //Professor Dashboard
            composable(Screen.PROFFESSOR_DASHBOARD.route) {
                ProfessorDashboardScreen(
                    quizResultsViewModel = quizResultsViewModel,
                    onQuizSelected = { quizId ->
                        navController.navigate(
                            "${Screen.QUIZ_RESULTS.route}/${Uri.encode(quizId)}"
                        )
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = "${Screen.QUIZ_RESULTS.route}/{quizId}",
                arguments = listOf(
                    navArgument("quizId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val quizId = backStackEntry.arguments
                    ?.getString("quizId")

                if(quizId != null) {
                    QuizResultsScreen(
                        quizId = quizId,
                        quizResultsViewModel = quizResultsViewModel,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                } else {
                    Text("Quiz not found")
                }
            }

            composable(
                route = "${Screen.FILE_VIEWER.route}/{fileId}",
                arguments = listOf(
                    navArgument("fileId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val fileId = backStackEntry.arguments
                    ?.getString("fileId")

                val file = libraryViewModel.files.find {
                    it.id == fileId
                }

                when {
                    libraryViewModel.isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    file != null -> {
                        FileViewerScreen(
                            file = file,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Text("File not found or unable to laod library.")

                            TextButton(
                                onClick = {
                                    navController.popBackStack()
                                }
                            ) {
                                Text("Back")
                            }
                        }
                    }
                }
            }
        }
    }
}
