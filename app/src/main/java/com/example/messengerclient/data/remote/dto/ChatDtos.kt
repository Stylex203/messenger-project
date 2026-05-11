package com.example.messengerclient.data.remote.dto

data class ChatItemDto(
    val id: Long,
    val title: String,
    val lastMessage: String?
)

data class MessageItemDto(
    val id: Long,
    val senderId: Long,
    val senderName: String,
    val content: String,
    val createdAt: String,
    val isMine: Boolean
)

data class CreateChatRequestDto(
    val otherUserId: Long
)

data class SendMessageRequestDto(
    val content: String
)