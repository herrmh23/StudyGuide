package com.example.studyguide.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studyguide.models.AITemplates.QuizResult
import kotlin.math.roundToInt

@Composable
fun QuizResultsCard(
    results: List<QuizResult>,
    onClick: (() -> Unit)? = null
) {
    if(results.isEmpty()) return

    val quizTitle = results.first().quizTitle
    val questionCount = results.first().totalQuestions

    val percentages = results.map {
        it.score.toDouble() / it.totalQuestions * 100
    }

    val average = percentages.average().roundToInt()
    val highest = percentages.max().roundToInt()
    val lowest = percentages.min().roundToInt()

    OutlinedCard(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(
            disabledContentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = quizTitle,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "$questionCount questions · ${results.size} submissions",
                style = MaterialTheme.typography.bodyMedium
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ResultStatistic("Average", "$average%")
                ResultStatistic("Highest", "$highest%")
                ResultStatistic("Lowest", "$lowest%")
            }
        }
    }
}

@Composable
private fun ResultStatistic(
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall
        )
    }
}