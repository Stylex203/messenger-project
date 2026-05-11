package com.example.messengerclient.domain.repository

import com.example.messengerclient.domain.model.AuthResponse
import com.example.messengerclient.domain.model.LoginRequest
import com.example.messengerclient.domain.model.RegisterRequest

interface AuthRepository {
    suspend fun login(request: LoginRequest): Result<AuthResponse>
    suspend fun register(request: RegisterRequest): Result<AuthResponse>
    suspend fun logout()
    suspend fun isLoggedIn(): Boolean
    suspend fun getCurrentUserId(): Long
}