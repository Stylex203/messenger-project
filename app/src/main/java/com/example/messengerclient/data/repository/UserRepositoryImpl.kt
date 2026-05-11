package com.example.messengerclient.data.repository

import com.example.messengerclient.data.remote.api.UserApi
import com.example.messengerclient.domain.model.UserItem
import com.example.messengerclient.domain.repository.UserRepository

class UserRepositoryImpl(
    private val userApi: UserApi
) : UserRepository {

    override suspend fun getUsers(): Result<List<UserItem>> {
        return try {
            val users = userApi.getUsers().map {
                UserItem(
                    id = it.id,
                    username = it.username,
                    email = it.email
                )
            }
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}