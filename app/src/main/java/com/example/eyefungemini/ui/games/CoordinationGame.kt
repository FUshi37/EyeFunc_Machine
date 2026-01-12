package com.example.eyefungemini.ui.games

import androidx.compose.animation.core.*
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
 * 接球游戏
 */
@Composable
fun CatchBallGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var missedCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    var paddlePosition by remember { mutableFloatStateOf(0.5f) } // 0-1
    var ballPosition by remember { mutableStateOf(Offset(0f, 0f)) }
    var ballVelocity by remember { mutableStateOf(Offset(0f, 5f)) }
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
        ballPosition = Offset(400f, 0f)
    }

    // 物理帧更新（~60fps）
    LaunchedEffect(gameState) {
        if (gameState != GameState.RUNNING) return@LaunchedEffect
        while (gameState == GameState.RUNNING && timeRemaining > 0) {
            delay(16) // ~60fps

            // 更新球的位置
            ballPosition = Offset(
                ballPosition.x + ballVelocity.x,
                ballPosition.y + ballVelocity.y
            )

            // 边界反弹（以 0..800 的虚拟坐标系为准）
            if (ballPosition.x < 0f || ballPosition.x > 800f) {
                ballVelocity = Offset(-ballVelocity.x, ballVelocity.y)
            }

            // 检查是否接住
            val paddleX = paddlePosition * 800f
            if (ballPosition.y > 700f && ballPosition.x in (paddleX - 60f)..(paddleX + 60f)) {
                score++
                ballPosition = Offset(Random.nextFloat() * 800f, 0f)
                ballVelocity = Offset(Random.nextFloat() * 12f - 6f, (5f + score * 0.05f).coerceAtMost(14f))
            } else if (ballPosition.y > 820f) {
                missedCount++
                ballPosition = Offset(Random.nextFloat() * 800f, 0f)
                ballVelocity = Offset(Random.nextFloat() * 12f - 6f, 6f)
            }
        }
    }

    // 倒计时（1s）
    LaunchedEffect(gameState) {
        if (gameState != GameState.RUNNING) return@LaunchedEffect
        while (timeRemaining > 0 && gameState == GameState.RUNNING) {
            delay(1000)
            timeRemaining--
        }
        if (timeRemaining == 0 && gameState == GameState.RUNNING) {
            gameState = GameState.FINISHED
            onResult?.invoke("接住: $score, 错过: $missedCount")
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (gameState != GameState.RUNNING) return@onKeyEvent false
                
                when (event.key) {
                    Key.DirectionLeft -> {
                        paddlePosition = (paddlePosition - 0.05f).coerceAtLeast(0f)
                        true
                    }
                    Key.DirectionRight -> {
                        paddlePosition = (paddlePosition + 0.05f).coerceAtMost(1f)
                        true
                    }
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB))
                }
                Text("接球游戏", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 游戏区域
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 绘制球
                    drawCircle(Color.Yellow, 20f, ballPosition)
                    
                    // 绘制挡板
                    val paddleX = paddlePosition * size.width
                    drawRect(Color.Blue, Offset(paddleX - 50f, size.height - 20f), androidx.compose.ui.geometry.Size(100f, 20f))
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("接住: $score, 错过: $missedCount", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
            Text("← → 移动挡板", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.7f))
        }
    }
}

/**
 * 目标点击游戏
 */
@Composable
fun TargetClickGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var missedCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    var targetPosition by remember { mutableStateOf(Offset(0f, 0f)) }
    var showTarget by remember { mutableStateOf(true) }
    
    val focusRequester = remember { FocusRequester() }
    
    fun generateNewTarget() {
        targetPosition = Offset(
            Random.nextFloat() * 700f + 50f,
            Random.nextFloat() * 500f + 50f
        )
        showTarget = true
    }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
        generateNewTarget()
    }
    
    LaunchedEffect(showTarget, gameState) {
        if (showTarget && gameState == GameState.RUNNING) {
            delay(2000) // 目标显示2秒
            if (gameState == GameState.RUNNING) {
                missedCount++
                generateNewTarget()
            }
        } else if (!showTarget && gameState == GameState.RUNNING) {
            delay(500)
            generateNewTarget()
        }
    }
    
    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                gameState = GameState.FINISHED
                onResult?.invoke("击中: $score, 错过: $missedCount")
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
                if (gameState != GameState.RUNNING || !showTarget) return@onKeyEvent false
                
                when (event.key) {
                    Key.DirectionLeft, Key.DirectionRight, Key.DirectionUp, Key.DirectionDown -> {
                        // 点击目标
                        score++
                        showTarget = false
                        true
                    }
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB))
                }
                Text("目标点击", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("快速点击出现的目标", style = MaterialTheme.typography.titleLarge, color = Color.White)
            
            // 目标显示区域
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                if (showTarget) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(Color.Red, 40f, targetPosition)
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("击中: $score, 错过: $missedCount", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

