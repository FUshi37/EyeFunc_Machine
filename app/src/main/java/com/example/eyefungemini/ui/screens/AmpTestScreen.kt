package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import kotlinx.coroutines.delay
import kotlin.random.Random

// AMP Test Configuration
data class AmpConfig(
    val stepSize: Float = 0.25f,  // Increment step: 0.25 or 0.50
    val initialLens: Float = -3.00f,  // Initial lens: -3.00D
    val maxLens: Float = -15.50f  // Maximum lens: -15.50D
)

enum class AmpStage {
    TESTING,   // Main Test loop
    RESULT     // Result display
}

@Composable
fun AmpTestScreen(
    config: AmpConfig = AmpConfig(),
    onExit: () -> Unit,
    onResult: ((Float) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(AmpStage.TESTING) }
    
    // Test State
    var currentLens by remember { mutableFloatStateOf(config.initialLens) } // Start at -3.00D
    var finalResult by remember { mutableFloatStateOf(0.0f) }
    
    // Testing Logic State
    var currentOptotypes by remember { mutableStateOf(List(5) { randomDirection() }) }
    var currentAnswerIndex by remember { mutableIntStateOf(0) } // 0..4
    var wrongCount by remember { mutableIntStateOf(0) }
    var roundResults by remember { mutableStateOf(mutableListOf<Boolean>()) } // Track this round (5 items)
    
    // Input Focus
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        // Initialize hardware to -3.00D
        // TODO: Send hardware command
        println("Hardware: Set Initial Lens to -3.00D")
    }
    
    // Hardware sync effect
    LaunchedEffect(currentLens) {
        // TODO: Send hardware command
        println("Hardware: Set Lens to ${String.format("%.2f", currentLens)}D")
    }
    
    // Re-request focus when entering new round (currentAnswerIndex resets to 0)
    LaunchedEffect(currentAnswerIndex, currentLens) {
        if (stage == AmpStage.TESTING && currentAnswerIndex == 0) {
            // New round started, ensure focus is set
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
                    AmpStage.TESTING -> {
                        val inputDir = when (event.key) {
                            Key.DirectionLeft -> E_Direction.LEFT
                            Key.DirectionRight -> E_Direction.RIGHT
                            Key.DirectionUp -> E_Direction.UP
                            Key.DirectionDown -> E_Direction.DOWN
                            Key.Escape, Key.Back -> { onExit(); return@onKeyEvent true }
                            else -> null
                        }

                        if (inputDir != null) {
                            val correctDir = currentOptotypes[currentAnswerIndex]
                            val isCorrect = inputDir == correctDir
                            roundResults.add(isCorrect)
                            if (!isCorrect) wrongCount++

                            if (currentAnswerIndex < 4) {
                                currentAnswerIndex++
                            } else {
                                // End of round (5 items)
                                if (wrongCount >= 3) {
                                    // Failed this level, AMP is previous level
                                    // Standard AMP definition: if failed at -3.25, AMP is -3.00.
                                    // Since currentLens is negative, we add stepSize to get previous value
                                    finalResult = (currentLens + config.stepSize).coerceAtLeast(config.initialLens)
                                    stage = AmpStage.RESULT
                                } else {
                                    // Passed, increase difficulty (more negative lens)
                                    if (currentLens > config.maxLens) {
                                        currentLens -= config.stepSize // More negative (e.g., -3.00 -> -3.25)
                                        // Reset for next round
                                        currentAnswerIndex = 0
                                        wrongCount = 0
                                        roundResults.clear()
                                        currentOptotypes = List(5) { randomDirection() }
                                    } else {
                                        // Reached max lens
                                        finalResult = currentLens
                                        stage = AmpStage.RESULT
                                    }
                                }
                            }
                            true
                        } else false
                    }
                    AmpStage.RESULT -> {
                        if (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar) {
                            onExit()
                            true
                        } else false
                    }
                }
            }
    ) {
        // Close Button (Back arrow icon)
        IconButton(
            onClick = onExit,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            Text("←", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Blue)
        }

        when (stage) {
            AmpStage.TESTING -> {
                AmpTestingView(
                    lens = currentLens,
                    optotypes = currentOptotypes,
                    currentIndex = currentAnswerIndex,
                    results = roundResults
                )
            }
            AmpStage.RESULT -> {
                AmpResultView(ampValue = finalResult, onExit = onExit, onResult = onResult)
            }
        }
    }
}

@Composable
fun AmpTestingView(
    lens: Float,
    optotypes: List<E_Direction>,
    currentIndex: Int,
    results: List<Boolean>
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Calculate responsive sizes based on available height
        val availableHeight = maxHeight
        val availableWidth = maxWidth
        
        // Calculate scale factor based on available height
        // Target: fit all content in available height
        // Estimated content height: header(60) + instruction(40) + optotypes(200) + hint(40) + spacing(60) = ~400dp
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
                    "AMP检测 ${String.format("%.2f", lens)}", 
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value * fontSizeScale).sp
                )
            }
            
            // Instructions - flexible spacing
            Text(
                "请依顺序辨别视标的方向",
                style = MaterialTheme.typography.titleMedium,
                fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeScale).sp,
                modifier = Modifier.padding(horizontal = 8.dp)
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
                    val resultColor = if (isPast) {
                        if (results.getOrNull(index) == true) Color.Green else Color.Red
                    } else Color.Black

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
                                color = if (isPast) resultColor.copy(alpha = 0.5f) else Color.Black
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
fun AmpResultView(ampValue: Float, onExit: () -> Unit, onResult: ((Float) -> Unit)? = null) {
    // Call onResult callback when result is displayed
    LaunchedEffect(ampValue) {
        onResult?.invoke(ampValue)
    }
    
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("检测结束", style = MaterialTheme.typography.displayMedium)
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "AMP 结果: ${String.format("%.2f", ampValue)} D",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(64.dp))
        Button(onClick = onExit) {
            Text("返回主菜单", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

