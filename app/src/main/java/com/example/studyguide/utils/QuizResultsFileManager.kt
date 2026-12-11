package com.example.studyguide.utils

import android.content.Context
import android.net.Uri
import com.example.studyguide.models.AITemplates.QuizResult
import com.google.gson.Gson

object QuizResultsFileManager {

    private val gson = Gson()

    //export quiz results
    fun exportResult(
        context: Context,
        uri: Uri,
        result: QuizResult
    ) {
        val json = gson.toJson(result)

        val outputStream =
            context.contentResolver.openOutputStream(uri)
                ?: throw Exception("Unable to create result file")

        outputStream.bufferedWriter().use { writer ->
            writer.write(json)
        }
    }

    //import quiz results for analysis
    fun importResults (
        context: Context,
        uri: Uri
    ): QuizResult {

        val inputStream =
            context.contentResolver.openInputStream(uri)
                ?: throw Exception("Unable to open result file")

        val json = inputStream.bufferedReader().use {reader ->
            reader.readText()
        }

        val result = gson.fromJson(json, QuizResult::class.java)
            ?: throw Exception("Invalid result file")

        validateResult(result)

        return result
    }


    //validate quiz result input
    private fun validateResult(result: QuizResult) {

        require(!result.id.isNullOrBlank()) {
            "Missing result ID"
        }

        require(!result.quizId.isNullOrBlank()) {
            "Missing quiz ID"
        }

        require(!result.quizTitle.isNullOrBlank()) {
            "Missing quiz title"
        }

        require(!result.studentName.isNullOrBlank()) {
            "Missing student name"
        }

        require(result.totalQuestions > 0) {
            "Invalid question count"
        }

        require(result.score in 0..result.totalQuestions) {
            "Invalid score"
        }

        require(result.selectedAnswers != null) {
            "Missing selected answers"
        }

        require(result.selectedAnswers.all { (question, answer) ->
            question in 0 until result.totalQuestions &&
                    answer in 0..3
        }) {
            "Invalid selected answers"
        }
    }
}
