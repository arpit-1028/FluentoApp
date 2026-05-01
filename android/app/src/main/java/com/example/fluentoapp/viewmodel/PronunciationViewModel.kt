package com.example.fluentoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fluentoapp.data.remote.dto.PronunciationScoreData
import com.example.fluentoapp.data.repository.AuthResult
import com.example.fluentoapp.data.repository.PronunciationRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable

// Recording ke 4 states
enum class RecordingState {
    IDLE,       // start se pehle — mic button dikhao
    RECORDING,  // azure SDK sun raha hai — stop button dikhao
    PROCESSING, // azure processing kar raha hai — loader dikhao
    DONE        // result aa gaya — score dikhao
}

data class PronunciationUiState(
    val recordingState: RecordingState          = RecordingState.IDLE,
    val currentWord:    String                  = "",
    val wordIndex:      Int                     = 0,   // words list mein position
    val result:         PronunciationScoreData? = null,
    val errorMessage:   String?                 = null,
    val isComplete:     Boolean                 = false // sab words ho gaye
)

class PronunciationViewModel(
    private val repository: PronunciationRepository,
    private val level:      String
) : ViewModel() {

    private val _uiState = MutableStateFlow(PronunciationUiState())
    val uiState: StateFlow<PronunciationUiState> = _uiState.asStateFlow()

    // Level ke hisaab se words/phrases/sentences
    private val wordsList = getWordsForLevel(level)

    init {
        // Pehla word set karo
        _uiState.value = _uiState.value.copy(
            currentWord = wordsList.firstOrNull() ?: ""
        )
    }

    // Mic button dabaya — recording shuru karo
    fun startRecording() {
        val state = _uiState.value
        if (state.recordingState != RecordingState.IDLE) return

        viewModelScope.launch {
            // RECORDING state — waveform dikhega, Azure internally sun raha hai
            // Yahan rukna zaroori hai — Azure khud detect karta hai jab speech khatam ho
            _uiState.value = state.copy(recordingState = RecordingState.RECORDING)

            android.util.Log.d("FluentoApp", "🎤 Recording started for: ${state.currentWord}")

            // Azure assess karo — yeh function tab tak block karta hai
            // jab tak user bolta rahe + silence detect na ho
            // Is wajah se RECORDING state puri listening ke dauran dikhta hai
            when (val result = repository.assessAndSave(state.currentWord, level)) {
                is AuthResult.Success -> {
                    android.util.Log.d("FluentoApp", "✅ Score: overall=${result.data.overallScore}, accuracy=${result.data.accuracyScore}")
                    _uiState.value = _uiState.value.copy(
                        recordingState = RecordingState.DONE,
                        result         = result.data
                    )
                }
                is AuthResult.Error -> {
                    android.util.Log.e("FluentoApp", "❌ Error: ${result.message}")
                    _uiState.value = _uiState.value.copy(
                        recordingState = RecordingState.IDLE,
                        errorMessage   = result.message
                    )
                }
            }
        }
    }

    // Next word pe jao
    fun nextWord() {
        val state    = _uiState.value
        val nextIndex = state.wordIndex + 1

        if (nextIndex >= wordsList.size) {
            _uiState.value = state.copy(isComplete = true)
        } else {
            _uiState.value = state.copy(
                wordIndex      = nextIndex,
                currentWord    = wordsList[nextIndex],
                recordingState = RecordingState.IDLE,
                result         = null,
                errorMessage   = null
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    // Level ke hisaab se words return karo
    private fun getWordsForLevel(level: String): List<String> = when (level) {
        "easy"   -> listOf(
            "Apple", "Water", "House", "Book", "Dog",
            "Cat", "Red", "Blue", "Tree", "Sun"
        )
        "medium" -> listOf(
            "Good morning", "My name is", "How are you",
            "Thank you very much", "I am learning",
            "Nice to meet you", "See you tomorrow",
            "I like this", "Very good", "Come here please"
        )
        "hard"   -> listOf(
            "I want to learn English every day",
            "The weather is very nice today",
            "Can you please help me with this",
            "I have been studying for two hours",
            "She is a very intelligent student"
        )
        else     -> listOf("Hello", "Water", "Apple")
    }
}

class PronunciationViewModelFactory(
    private val repository: PronunciationRepository,
    private val level:      String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return PronunciationViewModel(repository, level) as T
    }
}