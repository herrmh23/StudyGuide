package com.example.studyguide.models.AITemplates

const val MAX_FLASHCARDS = 10

data class FlashcardDeck (
    val title: String,
    val cards: List<Flashcard>
)