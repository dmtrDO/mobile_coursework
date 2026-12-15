package com.example.traffic_rules.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.traffic_rules.data.model.TestResultModel
import com.example.traffic_rules.data.model.UserModel
import com.example.traffic_rules.data.repository.TestResultRepository
import com.example.traffic_rules.data.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StatsViewModel(
    private val testResultRepository: TestResultRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    val currentUser: StateFlow<UserModel?> = userRepository.currentUser

    @OptIn(ExperimentalCoroutinesApi::class)
    val allResults: StateFlow<List<TestResultModel>> = currentUser.flatMapLatest { user ->
        if (user == null) {
            flowOf(emptyList())
        } else {
            testResultRepository.getTestResultsForUser(user.id)
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val passedCount: StateFlow<Int> = allResults.map { list -> list.count { it.isPassed } }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val totalCount: StateFlow<Int> = allResults.map { list -> list.size }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    init {
        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null) testResultRepository.syncFromServer(user.id)
            }
        }
    }
}
