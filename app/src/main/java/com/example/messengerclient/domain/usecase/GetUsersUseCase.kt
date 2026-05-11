package com.example.messengerclient.domain.usecase

import com.example.messengerclient.domain.repository.UserRepository

class GetUsersUseCase(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke() = userRepository.getUsers()
}