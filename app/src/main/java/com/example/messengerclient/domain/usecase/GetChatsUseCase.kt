package com.example.messengerclient.domain.usecase

import com.example.messengerclient.domain.repository.ChatRepository

class GetChatsUseCase(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke() = chatRepository.getChats()
}