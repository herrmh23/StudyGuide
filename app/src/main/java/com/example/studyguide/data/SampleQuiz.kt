package com.example.studyguide.data

import com.example.studyguide.models.AITemplates.Quiz
import com.example.studyguide.models.AITemplates.QuizQuestion

val sampleQuiz = Quiz(
    title = "Data Structures Practice Quiz",
    questions = listOf(
        QuizQuestion(
            questionText = "Which data structure follows FIFO?",
            answers = listOf(
                "Stack",
                "Queue",
                "Tree",
                "Graph"
            ),
            correctAnswerIndex = 1,
            explanation = "A queue follows First In, First Out."
        ),
        QuizQuestion(
            questionText = "What is the worst-case time complexity of Bubble Sort?",
            answers = listOf(
                "O(n)",
                "O(log n)",
                "O(n²)",
                "O(n log n)"
            ),
            correctAnswerIndex = 2,
            explanation = "Bubble Sort has quadratic worst-case time complexity."
        ),
        QuizQuestion(
            questionText = "Which algorithm requires sorted data?",
            answers = listOf(
                "Linear Search",
                "Binary Search",
                "Depth-First Search",
                "Breadth-First Search"
            ),
            correctAnswerIndex = 1,
            explanation = "Binary Search repeatedly divides a sorted search space."
        )
    )
)