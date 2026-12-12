package com.example.studyguide.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.studyguide.models.AITemplates.QuizResult

class QuizResultsViewModel: ViewModel() {

    var results by mutableStateOf<List<QuizResult>>(emptyList())
        private set

    fun addResult(result: QuizResult): Boolean {

        //protect against repeat submissions
        if (results.any { it.id == result.id }) {
            return false
        }

        results = results + result
        return true
    }

    //group quizzes by quizId
    fun getGroupedResults(): Map<String, List<QuizResult>> {
        return results.groupBy { it.quizId }
    }

    fun getQuizResults(quizId: String): List<QuizResult> {
        return results.filter { it.quizId == quizId }
    }

    fun removeResult(resultId: String) {
        results = results.filter { it.id != resultId }
    }

    fun clearResults() {
        results = emptyList()
    }
}

