package com.example.messengerclient.domain.usecase

import com.example.messengerclient.domain.model.RegisterRequest
import com.example.messengerclient.domain.repository.AuthRepository

class RegisterUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, email: String, password: String) =
        authRepository.register(RegisterRequest(username, email, password))
}