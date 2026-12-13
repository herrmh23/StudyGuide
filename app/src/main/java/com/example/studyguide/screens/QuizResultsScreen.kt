package com.example.studyguide.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studyguide.components.QuizResultsCard
import com.example.studyguide.components.StudentResultCard
import com.example.studyguide.models.AITemplates.QuizResult
import com.example.studyguide.models.ResultSortOrder
import com.example.studyguide.viewModels.QuizResultsViewModel

@Composable
fun QuizResultsScreen(
    quizId: String,
    quizResultsViewModel: QuizResultsViewModel,
    onBack: () -> Unit
) {
    val results = quizResultsViewModel.getQuizResults(quizId)

    var sortOrder by rememberSaveable {
        mutableStateOf(ResultSortOrder.NAME)
    }

    var showSortMenu by remember {
        mutableStateOf(false)
    }

    var resultToRemove by remember {
        mutableStateOf<QuizResult?>(null)
    }

    //controls how student results are sorted
    val sortedResults = when (sortOrder) {
        ResultSortOrder.NAME ->
            results.sortedBy { it.studentName.lowercase() }

        ResultSortOrder.HIGHEST_SCORE ->
            results.sortedByDescending {
                it.score.toDouble() / it.totalQuestions
            }

        ResultSortOrder.LOWEST_SCORE ->
            results.sortedBy {
                it.score.toDouble() / it.totalQuestions
            }

        ResultSortOrder.NEWEST ->
            results.sortedByDescending { it.completedAt }

        ResultSortOrder.OLDEST ->
            results.sortedBy { it.completedAt }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }

        Text(
            text = "Quiz Results",
            style = MaterialTheme.typography.headlineLarge
        )

        HorizontalDivider()

        if (results.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No submissions remaining.")
            }
        } else {
            QuizResultsCard(results = results)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Submissions",
                    style = MaterialTheme.typography.titleMedium
                )

                Box {
                    OutlinedButton(
                        onClick = { showSortMenu = true }
                    ) {
                        Text(sortOrder.label)
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = {
                            showSortMenu = false
                        }
                    ) {
                        ResultSortOrder.entries.forEach { order ->
                            DropdownMenuItem(
                                text = { Text(order.label) },
                                onClick = {
                                    sortOrder = order
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = sortedResults,
                    key = { it.id }
                ) { result ->
                    StudentResultCard(
                        result = result,
                        onRemove = {
                            resultToRemove = result
                        }
                    )
                }
            }
        }
    }

    resultToRemove?.let { result ->
        AlertDialog(
            onDismissRequest = {
                resultToRemove = null
            },
            title = {
                Text("Remove Submission?")
            },
            text = {
                Text(
                    "Remove the submission from " +
                            "${result.studentName}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        quizResultsViewModel.removeResult(result.id)
                        resultToRemove = null
                    }
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        resultToRemove = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}