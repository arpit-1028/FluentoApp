package com.example.fluentoapp.data.remote.dto

// Server se aane wala ek question ka shape
data class QuestionDto(
    val id:            String,
    val hindi:         String,
    val options:       List<String>,  // 4 shuffled options
    val correctAnswer: String,
    val category:      String,
    val level:         String
)

data class QuestionsResponse(
    val success: Boolean,
    val data:    QuestionsData?
)

data class QuestionsData(
    val questions: List<QuestionDto>,
    val total:     Int
)

// Score save karne ke liye request body
data class SaveScoreRequest(
    val correct: Int,
    val total:   Int,
    val level:   String
)

data class SaveScoreResponse(
    val success: Boolean,
    val data:    ScoreData?
)

data class ScoreData(
    val xpEarned:   Int,
    val totalXP:    Int,
    val correct:    Int,
    val total:      Int,
    val percentage: Int
)