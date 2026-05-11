package com.example.messengerclient.domain.usecase

import com.example.messengerclient.domain.repository.ChatRepository

class GetMessagesUseCase(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(chatId: Long) = chatRepository.getMessages(chatId)
}