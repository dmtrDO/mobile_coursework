package com.example.traffic_rules.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.traffic_rules.data.model.QuestionModel
import com.example.traffic_rules.data.repository.QuestionRepository
import com.example.traffic_rules.data.repository.SectionItem
import com.example.traffic_rules.data.repository.TestResultRepository
import com.example.traffic_rules.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TestState(
    val questions: List<QuestionModel> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptions: MutableMap<Int, Int> = mutableMapOf(),
    val isFinished: Boolean = false,
    val hasTimer: Boolean = false,
    val timeRemainingSeconds: Int = 1200,
    val testType: String = "EXAM",
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val isPassed: Boolean = false
)

class TestViewModel(
    private val questionRepository: QuestionRepository,
    private val testResultRepository: TestResultRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    val allSections: StateFlow<List<SectionItem>> = questionRepository.getAllSections()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _testState = MutableStateFlow(TestState())
    val testState: StateFlow<TestState> = _testState.asStateFlow()

    private val failedQuestionIds = mutableSetOf<Int>()

    private var timerJob: Job? = null

    fun startRandomExam() {
        viewModelScope.launch {
            val questions = questionRepository.getRandomExamQuestions(20)
            initTest(questions, testType = "EXAM", hasTimer = true)
        }
    }

    fun startSectionTest(sectionNumber: Int) {
        viewModelScope.launch {
            val questions = questionRepository.getQuestionsBySectionShuffled(sectionNumber)
            initTest(questions, testType = "SECTION_$sectionNumber", hasTimer = false)
        }
    }

    fun startErrorReviewTest() {
        viewModelScope.launch {
            val questions = questionRepository.getQuestionsByIds(failedQuestionIds)
            initTest(questions, testType = "ERROR_REVIEW", hasTimer = false)
        }
    }

    fun getFailedQuestionsCount(): Int = failedQuestionIds.size

    private fun initTest(questions: List<QuestionModel>, testType: String, hasTimer: Boolean) {
        timerJob?.cancel()
        _testState.value = TestState(
            questions = questions,
            currentIndex = 0,
            selectedOptions = mutableMapOf(),
            isFinished = false,
            hasTimer = hasTimer,
            timeRemainingSeconds = 1200,
            testType = testType
        )

        if (hasTimer) {
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (_testState.value.timeRemainingSeconds > 0 && !_testState.value.isFinished) {
                delay(1000)
                _testState.value = _testState.value.copy(
                    timeRemainingSeconds = _testState.value.timeRemainingSeconds - 1
                )
            }
            if (_testState.value.timeRemainingSeconds <= 0 && !_testState.value.isFinished) {
                finishTest()
            }
        }
    }

    fun selectOption(questionIndex: Int, optionIndex: Int) {
        val current = _testState.value
        if (current.isFinished || current.selectedOptions.containsKey(questionIndex)) return

        val newMap = current.selectedOptions.toMutableMap()
        newMap[questionIndex] = optionIndex
        _testState.value = current.copy(selectedOptions = newMap)

        val question = current.questions.getOrNull(questionIndex)
        if (question != null && optionIndex != question.correctAnswerIndex) {
            if (question.id > 0) {
                failedQuestionIds.add(question.id)
            }
        }

        viewModelScope.launch {
            delay(400)
            val updated = _testState.value
            if (!updated.isFinished && updated.currentIndex == questionIndex && questionIndex < updated.questions.size - 1) {
                _testState.value = updated.copy(currentIndex = questionIndex + 1)
            }
        }
    }

    fun goToQuestion(index: Int) {
        val current = _testState.value
        if (index in 0 until current.questions.size) {
            _testState.value = current.copy(currentIndex = index)
        }
    }

    fun cancelTest() {
        timerJob?.cancel()
        _testState.value = TestState()
    }

    fun finishTest() {
        timerJob?.cancel()
        val current = _testState.value
        var correct = 0
        var wrong = 0

        current.questions.forEachIndexed { idx, q ->
            val sel = current.selectedOptions[idx]
            if (sel == q.correctAnswerIndex) {
                correct++
            } else {
                wrong++
                if (q.id > 0) {
                    failedQuestionIds.add(q.id)
                }
            }
        }

        val isPassed = wrong <= 2 && current.questions.isNotEmpty()
        val timeSpent = if (current.hasTimer) (1200 - current.timeRemainingSeconds) else 0

        _testState.value = current.copy(
            isFinished = true,
            correctCount = correct,
            wrongCount = wrong,
            isPassed = isPassed
        )

        // Результат зберігається тільки якщо користувач авторизований і знаходиться в режимі іспиту
        val currentUser = userRepository.currentUser.value
        if (current.testType == "EXAM" && currentUser != null) {
            viewModelScope.launch {
                testResultRepository.saveTestResult(
                    userId = currentUser.id,
                    totalQuestions = current.questions.size,
                    correctCount = correct,
                    wrongCount = wrong,
                    isPassed = isPassed,
                    testType = current.testType,
                    timeSpentSeconds = timeSpent
                )
            }
        }
    }
}
