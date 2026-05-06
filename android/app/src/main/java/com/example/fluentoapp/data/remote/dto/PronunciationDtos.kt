package com.example.fluentoapp.data.remote.dto

// Azure se aane wala pronunciation result
// Yeh data class Azure SDK ke callback mein milega
data class PronunciationResult(
    val word:              String,
    val transcript:        String = "",  // user ne kya bola
    val accuracyScore:     Double,
    val fluencyScore:      Double,
    val completenessScore: Double,
    val isSuccess:         Boolean,
    val errorMessage:      String? = null
)

// Backend ko bhejne ke liye
data class SavePronunciationRequest(
    val word:              String,
    val level:             String,
    val accuracyScore:     Int,
    val fluencyScore:      Int,
    val completenessScore: Int
)

data class SavePronunciationResponse(
    val success: Boolean,
    val data:    PronunciationScoreData?
)

data class PronunciationScoreData(
    val overallScore:      Int,
    val accuracyScore:     Int,
    val fluencyScore:      Int,
    val completenessScore: Int,
    val xpEarned:          Int,
    val totalXP:           Int,
    val transcript:        String = ""
)