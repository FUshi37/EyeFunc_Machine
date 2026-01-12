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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * 颜色识别游戏
 */
@Composable
fun ColorRecognitionGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow, Color.Magenta, Color.Cyan)
    var currentColor by remember { mutableStateOf(colors.random()) }
    var targetColor by remember { mutableStateOf(colors.random()) }
    var options by remember { mutableStateOf(generateColorOptions(targetColor, colors)) }
    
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
                        if (options[0] == targetColor) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                        }
                        targetColor = colors.random()
                        options = generateColorOptions(targetColor, colors)
                        true
                    }
                    Key.DirectionRight -> {
                        totalCount++
                        if (options[1] == targetColor) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                        }
                        targetColor = colors.random()
                        options = generateColorOptions(targetColor, colors)
                        true
                    }
                    Key.DirectionUp -> {
                        totalCount++
                        if (options[2] == targetColor) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                        }
                        targetColor = colors.random()
                        options = generateColorOptions(targetColor, colors)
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB))
                }
                Text("颜色识别", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 显示目标颜色
            Text("请选择这个颜色", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
            Canvas(modifier = Modifier.size(200.dp)) {
                drawRect(targetColor, Offset(0f, 0f), Size(size.width, size.height))
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // 选项
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                options.forEachIndexed { index, color ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(modifier = Modifier.size(100.dp)) {
                            drawRect(color, Offset(0f, 0f), Size(size.width, size.height))
                        }
                        Text(
                            when (index) {
                                0 -> "←"
                                1 -> "→"
                                2 -> "↑"
                                else -> ""
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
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

fun generateColorOptions(correct: Color, allColors: List<Color>): List<Color> {
    val wrong = allColors.filter { it != correct }.shuffled().take(2)
    return listOf(wrong[0], wrong[1], correct).shuffled()
}

