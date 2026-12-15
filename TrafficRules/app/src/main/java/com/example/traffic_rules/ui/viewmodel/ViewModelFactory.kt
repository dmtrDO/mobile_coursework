package com.example.traffic_rules.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.traffic_rules.data.repository.QuestionRepository
import com.example.traffic_rules.data.repository.TestResultRepository
import com.example.traffic_rules.data.repository.TheoryRepository
import com.example.traffic_rules.data.repository.UserRepository

class AppViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    private val userRepository by lazy { UserRepository() }
    private val theoryRepository by lazy { TheoryRepository(context) }
    private val questionRepository by lazy { QuestionRepository(context) }
    private val testResultRepository by lazy { TestResultRepository(context) }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(userRepository) as T
            }
            modelClass.isAssignableFrom(TheoryViewModel::class.java) -> {
                TheoryViewModel(theoryRepository) as T
            }
            modelClass.isAssignableFrom(TestViewModel::class.java) -> {
                TestViewModel(questionRepository, testResultRepository, userRepository) as T
            }
            modelClass.isAssignableFrom(StatsViewModel::class.java) -> {
                StatsViewModel(testResultRepository, userRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
