package com.example.fluentoapp.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val currentStreak: Int,
    val totalXP: Int
)