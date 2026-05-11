package com.example.messengerclient.domain.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val userId: Long,
    val username: String,
    val email: String
)