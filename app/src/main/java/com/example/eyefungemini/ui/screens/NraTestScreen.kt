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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import kotlin.random.Random

// Configuration class used by VisionTestScreen
data class NraConfig(
    val stepSize: Float = 0.25f
)

// Mock hardware interface for this specific test
interface NraHardwareCallback {
    fun onLensChange(addedDiopter: Float)
}

enum class E_Direction(val angle: Float) {
    RIGHT(0f),
    DOWN(90f),
    LEFT(180f),
    UP(270f)
}

enum class NraStage {
    SELECTION, // Step 1: Select Visual Acuity
    TESTING,   // Step 2: Main Test loop
    RESULT     // Step 3: Show Result
}

data class OptotypeRow(
    val acuityLabel: String, // e.g. "0.6"
    val sizeFactor: Float,   // Relative size
    val keyLabel: String,    // "第一行"
    val keyIconRotation: Float // Arrow direction for UI prompt
)

@Composable
fun NraTestScreen(
    stepSize: Float = 0.25f, // Configurable step: 0.25 or 0.50
    onExit: () -> Unit,
    hardware: NraHardwareCallback? = null,
    onResult: ((Float) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(NraStage.SELECTION) }
    
    // Test State
    var currentLens by remember { mutableFloatStateOf(0.00f) } // Accumulated positive lens
    var currentAcuity by remember { mutableStateOf("0.8") }    // Selected VA
    var currentOptotypeSize by remember { mutableFloatStateOf(1.0f) }
    
    // Testing Logic State
    var currentOptotypes by remember { mutableStateOf(List(5) { randomDirection() }) }
    var currentAnswerIndex by remember { mutableIntStateOf(0) } // 0..4
    var wrongCount by remember { mutableIntStateOf(0) }
    var roundResults by remember { mutableStateOf(mutableListOf<Boolean>()) } // Track this round (5 items)
    
    // Input Focus
    val focusRequester = remember { FocusRequester() }
    
    // Layout Constants
    val rows = listOf(
        OptotypeRow("0.6", 1.5f, "第一行", 180f), // Left
        OptotypeRow("0.8", 1.0f, "第二行", 0f),   // Right
        OptotypeRow("1.0", 0.8f, "第三行", 270f)  // Up
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Hardware sync effect
    LaunchedEffect(currentLens) {
        hardware?.onLensChange(currentLens)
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
                    NraStage.SELECTION -> {
                        when (event.key) {
                            Key.DirectionLeft -> {
                                currentAcuity = "0.6"
                                currentOptotypeSize = 1.5f
                                stage = NraStage.TESTING
                                true
                            }
                            Key.DirectionRight -> {
                                currentAcuity = "0.8"
                                currentOptotypeSize = 1.0f
                                stage = NraStage.TESTING
                                true
                            }
                            Key.DirectionUp -> {
                                currentAcuity = "1.0"
                                currentOptotypeSize = 0.8f
                                stage = NraStage.TESTING
                                true
                            }
                            Key.Escape, Key.Back -> {
                                onExit()
                                true
                            }
                            else -> false
                        }
                    }
                    NraStage.TESTING -> {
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
                                    // Failed this level, NRA is previous level
                                    // Standard NRA definition: if failed at +2.25, NRA is +2.00.
                                    currentLens = (currentLens - stepSize).coerceAtLeast(0f)
                                    stage = NraStage.RESULT
                                } else {
                                    // Passed, increase difficulty (lens power)
                                    currentLens += stepSize
                                    // Reset for next round
                                    currentAnswerIndex = 0
                                    wrongCount = 0
                                    roundResults.clear()
                                    currentOptotypes = List(5) { randomDirection() }
                                }
                            }
                            true
                        } else false
                    }
                    NraStage.RESULT -> {
                         if (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar) {
                             onExit()
                             true
                         } else false
                    }
                }
            }
    ) {
        // Close Button
        IconButton(
            onClick = onExit,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            Text("X", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }

        when (stage) {
            NraStage.SELECTION -> SelectionView(rows)
            NraStage.TESTING -> TestingView(
                lens = currentLens,
                optotypes = currentOptotypes,
                currentIndex = currentAnswerIndex,
                baseSize = currentOptotypeSize,
                results = roundResults
            )
            NraStage.RESULT -> ResultView(nraValue = currentLens, onExit = onExit, onResult = onResult)
        }
    }
}

