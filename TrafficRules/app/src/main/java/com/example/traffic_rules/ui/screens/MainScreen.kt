package com.example.traffic_rules.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.traffic_rules.ui.viewmodel.AppViewModelFactory
import com.example.traffic_rules.ui.viewmodel.AuthViewModel
import com.example.traffic_rules.ui.viewmodel.StatsViewModel
import com.example.traffic_rules.ui.viewmodel.TestViewModel
import com.example.traffic_rules.ui.viewmodel.TheoryViewModel

sealed class NavigationItem(val route: String, val title: String, val icon: ImageVector) {
    object Theory : NavigationItem("theory", "Теорія", Icons.Default.Book)
    object Tests : NavigationItem("tests", "Тестування", Icons.Default.CheckCircle)
    object Stats : NavigationItem("stats", "Статистика", Icons.Default.BarChart)
    object Profile : NavigationItem("profile", "Профіль", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val factory = AppViewModelFactory(context)

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val theoryViewModel: TheoryViewModel = viewModel(factory = factory)
    val testViewModel: TestViewModel = viewModel(factory = factory)
    val statsViewModel: StatsViewModel = viewModel(factory = factory)

    val testState by testViewModel.testState.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    val navItems = listOf(
        NavigationItem.Theory,
        NavigationItem.Tests,
        NavigationItem.Stats,
        NavigationItem.Profile
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavigationItem.Theory.route
    val selectedTabIndex = navItems.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    val isInActiveTest = currentRoute == NavigationItem.Tests.route &&
            testState.questions.isNotEmpty() &&
            !testState.isFinished

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        if (isInActiveTest) {
                            Text("Тестування")
                        }
                    },
                    navigationIcon = {
                        if (isInActiveTest) {
                            IconButton(onClick = { testViewModel.cancelTest() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Скасувати тест")
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .clickable { navController.navigate(NavigationItem.Profile.route) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "Профіль",
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Анонім",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentUser != null) {
                            IconButton(onClick = { authViewModel.logout() }) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Вихід")
                            }
                        }
                    }
                )

                // Навігація (приховується, якщо в режимі тестування)
                if (!isInActiveTest) {
                    TabRow(selectedTabIndex = selectedTabIndex) {
                        navItems.forEachIndexed { index, item ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        item.icon,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.title,
                                        fontSize = 12.sp,
                                        fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavigationItem.Theory.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavigationItem.Theory.route) {
                TheoryScreen(viewModel = theoryViewModel)
            }
            composable(NavigationItem.Tests.route) {
                TestScreen(viewModel = testViewModel)
            }
            composable(NavigationItem.Stats.route) {
                StatsScreen(viewModel = statsViewModel)
            }
            composable(NavigationItem.Profile.route) {
                AuthScreen(viewModel = authViewModel)
            }
        }
    }
}
