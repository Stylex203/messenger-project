package com.example.messengerclient.domain.usecase

import com.example.messengerclient.domain.repository.ChatRepository

class CreateChatUseCase(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(otherUserId: Long) =
        chatRepository.createChat(otherUserId)
}