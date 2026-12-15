package com.example.traffic_rules.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.traffic_rules.data.model.UserModel
import com.example.traffic_rules.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val userRepository: UserRepository) : ViewModel() {

    val currentUser: StateFlow<UserModel?> = userRepository.currentUser

    private val _authState = MutableStateFlow<String?>(null)
    val authState: StateFlow<String?> = _authState.asStateFlow()

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            val res = userRepository.login(email, pass)
            if (res.isFailure) {
                _authState.value = res.exceptionOrNull()?.message ?: "Помилка авторизації"
            } else {
                _authState.value = null
            }
        }
    }

    fun register(email: String, pass: String, name: String) {
        viewModelScope.launch {
            val res = userRepository.register(email, pass, name)
            if (res.isFailure) {
                _authState.value = res.exceptionOrNull()?.message ?: "Помилка реєстрації"
            } else {
                _authState.value = null
            }
        }
    }

    fun logout() {
        userRepository.logout()
        _authState.value = null
    }

    fun deleteAccount() {
        viewModelScope.launch {
            val res = userRepository.deleteAccount()
            _authState.value = if (res.isFailure) {
                res.exceptionOrNull()?.message ?: "Не вдалося видалити акаунт"
            } else {
                null
            }
        }
    }

    fun clearError() {
        _authState.value = null
    }
}
