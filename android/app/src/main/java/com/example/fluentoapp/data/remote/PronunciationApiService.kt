package com.example.fluentoapp.data.remote

import com.example.fluentoapp.data.remote.dto.SavePronunciationRequest
import com.example.fluentoapp.data.remote.dto.SavePronunciationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface PronunciationApiService {

    @POST("api/pronunciation/save")
    suspend fun savePronunciationScore(
        @Header("Authorization") token: String,
        @Body request: SavePronunciationRequest
    ): Response<SavePronunciationResponse>
}