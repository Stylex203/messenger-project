package com.example.messengerclient.domain.repository

import com.example.messengerclient.domain.model.ChatItem
import com.example.messengerclient.domain.model.MessageItem

interface ChatRepository {
    suspend fun getChats(): Result<List<ChatItem>>
    suspend fun createChat(otherUserId: Long): Result<ChatItem>
    suspend fun getMessages(chatId: Long): Result<List<MessageItem>>
    suspend fun sendMessage(chatId: Long, content: String): Result<MessageItem>
}