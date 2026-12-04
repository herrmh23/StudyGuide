package com.example.studyguide.models.AITemplates

const val MAX_QUIZ_QUESTIONS = 25

//Takes a list of QuizQuestions to combine into a full quiz
data class Quiz(
    val title: String,
    val questions: List<QuizQuestion>
)