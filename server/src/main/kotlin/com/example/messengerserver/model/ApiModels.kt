package com.example.messengerserver.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val userId: Long,
    val username: String,
    val email: String
)

data class UserItem(
    val id: Long,
    val username: String,
    val email: String
)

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