@Composable
fun SelectionView(rows: List<OptotypeRow>) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Calculate responsive sizes based on available height
        val availableHeight = maxHeight
        
        // Calculate scale factor based on available height
        val baseHeight = 600.dp
        val scaleFactor = (availableHeight / baseHeight).coerceIn(0.6f, 1.3f)
        val fontSizeScale = scaleFactor.coerceIn(0.7f, 1.0f)
        val spacing = (24.dp * scaleFactor).coerceAtLeast(12.dp)
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "请选择能辨认的最清晰的一行视标，并按下对应方向键",
                style = MaterialTheme.typography.headlineSmall,
                fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value * fontSizeScale).sp,
                modifier = Modifier.padding(bottom = spacing)
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = spacing * 0.5f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Optotypes (Static Display)
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp * scaleFactor)) {
                        repeat(5) {
                            OptotypeE(
                                direction = randomDirection(), 
                                sizeScale = row.sizeFactor * fontSizeScale
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(32.dp * scaleFactor))
                    
                    Text(
                        row.acuityLabel, 
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = (MaterialTheme.typography.headlineMedium.fontSize.value * fontSizeScale).sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing))
            
            // Direction Prompts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rows.forEach { row ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            row.keyLabel, 
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                        )
                        // Using PlayArrow (pointing right) and rotating it as needed
                        Icon(
                            imageVector = Icons.Filled.PlayArrow, 
                            contentDescription = null,
                            modifier = Modifier
                                .size((48.dp * scaleFactor).coerceAtLeast(32.dp))
                                .rotate(row.keyIconRotation)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TestingView(
    lens: Float,
    optotypes: List<E_Direction>,
    currentIndex: Int,
    baseSize: Float,
    results: List<Boolean>
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Calculate responsive sizes based on available height
        val availableHeight = maxHeight
        
        // Calculate scale factor based on available height
        val baseHeight = 500.dp
        val scaleFactor = (availableHeight / baseHeight).coerceIn(0.6f, 1.3f)
        val fontSizeScale = scaleFactor.coerceIn(0.7f, 1.0f)
        val headerPadding = (24.dp * scaleFactor).coerceAtLeast(12.dp)
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "NRA检测", 
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = (MaterialTheme.typography.headlineMedium.fontSize.value * fontSizeScale).sp
                )
                Text(
                    "当前增加镜片: +${String.format("%.2f", lens)} D",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = (MaterialTheme.typography.headlineMedium.fontSize.value * fontSizeScale).sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))

            // 5 Optotypes
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                                sizeScale = baseSize * fontSizeScale, 
                                color = if (isPast) resultColor.copy(alpha = 0.5f) else Color.Black
                            )
                        }
                        
                        if (isCurrent) {
                            Text(
                                "↑",
                                fontSize = (32.sp * fontSizeScale),
                                color = Color.Blue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            
            Text(
                "请根据E字开口方向按下对应方向键", 
                style = MaterialTheme.typography.bodyLarge, 
                fontSize = (MaterialTheme.typography.bodyLarge.fontSize.value * fontSizeScale).sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = headerPadding)
            )
        }
    }
}

@Composable
fun ResultView(nraValue: Float, onExit: () -> Unit, onResult: ((Float) -> Unit)? = null) {
    // Call onResult callback when result is displayed
    LaunchedEffect(nraValue) {
        onResult?.invoke(nraValue)
    }
    
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("检测结束", style = MaterialTheme.typography.displayMedium)
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "NRA 结果: +${String.format("%.2f", nraValue)} D",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(64.dp))
        Button(onClick = onExit) {
            Text("返回主菜单", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
fun OptotypeE(
    direction: E_Direction,
    sizeScale: Float = 1.0f,
    color: Color = Color.Black
) {
    // Simple E drawing using Text for simplicity
    Text(
        text = "E",
        fontSize = 60.sp * sizeScale, 
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier.rotate(direction.angle)
    )
}

fun randomDirection(): E_Direction {
    return E_Direction.values()[Random.nextInt(E_Direction.values().size)]
}
