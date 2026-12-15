package com.example.traffic_rules.data.repository

import android.content.Context
import com.example.traffic_rules.data.local.AppDbHelper
import com.example.traffic_rules.data.model.TestResultModel
import com.example.traffic_rules.data.remote.RetrofitClient
import com.example.traffic_rules.data.remote.TestResultDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TestResultRepository(private val context: Context) {

    private val dbHelper = AppDbHelper(context)
    private val api = RetrofitClient.api

    /** Відправляє результат на сервер і зберігає його в локальному кеші. */
    suspend fun saveTestResult(
        userId: Long,
        totalQuestions: Int,
        correctCount: Int,
        wrongCount: Int,
        isPassed: Boolean,
        testType: String,
        timeSpentSeconds: Int
    ) {
        val timestamp = System.currentTimeMillis()
        val saved = try {
            api.postTestResult(
                TestResultDto(
                    id = 0,
                    userId = userId,
                    timestamp = timestamp,
                    totalQuestions = totalQuestions,
                    correctCount = correctCount,
                    wrongCount = wrongCount,
                    isPassed = isPassed,
                    testType = testType,
                    timeSpentSeconds = timeSpentSeconds
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
        dbHelper.insertStatistic(
            userId = userId,
            timestamp = saved?.timestamp ?: timestamp,
            score = correctCount,
            isPassed = saved?.isPassed ?: isPassed,
            testType = testType,
            timeSpent = timeSpentSeconds
        )
    }

    /** Завантажує історію користувача із сервера й оновлює локальний кеш. */
    suspend fun syncFromServer(userId: Long) {
        try {
            val remote = api.getResults()
            dbHelper.replaceUserResults(userId, remote)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getTestResultsForUser(userId: Long): Flow<List<TestResultModel>> {
        return dbHelper.getResultsFlow().map { list -> list.filter { it.userId == userId } }
    }

}
