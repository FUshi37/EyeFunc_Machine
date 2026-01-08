package com.example.eyefungemini.data.hardware

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import android.util.Log

/**
 * Simulated implementation of MotorController.
 * In a real scenario, replace the Log calls with SerialPort.write().
 */
class SimulatedMotorController : MotorController {
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    override val connectionState = _connectionState.asStateFlow()

    override suspend fun connect(portPath: String, baudRate: Int): Boolean {
        _connectionState.value = ConnectionState.CONNECTING
        // Simulate hardware handshake delay
        delay(1000) 
        Log.d("Hardware", "Connected to $portPath at $baudRate")
        _connectionState.value = ConnectionState.CONNECTED
        return true
    }

    override suspend fun disconnect() {
        delay(500)
        Log.d("Hardware", "Disconnected")
        _connectionState.value = ConnectionState.DISCONNECTED
    }

    override suspend fun liftUp() {
        sendCommand("LIFT_UP")
    }

    override suspend fun liftDown() {
        sendCommand("LIFT_DOWN")
    }

    override suspend fun liftStop() {
        sendCommand("LIFT_STOP")
    }

    override suspend fun switchLens(lensId: Int) {
        sendCommand("LENS_SWITCH:$lensId")
    }

    override suspend fun rotateLensDisk(direction: RotateDirection) {
        val cmd = if (direction == RotateDirection.CLOCKWISE) "ROT_CW" else "ROT_CCW"
        sendCommand(cmd)
    }

    private suspend fun sendCommand(cmd: String) {
        if (_connectionState.value != ConnectionState.CONNECTED) {
            Log.e("Hardware", "Cannot send $cmd: Not connected")
            return
        }
        // TODO: REAL IMPL -> outputStream.write(cmd.toByteArray())
        Log.i("Hardware", "Sending Command: $cmd")
        // Simulate processing time
        delay(100) 
    }
}




