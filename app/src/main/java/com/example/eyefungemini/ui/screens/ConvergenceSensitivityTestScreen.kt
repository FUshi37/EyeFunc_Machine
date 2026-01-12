package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import kotlin.random.Random

enum class ConvergenceSensitivityStage {
    TESTING,   // Main test phase
    RESULT     // Result display
}

// Configuration class for convergence sensitivity
data class ConvergenceSensitivityConfig(
    val biValue: Float = 3f,  // Default BI3
    val boValue: Float = 3f   // Default BO3
)

@Composable
fun ConvergenceSensitivityTestScreen(
    config: ConvergenceSensitivityConfig = ConvergenceSensitivityConfig(),
    onExit: () -> Unit,
    onResult: ((Int) -> Unit)? = null // Callback to update UI button value (cycles count)
) {
    var stage by remember { mutableStateOf(ConvergenceSensitivityStage.TESTING) }
    
    // Test State
    var currentPrism by remember { mutableStateOf("BI") } // Start with BI (Base In)
    var currentPrismValue by remember { mutableFloatStateOf(config.biValue) } // Start with configured BI value
    var currentOptotypes by remember { mutableStateOf(createOptotypePattern()) }
    var correctCount by remember { mutableIntStateOf(0) } // Total correct answers
    var cycleCount by remember { mutableIntStateOf(0) } // Complete cycles
    var lastPrismState by remember { mutableStateOf("BI") } // Track prism state for cycle counting
    
    // Timer state
    var timeRemaining by remember { mutableIntStateOf(60) } // 60 seconds
    var isRunning by remember { mutableStateOf(true) }
    
    // Input Focus
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        // Initialize hardware to configured BI value
        println("Hardware: Set Initial Prism to BI ${config.biValue.toInt()}")
    }
    
    // Timer countdown
    LaunchedEffect(isRunning) {
        while (isRunning && timeRemaining > 0) {
            delay(1000)
            timeRemaining--
        }
        if (timeRemaining == 0) {
            // Time's up, end test
            stage = ConvergenceSensitivityStage.RESULT
            isRunning = false
        }
    }
    
    // Hardware sync effect
    LaunchedEffect(currentPrism, currentPrismValue) {
        println("Hardware: Set Prism to $currentPrism ${String.format("%.0f", currentPrismValue)}")
    }
    
    // When result is finalized, call callback
    LaunchedEffect(cycleCount) {
        if (stage == ConvergenceSensitivityStage.RESULT) {
            onResult?.invoke(cycleCount)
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
                    ConvergenceSensitivityStage.TESTING -> {
                        if (!isRunning) return@onKeyEvent false
                        
                        val inputDir = when (event.key) {
                            Key.DirectionLeft -> E_Direction.LEFT
                            Key.DirectionRight -> E_Direction.RIGHT
                            Key.DirectionUp -> E_Direction.UP
                            Key.DirectionDown -> E_Direction.DOWN
                            Key.Escape, Key.Back -> { onExit(); return@onKeyEvent true }
                            else -> null
                        }

                        if (inputDir != null) {
                            val centerOptotype = currentOptotypes[2] // Center optotype (index 2)
                            val isCorrect = inputDir == centerOptotype
                            
                            if (isCorrect) {
                                correctCount++
                                
                                // Track cycles: BI -> BO -> BI = 1 cycle
                                // Switch prism: if currently BI, switch to BO; if BO, switch to BI
                                if (currentPrism == "BI") {
                                    // Currently at BI, switch to BO
                                    currentPrism = "BO"
                                    currentPrismValue = config.boValue // Use configured BO value
                                    lastPrismState = "BO"
                                } else if (currentPrism == "BO") {
                                    // Currently at BO, switch to BI
                                    currentPrism = "BI"
                                    currentPrismValue = config.biValue // Use configured BI value
                                    lastPrismState = "BI"
                                    // Complete one cycle: BI -> BO -> BI
                                    cycleCount++
                                }
                                
                                // Generate new optotype pattern
                                currentOptotypes = createOptotypePattern()
                            }
                            true
                        } else false
                    }
                    ConvergenceSensitivityStage.RESULT -> {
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
            ConvergenceSensitivityStage.TESTING -> {
                ConvergenceSensitivityTestingView(
                    prism = currentPrism,
                    prismValue = currentPrismValue,
                    optotypes = currentOptotypes,
                    timeRemaining = timeRemaining,
                    correctCount = correctCount,
                    cycleCount = cycleCount
                )
            }
            ConvergenceSensitivityStage.RESULT -> {
                ConvergenceSensitivityResultView(
                    cycleCount = cycleCount,
                    correctCount = correctCount,
                    onExit = onExit
                )
            }
        }
    }
}

