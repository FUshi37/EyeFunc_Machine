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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 眼球追踪游戏
 */
@Composable
fun EyeTrackingGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    var angle by remember { mutableFloatStateOf(0f) }
    var radius by remember { mutableFloatStateOf(150f) }
    
    val infiniteTransition = rememberInfiniteTransition(label = "tracking")
    val animatedAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
    }
    
    LaunchedEffect(animatedAngle) {
        angle = animatedAngle
    }
    
    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                gameState = GameState.FINISHED
                onResult?.invoke("完成")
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB))
                }
                Text("眼球追踪", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("追踪移动的球", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
            
            // 追踪区域
            Box(
                modifier = Modifier
                    .size(400.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val rad = angle * Math.PI / 180
                    val x = center.x + radius * cos(rad).toFloat()
                    val y = center.y + radius * sin(rad).toFloat()
                    
                    drawCircle(Color.Yellow, 30f, Offset(x, y))
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("训练中...", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

/**
 * 扫视训练游戏
 */
@Composable
fun SaccadeTrainingGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    var targetPosition by remember { mutableStateOf(Offset(0f, 0f)) }
    var showTarget by remember { mutableStateOf(true) }
    
    val focusRequester = remember { FocusRequester() }
    
    fun generateNewTarget() {
        targetPosition = Offset(
            Random.nextFloat() * 800f + 100f,
            Random.nextFloat() * 600f + 100f
        )
    }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
        generateNewTarget()
    }
    
    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(2000) // 每2秒切换目标
                showTarget = false
                delay(500)
                generateNewTarget()
                showTarget = true
                totalCount++
            }
            if (timeRemaining == 0) {
                gameState = GameState.FINISHED
                onResult?.invoke("${correctCount}/${totalCount}")
            }
        }
    }
    
    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(1000)
                timeRemaining--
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
                if (gameState != GameState.RUNNING) return@onKeyEvent false
                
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB))
                }
                Text("扫视训练", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("快速看向出现的目标", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
            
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
            
            Text("正确: $correctCount / 总数: $totalCount", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

