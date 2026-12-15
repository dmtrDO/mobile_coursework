package com.example.traffic_rules.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.traffic_rules.data.repository.SectionItem
import com.example.traffic_rules.ui.viewmodel.TestState
import com.example.traffic_rules.ui.viewmodel.TestViewModel

@Composable
fun TestScreen(viewModel: TestViewModel) {
    val state by viewModel.testState.collectAsState()
    val sections by viewModel.allSections.collectAsState()

    if (state.questions.isEmpty()) {
        TestSelectionScreen(
            sections = sections,
            failedCount = viewModel.getFailedQuestionsCount(),
            onRandomExamSelected = { viewModel.startRandomExam() },
            onSectionSelected = { sectionNumber -> viewModel.startSectionTest(sectionNumber) },
            onErrorReviewSelected = { viewModel.startErrorReviewTest() }
        )
    } else if (state.isFinished) {
        TestResultScreen(
            state = state,
            onRestart = { viewModel.cancelTest() }
        )
    } else {
        // Скасування тестування
        BackHandler {
            viewModel.cancelTest()
        }

        TestPassingScreen(
            state = state,
            viewModel = viewModel
        )
    }
}

@Composable
fun TestSelectionScreen(
    sections: List<SectionItem>,
    failedCount: Int,
    onRandomExamSelected: () -> Unit,
    onSectionSelected: (Int) -> Unit,
    onErrorReviewSelected: () -> Unit
) {
    var showSectionsDialog by remember { mutableStateOf(false) }
    var showErrorEmptyDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // 1. Випадковий іспит
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Випадковий іспит",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "20 питань у випадковому порядку. Обмеження за часом: 20 хвилин. Дозволено не більше 2 помилок.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onRandomExamSelected,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Розпочати іспит (на час)")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 2. Тестування за розділами
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Тестування за розділами",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Вибір з усієї бази розділів ПДР. Усі питання обраного розділу у випадковому порядку без обмеження часу.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showSectionsDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Обрати розділ (${sections.size} розділів)")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 3. Проходження питань, відповідь на які раніше були неправильними
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Робота над помилками",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Питання, на які ви надали неправильну відповідь у попередніх тестах. Без обмеження часу.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Наявних помилок для опрацювання: $failedCount",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (failedCount > 0) MaterialTheme.colorScheme.error else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (failedCount > 0) {
                                onErrorReviewSelected()
                            } else {
                                showErrorEmptyDialog = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Опрацювати помилки")
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Діалогове вікно для вибору розділа
    if (showSectionsDialog) {
        AlertDialog(
            onDismissRequest = { showSectionsDialog = false },
            title = { Text("Оберіть розділ ПДР") },
            text = {
                LazyColumn(modifier = Modifier.height(350.dp)) {
                    items(sections) { sec ->
                        OutlinedButton(
                            onClick = {
                                showSectionsDialog = false
                                onSectionSelected(sec.sectionNumber)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text("${sec.title} (${sec.questionCount} питань)")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showSectionsDialog = false }) {
                    Text("Закрити")
                }
            }
        )
    }

    // Діалогове вікно, якщо помилок немає
    if (showErrorEmptyDialog) {
        AlertDialog(
            onDismissRequest = { showErrorEmptyDialog = false },
            title = { Text("Робота над помилками") },
            text = { Text("У вас поки немає збережених помилок! Проходьте іспити та тести за розділами — помилкові відповіді автоматично потраплять сюди.") },
            confirmButton = {
                Button(onClick = { showErrorEmptyDialog = false }) {
                    Text("Зрозуміло")
                }
            }
        )
    }
}

@Composable
fun TestPassingScreen(
    state: TestState,
    viewModel: TestViewModel
) {
    val currentQuestion = state.questions[state.currentIndex]
    val options = currentQuestion.options
    val selectedOption = state.selectedOptions[state.currentIndex]
    var fullScreenImageModel by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // 1. Слайдер питань при їх проходженні (відображається вгорі)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(state.questions) { idx, q ->
                val sel = state.selectedOptions[idx]
                val isCurrent = idx == state.currentIndex
                val isCorrect = sel != null && sel == q.correctAnswerIndex
                val isWrong = sel != null && sel != q.correctAnswerIndex

                val badgeBackground = when {
                    isCorrect -> Color(0xFF2E7D32) // Green
                    isWrong -> Color(0xFFC62828)   // Red
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }

                val textColor = when {
                    isCorrect || isWrong -> Color.White
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                val borderModifier = if (isCurrent) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                } else {
                    Modifier
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .then(borderModifier)
                        .background(badgeBackground, RoundedCornerShape(8.dp))
                        .clickable { viewModel.goToQuestion(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = textColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Таймер, якщо це випадковий іспит
        if (state.hasTimer) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val minutes = state.timeRemainingSeconds / 60
                val seconds = state.timeRemainingSeconds % 60
                Text(
                    text = String.format("%02d:%02d", minutes, seconds),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // 2. Картка з питанням, розділом і можливою картинкою
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Розділ ${currentQuestion.sectionNumber}. ${currentQuestion.sectionTitle}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                val imgPath = currentQuestion.imagePath ?: ""
                if (imgPath.isNotEmpty()) {
                    val imageModel = if (imgPath.startsWith("images/")) {
                        "file:///android_asset/$imgPath"
                    } else {
                        imgPath
                    }
                    val context = LocalContext.current
                    val imageRequest = ImageRequest.Builder(context)
                        .data(imageModel)
                        .crossfade(true)
                        .size(600, 400)
                        .build()

                    AsyncImage(
                        model = imageRequest,
                        contentDescription = "Ілюстрація до питання (натисніть для збільшення)",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(bottom = 12.dp)
                            .clickable { fullScreenImageModel = imageModel },
                        contentScale = ContentScale.Fit
                    )
                }

                Text(
                    text = currentQuestion.questionText,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Список можливих відповідей
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEachIndexed { optIndex, optionText ->
                val isSelected = selectedOption == optIndex
                val isAnswered = selectedOption != null
                val isCorrectOption = optIndex == currentQuestion.correctAnswerIndex

                val (backgroundColor, borderColor, textColor) = when {
                    isAnswered && isCorrectOption -> Triple(
                        Color(0xFFE8F5E9),
                        Color(0xFF2E7D32),
                        Color(0xFF1B5E20)
                    )
                    isAnswered && isSelected -> Triple(
                        Color(0xFFFFEBEE),
                        Color(0xFFC62828),
                        Color(0xFFB71C1C)
                    )
                    else -> Triple(
                        MaterialTheme.colorScheme.surface,
                        Color.Gray,
                        MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(backgroundColor, RoundedCornerShape(8.dp))
                        .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                        .clickable { viewModel.selectOption(state.currentIndex, optIndex) }
                        .padding(16.dp)
                ) {
                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isAnswered && (isCorrectOption || isSelected)) FontWeight.Bold else FontWeight.Normal,
                        color = textColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Завершення тесту на останньому питанні
        if (state.selectedOptions.size == state.questions.size || state.currentIndex == state.questions.size - 1) {
            Button(
                onClick = { viewModel.finishTest() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Завершити тест")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Перегляд картинки
    if (fullScreenImageModel != null) {
        var scale by remember { mutableFloatStateOf(1f) }
        var offsetX by remember { mutableFloatStateOf(0f) }
        var offsetY by remember { mutableFloatStateOf(0f) }

        Dialog(
            onDismissRequest = { fullScreenImageModel = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .clickable { 
                        if (scale == 1f) {
                            fullScreenImageModel = null
                        } else {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val context = LocalContext.current
                val fullImageRequest = ImageRequest.Builder(context)
                    .data(fullScreenImageModel)
                    .crossfade(true)
                    .build()

                AsyncImage(
                    model = fullImageRequest,
                    contentDescription = "Збільшене зображення",
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .fillMaxHeight(0.85f)
                        .graphicsLayer(
                            scaleX = maxOf(1f, scale),
                            scaleY = maxOf(1f, scale),
                            translationX = offsetX,
                            translationY = offsetY
                        )
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 5f)
                                if (scale > 1f) {
                                    offsetX += pan.x * scale
                                    offsetY += pan.y * scale
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1f) {
                                        scale = 1f
                                        offsetX = 0f
                                        offsetY = 0f
                                    } else {
                                        scale = 2.5f
                                    }
                                }
                            )
                        },
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = { fullScreenImageModel = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Закрити",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun TestResultScreen(
    state: TestState,
    onRestart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val resultTitle = if (state.isPassed) "ТЕСТ СКЛАДЕНО!" else "ТЕСТ НЕ СКЛАДЕНО"
        val resultColor = if (state.isPassed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error

        Text(
            text = resultTitle,
            style = MaterialTheme.typography.headlineLarge,
            color = resultColor
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Правильних відповідей: ${state.correctCount} / ${state.questions.size}")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Помилок: ${state.wrongCount}")

                if (state.hasTimer) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Витрачений час: ${(1200 - state.timeRemainingSeconds) / 60} хв ${(1200 - state.timeRemainingSeconds) % 60} сек")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Повернутися до вибору тестів")
        }
    }
}
