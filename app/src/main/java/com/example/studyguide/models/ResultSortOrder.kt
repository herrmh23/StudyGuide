package com.example.studyguide.models

enum class ResultSortOrder(val label: String) {
    NAME("Name (A-Z)"),
    HIGHEST_SCORE("Highest Score"),
    LOWEST_SCORE("Lowest Score"),
    NEWEST("Newest Submission"),
    OLDEST("Oldest Submission")
}