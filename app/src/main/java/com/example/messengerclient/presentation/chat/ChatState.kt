package com.example.messengerclient.presentation.chat

import com.example.messengerclient.domain.model.MessageItem

data class ChatState(
    val messages: List<MessageItem> = emptyList(),
    val input: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)