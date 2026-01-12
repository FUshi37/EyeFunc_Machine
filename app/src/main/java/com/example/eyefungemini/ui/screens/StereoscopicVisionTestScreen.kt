package com.example.eyefungemini.ui.screens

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

enum class StereoscopicVisionStage {
    TESTING,    // Main test phase
    RESULT      // Result display
}

enum class StereoscopicVisionResponse {
    NUMBER_8,    // 数字8 (Left)
    STAR,        // 星形 (Right)
    SQUARE,      // 方形 (Up)
    NUMBER_0     // 数字0 (Down)
}

@Composable
fun StereoscopicVisionTestScreen(
    initialArcSeconds: Int = 4800, // Default 4800 arc seconds
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(StereoscopicVisionStage.TESTING) }
    var arcSeconds by remember { mutableIntStateOf(initialArcSeconds) }
    
    // Timer state
    var timeRemaining by remember { mutableIntStateOf(30) } // 30 seconds countdown
    var isRunning by remember { mutableStateOf(true) }
    
    // Test results
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    
    // Current correct answer (randomly selected)
    var currentCorrectAnswer by remember { mutableStateOf(StereoscopicVisionResponse.values().random()) }
    
    // Input Focus
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    // Timer countdown
    LaunchedEffect(isRunning) {
        if (isRunning && stage == StereoscopicVisionStage.TESTING) {
            while (timeRemaining > 0 && isRunning) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                // Time's up, reset countdown for next round
                timeRemaining = 30
                currentCorrectAnswer = StereoscopicVisionResponse.values().random()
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
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                
                when (stage) {
                    StereoscopicVisionStage.TESTING -> {
                        if (!isRunning) return@onKeyEvent false
                        
                        val response = when (event.key) {
                            Key.DirectionLeft -> StereoscopicVisionResponse.NUMBER_8
                            Key.DirectionRight -> StereoscopicVisionResponse.STAR
                            Key.DirectionUp -> StereoscopicVisionResponse.SQUARE
                            Key.DirectionDown -> StereoscopicVisionResponse.NUMBER_0
                            Key.Escape, Key.Back -> {
                                isRunning = false
                                stage = StereoscopicVisionStage.RESULT
                                return@onKeyEvent true
                            }
                            else -> null
                        }
                        
                        if (response != null) {
                            totalCount++
                            if (response == currentCorrectAnswer) {
                                correctCount++
                            }
                            // Reset countdown and generate new answer for next round
                            timeRemaining = 30
                            currentCorrectAnswer = StereoscopicVisionResponse.values().random()
                            true
                        } else {
                            false
                        }
                    }
                    StereoscopicVisionStage.RESULT -> {
                        when (event.key) {
                            Key.Escape, Key.Back -> {
                                onResult?.invoke("正确: $correctCount / 总计: $totalCount")
                                onExit()
                                true
                            }
                            else -> false
                        }
                    }
                }
            }
    ) {
        when (stage) {
            StereoscopicVisionStage.TESTING -> {
                StereoscopicVisionTestingView(
                    arcSeconds = arcSeconds,
                    timeRemaining = timeRemaining,
                    onExit = {
                        isRunning = false
                        stage = StereoscopicVisionStage.RESULT
                    }
                )
            }
            StereoscopicVisionStage.RESULT -> {
                StereoscopicVisionResultView(
                    correctCount = correctCount,
                    totalCount = totalCount,
                    onExit = {
                        onResult?.invoke("正确: $correctCount / 总计: $totalCount")
                        onExit()
                    }
                )
            }
        }
    }
}

@Composable
fun StereoscopicVisionTestingView(
    arcSeconds: Int,
    timeRemaining: Int,
    onExit: () -> Unit = {}
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Calculate responsive sizes based on available height
        val availableHeight = maxHeight
        val baseHeight = 500.dp
        val scaleFactor = (availableHeight / baseHeight).coerceIn(0.6f, 1.3f)
        val fontSizeScale = scaleFactor.coerceIn(0.7f, 1.0f)
        val headerPadding = (12.dp * scaleFactor).coerceAtLeast(8.dp)
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header - fixed at top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "立体视检测 $arcSeconds\"",
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value * fontSizeScale).sp,
                    color = Color.White
                )
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.size(48.dp * scaleFactor)
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "返回",
                        tint = Color(0xFF87CEEB), // Light blue
                        modifier = Modifier.size(32.dp * scaleFactor)
                    )
                }
            }
            
            // Instructions and countdown
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    "请选择立体感最清晰的一幅图像",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeScale).sp,
                    color = Color.White
                )
                Text(
                    "倒计时 $timeRemaining",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp,
                    color = Color.White
                )
            }
            
            // Center: Random dot stereogram pattern
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth(0.8f)
                    .aspectRatio(1.2f),
                contentAlignment = Alignment.Center
            ) {
                RandomDotPattern()
            }
            
            // Bottom: Four selection options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StereoscopicVisionOption(
                    label = "数字8",
                    keyHint = "←",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                StereoscopicVisionOption(
                    label = "星形",
                    keyHint = "→",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                StereoscopicVisionOption(
                    label = "方形",
                    keyHint = "↑",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                StereoscopicVisionOption(
                    label = "数字0",
                    keyHint = "↓",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
            }
        }
    }
}

@Composable
fun RandomDotPattern() {
    val dots = remember {
        // Generate random dots
        List(2000) {
            DotData(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                isRed = Random.nextBoolean(),
                size = Random.nextFloat() * 0.01f + 0.005f // Small random size
            )
        }
    }
    
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFEB3B)) // Bright yellow background
    ) {
        val width = size.width
        val height = size.height
        
        dots.forEach { dot ->
            val x = dot.x * width
            val y = dot.y * height
            val radius = dot.size * width.coerceAtMost(height)
            
            drawCircle(
                color = if (dot.isRed) Color(0xFFFF0000) else Color(0xFF00FF00), // Red or Green
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}

data class DotData(
    val x: Float,
    val y: Float,
    val isRed: Boolean,
    val size: Float
)

@Composable
fun StereoscopicVisionOption(
    label: String,
    keyHint: String,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            fontSize = fontSize,
            color = Color.White
        )
        Text(
            text = keyHint,
            style = MaterialTheme.typography.headlineMedium,
            fontSize = (fontSize.value * 1.5f).sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun StereoscopicVisionResultView(
    correctCount: Int,
    totalCount: Int,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "检测结束",
            style = MaterialTheme.typography.displayMedium,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "正确: $correctCount",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "总计: $totalCount",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(64.dp))
        Button(onClick = onExit) {
            Text("返回主菜单", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

