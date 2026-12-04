package com.example.studyguide.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.studyguide.models.AITemplates.QuizQuestion

@Composable
fun QuizReviewCard(
    questionNumber: Int,
    question: QuizQuestion,
    selectedAnswerIndex: Int?
) {
    val isCorrect =
        selectedAnswerIndex == question.correctAnswerIndex

    val correctColor = Color(0xFF2E7D32)
    val incorrectColor = MaterialTheme.colorScheme.error

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Question $questionNumber")

                Text(
                    text = when {
                        selectedAnswerIndex == null -> "Unanswered"
                        isCorrect -> "Correct"
                        else -> "Incorrect"
                    },
                    color = if (isCorrect) {
                        correctColor
                    } else {
                        incorrectColor
                    }
                )
            }

            Text(
                text = question.questionText,
                style = MaterialTheme.typography.titleMedium
            )

            question.answers.forEachIndexed { index, answer ->

                val isCorrectAnswer =
                    index == question.correctAnswerIndex

                val isSelectedAnswer =
                    index == selectedAnswerIndex

                val answerColor = when {
                    isCorrectAnswer -> correctColor
                    isSelectedAnswer -> incorrectColor
                    else -> MaterialTheme.colorScheme.outlineVariant
                }

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, answerColor),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor =
                            if (isCorrectAnswer || isSelectedAnswer) {
                                answerColor.copy(alpha = 0.1f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "${('A' + index)}. $answer"
                        )

                        if (isCorrectAnswer) {
                            Text(
                                text = if (isSelectedAnswer) {
                                    "Your answer — Correct"
                                } else {
                                    "Correct answer"
                                },
                                color = correctColor,
                                style = MaterialTheme.typography.labelMedium
                            )
                        } else if (isSelectedAnswer) {
                            Text(
                                text = "Your answer — Incorrect",
                                color = incorrectColor,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Explanation",
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = question.explanation,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}