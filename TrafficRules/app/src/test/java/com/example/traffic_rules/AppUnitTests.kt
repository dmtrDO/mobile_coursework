package com.example.traffic_rules

import com.example.traffic_rules.data.remote.AuthTokenHolder
import com.example.traffic_rules.data.remote.toUserMessage
import com.example.traffic_rules.data.repository.UserRepository
import com.example.traffic_rules.ui.viewmodel.TestState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AppUnitTests {

    @Test
    fun login_withBlankFields_returnsFailure() = runBlocking {
        val result = UserRepository().login("", "")
        assertTrue(result.isFailure)
        assertEquals("Заповніть email та пароль", result.exceptionOrNull()?.message)
    }

    @Test
    fun register_withShortPassword_returnsFailure() = runBlocking {
        val result = UserRepository().register("test@kpi.ua", "123", "")
        assertTrue(result.isFailure)
        assertEquals(
            "Введіть коректний email та пароль (мін. 4 символи)",
            result.exceptionOrNull()?.message
        )
    }

    @Test
    fun register_withBlankEmail_returnsFailure() = runBlocking {
        val result = UserRepository().register("", "1234", "")
        assertTrue(result.isFailure)
    }

    @Test
    fun logout_clearsTokenAndCurrentUser() {
        AuthTokenHolder.token = "test-token"
        val repository = UserRepository()

        repository.logout()

        assertNull(AuthTokenHolder.token)
        assertNull(repository.currentUser.value)
    }

    @Test
    fun toUserMessage_forIoException_returnsConnectionMessage() {
        val message = IOException("timeout").toUserMessage("Помилка")
        assertEquals("Немає зв'язку із сервером", message)
    }

    @Test
    fun toUserMessage_forOtherException_returnsDefault() {
        val message = IllegalStateException("boom").toUserMessage("Помилка авторизації")
        assertEquals("Помилка авторизації", message)
    }

    @Test
    fun testState_hasExpectedDefaults() {
        val state = TestState()
        assertTrue(state.questions.isEmpty())
        assertEquals(0, state.currentIndex)
        assertEquals(1200, state.timeRemainingSeconds)
        assertEquals("EXAM", state.testType)
        assertFalse(state.isFinished)
        assertFalse(state.hasTimer)
        assertFalse(state.isPassed)
    }
}
