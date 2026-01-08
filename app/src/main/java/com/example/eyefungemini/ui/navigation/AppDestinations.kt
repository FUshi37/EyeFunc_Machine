package com.example.eyefungemini.ui.navigation

sealed class AppDestinations(val route: String) {
    object Home : AppDestinations("home")
    object VisionTest : AppDestinations("vision_test")
    object Game : AppDestinations("game")
    object Control : AppDestinations("control")
}




