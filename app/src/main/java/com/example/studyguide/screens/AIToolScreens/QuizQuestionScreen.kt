package com.example.studyguide.screens.AIToolScreens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Button
import androidx.compose.ui.draw.paint
import androidx.compose.ui.unit.dp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.example.studyguide.R
import androidx.compose.material3.SearchBarDefaults.colors
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.example.studyguide.components.OverviewCard
import com.example.studyguide.components.RecentFileCard

@Composable
fun QuizQuestionScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) { //start of outer column

        //Header
        Text(
            text = "Quiz",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            //Row for question numbers
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Question 1",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "1/15",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }


            //Quiz Question Spot
            //
            //
            //
            //


            //Next and submit button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Absolute.Left
            ) {

                //Next button
                val nextQuestion = true
                //if questionNubmer < numberOfQuestions && answer is answered: nextQuestion = false
                Button(
                    onClick = { /* TODO */ },
                    enabled = nextQuestion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Next")
                }


                //Submit button
                val finalQuestion = false
                //if questionNumber == numberOfQuestions && answer is answered
                Button(
                    onClick = { /* TODO */ },
                    enabled = finalQuestion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Submit")
                }

            }
        }
    } //end of outer column
}