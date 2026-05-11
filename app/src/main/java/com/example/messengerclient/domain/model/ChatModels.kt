package com.example.messengerclient.domain.model

data class ChatItem(
    val id: Long,
    val title: String,
    val lastMessage: String?
)

data class MessageItem(
    val id: Long,
    val senderId: Long,
    val senderName: String,
    val content: String,
    val createdAt: String,
    val isMine: Boolean
)

data class CreateChatRequest(
    val otherUserId: Long
)

data class SendMessageRequest(
    val content: String
)