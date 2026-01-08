package com.example.eyefungemini.data

import com.example.eyefungemini.data.hardware.MotorController
import com.example.eyefungemini.data.hardware.SimulatedMotorController

/**
 * Simple manual dependency injection container.
 */
object AppContainer {
    // Replace with RealMotorController when ready
    val motorController: MotorController by lazy { 
        SimulatedMotorController() 
    }
}




