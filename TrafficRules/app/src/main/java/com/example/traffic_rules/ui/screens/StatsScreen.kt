package com.example.traffic_rules.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.traffic_rules.data.model.TestResultModel
import com.example.traffic_rules.ui.viewmodel.StatsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(viewModel: StatsViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val results by viewModel.allResults.collectAsState()
    val passedCount by viewModel.passedCount.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()

    val passRate = if (totalCount > 0) (passedCount * 100 / totalCount) else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (currentUser == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Анонімний режим",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Щоб зберігати та переглядати свою персональну статистику іспитів, будь ласка, зареєструйтесь або увійдіть в акаунт у розділі «Профіль».",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            // Відображення картки із статистикою користувача
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Користувач: ${currentUser?.displayName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Всього тестів", style = MaterialTheme.typography.bodyMedium)
                            Text("$totalCount", style = MaterialTheme.typography.headlineSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Успішних", style = MaterialTheme.typography.bodyMedium)
                            Text("$passedCount", style = MaterialTheme.typography.headlineSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Успішність", style = MaterialTheme.typography.bodyMedium)
                            Text("$passRate%", style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Історія проходження тестів:",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (results.isEmpty()) {
                Text(
                    text = "Ви ще не проходили іспити під цим обліковим записом.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            } else {
                LazyColumn {
                    items(results) { item ->
                        ResultHistoryCard(result = item)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ResultHistoryCard(result: TestResultModel) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val dateStr = dateFormat.format(Date(result.timestamp))
    val statusColor = if (result.isPassed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
    val statusText = if (result.isPassed) "Складено" else "Не складено"

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Іспит",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleSmall,
                    color = statusColor
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Дата: $dateStr",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Результат: ${result.correctCount} / ${result.totalQuestions} правильних (помилок: ${result.wrongCount})",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
