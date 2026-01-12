package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class Worth4Stage {
    TESTING,    // Main test phase
    RESULT      // Result display
}

enum class Worth4Response {
    TWO_RED,        // 两个红色 (Left)
    THREE_GREEN,    // 三个绿色 (Right)
    FOUR_DOTS,      // 四个点 (Up)
    FIVE_DOTS       // 五个点 (Down)
}

@Composable
fun Worth4TestScreen(
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(Worth4Stage.TESTING) }
    
    // Timer state
    var timeRemaining by remember { mutableIntStateOf(5) } // 5 seconds countdown
    var isRunning by remember { mutableStateOf(true) }
    
    // Test results
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    
    // Input Focus
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    // Timer countdown
    LaunchedEffect(isRunning) {
        if (isRunning && stage == Worth4Stage.TESTING) {
            while (timeRemaining > 0 && isRunning) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                // Time's up, reset countdown for next round
                timeRemaining = 5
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
                    Worth4Stage.TESTING -> {
                        if (!isRunning) return@onKeyEvent false
                        
                        val response = when (event.key) {
                            Key.DirectionLeft -> Worth4Response.TWO_RED
                            Key.DirectionRight -> Worth4Response.THREE_GREEN
                            Key.DirectionUp -> Worth4Response.FOUR_DOTS
                            Key.DirectionDown -> Worth4Response.FIVE_DOTS
                            Key.Escape, Key.Back -> {
                                isRunning = false
                                stage = Worth4Stage.RESULT
                                return@onKeyEvent true
                            }
                            else -> null
                        }
                        
                        if (response != null) {
                            totalCount++
                            // The correct answer is always "四个点" (FOUR_DOTS) since we show 4 circles
                            if (response == Worth4Response.FOUR_DOTS) {
                                correctCount++
                            }
                            // Reset countdown for next round
                            timeRemaining = 5
                            true
                        } else {
                            false
                        }
                    }
                    Worth4Stage.RESULT -> {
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
            Worth4Stage.TESTING -> {
                Worth4TestingView(
                    timeRemaining = timeRemaining,
                    onExit = {
                        isRunning = false
                        stage = Worth4Stage.RESULT
                    }
                )
            }
            Worth4Stage.RESULT -> {
                Worth4ResultView(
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
fun Worth4TestingView(
    timeRemaining: Int,
    onExit: () -> Unit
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
                    "Worth4点检测",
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
                    "请用摇杆选择您看到的图形",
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
            
            // Center: Four circles in diamond pattern
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                val circleSize = (20.dp * scaleFactor).coerceIn(15.dp, 30.dp)
                val spacing = (30.dp * scaleFactor).coerceIn(20.dp, 40.dp)
                
                // Use Box with absolute positioning for diamond layout
                Box(
                    modifier = Modifier.size(spacing * 2 + circleSize),
                    contentAlignment = Alignment.Center
                ) {
                    // Top circle - Red
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .align(Alignment.TopCenter)
                            .background(Color.Red, CircleShape)
                    )
                    
                    // Bottom circle - Red
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .align(Alignment.BottomCenter)
                            .background(Color.Red, CircleShape)
                    )
                    
                    // Left circle - White
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .align(Alignment.CenterStart)
                            .background(Color.White, CircleShape)
                    )
                    
                    // Right circle - Green
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .align(Alignment.CenterEnd)
                            .background(Color(0xFF00FF00), CircleShape) // Bright green
                    )
                }
            }
            
            // Bottom: Four selection options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Worth4Option(
                    label = "两个红色",
                    keyHint = "←",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                Worth4Option(
                    label = "三个绿色",
                    keyHint = "→",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                Worth4Option(
                    label = "四个点",
                    keyHint = "↑",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                Worth4Option(
                    label = "五个点",
                    keyHint = "↓",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
            }
        }
    }
}

@Composable
fun Worth4Option(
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
fun Worth4ResultView(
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












