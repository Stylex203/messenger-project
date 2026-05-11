package com.example.messengerclient.data.remote.dto

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class RegisterRequestDto(
    val username: String,
    val email: String,
    val password: String
)

data class AuthResponseDto(
    val token: String,
    val userId: Long,
    val username: String,
    val email: String
)