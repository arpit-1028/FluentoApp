package com.example.fluentoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fluentoapp.data.repository.AuthRepository
import com.example.fluentoapp.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// UI State — screen pe kya dikhana hai yeh decide karta hai
data class AuthUiState(
    val isLoading:    Boolean = false,
    val errorMessage: String? = null,
    val isSuccess:    Boolean = false,
    val userName:     String  = ""
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            when (val result = repository.register(name, email, password)) {
                is AuthResult.Success -> {
                    _uiState.value = AuthUiState(
                        isSuccess = true,
                        userName  = result.data.data?.user?.name ?: ""
                    )
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState(errorMessage = result.message)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            when (val result = repository.login(email, password)) {
                is AuthResult.Success -> {
                    _uiState.value = AuthUiState(
                        isSuccess = true,
                        userName  = result.data.data?.user?.name ?: ""
                    )
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState(errorMessage = result.message)
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}