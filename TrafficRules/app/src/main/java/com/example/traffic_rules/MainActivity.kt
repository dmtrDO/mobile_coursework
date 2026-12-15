package com.example.traffic_rules

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.traffic_rules.ui.screens.MainScreen
import com.example.traffic_rules.ui.theme.Traffic_rulesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Traffic_rulesTheme {
                MainScreen()
            }
        }
    }
}

