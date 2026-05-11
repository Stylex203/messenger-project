package com.example.messengerclient.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.messengerclient.domain.usecase.RegisterUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    fun onUsernameChanged(value: String) {
        _state.value = _state.value.copy(username = value)
    }

    fun onEmailChanged(value: String) {
        _state.value = _state.value.copy(email = value)
    }

    fun onPasswordChanged(value: String) {
        _state.value = _state.value.copy(password = value)
    }

    fun register() {
        val current = _state.value

        if (current.username.isBlank() || current.email.isBlank() || current.password.isBlank()) {
            _state.value = current.copy(error = "Заполни все поля")
            return
        }

        viewModelScope.launch {
            _state.value = current.copy(isLoading = true, error = null)

            registerUseCase(
                current.username,
                current.email,
                current.password
            ).onSuccess {
                _state.value = _state.value.copy(
                    isLoading = false,
                    isSuccess = true
                )
            }.onFailure {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = it.message ?: "Ошибка регистрации"
                )
            }
        }
    }
}
