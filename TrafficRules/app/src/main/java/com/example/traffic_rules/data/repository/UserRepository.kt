package com.example.traffic_rules.data.repository

import com.example.traffic_rules.data.model.UserModel
import com.example.traffic_rules.data.remote.AuthRequest
import com.example.traffic_rules.data.remote.AuthResponse
import com.example.traffic_rules.data.remote.AuthTokenHolder
import com.example.traffic_rules.data.remote.RetrofitClient
import com.example.traffic_rules.data.remote.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

class UserRepository() {

    private val api = RetrofitClient.api

    private val _currentUser = MutableStateFlow<UserModel?>(null)
    val currentUser: StateFlow<UserModel?> = _currentUser.asStateFlow()

    suspend fun login(email: String, password: String): Result<UserModel> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(Exception("Заповніть email та пароль"))
        }
        return try {
            val response = api.login(AuthRequest(email.trim(), hashPassword(password)))
            Result.success(onAuthorized(response))
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage("Помилка авторизації")))
        }
    }

    suspend fun register(email: String, password: String, displayName: String): Result<UserModel> {
        if (email.isBlank() || password.length < 4) {
            return Result.failure(Exception("Введіть коректний email та пароль (мін. 4 символи)"))
        }
        val name = displayName.ifEmpty { email.substringBefore("@") }
        return try {
            val response = api.register(AuthRequest(email.trim(), hashPassword(password), name))
            Result.success(onAuthorized(response))
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage("Помилка при реєстрації")))
        }
    }

    fun logout() {
        AuthTokenHolder.token = null
        _currentUser.value = null
    }

    suspend fun deleteAccount(): Result<Unit> {
        if (_currentUser.value == null) {
            return Result.failure(Exception("Користувач не авторизований"))
        }
        return try {
            api.deleteAccount()
            AuthTokenHolder.token = null
            _currentUser.value = null
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage("Не вдалося видалити акаунт")))
        }
    }

    private fun onAuthorized(response: AuthResponse): UserModel {
        AuthTokenHolder.token = response.token
        val user = UserModel(
            id = response.userId,
            email = response.email,
            displayName = response.displayName
        )
        _currentUser.value = user
        return user
    }

    private fun hashPassword(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
