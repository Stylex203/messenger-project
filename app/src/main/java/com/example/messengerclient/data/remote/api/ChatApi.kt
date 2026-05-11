package com.example.messengerclient.data.remote.api

import com.example.messengerclient.data.remote.dto.ChatItemDto
import com.example.messengerclient.data.remote.dto.CreateChatRequestDto
import com.example.messengerclient.data.remote.dto.MessageItemDto
import com.example.messengerclient.data.remote.dto.SendMessageRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ChatApi {

    @GET("chats")
    suspend fun getChats(): List<ChatItemDto>

    @POST("chats")
    suspend fun createChat(
        @Body request: CreateChatRequestDto
    ): ChatItemDto

    @GET("chats/{chatId}/messages")
    suspend fun getMessages(
        @Path("chatId") chatId: Long
    ): List<MessageItemDto>

    @POST("chats/{chatId}/messages")
    suspend fun sendMessage(
        @Path("chatId") chatId: Long,
        @Body request: SendMessageRequestDto
    ): MessageItemDto
}