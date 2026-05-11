package com.example.messengerclient.domain.usecase

import com.example.messengerclient.domain.repository.ChatRepository

class SendMessageUseCase(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(chatId: Long, content: String) =
        chatRepository.sendMessage(chatId, content)
}