package com.example.messengerclient.domain.repository

import com.example.messengerclient.domain.model.UserItem

interface UserRepository {
    suspend fun getUsers(): Result<List<UserItem>>
}