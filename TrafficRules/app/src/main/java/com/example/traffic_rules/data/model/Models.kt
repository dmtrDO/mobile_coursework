package com.example.traffic_rules.data.model

data class QuestionModel(
    val id: Int = 0,
    val sectionNumber: Int,
    val sectionTitle: String,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val imagePath: String?
)

data class TheorySectionModel(
    val sectionNumber: Int,
    val title: String,
    val content: String,
    val keywords: String,
    val url: String = ""
)

data class TestResultModel(
    val id: Long = 0,
    val userId: Long,
    val timestamp: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val isPassed: Boolean,
    val testType: String,
    val timeSpentSeconds: Int
)

data class UserModel(
    val id: Long = 1,
    val email: String,
    val displayName: String
)
