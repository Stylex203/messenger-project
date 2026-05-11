package com.example.messengerserver

import com.example.messengerserver.db.DatabaseFactory
import com.example.messengerserver.model.CreateChatRequest
import com.example.messengerserver.model.LoginRequest
import com.example.messengerserver.model.RegisterRequest
import com.example.messengerserver.model.SendMessageRequest
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.jackson.jackson
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.callloging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun main() {
    DatabaseFactory.init()

    embeddedServer(
        factory = Netty,
        port = 8080,
        host = "0.0.0.0"
    ) {
        install(CallLogging)
        install(CORS) {
            anyHost()
            allowHeader("Authorization")
            allowHeader("Content-Type")
        }
        install(ContentNegotiation) {
            jackson()
        }

        routing {
            post("/auth/register") {
                handleRequest(call) {
                    val request = call.receive<RegisterRequest>()
                    call.respond(DatabaseFactory.register(request.username, request.email, request.password))
                }
            }

            post("/auth/login") {
                handleRequest(call) {
                    val request = call.receive<LoginRequest>()
                    call.respond(DatabaseFactory.login(request.email, request.password))
                }
            }

            get("/users") {
                handleRequest(call) {
                    withAuthorizedUser(call) { userId ->
                        call.respond(DatabaseFactory.getUsers(userId))
                    }
                }
            }

            route("/chats") {
                get {
                    handleRequest(call) {
                        withAuthorizedUser(call) { userId ->
                            call.respond(DatabaseFactory.getChats(userId))
                        }
                    }
                }

                post {
                    handleRequest(call) {
                        withAuthorizedUser(call) { userId ->
                            val request = call.receive<CreateChatRequest>()
                            call.respond(DatabaseFactory.createOrGetDirectChat(userId, request.otherUserId))
                        }
                    }
                }

                get("/{chatId}/messages") {
                    handleRequest(call) {
                        withAuthorizedUser(call) { userId ->
                            val chatId = call.parameters["chatId"]?.toLongOrNull()
                                ?: error("Некорректный chatId")
                            call.respond(DatabaseFactory.getMessages(chatId, userId))
                        }
                    }
                }

                post("/{chatId}/messages") {
                    handleRequest(call) {
                        withAuthorizedUser(call) { userId ->
                            val chatId = call.parameters["chatId"]?.toLongOrNull()
                                ?: error("Некорректный chatId")
                            val request = call.receive<SendMessageRequest>()
                            call.respond(DatabaseFactory.sendMessage(chatId, userId, request.content))
                        }
                    }
                }
            }
        }
    }.start(wait = true)
}

private suspend fun withAuthorizedUser(
    call: ApplicationCall,
    block: suspend (Long) -> Unit
) {
    val authHeader = call.request.headers["Authorization"]
        ?: return call.respond(HttpStatusCode.Unauthorized, mapOf("message" to "Требуется авторизация"))

    val token = authHeader.removePrefix("Bearer ").trim()
    if (token.isBlank()) {
        call.respond(HttpStatusCode.Unauthorized, mapOf("message" to "Некорректный токен"))
        return
    }

    val userId = DatabaseFactory.findUserIdByToken(token)
    if (userId == null) {
        call.respond(HttpStatusCode.Unauthorized, mapOf("message" to "Сессия не найдена"))
        return
    }

    block(userId)
}

private suspend fun handleRequest(
    call: ApplicationCall,
    block: suspend () -> Unit
) {
    try {
        block()
    } catch (e: IllegalArgumentException) {
        call.respond(HttpStatusCode.BadRequest, mapOf("message" to (e.message ?: "Некорректный запрос")))
    } catch (e: IllegalStateException) {
        call.respond(HttpStatusCode.BadRequest, mapOf("message" to (e.message ?: "Ошибка обработки запроса")))
    } catch (e: Throwable) {
        call.respond(HttpStatusCode.InternalServerError, mapOf("message" to (e.message ?: "Внутренняя ошибка сервера")))
    }
}