@Composable
fun ConvergenceSensitivityTestingView(
    prism: String,
    prismValue: Float,
    optotypes: List<E_Direction>,
    timeRemaining: Int,
    correctCount: Int,
    cycleCount: Int
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Calculate responsive sizes based on available height
        val availableHeight = maxHeight
        val availableWidth = maxWidth
        
        // Calculate scale factor based on available height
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
            // Header Info - fixed at top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "聚散灵敏度检测 $prism${String.format("%.0f", prismValue)}", 
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value * fontSizeScale).sp
                )
                Text(
                    "倒计时 $timeRemaining",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp,
                    color = Color.Blue
                )
            }
            
            // Instructions - flexible spacing
            Text(
                "请辨别中间视标的方向",
                style = MaterialTheme.typography.titleMedium,
                fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeScale).sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // 5 Optotypes in cross pattern - very close together, no borders, same size
            // Use a compact layout with minimal offsets
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .width(80.dp) // Much smaller width to keep E's extremely close
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                // Unified size for all E's
                val unifiedSizeScale = (0.2f * scaleFactor).coerceIn(0.12f, 0.25f)
                
                // Center optotype - same size as others, with red circle border
                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    // Red circle around center E - tight fit, only around the E, not touching surrounding E's
                    Box(
                        modifier = Modifier
                            .size((unifiedSizeScale * 200f).dp * 0.6f) // Further reduced to 1.05f for very tight fit
                            .border(2.dp, Color.Red, CircleShape)
                    )
                    OptotypeEOnly(
                        direction = optotypes[2],
                        sizeScale = unifiedSizeScale // Same size as others
                    )
                }
                
                // Top optotype - extremely close to center (minimal offset)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-0.1.dp)), // Minimal offset, extremely close
                    contentAlignment = Alignment.Center
                ) {
                    OptotypeEOnly(
                        direction = optotypes[0],
                        sizeScale = unifiedSizeScale // Same size as center
                    )
                }
                
                // Bottom optotype - extremely close to center (minimal offset)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 0.1.dp), // Minimal offset, extremely close
                    contentAlignment = Alignment.Center
                ) {
                    OptotypeEOnly(
                        direction = optotypes[1],
                        sizeScale = unifiedSizeScale // Same size as center
                    )
                }
                
                // Left optotype - extremely close to center (minimal offset)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = (-0.1.dp)), // Minimal offset, extremely close
                    contentAlignment = Alignment.Center
                ) {
                    OptotypeEOnly(
                        direction = optotypes[3],
                        sizeScale = unifiedSizeScale // Same size as center
                    )
                }
                
                // Right optotype - extremely close to center (minimal offset)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = 0.1.dp), // Minimal offset, extremely close
                    contentAlignment = Alignment.Center
                ) {
                    OptotypeEOnly(
                        direction = optotypes[4],
                        sizeScale = unifiedSizeScale // Same size as center
                    )
                }
            }

            // Stats and hint - fixed at bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        "正确: $correctCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeScale).sp,
                        color = Color.Green
                    )
                    Text(
                        "循环: $cycleCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeScale).sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "请根据中间视标的方向按下对应方向键", 
                    style = MaterialTheme.typography.bodyMedium, 
                    fontSize = (MaterialTheme.typography.bodyMedium.fontSize.value * fontSizeScale).sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun ConvergenceSensitivityResultView(
    cycleCount: Int,
    correctCount: Int,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("检测结束", style = MaterialTheme.typography.displayMedium)
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "聚散灵敏度结果",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "完成循环数: $cycleCount",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "正确次数: $correctCount",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(64.dp))
        Button(onClick = onExit) {
            Text("返回主菜单", style = MaterialTheme.typography.headlineSmall)
        }
    }
}



