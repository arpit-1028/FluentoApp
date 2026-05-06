package com.example.fluentoapp.data.remote

import android.util.Log
import com.example.fluentoapp.data.remote.dto.PronunciationResult
import com.microsoft.cognitiveservices.speech.*
import com.microsoft.cognitiveservices.speech.audio.AudioConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AzureSpeechService {

    companion object {
        private const val TAG = "FluentoAzure"   // ✅ ADD THIS
        @Volatile
        private var activeRecognizer: SpeechRecognizer? = null
    }

    // 🔴 STOP FUNCTION (THIS IS MISSING)
    fun stopRecording() {
        android.util.Log.d("FluentoAzure", "🛑 Stop called")
        activeRecognizer?.stopContinuousRecognitionAsync()
    }

    suspend fun assessPronunciation(referenceText: String): PronunciationResult {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "📡 Connecting to Azure... region=${AzureConfig.SPEECH_REGION}")

                val speechConfig = SpeechConfig.fromSubscription(
                    AzureConfig.SPEECH_KEY,
                    AzureConfig.SPEECH_REGION
                )
                speechConfig.speechRecognitionLanguage = "en-US"

                // Silence timeouts — user ko bolne ka pura time do
                // InitialSilence: pehli awaaz aane tak kitna wait karo
                // EndSilence: baat khatam hone ke baad kitna wait karo
                speechConfig.setProperty(
                    PropertyId.SpeechServiceConnection_InitialSilenceTimeoutMs, "10000"
                )
                speechConfig.setProperty(
                    PropertyId.SpeechServiceConnection_EndSilenceTimeoutMs,     "2000"
                )

                // Pronunciation assessment config
                val pronunciationConfig = PronunciationAssessmentConfig(
                    referenceText,
                    PronunciationAssessmentGradingSystem.HundredMark,
                    PronunciationAssessmentGranularity.Phoneme,
                    true
                )

                Log.d(TAG, "🎤 Mic open — listening for: $referenceText")

                val audioConfig = AudioConfig.fromDefaultMicrophoneInput()
                val recognizer  = SpeechRecognizer(speechConfig, audioConfig)
                pronunciationConfig.applyTo(recognizer)

                // Recognized text ko logcat mein dikhao
                recognizer.recognized.addEventListener { _, e ->
                    Log.d(TAG, "🗣️ User said: '${e.result.text}'")
                }

                // Azure internally sun raha hai — yeh call tab return karti hai
                // jab speech detect ho ya timeout ho
                val result = recognizer.recognizeOnceAsync().get()

                Log.d(TAG, "📊 Azure result reason: ${result.reason}")

                recognizer.close()
                speechConfig.close()
                audioConfig.close()

                when (result.reason) {
                    ResultReason.RecognizedSpeech -> {
                        val pr = PronunciationAssessmentResult.fromResult(result)
                        Log.d(TAG, "✅ Accuracy=${pr.accuracyScore}, Fluency=${pr.fluencyScore}, Completeness=${pr.completenessScore}")
                        Log.d(TAG, "🗣️ Recognized text: '${result.text}'")

                        PronunciationResult(
                            word              = referenceText,
                            accuracyScore     = pr.accuracyScore,
                            fluencyScore      = pr.fluencyScore,
                            completenessScore = pr.completenessScore,
                            isSuccess         = true
                        )
                    }

                    ResultReason.NoMatch -> {
                        val detail = NoMatchDetails.fromResult(result)
                        Log.w(TAG, "⚠️ No match — reason: ${detail.reason}")
                        PronunciationResult(
                            word = referenceText, accuracyScore = 0.0,
                            fluencyScore = 0.0, completenessScore = 0.0,
                            isSuccess    = false,
                            errorMessage = "No speech detected — speak louder and clearly"
                        )
                    }

                    ResultReason.Canceled -> {
                        val cancel = CancellationDetails.fromResult(result)
                        Log.e(TAG, "❌ Canceled — reason: ${cancel.reason}, details: ${cancel.errorDetails}")
                        PronunciationResult(
                            word = referenceText, accuracyScore = 0.0,
                            fluencyScore = 0.0, completenessScore = 0.0,
                            isSuccess    = false,
                            errorMessage = "Azure error: ${cancel.errorDetails}"
                        )
                    }

                    else -> PronunciationResult(
                        word = referenceText, accuracyScore = 0.0,
                        fluencyScore = 0.0, completenessScore = 0.0,
                        isSuccess = false, errorMessage = "Unknown error"
                    )
                }

            } catch (e: Exception) {
                Log.e(TAG, "💥 Exception: ${e.message}", e)
                PronunciationResult(
                    word = referenceText, accuracyScore = 0.0,
                    fluencyScore = 0.0, completenessScore = 0.0,
                    isSuccess = false, errorMessage = "SDK Error: ${e.message}"
                )
            }
        }
    }
}