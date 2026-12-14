package com.example.studyguide.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyguide.models.AITemplates.Quiz
import com.example.studyguide.models.QuizSource
import com.example.studyguide.models.StudyFile
import com.example.studyguide.data.sampleQuiz
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.studyguide.network.AIService
import kotlinx.coroutines.CancellationException
import com.example.studyguide.models.AITemplates.FlashcardDeck
import com.example.studyguide.models.AITemplates.MAX_FLASHCARDS
import android.util.Log

class StudyToolsViewModel : ViewModel() {

    var generatedQuiz by mutableStateOf<Quiz?>(null)
            private set

    var generatedFlashcards by mutableStateOf<FlashcardDeck?>(null)
        private set

    var quizSource by mutableStateOf<QuizSource?>(null)
        private set

    var isGenerating by mutableStateOf(false)
        private set

    var generationError by mutableStateOf<String?>(null)

    private var generationJob : Job? = null

    fun generateQuiz(selectedFiles: List<StudyFile>, questionCount: Int) {

        if(selectedFiles.isEmpty() || isGenerating) return

        clearQuiz()
        generationError = null
        isGenerating = true


        generationJob = viewModelScope.launch {
            try {
                //testing to simultate AI request
                //delay(3000)
                generatedQuiz = AIService.generateQuiz(selectedFiles, questionCount)
                quizSource = QuizSource.GENERATED

                //temp response
               // generatedQuiz = sampleQuiz
            } catch(error: CancellationException) {

                throw error

            }catch (error: Exception) {

                generationError = error.message
                    ?: "Failed to generate quiz"

            } finally {

                isGenerating = false

            }
        }
    }

    fun generateFlashcards(
        selectedFiles: List<StudyFile>,
        cardCount: Int
    ) {

        if (selectedFiles.isEmpty() || isGenerating) return

        if (cardCount !in 1..MAX_FLASHCARDS) {
            generationError = "Invalid flashcard count"
            return
        }

        clearFlashcards()
        generationError = null
        isGenerating = true

        generationJob = viewModelScope.launch {

            try {

                generatedFlashcards = AIService.generateFlashcards(
                    selectedFiles,
                    cardCount
                )

                Log.d(
                    "FlashcardDebug",
                    "Generated ${generatedFlashcards?.cards?.size} flashcards"
                )

            } catch (error: CancellationException) {

                throw error

            } catch (error: Exception) {

                generationError = error.message
                    ?: "Failed to generate flashcards"

                Log.e("FlashcardDebug", "Generation failed", error)

            } finally {

                isGenerating = false

            }
        }
    }

    fun cancelGeneration() {
        generationJob?.cancel()
        generationJob = null
        isGenerating = false
        clearQuiz()
        clearFlashcards()
    }

    private fun clearQuiz() {
        generatedQuiz = null
        quizSource = null
    }

    private fun clearFlashcards() {
        generatedFlashcards = null
    }

    fun clearError() {
        generationError = null
    }

    //loads a shared quiz from teacher
    //sets the generated quiz to the quiz provided from teacher rather than AI
    fun loadQuiz(quiz: Quiz) {
        if(isGenerating) return

        generationError = null
        generatedQuiz = quiz
        quizSource = QuizSource.IMPORTED
    }


}