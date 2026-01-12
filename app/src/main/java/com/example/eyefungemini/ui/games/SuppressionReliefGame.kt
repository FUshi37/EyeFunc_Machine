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
 * 红绿分视训练游戏
 */
@Composable
fun RedGreenSuppressionGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    val shapes = listOf("圆形", "方形", "三角形")
    var leftShape by remember { mutableStateOf(shapes.random()) }
    var rightShape by remember { mutableStateOf(shapes.random()) }
    var targetShape by remember { mutableStateOf(leftShape) }
    var options by remember { mutableStateOf(generateShapeOptions(targetShape, shapes)) }
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
    }
    
    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                gameState = GameState.FINISHED
                onResult?.invoke("${correctCount}/${totalCount}")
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
                    Key.DirectionLeft -> {
                        totalCount++
                        if (options[0] == targetShape) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                        }
                        leftShape = shapes.random()
                        rightShape = shapes.random()
                        targetShape = leftShape
                        options = generateShapeOptions(targetShape, shapes)
                        true
                    }
                    Key.DirectionRight -> {
                        totalCount++
                        if (options[1] == targetShape) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                        }
                        leftShape = shapes.random()
                        rightShape = shapes.random()
                        targetShape = leftShape
                        options = generateShapeOptions(targetShape, shapes)
                        true
                    }
                    Key.DirectionUp -> {
                        totalCount++
                        if (options[2] == targetShape) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                        }
                        leftShape = shapes.random()
                        rightShape = shapes.random()
                        targetShape = leftShape
                        options = generateShapeOptions(targetShape, shapes)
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
                Text("红绿分视训练", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 红绿分视显示
            Row(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // 左眼（绿色）
                Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawShape(leftShape, Color.Green, size)
                    }
                }
                // 右眼（红色）
                Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawShape(rightShape, Color.Red, size)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // 选项
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                options.forEachIndexed { index, shape ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(shape, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            when (index) {
                                0 -> "←"
                                1 -> "→"
                                2 -> "↑"
                                else -> ""
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("正确: $correctCount / 总数: $totalCount", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

/**
 * 闪烁训练游戏
 */
@Composable
fun FlashingSuppressionGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    var isVisible by remember { mutableStateOf(true) }
    val infiniteTransition = rememberInfiniteTransition(label = "flash")
    val flashAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
    }
    
    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                gameState = GameState.FINISHED
                onResult?.invoke("${correctCount}/${totalCount}")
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
                Text("闪烁训练", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("观察闪烁的图案", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
            
            // 闪烁图案
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .background(Color.White.copy(alpha = flashAlpha)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(Color.Red, 80f, Offset(size.width / 2, size.height / 2))
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("训练中...", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

fun androidx.compose.ui.graphics.drawscope.DrawScope.drawShape(shape: String, color: Color, size: androidx.compose.ui.geometry.Size) {
    val center = Offset(size.width / 2, size.height / 2)
    val radius = minOf(size.width, size.height) * 0.3f
    
    when (shape) {
        "圆形" -> drawCircle(color, radius, center)
        "方形" -> {
            val rectSize = radius * 2
            drawRect(color, Offset(center.x - rectSize / 2, center.y - rectSize / 2), androidx.compose.ui.geometry.Size(rectSize, rectSize))
        }
        "三角形" -> {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x - radius, center.y + radius)
                lineTo(center.x + radius, center.y + radius)
                close()
            }
            drawPath(path, color)
        }
    }
}

