package com.example.studyguide.models.AITemplates

import java.util.UUID

data class QuizResult(
    val id: String = UUID.randomUUID().toString(),
    val quizId: String,
    val quizTitle: String,
    val studentName: String,
    val score: Int,
    val totalQuestions: Int,
    val selectedAnswers: Map<Int, Int>,
    val completedAt: Long = System.currentTimeMillis()
)