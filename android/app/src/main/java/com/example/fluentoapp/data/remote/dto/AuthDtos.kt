package com.example.fluentoapp.data.remote.dto

import com.google.gson.annotations.SerializedName

// ── Requests ──────────────────────────────────────────────

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

// ── Responses ─────────────────────────────────────────────

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val data: AuthData?
)

data class AuthData(
    val user: UserDto,
    val token: String
)

data class UserDto(
    @SerializedName("_id")      val id: String,
    val name: String,
    val email: String,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalXP: Int
)