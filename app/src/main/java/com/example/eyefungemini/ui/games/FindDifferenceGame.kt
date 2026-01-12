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
 * 找不同游戏
 */
@Composable
fun FindDifferenceGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    var differencePosition by remember { mutableStateOf(Offset(0f, 0f)) }
    var found by remember { mutableStateOf(false) }
    
    val focusRequester = remember { FocusRequester() }
    
    fun generateNewDifference() {
        differencePosition = Offset(
            Random.nextFloat() * 600f + 100f,
            Random.nextFloat() * 400f + 100f
        )
        found = false
    }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
        generateNewDifference()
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
                Text("找不同", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("找出两幅图中的不同之处", style = MaterialTheme.typography.titleLarge, color = Color.White)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 两幅图对比
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // 左图
                Box(modifier = Modifier.weight(1f).height(300.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(Color.Blue, 50f, Offset(200f, 150f))
                        if (!found) {
                            drawCircle(Color.Red, 20f, differencePosition)
                        }
                    }
                }
                
                // 右图
                Box(modifier = Modifier.weight(1f).height(300.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(Color.Blue, 50f, Offset(200f, 150f))
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            if (found) {
                Text("找到了！", style = MaterialTheme.typography.titleLarge, color = Color.Green, modifier = Modifier.padding(16.dp))
                LaunchedEffect(found) {
                    delay(1000)
                    correctCount++
                    totalCount++
                    generateNewDifference()
                }
            } else {
                Text("点击不同之处", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

