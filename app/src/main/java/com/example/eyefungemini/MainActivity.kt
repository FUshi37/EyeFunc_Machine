package com.example.eyefungemini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.eyefungemini.ui.screens.MainScreen
import com.example.eyefungemini.ui.theme.EyeFunGeminiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EyeFunGeminiTheme {
                MainScreen()
                }
            }
        }
    }
