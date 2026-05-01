package com.example.fluentoapp.data.repository

import com.example.fluentoapp.data.local.TokenDataStore
import com.example.fluentoapp.data.remote.RetrofitClient
import com.example.fluentoapp.data.remote.dto.AuthResponse
import com.example.fluentoapp.data.remote.dto.LoginRequest
import com.example.fluentoapp.data.remote.dto.RegisterRequest

// Sealed class — success ya error, dono cases handle honge
sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val message: String) : AuthResult<Nothing>()
}

class AuthRepository(private val tokenDataStore: TokenDataStore) {

    private val api = RetrofitClient.instance

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): AuthResult<AuthResponse> {
        return try {
            val response = api.register(RegisterRequest(name, email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()!!
                // Token aur user info save karo
                body.data?.let { data ->
                    tokenDataStore.saveToken(data.token)
                    tokenDataStore.saveUserInfo(data.user.id, data.user.name)
                }
                AuthResult.Success(body)
            } else {
                AuthResult.Error(response.body()?.message ?: "Registration failed")
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): AuthResult<AuthResponse> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()!!
                body.data?.let { data ->
                    tokenDataStore.saveToken(data.token)
                    tokenDataStore.saveUserInfo(data.user.id, data.user.name)
                }
                AuthResult.Success(body)
            } else {
                AuthResult.Error(response.body()?.message ?: "Login failed")
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message}")
        }
    }
}