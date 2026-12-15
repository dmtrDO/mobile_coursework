package com.example.traffic_rules.data.repository

import android.content.Context
import com.example.traffic_rules.data.model.QuestionModel
import com.example.traffic_rules.data.model.TheorySectionModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class TheoryRepository(private val context: Context) {
    private val gson = Gson()

    private val links: List<String> by lazy {
        try {
            context.assets.open("links.txt").bufferedReader().use { reader ->
                reader.readLines().map { it.trim() }.filter { it.isNotEmpty() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private val sections: List<TheorySectionModel> by lazy {
        try {
            context.assets.open("questions_full.json").bufferedReader().use { reader ->
                val type = object : TypeToken<List<QuestionModel>>() {}.type
                val raw: List<QuestionModel> = gson.fromJson(reader, type) ?: emptyList()
                raw.groupBy { it.sectionNumber }.map { (num, list) ->
                    val title = list.first().sectionTitle
                    val urlIndex = num - 1
                    val sectionUrl = if (urlIndex >= 0 && urlIndex < links.size) {
                        links[urlIndex]
                    } else {
                        "https://zakon.rada.gov.ua/laws/show/1306-2001-%D0%BF"
                    }

                    TheorySectionModel(
                        sectionNumber = num,
                        title = title,
                        content = "Кількість питань у базі: ${list.size}.",
                        keywords = title,
                        url = sectionUrl
                    )
                }.sortedBy { it.sectionNumber }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun searchTheory(query: String): Flow<List<TheorySectionModel>> = flow {
        if (query.isBlank()) {
            emit(sections)
        } else {
            val filtered = sections.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.content.contains(query, ignoreCase = true)
            }
            emit(filtered)
        }
    }
}
