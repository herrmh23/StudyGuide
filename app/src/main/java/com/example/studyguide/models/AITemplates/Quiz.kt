package com.example.studyguide.models.AITemplates

//Takes a list of QuizQuestions to combine into a full quiz
data class Quiz(
    val title: String,
    val questions: List<QuizQuestion>
)