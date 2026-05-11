package com.example.messengerclient.data.remote.api

import com.example.messengerclient.data.remote.dto.UserItemDto
import retrofit2.http.GET

interface UserApi {

    @GET("users")
    suspend fun getUsers(): List<UserItemDto>
}