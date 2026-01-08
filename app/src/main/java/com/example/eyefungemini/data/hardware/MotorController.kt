package com.example.eyefungemini.data.hardware

import kotlinx.coroutines.flow.Flow

/**
 * Interface for the hardware control system (Lens and Lift Table).
 * Defines the contract for the lower-level machine communication.
 */
interface MotorController {
    val connectionState: Flow<ConnectionState>

    suspend fun connect(portPath: String, baudRate: Int): Boolean
    suspend fun disconnect()

    // 升降台控制
    suspend fun liftUp()
    suspend fun liftDown()
    suspend fun liftStop()

    // 镜片/转盘控制 (示例: 切换到特定镜片或旋转)
    suspend fun switchLens(lensId: Int)
    suspend fun rotateLensDisk(direction: RotateDirection)
}

enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

enum class RotateDirection {
    CLOCKWISE,
    COUNTER_CLOCKWISE
}




