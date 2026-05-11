package com.example.messengerserver.db

import com.example.messengerserver.model.AuthResponse
import com.example.messengerserver.model.ChatItem
import com.example.messengerserver.model.MessageItem
import com.example.messengerserver.model.UserItem
import java.security.MessageDigest
import java.sql.Connection
import java.sql.DriverManager
import java.sql.Timestamp
import java.time.Instant
import java.util.Properties
import java.util.UUID

object DatabaseFactory {
    private lateinit var dbUrl: String
    private lateinit var dbUser: String
    private lateinit var dbPassword: String

    fun init() {
        Class.forName("org.postgresql.Driver")

        val properties = loadDbProperties()
        dbUrl = System.getenv("DB_URL")
            ?: properties.getProperty("db.url")
            ?: "jdbc:postgresql://localhost:5432/messenger"
        dbUser = System.getenv("DB_USER")
            ?: properties.getProperty("db.user")
            ?: "postgres"
        dbPassword = System.getenv("DB_PASSWORD")
            ?: properties.getProperty("db.password")
            ?: "postgres"

        connection().use { conn ->
            conn.createStatement().use { statement ->
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS users (
                        id BIGSERIAL PRIMARY KEY,
                        username TEXT NOT NULL UNIQUE,
                        email TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS sessions (
                        token TEXT PRIMARY KEY,
                        user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                        created_at TIMESTAMP NOT NULL
                    )
                    """.trimIndent()
                )
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS chats (
                        id BIGSERIAL PRIMARY KEY,
                        created_at TIMESTAMP NOT NULL
                    )
                    """.trimIndent()
                )
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS chat_participants (
                        chat_id BIGINT NOT NULL REFERENCES chats(id) ON DELETE CASCADE,
                        user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                        PRIMARY KEY(chat_id, user_id),
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                    )
                    """.trimIndent()
                )
                statement.executeUpdate(
                    """
                    CREATE TABLE IF NOT EXISTS messages (
                        id BIGSERIAL PRIMARY KEY,
                        chat_id BIGINT NOT NULL REFERENCES chats(id) ON DELETE CASCADE,
                        sender_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                        content TEXT NOT NULL,
                        created_at TIMESTAMP NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }

    fun register(username: String, email: String, password: String): AuthResponse {
        val normalizedUsername = username.trim()
        val normalizedEmail = email.trim().lowercase()
        require(normalizedUsername.isNotBlank()) { "Имя пользователя не может быть пустым" }
        require(normalizedEmail.isNotBlank()) { "Email не может быть пустым" }
        require(password.isNotBlank()) { "Пароль не может быть пустым" }

        connection().use { conn ->
            if (userExistsByEmail(conn, normalizedEmail)) {
                error("Пользователь с таким email уже существует")
            }
            if (userExistsByUsername(conn, normalizedUsername)) {
                error("Пользователь с таким именем уже существует")
            }

            val passwordHash = hashPassword(password)
            val userId = conn.prepareStatement(
                "INSERT INTO users(username, email, password_hash) VALUES (?, ?, ?)",
                java.sql.Statement.RETURN_GENERATED_KEYS
            ).use { statement ->
                statement.setString(1, normalizedUsername)
                statement.setString(2, normalizedEmail)
                statement.setString(3, passwordHash)
                statement.executeUpdate()
                statement.generatedKeys.use { keys ->
                    if (keys.next()) keys.getLong(1) else error("Не удалось создать пользователя")
                }
            }

            return createSession(conn, userId, normalizedUsername, normalizedEmail)
        }
    }

    fun login(email: String, password: String): AuthResponse {
        val normalizedEmail = email.trim().lowercase()
        require(normalizedEmail.isNotBlank()) { "Email не может быть пустым" }
        require(password.isNotBlank()) { "Пароль не может быть пустым" }

        connection().use { conn ->
            val user = conn.prepareStatement(
                "SELECT id, username, email, password_hash FROM users WHERE email = ?"
            ).use { statement ->
                statement.setString(1, normalizedEmail)
                statement.executeQuery().use { rs ->
                    if (!rs.next()) {
                        error("Неверный email или пароль")
                    }
                    UserRecord(
                        id = rs.getLong("id"),
                        username = rs.getString("username"),
                        email = rs.getString("email"),
                        passwordHash = rs.getString("password_hash")
                    )
                }
            }

            if (user.passwordHash != hashPassword(password)) {
                error("Неверный email или пароль")
            }

            return createSession(conn, user.id, user.username, user.email)
        }
    }

    fun findUserIdByToken(token: String): Long? {
        return connection().use { conn ->
            conn.prepareStatement("SELECT user_id FROM sessions WHERE token = ?").use { statement ->
                statement.setString(1, token)
                statement.executeQuery().use { rs ->
                    if (rs.next()) rs.getLong("user_id") else null
                }
            }
        }
    }

    fun getUsers(currentUserId: Long): List<UserItem> {
        return connection().use { conn ->
            conn.prepareStatement(
                """
                SELECT id, username, email
                FROM users
                WHERE id <> ?
                ORDER BY LOWER(username), id
                """.trimIndent()
            ).use { statement ->
                statement.setLong(1, currentUserId)
                statement.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) {
                            add(
                                UserItem(
                                    id = rs.getLong("id"),
                                    username = rs.getString("username"),
                                    email = rs.getString("email")
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun getChats(currentUserId: Long): List<ChatItem> {
        return connection().use { conn ->
            conn.prepareStatement(
                """
                SELECT
                    c.id,
                    COALESCE(other_user.username, 'Чат') AS title,
                    (
                        SELECT m.content
                        FROM messages m
                        WHERE m.chat_id = c.id
                        ORDER BY m.id DESC
                        LIMIT 1
                    ) AS last_message
                FROM chats c
                INNER JOIN chat_participants current_participant
                    ON current_participant.chat_id = c.id AND current_participant.user_id = ?
                LEFT JOIN chat_participants other_participant
                    ON other_participant.chat_id = c.id AND other_participant.user_id <> ?
                LEFT JOIN users other_user
                    ON other_user.id = other_participant.user_id
                GROUP BY c.id, other_user.username
                ORDER BY
                    COALESCE((
                        SELECT MAX(m.id)
                        FROM messages m
                        WHERE m.chat_id = c.id
                    ), 0) DESC,
                    c.id DESC
                """.trimIndent()
            ).use { statement ->
                statement.setLong(1, currentUserId)
                statement.setLong(2, currentUserId)
                statement.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) {
                            add(
                                ChatItem(
                                    id = rs.getLong("id"),
                                    title = rs.getString("title"),
                                    lastMessage = rs.getString("last_message")
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun createOrGetDirectChat(currentUserId: Long, otherUserId: Long): ChatItem {
        require(currentUserId != otherUserId) { "Нельзя создать чат с самим собой" }

        connection().use { conn ->
            if (!userExistsById(conn, otherUserId)) {
                error("Пользователь не найден")
            }

            val existingChatId = conn.prepareStatement(
                """
                SELECT c.id
                FROM chats c
                INNER JOIN chat_participants first_user
                    ON first_user.chat_id = c.id AND first_user.user_id = ?
                INNER JOIN chat_participants second_user
                    ON second_user.chat_id = c.id AND second_user.user_id = ?
                WHERE (
                    SELECT COUNT(*)
                    FROM chat_participants cp
                    WHERE cp.chat_id = c.id
                ) = 2
                LIMIT 1
                """.trimIndent()
            ).use { statement ->
                statement.setLong(1, currentUserId)
                statement.setLong(2, otherUserId)
                statement.executeQuery().use { rs ->
                    if (rs.next()) rs.getLong("id") else null
                }
            }

            val chatId = existingChatId ?: createChat(conn, currentUserId, otherUserId)
            return getChatById(conn, chatId, currentUserId)
        }
    }

    fun getMessages(chatId: Long, currentUserId: Long): List<MessageItem> {
        connection().use { conn ->
            ensureChatParticipant(conn, chatId, currentUserId)

            return conn.prepareStatement(
                """
                SELECT m.id, m.sender_id, u.username, m.content, m.created_at
                FROM messages m
                INNER JOIN users u ON u.id = m.sender_id
                WHERE m.chat_id = ?
                ORDER BY m.id ASC
                """.trimIndent()
            ).use { statement ->
                statement.setLong(1, chatId)
                statement.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) {
                            val senderId = rs.getLong("sender_id")
                            add(
                                MessageItem(
                                    id = rs.getLong("id"),
                                    senderId = senderId,
                                    senderName = rs.getString("username"),
                                    content = rs.getString("content"),
                                    createdAt = rs.getTimestamp("created_at").toInstant().toString(),
                                    isMine = senderId == currentUserId
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun sendMessage(chatId: Long, currentUserId: Long, content: String): MessageItem {
        val trimmedContent = content.trim()
        require(trimmedContent.isNotBlank()) { "Сообщение не может быть пустым" }

        connection().use { conn ->
            ensureChatParticipant(conn, chatId, currentUserId)

            val createdAt = Instant.now()
            val messageId = conn.prepareStatement(
                "INSERT INTO messages(chat_id, sender_id, content, created_at) VALUES (?, ?, ?, ?)",
                java.sql.Statement.RETURN_GENERATED_KEYS
            ).use { statement ->
                statement.setLong(1, chatId)
                statement.setLong(2, currentUserId)
                statement.setString(3, trimmedContent)
                statement.setTimestamp(4, Timestamp.from(createdAt))
                statement.executeUpdate()
                statement.generatedKeys.use { keys ->
                    if (keys.next()) keys.getLong(1) else error("Не удалось сохранить сообщение")
                }
            }

            val senderName = getUsernameById(conn, currentUserId)
            return MessageItem(
                id = messageId,
                senderId = currentUserId,
                senderName = senderName,
                content = trimmedContent,
                createdAt = createdAt.toString(),
                isMine = true
            )
        }
    }

    private fun createSession(conn: Connection, userId: Long, username: String, email: String): AuthResponse {
        val token = UUID.randomUUID().toString()
        conn.prepareStatement("INSERT INTO sessions(token, user_id, created_at) VALUES (?, ?, ?)").use { statement ->
            statement.setString(1, token)
            statement.setLong(2, userId)
            statement.setTimestamp(3, Timestamp.from(Instant.now()))
            statement.executeUpdate()
        }
        return AuthResponse(
            token = token,
            userId = userId,
            username = username,
            email = email
        )
    }

    private fun createChat(conn: Connection, currentUserId: Long, otherUserId: Long): Long {
        val chatId = conn.prepareStatement(
            "INSERT INTO chats(created_at) VALUES (?)",
            java.sql.Statement.RETURN_GENERATED_KEYS
        ).use { statement ->
            statement.setTimestamp(1, Timestamp.from(Instant.now()))
            statement.executeUpdate()
            statement.generatedKeys.use { keys ->
                if (keys.next()) keys.getLong(1) else error("Не удалось создать чат")
            }
        }

        conn.prepareStatement("INSERT INTO chat_participants(chat_id, user_id) VALUES (?, ?)").use { statement ->
            statement.setLong(1, chatId)
            statement.setLong(2, currentUserId)
            statement.executeUpdate()

            statement.setLong(1, chatId)
            statement.setLong(2, otherUserId)
            statement.executeUpdate()
        }

        return chatId
    }

    private fun getChatById(conn: Connection, chatId: Long, currentUserId: Long): ChatItem {
        return conn.prepareStatement(
            """
            SELECT
                c.id,
                COALESCE(other_user.username, 'Чат') AS title,
                (
                    SELECT m.content
                    FROM messages m
                    WHERE m.chat_id = c.id
                    ORDER BY m.id DESC
                    LIMIT 1
                ) AS last_message
            FROM chats c
            INNER JOIN chat_participants current_participant
                ON current_participant.chat_id = c.id AND current_participant.user_id = ?
            LEFT JOIN chat_participants other_participant
                ON other_participant.chat_id = c.id AND other_participant.user_id <> ?
            LEFT JOIN users other_user
                ON other_user.id = other_participant.user_id
            WHERE c.id = ?
            """.trimIndent()
        ).use { statement ->
            statement.setLong(1, currentUserId)
            statement.setLong(2, currentUserId)
            statement.setLong(3, chatId)
            statement.executeQuery().use { rs ->
                if (!rs.next()) error("Чат не найден")
                ChatItem(
                    id = rs.getLong("id"),
                    title = rs.getString("title"),
                    lastMessage = rs.getString("last_message")
                )
            }
        }
    }

    private fun ensureChatParticipant(conn: Connection, chatId: Long, userId: Long) {
        val exists = conn.prepareStatement(
            "SELECT 1 FROM chat_participants WHERE chat_id = ? AND user_id = ?"
        ).use { statement ->
            statement.setLong(1, chatId)
            statement.setLong(2, userId)
            statement.executeQuery().use { rs -> rs.next() }
        }

        if (!exists) {
            error("Чат не найден или доступ запрещен")
        }
    }

    private fun userExistsByEmail(conn: Connection, email: String): Boolean {
        return conn.prepareStatement("SELECT 1 FROM users WHERE email = ?").use { statement ->
            statement.setString(1, email)
            statement.executeQuery().use { rs -> rs.next() }
        }
    }

    private fun userExistsByUsername(conn: Connection, username: String): Boolean {
        return conn.prepareStatement("SELECT 1 FROM users WHERE username = ?").use { statement ->
            statement.setString(1, username)
            statement.executeQuery().use { rs -> rs.next() }
        }
    }

    private fun userExistsById(conn: Connection, userId: Long): Boolean {
        return conn.prepareStatement("SELECT 1 FROM users WHERE id = ?").use { statement ->
            statement.setLong(1, userId)
            statement.executeQuery().use { rs -> rs.next() }
        }
    }

    private fun getUsernameById(conn: Connection, userId: Long): String {
        return conn.prepareStatement("SELECT username FROM users WHERE id = ?").use { statement ->
            statement.setLong(1, userId)
            statement.executeQuery().use { rs ->
                if (!rs.next()) error("Пользователь не найден")
                rs.getString("username")
            }
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun loadDbProperties(): Properties {
        val properties = Properties()
        val resourceStream = javaClass.classLoader.getResourceAsStream("db.properties") ?: return properties
        resourceStream.use(properties::load)
        return properties
    }

    private fun connection(): Connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword)

    private data class UserRecord(
        val id: Long,
        val username: String,
        val email: String,
        val passwordHash: String
    )
}
