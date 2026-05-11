package com.example.messengerclient.presentation.chat

import com.example.messengerclient.domain.model.ChatItem

data class ChatListState(
    val chats: List<ChatItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)