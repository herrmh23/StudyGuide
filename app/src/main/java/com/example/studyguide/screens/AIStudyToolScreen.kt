package com.example.studyguide.screens

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.studyguide.utils.isInternetAvailable
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.studyguide.utils.observeInternetConnection
import com.example.studyguide.components.OfflineNotice
import androidx.compose.material3.Button
import com.example.studyguide.viewModels.LibraryViewModel
import com.example.studyguide.components.MaterialSelectionCard
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.studyguide.R
import com.example.studyguide.models.AITemplates.MAX_QUIZ_QUESTIONS
import androidx.compose.foundation.verticalScroll
import com.example.studyguide.screens.AIToolScreens.MaterialSelectionScreen
import com.example.studyguide.components.SelectedMaterialCard
import androidx.compose.ui.Alignment
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.compose.BackHandler
import com.example.studyguide.viewModels.StudyToolsViewModel
import com.example.studyguide.screens.AIToolScreens.GenerationLoadingScreen
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.studyguide.utils.QuizFileManager
import com.example.studyguide.models.AITemplates.MAX_FLASHCARDS

@Composable
fun AIStudyToolsScreen(
    libraryViewModel: LibraryViewModel,
    studyToolsViewModel: StudyToolsViewModel,
    onQuizGenerated: () -> Unit,
    onFlashcardsGenerated: () -> Unit
) {


    //val folders = libraryViewModel.folders
    val files = libraryViewModel.files

    var showMaterialSelection by remember {
        mutableStateOf(false)
    }

    var selectedFileIds by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    val selectedFiles = files.filter {
        it.id in selectedFileIds

    }

    val context = LocalContext.current
    val connectionFlow = remember(context) {
        observeInternetConnection(context)

    }
    val isConnected by connectionFlow.collectAsState(
        initial = isInternetAvailable(context)
    )

    val isGenerating = studyToolsViewModel.isGenerating
    val generatedQuiz = studyToolsViewModel.generatedQuiz

    var awaitingQuiz by remember {
        mutableStateOf(false)
    }

    var showQuestionCount by rememberSaveable { mutableStateOf(false) }
    var questionCountInput by rememberSaveable { mutableStateOf("") }

    val generatedFlashcards = studyToolsViewModel.generatedFlashcards
    var awaitingFlashcards by remember {
        mutableStateOf(false)
    }

    var showFlashcardCount by rememberSaveable {
        mutableStateOf(false)
    }

    var flashcardCountInput by rememberSaveable {
        mutableStateOf("10")
    }

    val generationError = studyToolsViewModel.generationError

    val scope = rememberCoroutineScope()

    val importQuizLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    try {
                        val importedQuiz = withContext(Dispatchers.IO) {
                            QuizFileManager.importQuiz(
                                context,
                                uri
                            )
                        }

                        studyToolsViewModel.loadQuiz(importedQuiz)

                        onQuizGenerated()
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Invalid or unreadable quiz file",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

    //checks if a quiz is generated and the system is awaiting a quiz
    LaunchedEffect(generatedQuiz, awaitingQuiz) {
        if (generatedQuiz != null && awaitingQuiz) {
            awaitingQuiz = false
            onQuizGenerated()
        }
    }

    LaunchedEffect(generatedFlashcards, awaitingFlashcards) {

        Log.d(
            "FlashcardDebug",
            "Deck exists: ${generatedFlashcards != null}, " +
                    "Awaiting flashcards: $awaitingFlashcards"
        )

        if (generatedFlashcards != null && awaitingFlashcards) {

            Log.d("FlashcardDebug", "Navigating to flashcard screen")

            awaitingFlashcards = false
            onFlashcardsGenerated()
        }
    }

    if (generationError != null) {

        AlertDialog(
            onDismissRequest = {
                awaitingQuiz = false
                awaitingFlashcards = false
                studyToolsViewModel.clearError()
            },
            title = {
                Text("Generation Failed")
            },
            text = {
                Text(generationError)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        awaitingQuiz = false
                        awaitingFlashcards = false
                        studyToolsViewModel.clearError()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }


    //loading screen
    if (isGenerating) {

        val cancelGeneration: () -> Unit = {
            awaitingQuiz = false
            awaitingFlashcards = false
            studyToolsViewModel.cancelGeneration()
        }

        BackHandler(onBack = cancelGeneration)

        GenerationLoadingScreen(
            title =
                if(awaitingFlashcards) "Generating Flashcards"
                else "Generating Quiz",

            description =
                if(awaitingFlashcards) "Analyzing your learning materials and flashcards."
                else "Analyzing your learning materials and creating practice questions.",
            onCancel = cancelGeneration
        )

        return
    }

    //material selection conditional
    if (showMaterialSelection) {

        MaterialSelectionScreen(
            libraryViewModel = libraryViewModel,
            initialSelection = selectedFileIds,
            onConfirm = { selection ->
                selectedFileIds = selection
                showMaterialSelection = false
            },
            onCancel = {
                showMaterialSelection = false
            }
        )

        return
    }

    val toolsEnabled = isConnected && selectedFiles.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "AI Study Tools",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Turn your documents into study resources",
            style = MaterialTheme.typography.bodyLarge
        )

        //no internet pop-up
        Spacer(modifier = Modifier.height(20.dp))

        if (!isConnected) {
            OfflineNotice()
        }

        Spacer(modifier = Modifier.height(20.dp))

        //material selection button card thing
        MaterialSelectionCard(
            selectedCount = selectedFiles.size,
            onClick = {
                showMaterialSelection = true
            }
        )

        //no files selected explination
        if (selectedFiles.isEmpty()) {
            Text(
                text = "Select learning materials to enable study tools.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (selectedFiles.isNotEmpty()) {

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Selected Materials (${selectedFiles.size})",
                    style = MaterialTheme.typography.titleMedium
                )

                TextButton(
                    onClick = {
                        selectedFileIds = emptySet()
                    }
                ) {
                    Text("Clear All")
                }
            }

            selectedFiles.forEach { file ->

                SelectedMaterialCard(
                    fileName = file.name,
                    onRemove = {
                        selectedFileIds = selectedFileIds - file.id
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        //testing text
//        Text("Available folders: ${folders.size}")
//        Text("Available files: ${files.size}")


        //temporary for demo purposes
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                flashcardCountInput = "10"
                showFlashcardCount = true
            },
            enabled = toolsEnabled && !isGenerating,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate flashcards")
        }

        //generate new AI quiz button
        Button(
            onClick = {
                questionCountInput = ""
                showQuestionCount = true
            },
            enabled = toolsEnabled && !isGenerating,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.generate_quiz))
        }

        //load premade quiz button
        OutlinedButton(
            onClick = {
                importQuizLauncher.launch(arrayOf("*/*"))
            },
            enabled = !isGenerating,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Import Quiz")
        }

        //professor dashboard
//        OutlinedButton(
//            onClick = onProfessorDashboard,
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("Professor Dashbaord")
//        }
//    }

        if (showQuestionCount) {
            val questionCount = questionCountInput.toIntOrNull()
                ?.takeIf { it in 1..MAX_QUIZ_QUESTIONS }

            AlertDialog(
                onDismissRequest = { showQuestionCount = false },
                title = { Text(stringResource(R.string.quiz_question_count)) },
                text = {
                    OutlinedTextField(
                        value = questionCountInput,
                        onValueChange = { questionCountInput = it },
                        label = { Text(stringResource(R.string.quiz_question_count)) },
                        supportingText = {
                            Text(
                                stringResource(
                                    R.string.quiz_question_count_range,
                                    MAX_QUIZ_QUESTIONS
                                )
                            )
                        },
                        isError = questionCountInput.isNotEmpty() && questionCount == null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = toolsEnabled && questionCount != null,
                        onClick = {
                            val count = questionCount ?: return@TextButton
                            showQuestionCount = false
                            awaitingQuiz = true
                            studyToolsViewModel.generateQuiz(selectedFiles, count)
                        }
                    ) { Text(stringResource(R.string.generate_quiz)) }
                },
                dismissButton = {
                    TextButton(onClick = { showQuestionCount = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
        if (showFlashcardCount) {

            val cardCount = flashcardCountInput.toIntOrNull()
                ?.takeIf { it in 1..MAX_FLASHCARDS }

            AlertDialog(
                onDismissRequest = {
                    showFlashcardCount = false
                },

                title = {
                    Text("Flashcard Count")
                },

                text = {
                    OutlinedTextField(
                        value = flashcardCountInput,
                        onValueChange = {
                            flashcardCountInput = it
                        },
                        label = {
                            Text("Number of Flashcards")
                        },
                        supportingText = {
                            Text("Enter a number between 1 and $MAX_FLASHCARDS")
                        },
                        isError = flashcardCountInput.isNotEmpty()
                                && cardCount == null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },

                confirmButton = {
                    TextButton(
                        enabled = toolsEnabled && cardCount != null,
                        onClick = {
                            val count = cardCount ?: return@TextButton

                            showFlashcardCount = false
                            awaitingQuiz = false
                            awaitingFlashcards = true

                            studyToolsViewModel.generateFlashcards(
                                selectedFiles,
                                count
                            )
                        }
                    ) {
                        Text("Generate")
                    }
                },

                dismissButton = {
                    TextButton(
                        onClick = {
                            showFlashcardCount = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

    }
}