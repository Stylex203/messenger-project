package com.example.messengerclient.data.repository

import com.example.messengerclient.data.local.TokenManager
import com.example.messengerclient.data.remote.api.AuthApi
import com.example.messengerclient.data.remote.dto.LoginRequestDto
import com.example.messengerclient.data.remote.dto.RegisterRequestDto
import com.example.messengerclient.domain.model.AuthResponse
import com.example.messengerclient.domain.model.LoginRequest
import com.example.messengerclient.domain.model.RegisterRequest
import com.example.messengerclient.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(request: LoginRequest): Result<AuthResponse> {
        return try {
            val response = authApi.login(
                LoginRequestDto(
                    email = request.email,
                    password = request.password
                )
            )

            tokenManager.saveToken(response.token)
            tokenManager.saveUserId(response.userId)

            Result.success(
                AuthResponse(
                    token = response.token,
                    userId = response.userId,
                    username = response.username,
                    email = response.email
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(request: RegisterRequest): Result<AuthResponse> {
        return try {
            val response = authApi.register(
                RegisterRequestDto(
                    username = request.username,
                    email = request.email,
                    password = request.password
                )
            )

            tokenManager.saveToken(response.token)
            tokenManager.saveUserId(response.userId)

            Result.success(
                AuthResponse(
                    token = response.token,
                    userId = response.userId,
                    username = response.username,
                    email = response.email
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        tokenManager.clear()
    }

    override suspend fun isLoggedIn(): Boolean {
        return !tokenManager.getToken().isNullOrBlank()
    }

    override suspend fun getCurrentUserId(): Long {
        return tokenManager.getUserId()
    }
}