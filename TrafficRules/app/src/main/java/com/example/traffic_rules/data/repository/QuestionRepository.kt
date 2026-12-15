package com.example.traffic_rules.data.repository

import android.content.Context
import com.example.traffic_rules.data.model.QuestionModel
import com.example.traffic_rules.data.remote.QuestionDto
import com.example.traffic_rules.data.remote.RetrofitClient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class SectionItem(
    val sectionNumber: Int,
    val title: String,
    val questionCount: Int
)

class QuestionRepository(private val context: Context) {

    private val gson = Gson()
    private val mutex = Mutex()
    private var cache: List<QuestionModel>? = null

    /** Питання беруться із сервера; якщо сервер недоступний — із assets. */
    private suspend fun allQuestions(): List<QuestionModel> = mutex.withLock {
        cache ?: loadQuestions().also { if (it.isNotEmpty()) cache = it }
    }

    private suspend fun loadQuestions(): List<QuestionModel> {
        val remote = try {
            RetrofitClient.api.getQuestions(null).map { it.toModel() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
        return remote.ifEmpty { loadFromAssets() }
    }

    private fun loadFromAssets(): List<QuestionModel> {
        return try {
            context.assets.open("questions_full.json").bufferedReader().use { reader ->
                val type = object : TypeToken<List<QuestionModel>>() {}.type
                val raw: List<QuestionModel> = gson.fromJson(reader, type) ?: emptyList()
                raw.mapIndexed { idx, q -> q.copy(id = idx + 1) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun QuestionDto.toModel() = QuestionModel(
        id = id.toInt(),
        sectionNumber = sectionId,
        sectionTitle = sectionTitle,
        questionText = questionText,
        options = options,
        correctAnswerIndex = correctAnswerIndex,
        imagePath = imageUrl.ifBlank { null }
    )

    suspend fun getRandomExamQuestions(count: Int = 20): List<QuestionModel> {
        return allQuestions().shuffled().take(count)
    }

    suspend fun getQuestionsBySectionShuffled(sectionNumber: Int): List<QuestionModel> {
        return allQuestions().filter { it.sectionNumber == sectionNumber }.shuffled()
    }

    suspend fun getQuestionsByIds(ids: Collection<Int>): List<QuestionModel> {
        return allQuestions().filter { it.id in ids }.shuffled()
    }

    fun getAllSections(): Flow<List<SectionItem>> = flow {
        val sections = allQuestions().groupBy { it.sectionNumber }.map { (num, list) ->
            SectionItem(
                sectionNumber = num,
                title = list.first().sectionTitle,
                questionCount = list.size
            )
        }.sortedBy { it.sectionNumber }
        emit(sections)
    }
}
