package com.example.studyguide.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.studyguide.components.QuizResultsCard
import com.example.studyguide.models.AITemplates.QuizResult
import com.example.studyguide.utils.QuizResultsFileManager
import com.example.studyguide.viewModels.QuizResultsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log

@Composable
fun ProfessorDashboardScreen(
    quizResultsViewModel: QuizResultsViewModel,
    onQuizSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val groupedResults = quizResultsViewModel.getGroupedResults()
    var isImporting by remember{mutableStateOf(false)}

    //import launcher
    val importResultsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments() //can select multiple quiz sumbissions at once
    ) { uris ->

        if(uris.isNotEmpty()) {
            scope.launch {
                isImporting = true

                var importedCount = 0
                var duplicateCount = 0
                var failedCount = 0

                try{
                    for(uri in uris) {
                        try {
                            val result = withContext(Dispatchers.IO) {
                                QuizResultsFileManager.importResults(
                                    context,
                                    uri
                                )
                            }

                            if (quizResultsViewModel.addResult(result)) {
                                importedCount++
                            } else {
                                duplicateCount++
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            failedCount++

                            Log.e("ResultImport", "Failed to import result", e)
                        }
                    }

                        Toast.makeText(
                            context,
                            "Imported: $importedCount\n" +
                            "Duplicates: $duplicateCount\n" +
                            "Failed: $failedCount",
                            Toast.LENGTH_LONG
                        ).show()

                    } finally {
                    isImporting = false
                }
            }
        }

    }

    //professor dashboard ui
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Back")
        }

        Text(
            text = "Professor Dashboard",
            style = MaterialTheme.typography.headlineLarge
        )

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardOverviewCard(
                label = "Quizzes",
                value = groupedResults.size.toString(),
                modifier = Modifier.weight(1f)
            )

            DashboardOverviewCard(
                label = "Submissions",
                value = quizResultsViewModel.results.size.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        //import button
        Button(
            onClick = {
                importResultsLauncher.launch(arrayOf("*/*"))
            },
            enabled = !isImporting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if(isImporting) {
                    "Importing Results..."
                } else {
                    "Import Quiz Results"
                }
            )
        }

        Text(
            text = "Quiz Results",
            style = MaterialTheme.typography.titleLarge
        )

        if(groupedResults.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No quiz results imported yet.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = groupedResults.entries.toList(),
                    key = {it.key}
                ) { entry ->

                    QuizResultsCard(
                        results = entry.value,
                        onClick = {
                            onQuizSelected(entry.key)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardOverviewCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}