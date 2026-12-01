package com.example.studyguide.models.AITemplates

//Question class that acts as a template for AI quizzes
data class QuizQuestion(
    val questionText: String,
    val answers: List<String>,
    val correctAnswerIndex: Int,
    val explinationText: String
)