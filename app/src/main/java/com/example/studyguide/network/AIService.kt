package com.example.studyguide.network

import com.example.studyguide.models.AITemplates.MAX_QUIZ_QUESTIONS
import com.example.studyguide.models.AITemplates.Quiz
import com.example.studyguide.models.StudyFile
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit
import com.example.studyguide.models.AITemplates.FlashcardDeck
import com.example.studyguide.models.AITemplates.MAX_FLASHCARDS

object AIService {

    private const val BASE_URL = "http://10.0.2.2:8000"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    suspend fun generateQuiz(
        selectedFiles: List<StudyFile>,
        questionCount: Int
    ): Quiz = withContext(Dispatchers.IO) { //moves networking off main UI thread so app still works while quiz is being generated

        require(questionCount in 1..MAX_QUIZ_QUESTIONS)

        val requestBody = MultipartBody.Builder() //MultipartBody multiple file to single HTTP request
            .setType(MultipartBody.FORM)
            .addFormDataPart("question_count", questionCount.toString())

        for(studyFile in selectedFiles) {

            val file = File(studyFile.filePath)

            if(!file.exists()) {
                throw Exception("File not found: ${studyFile.name}") //uses origional file name because python needs the name for type extraction
            }

            requestBody.addFormDataPart(
                "files",
                studyFile.name,
                file.asRequestBody(
                    studyFile.mimeType.toMediaTypeOrNull()
                )
            )
        }

        val request = Request.Builder()
            .url("$BASE_URL/generate-quiz")
            .post(requestBody.build())
            .build()

        client.newCall(request).execute().use { response ->

            val responseBody = response.body?.string()
                ?: throw Exception("Empty server response")

            if(!response.isSuccessful) {
                throw Exception (
                    "Server error: $responseBody"
                )
            }

            val quiz = gson.fromJson(responseBody, Quiz::class.java)
                ?: throw Exception("Invalid quiz response")

            quiz.copy(id = UUID.randomUUID().toString())

            check(quiz.questions.size >= questionCount) {
                "The server returned ${quiz.questions.size} questions. Try requesting fewer questions."
            }
            quiz.copy(questions = quiz.questions.take(questionCount))
        }
    }


    suspend fun generateFlashcards(
        selectedFiles: List<StudyFile>,
        cardCount: Int
    ): FlashcardDeck = withContext(Dispatchers.IO) {

        require(cardCount in 1..MAX_FLASHCARDS)
        require(selectedFiles.isNotEmpty())

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("card_count", cardCount.toString())

        for (studyFile in selectedFiles) {

            val file = File(studyFile.filePath)

            if (!file.exists()) {
                throw Exception("File not found: ${studyFile.name}")
            }

            requestBody.addFormDataPart(
                "files",
                studyFile.name,
                file.asRequestBody(
                    studyFile.mimeType.toMediaTypeOrNull()
                )
            )
        }

        val request = Request.Builder()
            .url("$BASE_URL/generate-flashcards")
            .post(requestBody.build())
            .build()

        client.newCall(request).execute().use { response ->

            val responseBody = response.body?.string()
                ?: throw Exception("Empty server response")

            if (!response.isSuccessful) {
                throw Exception("Server error: $responseBody")
            }

            val deck = gson.fromJson(
                responseBody,
                FlashcardDeck::class.java
            ) ?: throw Exception("Invalid flashcard response")

            check(deck.cards.size == cardCount) {
                "The server returned an incorrect number of flashcards."
            }

            deck
        }
    }
}