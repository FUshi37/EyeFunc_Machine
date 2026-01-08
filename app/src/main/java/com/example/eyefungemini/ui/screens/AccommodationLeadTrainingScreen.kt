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
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class AccommodationLeadTrainingStage {
    TRAINING,   // Training in progress
    RESULT      // Show result
}

@Composable
fun AccommodationLeadTrainingScreen(
    initialLensPower: Float = 0.25f, // Default +0.25
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(AccommodationLeadTrainingStage.TRAINING) }
    var lensPower by remember { mutableFloatStateOf(initialLensPower) }
    
    // Training state
    var optotypes by remember { mutableStateOf(generateOptotypeGrid()) } // 6x6 = 36 E's
    var currentIndex by remember { mutableIntStateOf(0) } // Current E to identify (0-35)
    var timeRemaining by remember { mutableIntStateOf(60) } // 60 seconds countdown
    var isTrainingActive by remember { mutableStateOf(true) } // Start immediately
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        // Initialize training state
        optotypes = generateOptotypeGrid()
        currentIndex = 0
        correctCount = 0
        totalCount = 0
        timeRemaining = 60
        isTrainingActive = true
    }
    
    // Countdown timer
    LaunchedEffect(isTrainingActive) {
        if (isTrainingActive && stage == AccommodationLeadTrainingStage.TRAINING) {
            while (timeRemaining > 0 && isTrainingActive) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                isTrainingActive = false
                stage = AccommodationLeadTrainingStage.RESULT
            }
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
                    AccommodationLeadTrainingStage.TRAINING -> {
                        if (!isTrainingActive) return@onKeyEvent false
                        
                        val inputDir = when (event.key) {
                            Key.DirectionLeft -> E_Direction.LEFT
                            Key.DirectionRight -> E_Direction.RIGHT
                            Key.DirectionUp -> E_Direction.UP
                            Key.DirectionDown -> E_Direction.DOWN
                            Key.Escape, Key.Back -> {
                                isTrainingActive = false
                                stage = AccommodationLeadTrainingStage.RESULT
                                return@onKeyEvent true
                            }
                            else -> null
                        }
                        
                        if (inputDir != null && currentIndex < 36) {
                            val correctDir = optotypes[currentIndex]
                            val isCorrect = inputDir == correctDir
                            
                            totalCount++
                            if (isCorrect) {
                                correctCount++
                                currentIndex++
                                if (currentIndex >= 36) {
                                    // Completed all 36, regenerate grid
                                    optotypes = generateOptotypeGrid()
                                    currentIndex = 0
                                }
                            }
                            // If wrong, stay at current index (user needs to get it right)
                            
                            true
                        } else {
                            false
                        }
                    }
                    AccommodationLeadTrainingStage.RESULT -> {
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
            AccommodationLeadTrainingStage.TRAINING -> {
                AccommodationLeadTrainingView(
                    lensPower = lensPower,
                    optotypes = optotypes,
                    currentIndex = currentIndex,
                    timeRemaining = timeRemaining,
                    onExit = {
                        isTrainingActive = false
                        stage = AccommodationLeadTrainingStage.RESULT
                    }
                )
            }
            AccommodationLeadTrainingStage.RESULT -> {
                AccommodationLeadResultView(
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
fun AccommodationLeadTrainingView(
    lensPower: Float,
    optotypes: List<E_Direction>,
    currentIndex: Int,
    timeRemaining: Int,
    onExit: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val availableHeight = constraints.maxHeight.toFloat()
        val availableWidth = constraints.maxWidth.toFloat()
        val scaleFactor = (availableHeight / 1080f).coerceIn(0.5f, 1.2f)
        val fontSizeScale = (availableHeight / 1080f).coerceIn(0.6f, 1.0f)
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp * scaleFactor),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "调节超前训练 +${String.format("%.2f", lensPower)}",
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
            
            Spacer(modifier = Modifier.height(8.dp * scaleFactor))
            
            // Instructions and countdown
            Text(
                "请按顺序辨认选中的视标",
                style = MaterialTheme.typography.titleMedium,
                fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeScale).sp,
                color = Color.Gray
            )
            Text(
                "倒计时 $timeRemaining",
                style = MaterialTheme.typography.titleLarge,
                fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp,
                color = Color.Blue
            )
            
            Spacer(modifier = Modifier.height(16.dp * scaleFactor))
            
            // 6x6 E optotype grid - make E optotypes much smaller
            val gridSizeDp = ((availableHeight * 0.4f).coerceAtMost(availableWidth * 0.6f) * scaleFactor).dp
            val optotypeSizeDp = ((gridSizeDp.value / 6f * 0.1f).coerceAtMost(25f * scaleFactor)).dp
            val optotypeSizeScale = (optotypeSizeDp.value / 60f).coerceIn(0.15f, 0.5f)
            
            Column(
                modifier = Modifier.size(gridSizeDp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(6) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(6) { col ->
                            val index = row * 6 + col
                            val isSelected = index == currentIndex
                            
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                OptotypeE(
                                    direction = optotypes[index],
                                    sizeScale = optotypeSizeScale,
                                    color = Color.Black
                                )
                                // Horizontal line under selected E
                                if (isSelected) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(optotypeSizeDp * 1.2f)
                                            .height(3.dp)
                                            .background(Color.Red)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccommodationLeadResultView(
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
        Spacer(modifier = Modifier.height(64.dp))
        Button(onClick = onExit) {
            Text("返回主菜单", style = MaterialTheme.typography.headlineSmall)
        }
    }
}




























