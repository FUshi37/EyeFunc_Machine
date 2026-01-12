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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * 路径描图游戏
 */
@Composable
fun PathTracingGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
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
                Text("路径描图", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("沿着路径描图", style = MaterialTheme.typography.titleLarge, color = Color.White)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 描图区域
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path().apply {
                        moveTo(100f, 100f)
                        lineTo(300f, 150f)
                        lineTo(500f, 100f)
                        lineTo(700f, 200f)
                        cubicTo(750f, 250f, 800f, 300f, 700f, 400f)
                    }
                    drawPath(path, Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("训练中...", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

/**
 * 形状描图游戏
 */
@Composable
fun ShapeTracingGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    var currentShape by remember { mutableStateOf("圆形") }
    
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
                Text("形状描图", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("描画: $currentShape", style = MaterialTheme.typography.titleLarge, color = Color.White)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 描图区域
            Box(
                modifier = Modifier
                    .size(400.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = 150f
                    
                    when (currentShape) {
                        "圆形" -> drawCircle(Color.White, radius, center, style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                        "方形" -> {
                            val rectSize = radius * 2
                            drawRect(Color.White, Offset(center.x - rectSize / 2, center.y - rectSize / 2), androidx.compose.ui.geometry.Size(rectSize, rectSize), style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                        }
                        "三角形" -> {
                            val path = Path().apply {
                                moveTo(center.x, center.y - radius)
                                lineTo(center.x - radius, center.y + radius)
                                lineTo(center.x + radius, center.y + radius)
                                close()
                            }
                            drawPath(path, Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("训练中...", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}







