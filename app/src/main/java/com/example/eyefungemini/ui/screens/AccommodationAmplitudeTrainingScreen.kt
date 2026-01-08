package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

enum class AccommodationAmplitudeTrainingStage {
    TRAINING,   // Training in progress
    RESULT      // Show result
}

@Composable
fun AccommodationAmplitudeTrainingScreen(
    initialLensPower: Float = -1.00f, // Default -1.00
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(AccommodationAmplitudeTrainingStage.TRAINING) }
    var lensPower by remember { mutableFloatStateOf(initialLensPower) }
    
    // Training state
    var optotypes by remember { mutableStateOf(List(5) { randomDirection() }) } // 5 E's
    var currentIndex by remember { mutableIntStateOf(0) } // Current E to identify (0-4)
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var roundCount by remember { mutableIntStateOf(0) } // Number of completed rounds
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        // Initialize training state
        optotypes = List(5) { randomDirection() }
        currentIndex = 0
        correctCount = 0
        totalCount = 0
        roundCount = 0
    }
    
    // Re-request focus when entering new round
    LaunchedEffect(currentIndex, lensPower) {
        if (stage == AccommodationAmplitudeTrainingStage.TRAINING && currentIndex == 0) {
            kotlinx.coroutines.delay(500)
            focusRequester.requestFocus()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                
                when (stage) {
                    AccommodationAmplitudeTrainingStage.TRAINING -> {
                        val inputDir = when (event.key) {
                            Key.DirectionLeft -> E_Direction.LEFT
                            Key.DirectionRight -> E_Direction.RIGHT
                            Key.DirectionUp -> E_Direction.UP
                            Key.DirectionDown -> E_Direction.DOWN
                            Key.Escape, Key.Back -> {
                                stage = AccommodationAmplitudeTrainingStage.RESULT
                                return@onKeyEvent true
                            }
                            else -> null
                        }
                        
                        if (inputDir != null && currentIndex < 5) {
                            val correctDir = optotypes[currentIndex]
                            val isCorrect = inputDir == correctDir
                            
                            totalCount++
                            if (isCorrect) {
                                correctCount++
                                currentIndex++
                                
                                if (currentIndex >= 5) {
                                    // Completed one round (5 items)
                                    roundCount++
                                    // Reset for next round
                                    currentIndex = 0
                                    optotypes = List(5) { randomDirection() }
                                }
                            }
                            // If wrong, stay at current index (user needs to get it right)
                            
                            true
                        } else {
                            false
                        }
                    }
                    AccommodationAmplitudeTrainingStage.RESULT -> {
                        when (event.key) {
                            Key.Escape, Key.Back -> {
                                onExit()
                                true
                            }
                            else -> false
                        }
                    }
                    else -> false
                }
            }
    ) {
        when (stage) {
            AccommodationAmplitudeTrainingStage.TRAINING -> {
                AccommodationAmplitudeTrainingView(
                    lensPower = lensPower,
                    optotypes = optotypes,
                    currentIndex = currentIndex,
                    roundCount = roundCount,
                    onExit = {
                        stage = AccommodationAmplitudeTrainingStage.RESULT
                    }
                )
            }
            AccommodationAmplitudeTrainingStage.RESULT -> {
                AccommodationAmplitudeResultView(
                    correctCount = correctCount,
                    totalCount = totalCount,
                    roundCount = roundCount,
                    onExit = {
                        onResult?.invoke("正确: $correctCount / 总计: $totalCount / 轮次: $roundCount")
                        onExit()
                    }
                )
            }
        }
    }
}

@Composable
fun AccommodationAmplitudeTrainingView(
    lensPower: Float,
    optotypes: List<E_Direction>,
    currentIndex: Int,
    roundCount: Int,
    onExit: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val availableHeight = maxHeight
        val availableWidth = maxWidth
        
        // Calculate scale factor based on available height
        val baseHeight = 400.dp
        val scaleFactor = (availableHeight / baseHeight).coerceIn(0.6f, 1.3f)
        
        // Calculate responsive sizes
        val headerPadding = (12.dp * scaleFactor).coerceAtLeast(8.dp)
        val fontSizeScale = scaleFactor.coerceIn(0.7f, 1.0f)
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Info - fixed at top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "调节幅度训练 ${String.format("%.2f", lensPower)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value * fontSizeScale).sp
                )
                IconButton(onClick = onExit) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "返回",
                        tint = Color.Blue
                    )
                }
            }
            
            // Instructions - flexible spacing
            Text(
                "请依顺序辨别视标的方向",
                style = MaterialTheme.typography.titleMedium,
                fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeScale).sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            
            // Round count display
            Text(
                "已完成轮次: $roundCount",
                style = MaterialTheme.typography.titleSmall,
                fontSize = (MaterialTheme.typography.titleSmall.fontSize.value * fontSizeScale).sp,
                color = Color.Gray
            )

            // 5 Optotypes - centered with flexible spacing
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                optotypes.forEachIndexed { index, direction ->
                    val isCurrent = index == currentIndex
                    val isPast = index < currentIndex

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .border(
                                    width = if (isCurrent) 2.dp else 0.dp,
                                    color = if (isCurrent) Color.Blue else Color.Transparent,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(8.dp)
                        ) {
                            OptotypeE(
                                direction = direction, 
                                sizeScale = fontSizeScale, 
                                color = if (isPast) Color.Gray.copy(alpha = 0.5f) else Color.Black
                            )
                        }
                        
                        if (isCurrent) {
                            Text(
                                "↑",
                                fontSize = (28.sp * fontSizeScale),
                                color = Color.Blue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Hint text - fixed at bottom
            Text(
                "请根据E字开口方向按下对应方向键", 
                style = MaterialTheme.typography.bodyMedium, 
                fontSize = (MaterialTheme.typography.bodyMedium.fontSize.value * fontSizeScale).sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = headerPadding)
            )
        }
    }
}

@Composable
fun AccommodationAmplitudeResultView(
    correctCount: Int,
    totalCount: Int,
    roundCount: Int,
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
            "训练结束",
            style = MaterialTheme.typography.displayMedium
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
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "完成轮次: $roundCount",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(64.dp))
        Button(onClick = onExit) {
            Text("返回主菜单", style = MaterialTheme.typography.headlineSmall)
        }
    }
}




























