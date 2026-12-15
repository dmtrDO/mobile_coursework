package com.example.traffic_rules.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.traffic_rules.data.model.TestResultModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.traffic_rules.data.remote.TestResultDto

class AppDbHelper(context: Context) : SQLiteOpenHelper(context, "traffic_rules.db", null, 2) {

    private val _resultsFlow = MutableStateFlow<List<TestResultModel>>(emptyList())

    init {
        loadAllResults()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS statistics (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                userId INTEGER NOT NULL,
                data INTEGER NOT NULL,
                score INTEGER NOT NULL,
                isPassed INTEGER NOT NULL,
                testType TEXT NOT NULL,
                timeSpentSeconds INTEGER NOT NULL
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS statistics")
        onCreate(db)
    }

    fun insertStatistic(userId: Long, timestamp: Long, score: Int, isPassed: Boolean, testType: String, timeSpent: Int): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("userId", userId)
            put("data", timestamp)
            put("score", score)
            put("isPassed", if (isPassed) 1 else 0)
            put("testType", testType)
            put("timeSpentSeconds", timeSpent)
        }
        val id = db.insert("statistics", null, values)
        loadAllResults()
        return id
    }

    private fun loadAllResults() {
        try {
            val db = readableDatabase
            val cursor = db.rawQuery("SELECT id, userId, data, score, isPassed, testType, timeSpentSeconds FROM statistics ORDER BY data DESC", null)
            val list = mutableListOf<TestResultModel>()
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                val userId = cursor.getLong(1)
                val data = cursor.getLong(2)
                val score = cursor.getInt(3)
                val isPassed = cursor.getInt(4) == 1
                val testType = cursor.getString(5)
                val time = cursor.getInt(6)

                list.add(
                    TestResultModel(
                        id = id,
                        userId = userId,
                        timestamp = data,
                        totalQuestions = 20,
                        correctCount = score,
                        wrongCount = 20 - score,
                        isPassed = isPassed,
                        testType = testType,
                        timeSpentSeconds = time
                    )
                )
            }
            cursor.close()
            _resultsFlow.value = list
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getResultsFlow(): Flow<List<TestResultModel>> = _resultsFlow.asStateFlow()

    fun replaceUserResults(userId: Long, results: List<TestResultDto>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("statistics", "userId = ?", arrayOf(userId.toString()))
            results.forEach { r ->
                val values = ContentValues().apply {
                    put("userId", userId)
                    put("data", r.timestamp)
                    put("score", r.correctCount)
                    put("isPassed", if (r.isPassed) 1 else 0)
                    put("testType", r.testType)
                    put("timeSpentSeconds", r.timeSpentSeconds)
                }
                db.insert("statistics", null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        loadAllResults()
    }
}
