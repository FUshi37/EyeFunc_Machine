package com.example.eyefungemini.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * 简单的视觉训练游戏屏幕
 * 作为占位符，可以后续扩展为具体的游戏实现
 */
@Composable
fun SimpleVisionGameScreen(
    gameInfo: GameInfo,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(gameInfo.config.duration) }
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${gameInfo.config.biPrism} BO ${gameInfo.config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
    }
    
    // 倒计时
    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                gameState = GameState.FINISHED
                onResult?.invoke("分数: $score")
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                when (event.key) {
                    Key.Escape, Key.Back -> {
                        gameState = GameState.STOPPED
                        onExit()
                        true
                    }
                    else -> false
                }
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 标题栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "返回",
                        tint = Color(0xFF87CEEB)
                    )
                }
                Text(
                    gameInfo.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "倒计时: $timeRemaining",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 游戏内容区域
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 简单的游戏内容
                    drawCircle(
                        color = gameInfo.color,
                        radius = 50f,
                        center = Offset(size.width / 2, size.height / 2)
                    )
                }
            }
            
            // 分数显示
            Text(
                "分数: $score",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            )
            
            // 说明文字
            Text(
                "游戏开发中...",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}







