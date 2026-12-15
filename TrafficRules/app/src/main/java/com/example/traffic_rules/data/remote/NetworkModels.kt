package com.example.traffic_rules.data.remote

data class AuthRequest(
    val email: String,
    val passwordHash: String,
    val displayName: String? = null
)

data class AuthResponse(
    val token: String,
    val userId: Long,
    val email: String,
    val displayName: String
)

data class QuestionDto(
    val id: Long,
    val sectionId: Int,
    val sectionTitle: String,
    val ticketNumber: Int,
    val questionText: String,
    val imageUrl: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

data class TheoryDto(
    val id: Long,
    val sectionNumber: Int,
    val title: String,
    val content: String,
    val keywords: String,
    val url: String = ""
)

data class TestResultDto(
    val id: Long,
    val userId: Long,
    val timestamp: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val isPassed: Boolean,
    val testType: String,
    val timeSpentSeconds: Int
)
