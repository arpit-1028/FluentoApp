package com.example.fluentoapp.data.repository

import com.example.fluentoapp.data.local.TokenDataStore
import com.example.fluentoapp.data.remote.RetrofitClient
import com.example.fluentoapp.data.remote.dto.QuestionDto
import com.example.fluentoapp.data.remote.dto.SaveScoreRequest
import com.example.fluentoapp.data.remote.dto.ScoreData
import kotlinx.coroutines.flow.first

class QuizRepository(private val tokenDataStore: TokenDataStore) {

    private val api = RetrofitClient.quizInstance

    // Token DataStore se lo — suspend function hai isliye first() use karte hain
    private suspend fun getAuthHeader(): String {
        val token = tokenDataStore.tokenFlow.first() ?: ""
        return "Bearer $token"
    }

    suspend fun getQuestions(level: String): AuthResult<List<QuestionDto>> {
        return try {
            val response = api.getQuestions(
                token = getAuthHeader(),
                level = level
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val questions = response.body()!!.data?.questions ?: emptyList()
                AuthResult.Success(questions)
            } else {
                AuthResult.Error("Failed to load questions")
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }

    suspend fun saveScore(
        correct: Int,
        total:   Int,
        level:   String
    ): AuthResult<ScoreData> {
        return try {
            val response = api.saveScore(
                token   = getAuthHeader(),
                request = SaveScoreRequest(correct, total, level)
            )
            if (response.isSuccessful && response.body()?.success == true) {
                AuthResult.Success(response.body()!!.data!!)
            } else {
                AuthResult.Error("Failed to save score")
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }
}