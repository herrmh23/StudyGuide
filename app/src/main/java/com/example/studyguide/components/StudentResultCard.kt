package com.example.studyguide.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studyguide.models.AITemplates.QuizResult
import kotlin.math.roundToInt

@Composable
fun StudentResultCard(
    result: QuizResult,
    onRemove: () -> Unit
) {
    val percentage =
        result.score.toDouble() / result.totalQuestions * 100

    OutlinedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = result.studentName,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Text(
                    text = "${percentage.roundToInt()}%",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            LinearProgressIndicator(
                progress = { (percentage / 100).toFloat() },
                modifier = Modifier.fillMaxWidth()
            )

            TextButton(
                onClick = onRemove,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = "Remove",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
