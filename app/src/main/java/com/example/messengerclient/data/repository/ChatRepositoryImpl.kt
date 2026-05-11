package com.example.messengerclient.data.repository

import com.example.messengerclient.data.remote.api.ChatApi
import com.example.messengerclient.data.remote.dto.CreateChatRequestDto
import com.example.messengerclient.data.remote.dto.SendMessageRequestDto
import com.example.messengerclient.domain.model.ChatItem
import com.example.messengerclient.domain.model.MessageItem
import com.example.messengerclient.domain.repository.ChatRepository

class ChatRepositoryImpl(
    private val chatApi: ChatApi
) : ChatRepository {

    override suspend fun getChats(): Result<List<ChatItem>> {
        return try {
            val chats = chatApi.getChats().map {
                ChatItem(
                    id = it.id,
                    title = it.title,
                    lastMessage = it.lastMessage
                )
            }
            Result.success(chats)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createChat(otherUserId: Long): Result<ChatItem> {
        return try {
            val chat = chatApi.createChat(CreateChatRequestDto(otherUserId)).let {
                ChatItem(
                    id = it.id,
                    title = it.title,
                    lastMessage = it.lastMessage
                )
            }
            Result.success(chat)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMessages(chatId: Long): Result<List<MessageItem>> {
        return try {
            val messages = chatApi.getMessages(chatId).map {
                MessageItem(
                    id = it.id,
                    senderId = it.senderId,
                    senderName = it.senderName,
                    content = it.content,
                    createdAt = it.createdAt,
                    isMine = it.isMine
                )
            }
            Result.success(messages)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendMessage(chatId: Long, content: String): Result<MessageItem> {
        return try {
            val message = chatApi.sendMessage(
                chatId = chatId,
                request = SendMessageRequestDto(content)
            ).let {
                MessageItem(
                    id = it.id,
                    senderId = it.senderId,
                    senderName = it.senderName,
                    content = it.content,
                    createdAt = it.createdAt,
                    isMine = it.isMine
                )
            }
            Result.success(message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}