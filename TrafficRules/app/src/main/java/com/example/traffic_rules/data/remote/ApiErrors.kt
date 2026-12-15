package com.example.traffic_rules.data.remote

import retrofit2.HttpException
import java.io.IOException

/** Перетворює помилку мережі або сервера на текст для користувача. */
fun Throwable.toUserMessage(default: String): String = when (this) {
    is HttpException -> {
        val body = response()?.errorBody()?.string()
        val detail = try {
            val obj = com.google.gson.JsonParser.parseString(body).asJsonObject
            val first = obj.get("detail") ?: obj.entrySet().firstOrNull()?.value
            if (first != null && first.isJsonArray) first.asJsonArray.firstOrNull()?.asString
            else first?.asString
        } catch (e: Exception) {
            null
        }
        detail ?: default
    }
    is IOException -> "Немає зв'язку із сервером"
    else -> default
}
