package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eyefungemini.data.AppContainer
import com.example.eyefungemini.data.hardware.ConnectionState
import com.example.eyefungemini.data.hardware.RotateDirection
import kotlinx.coroutines.launch

@Composable
fun ControlScreen(
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val controller = AppContainer.motorController
    val connectionState by controller.connectionState.collectAsState(initial = ConnectionState.DISCONNECTED)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("硬件控制中心 (Hardware Control)", style = MaterialTheme.typography.headlineMedium)

        // Connection Status
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (connectionState == ConnectionState.CONNECTED) 
                    MaterialTheme.colorScheme.primaryContainer 
                else MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("状态: ${connectionState.name}")
                if (connectionState != ConnectionState.CONNECTED) {
                    Button(onClick = {
                        scope.launch { controller.connect("/dev/ttyS1", 9600) }
                    }) {
                        Text("连接设备")
                    }
                } else {
                    Button(onClick = {
                        scope.launch { controller.disconnect() }
                    }) {
                        Text("断开连接")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lift Control
        Text("升降台控制", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { scope.launch { controller.liftUp() } }) { Text("上升 (UP)") }
            Button(onClick = { scope.launch { controller.liftStop() } }) { Text("停止 (STOP)") }
            Button(onClick = { scope.launch { controller.liftDown() } }) { Text("下降 (DOWN)") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lens Control
        Text("镜片/转盘控制", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { scope.launch { controller.rotateLensDisk(RotateDirection.COUNTER_CLOCKWISE) } }) {
                Text("逆时针 (CCW)")
            }
            Button(onClick = { scope.launch { controller.rotateLensDisk(RotateDirection.CLOCKWISE) } }) {
                Text("顺时针 (CW)")
            }
        }
        
        Button(onClick = { scope.launch { controller.switchLens(1) } }) {
            Text("切换至镜片 1")
        }
    }
}




