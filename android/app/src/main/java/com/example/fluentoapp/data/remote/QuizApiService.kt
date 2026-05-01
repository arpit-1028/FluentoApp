package com.example.fluentoapp.data.remote

import com.example.fluentoapp.data.remote.dto.QuestionsResponse
import com.example.fluentoapp.data.remote.dto.SaveScoreRequest
import com.example.fluentoapp.data.remote.dto.SaveScoreResponse
import retrofit2.Response
import retrofit2.http.*

interface QuizApiService {

    // ?level=easy query parameter
    @GET("api/questions")
    suspend fun getQuestions(
        @Header("Authorization") token: String,
        @Query("level") level: String,
        @Query("limit") limit: Int = 10
    ): Response<QuestionsResponse>

    @POST("api/score/save")
    suspend fun saveScore(
        @Header("Authorization") token: String,
        @Body request: SaveScoreRequest
    ): Response<SaveScoreResponse>
}