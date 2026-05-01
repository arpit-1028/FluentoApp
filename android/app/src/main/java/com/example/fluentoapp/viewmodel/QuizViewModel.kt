package com.example.fluentoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fluentoapp.data.remote.dto.QuestionDto
import com.example.fluentoapp.data.repository.AuthResult
import com.example.fluentoapp.data.repository.QuizRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Quiz ke ek question ki state
data class QuizUiState(
    val questions:       List<QuestionDto> = emptyList(),
    val currentIndex:    Int               = 0,    // konsa question chal raha hai
    val selectedAnswer:  String?           = null, // user ne kya select kiya
    val isAnswerLocked:  Boolean           = false, // answer select hone ke baad lock ho
    val correctCount:    Int               = 0,
    val isLoading:       Boolean           = false,
    val isQuizComplete:  Boolean           = false, // sab questions ho gaye
    val errorMessage:    String?           = null,
    val xpEarned:        Int               = 0,
    val percentage:      Int               = 0,
    val level:           String            = "easy"
)

class QuizViewModel(private val repository: QuizRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    // Current question shortcut
    val currentQuestion: QuestionDto?
        get() = _uiState.value.questions.getOrNull(_uiState.value.currentIndex)

    // Questions load karo — level pass karo
    fun loadQuestions(level: String) {
        viewModelScope.launch {
            _uiState.value = QuizUiState(isLoading = true, level = level)

            when (val result = repository.getQuestions(level)) {
                is AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        questions  = result.data,
                        isLoading  = false
                    )
                }
                is AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading    = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    // User ne koi option tap kiya
    fun selectAnswer(answer: String) {
        val state = _uiState.value
        // Already locked hai toh ignore karo
        if (state.isAnswerLocked) return

        val isCorrect = answer == currentQuestion?.correctAnswer

        _uiState.value = state.copy(
            selectedAnswer = answer,
            isAnswerLocked = true, // ab aur tap nahi hoga
            correctCount   = if (isCorrect) state.correctCount + 1 else state.correctCount
        )
    }

    // "Next" button tap kiya
    fun nextQuestion() {
        val state = _uiState.value
        val nextIndex = state.currentIndex + 1

        if (nextIndex >= state.questions.size) {
            // Quiz khatam — score save karo
            finishQuiz()
        } else {
            // Next question pe jao, lock reset karo
            _uiState.value = state.copy(
                currentIndex   = nextIndex,
                selectedAnswer = null,
                isAnswerLocked = false
            )
        }
    }

    private fun finishQuiz() {
        val state = _uiState.value
        viewModelScope.launch {
            when (val result = repository.saveScore(
                correct = state.correctCount,
                total   = state.questions.size,
                level   = state.level
            )) {
                is AuthResult.Success -> {
                    _uiState.value = state.copy(
                        isQuizComplete = true,
                        xpEarned       = result.data.xpEarned,
                        percentage     = result.data.percentage
                    )
                }
                is AuthResult.Error -> {
                    // Score save fail hua — phir bhi result dikhao
                    _uiState.value = state.copy(
                        isQuizComplete = true,
                        percentage     = if (state.questions.isNotEmpty())
                            ((state.correctCount * 100) / state.questions.size) else 0
                    )
                }
            }
        }
    }

    // Quiz dobara khelo
    fun restartQuiz() {
        loadQuestions(_uiState.value.level)
    }
}

// Factory — Repository inject karne ke liye
class QuizViewModelFactory(
    private val repository: QuizRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return QuizViewModel(repository) as T
    }
}