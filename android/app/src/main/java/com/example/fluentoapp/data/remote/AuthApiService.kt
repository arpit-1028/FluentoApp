package com.example.fluentoapp.data.remote

import com.example.fluentoapp.data.remote.dto.AuthResponse
import com.example.fluentoapp.data.remote.dto.LoginRequest
import com.example.fluentoapp.data.remote.dto.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
}