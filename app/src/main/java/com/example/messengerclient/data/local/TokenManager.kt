package com.example.messengerclient.data.local

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class TokenManager(
    private val context: Context
) {
    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var cachedUserId: Long? = null

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("token")
        private val USER_ID_KEY = longPreferencesKey("user_id")
    }

    suspend fun preload() {
        val prefs = context.dataStore.data.first()
        cachedToken = prefs[TOKEN_KEY]
        cachedUserId = prefs[USER_ID_KEY]
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
        cachedToken = token
    }

    suspend fun saveUserId(userId: Long) {
        context.dataStore.edit { prefs ->
            prefs[USER_ID_KEY] = userId
        }
        cachedUserId = userId
    }

    suspend fun getToken(): String? {
        cachedToken?.let { return it }

        val prefs = context.dataStore.data.first()
        val token = prefs[TOKEN_KEY]
        cachedToken = token
        return token
    }

    suspend fun getUserId(): Long {
        cachedUserId?.let { return it }

        val prefs = context.dataStore.data.first()
        val userId = prefs[USER_ID_KEY] ?: -1L
        cachedUserId = userId
        return userId
    }

    suspend fun clear() {
        context.dataStore.edit { prefs: MutablePreferences ->
            prefs.clear()
        }
        cachedToken = null
        cachedUserId = null
    }
}
