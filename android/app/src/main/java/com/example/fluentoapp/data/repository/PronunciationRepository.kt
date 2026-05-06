package com.example.fluentoapp.data.repository

import com.example.fluentoapp.data.local.TokenDataStore
import com.example.fluentoapp.data.remote.AzureSpeechService
import com.example.fluentoapp.data.remote.RetrofitClient
import com.example.fluentoapp.data.remote.dto.PronunciationResult
import com.example.fluentoapp.data.remote.dto.PronunciationScoreData
import com.example.fluentoapp.data.remote.dto.SavePronunciationRequest
import kotlinx.coroutines.flow.first

class PronunciationRepository(
    private val tokenDataStore: TokenDataStore,
    private val speechService: AzureSpeechService = AzureSpeechService()
) {

    private val api = RetrofitClient.pronunciationInstance

    private suspend fun getAuthHeader(): String {
        val token = tokenDataStore.tokenFlow.first() ?: ""
        return "Bearer $token"
    }
    // stopRecording function add karo
    fun stopRecording() {
        speechService.stopRecording()
    }

    // Step 1: Azure se pronunciation assess karo
    // Step 2: Score backend pe save karo
    // Dono steps ek function mein
    suspend fun assessAndSave(
        referenceText: String,
        level:         String
    ): AuthResult<PronunciationScoreData> {

        // Azure call
        val azureResult = speechService.assessPronunciation(referenceText)

        if (!azureResult.isSuccess) {
            android.util.Log.e("FluentoRepo", "Azure failed: ${azureResult.errorMessage}")
            return AuthResult.Error(azureResult.errorMessage ?: "Assessment failed")
        }

        android.util.Log.d("FluentoRepo", "Azure success — saving to backend...")

        // Backend save
        return try {
            val token = getAuthHeader()
            android.util.Log.d("FluentoRepo", "Token: ${token.take(20)}...")

            val response = api.savePronunciationScore(
                token   = token,
                request = SavePronunciationRequest(
                    word              = referenceText,
                    level             = level,
                    accuracyScore     = azureResult.accuracyScore.toInt(),
                    fluencyScore      = azureResult.fluencyScore.toInt(),
                    completenessScore = azureResult.completenessScore.toInt()
                )
            )

            android.util.Log.d("FluentoRepo", "Backend response: ${response.code()} - ${response.body()?.success}")

            if (response.isSuccessful && response.body()?.success == true) {
                AuthResult.Success(response.body()!!.data!!)
            } else {
                val errBody = response.errorBody()?.string()
                android.util.Log.e("FluentoRepo", "Backend error: $errBody")
                AuthResult.Error("Score save failed: ${response.code()}")
            }
        } catch (e: Exception) {
            android.util.Log.e("FluentoRepo", "Network exception: ${e.message}")
            AuthResult.Error("Network error: ${e.message}")
        }
    }

    // Sirf assess karo — save mat karo (practice mode ke liye)
    suspend fun assessOnly(referenceText: String): AuthResult<PronunciationResult> {
        val result = speechService.assessPronunciation(referenceText)
        return if (result.isSuccess) AuthResult.Success(result)
        else AuthResult.Error(result.errorMessage ?: "Assessment failed")
    }
}