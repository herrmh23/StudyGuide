package com.example.studyguide.screens.AIToolScreens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studyguide.models.AITemplates.Quiz
import com.example.studyguide.components.QuizReviewCard

@Composable
fun QuizReviewScreen(
    quiz: Quiz,
    selectedAnswers: Map<Int, Int>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Review Answers",
                    style = MaterialTheme.typography.titleLarge
                )

                TextButton(onClick = onBack) {
                    Text("Done")
                }
            }
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = quiz.title,
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            itemsIndexed(quiz.questions) { index, question ->
                QuizReviewCard(
                    questionNumber = index + 1,
                    question = question,
                    selectedAnswerIndex = selectedAnswers[index]
                )
            }
        }
    }
}