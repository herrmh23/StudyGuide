package com.example.studyguide.utils

import android.content.Context
import android.net.Uri
import com.example.studyguide.models.AITemplates.Quiz
import com.google.gson.Gson

object QuizFileManager {

    private val gson = Gson()

    fun exportQuiz(
        context: Context,
        uri: Uri,
        quiz: Quiz
    ) {
        val json = gson.toJson(quiz)

        val outputStream =
            context.contentResolver.openOutputStream(uri)
                ?: throw Exception("Unable to create quiz file")

        outputStream.bufferedWriter().use { writer ->
            writer.write(json)
        }
    }

    fun importQuiz(
        context: Context,
        uri: Uri
    ): Quiz {
        val inputStream =
            context.contentResolver.openInputStream(uri)
                ?: throw Exception("Unable to open quiz file")

        val json = inputStream.bufferedReader().use { reader ->
            reader.readText()
        }

        val quiz = gson.fromJson(json, Quiz::class.java)
            ?:throw Exception("Invalid quiz file")

        validateQuiz(quiz)

        return quiz
    }

    private fun validateQuiz(quiz: Quiz) {
        require(!quiz.id.isNullOrBlank()) {
            "Missing quiz ID"
        }

        require(!quiz.title.isNullOrBlank()) {
            "Missing quiz title"
        }

        require(!quiz.questions.isNullOrEmpty()) {
            "Quiz contains no questions"
        }

        require(quiz.questions.size in 1..30) {
            "Invalid question count"
        }

        quiz.questions.forEach { question ->
            require(!question.questionText.isNullOrBlank()) {
                "Missing question text"
            }

            require(question.answers?.size == 4) {
                "Invalid number of answers"
            }

            require(question.correctAnswerIndex in 0..3) {
                "Invalid correct answer index"
            }

            require(question.answers.none { it.isNullOrBlank() }) {
                "Invalid answer text"
            }

            require(!question.explanation.isNullOrBlank()) {
                "Missing explanation"
            }
        }
    }
}

