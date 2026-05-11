package com.example.messengerclient.presentation.users

import com.example.messengerclient.domain.model.UserItem

data class UsersState(
    val users: List<UserItem> = emptyList(),
    val query: String = "",
    val history: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
