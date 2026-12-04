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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.ui.draw.paint
import androidx.compose.ui.unit.dp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.res.painterResource
import com.example.studyguide.R
import androidx.compose.material3.SearchBarDefaults.colors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.example.studyguide.components.OverviewCard
import com.example.studyguide.components.QuizAnswerCard
import com.example.studyguide.components.RecentFileCard
import com.example.studyguide.data.sampleQuiz
import com.example.studyguide.models.AITemplates.Quiz

@Composable
fun QuizQuestionScreen(quiz: Quiz = sampleQuiz) {


    //quiz variables
    var currentQuestionIndex by remember {
        mutableIntStateOf(0)
    }

    val selectedAnswers = remember {
        mutableStateMapOf<Int, Int>()
    }

    var isSubmitted by remember {
        mutableStateOf(false)
    }

    val numberOfQuestions = quiz.questions.size

    if(numberOfQuestions == 0) {
        Text("No questions available")
        return
    }

    var showReview by remember(quiz) {
        mutableStateOf(false)
    }

    val currentQuestion = quiz.questions[currentQuestionIndex]

    val isAnswered = selectedAnswers.containsKey(currentQuestionIndex)

    val isFinalQuestion = currentQuestionIndex == numberOfQuestions - 1


    //show review at end of quiz
    if (isSubmitted && showReview) {
        QuizReviewScreen(
            quiz = quiz,
            selectedAnswers = selectedAnswers.toMap(),
            onBack = {
                showReview = false
            }
        )
        return
    }


    //ui

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) { //start of outer column

        //Header
        Text(
            text = "Quiz",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        if(!isSubmitted) {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                //Quiz title
                Text(
                    text = quiz.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                //Question Numbers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentQuestionIndex + 1}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "${currentQuestionIndex + 1}/$numberOfQuestions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                //Progress bar
                LinearProgressIndicator(
                    progress = {
                        (currentQuestionIndex + 1).toFloat() / numberOfQuestions
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.fillMaxWidth())

                //Quiz questions
                //Question Text
                Text(
                    text = currentQuestion.questionText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                //possible answers
                currentQuestion.answers.forEachIndexed { index, answer ->

                    QuizAnswerCard(
                        letter = ('A' + index).toString(),
                        answer = answer,
                        isSelected = selectedAnswers[currentQuestionIndex] == index,
                        onClick = {
                            selectedAnswers[currentQuestionIndex] = index
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                //navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    //previous button
                    OutlinedButton(
                        onClick = {
                            currentQuestionIndex--
                        },
                        enabled = currentQuestionIndex > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("previous")
                    }

                    if(!isFinalQuestion) {

                        //next button
                        Button(
                            onClick = {
                                currentQuestionIndex++
                            },
                            enabled = isAnswered,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Next")
                        }

                    } else {

                        //Submit button
                        Button(
                            onClick = {
                                isSubmitted = true
                            },
                            enabled = selectedAnswers.size == numberOfQuestions,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Submit")
                        }
                    }
                }

            }

        } else {
            // Temporary quiz results
            val score = quiz.questions.indices.count { index ->
                selectedAnswers[index] ==
                        quiz.questions[index].correctAnswerIndex
            }

            Text(
                text = "Quiz Complete!",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Score: $score/$numberOfQuestions",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    currentQuestionIndex = 0
                    selectedAnswers.clear()
                    isSubmitted = false
                }
            ) {
                Text("Retake Quiz")
            }

            OutlinedButton(
                onClick = {
                    showReview = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Review Answers")
            }
        }

    } //end of outer column
}