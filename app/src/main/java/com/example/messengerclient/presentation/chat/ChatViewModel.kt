    package com.example.messengerclient.presentation.chat

    import androidx.lifecycle.ViewModel
    import androidx.lifecycle.viewModelScope
    import com.example.messengerclient.domain.usecase.GetMessagesUseCase
    import com.example.messengerclient.domain.usecase.SendMessageUseCase
    import kotlinx.coroutines.flow.MutableStateFlow
    import kotlinx.coroutines.flow.StateFlow
    import kotlinx.coroutines.flow.asStateFlow
    import kotlinx.coroutines.launch

    class ChatViewModel(
        private val getMessagesUseCase: GetMessagesUseCase,
        private val sendMessageUseCase: SendMessageUseCase
    ) : ViewModel() {

        private val _state = MutableStateFlow(ChatState())
        val state: StateFlow<ChatState> = _state.asStateFlow()

        fun onInputChanged(value: String) {
            _state.value = _state.value.copy(input = value)
        }

        fun loadMessages(chatId: Long) {
            viewModelScope.launch {
                _state.value = _state.value.copy(isLoading = true, error = null)

                getMessagesUseCase(chatId)
                    .onSuccess {
                        _state.value = _state.value.copy(
                            messages = it,
                            isLoading = false
                        )
                    }
                    .onFailure {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = it.message ?: "Ошибка загрузки сообщений"
                        )
                    }
            }
        }

        fun sendMessage(chatId: Long) {
            val content = _state.value.input.trim()
            if (content.isBlank()) return

            viewModelScope.launch {
                sendMessageUseCase(chatId, content)
                    .onSuccess {
                        _state.value = _state.value.copy(input = "")
                        loadMessages(chatId)
                    }
                    .onFailure {
                        _state.value = _state.value.copy(
                            error = it.message ?: "Ошибка отправки сообщения"
                        )
                    }
            }
        }
    }
