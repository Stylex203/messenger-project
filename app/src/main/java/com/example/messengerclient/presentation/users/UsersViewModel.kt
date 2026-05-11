package com.example.messengerclient.presentation.users

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.messengerclient.domain.usecase.CreateChatUseCase
import com.example.messengerclient.domain.usecase.GetUsersUseCase
import kotlinx.coroutines.launch

class UsersViewModel(
    private val getUsersUseCase: GetUsersUseCase,
    private val createChatUseCase: CreateChatUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = mutableStateOf(
        UsersState(
            query = savedStateHandle[KEY_QUERY] ?: "",
            history = savedStateHandle[KEY_HISTORY] ?: emptyList()
        )
    )
    val state: State<UsersState> = _state

    fun loadUsers() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            getUsersUseCase()
                .onSuccess {
                    _state.value = _state.value.copy(
                        users = it,
                        isLoading = false
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = it.message ?: "Ошибка загрузки пользователей"
                    )
                }
        }
    }

    fun onQueryChange(value: String) {
        _state.value = _state.value.copy(query = value)
        savedStateHandle[KEY_QUERY] = value
    }

    fun clearHistory() {
        _state.value = _state.value.copy(history = emptyList())
        savedStateHandle[KEY_HISTORY] = emptyList<String>()
    }

    fun onResultSelected(title: String) {
        addToHistory(title)
    }

    fun onHistorySelected(title: String) {
        onQueryChange(title)
        addToHistory(title)
    }

    fun createChat(otherUserId: Long, onResult: (Long?) -> Unit) {
        viewModelScope.launch {
            val chatId = createChatUseCase(otherUserId)
                .getOrNull()
                ?.id
            onResult(chatId)
        }
    }

    private fun addToHistory(value: String) {
        val trimmed = value.trim()
        if (trimmed.isBlank()) return

        val current = _state.value.history
        val updated = listOf(trimmed) + current.filterNot { it.equals(trimmed, ignoreCase = true) }
        val limited = updated.take(MAX_HISTORY)
        _state.value = _state.value.copy(history = limited)
        savedStateHandle[KEY_HISTORY] = limited
    }

    companion object {
        private const val KEY_QUERY = "query"
        private const val KEY_HISTORY = "history"
        private const val MAX_HISTORY = 10
    }
}
