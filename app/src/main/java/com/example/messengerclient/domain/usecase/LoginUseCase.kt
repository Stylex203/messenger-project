package com.example.messengerclient.domain.usecase

import com.example.messengerclient.domain.model.LoginRequest
import com.example.messengerclient.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String) =
        authRepository.login(LoginRequest(email, password))
}