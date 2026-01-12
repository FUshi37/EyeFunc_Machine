package com.example.eyefungemini.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eyefungemini.R
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class PositiveFusionTrainingStage {
    TRAINING,   // Training in progress
    RESULT      // Show result
}

enum class PatternType {
    TRAIN,      // 火车
    JET_SKI,    // 摩托艇
    SHIP,       // 轮船
    CAR,        // 汽车
    AIRPLANE,   // 飞机
    BICYCLE,    // 自行车
    HOUSE,      // 房子
    TREE        // 树
}

data class PatternData(
    val type: PatternType,
    val correctAnswer: PatternType,
    val options: List<PatternType> // Three options including the correct answer
)

@Composable
fun PositiveFusionTrainingScreen(
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var stage by remember { mutableStateOf(PositiveFusionTrainingStage.TRAINING) }
    
    // Current pattern
    var currentPattern by remember { mutableStateOf(generateRandomPattern()) }
    var patternIndex by remember { mutableIntStateOf(0) }
    
    // Animation state for convergence (positive fusion: patterns move closer)
    var animationProgress by remember { mutableFloatStateOf(0f) }
    val infiniteTransition = rememberInfiniteTransition(label = "fusion")
    val animatedProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )
    
    // Timer state
    var timeRemaining by remember { mutableIntStateOf(60) }
    var isRunning by remember { mutableStateOf(true) }
    
    // Test results
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    
    // Input Focus
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    // Update animation progress
    LaunchedEffect(animatedProgress) {
        animationProgress = animatedProgress
    }
    
    // Timer countdown
    LaunchedEffect(isRunning) {
        if (isRunning && stage == PositiveFusionTrainingStage.TRAINING) {
            while (timeRemaining > 0 && isRunning) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                isRunning = false
                stage = PositiveFusionTrainingStage.RESULT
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
                    PositiveFusionTrainingStage.TRAINING -> {
                        if (!isRunning) return@onKeyEvent false
                        
                        val selectedPattern = when (event.key) {
                            Key.DirectionLeft -> currentPattern.options[0]
                            Key.DirectionRight -> currentPattern.options[1]
                            Key.DirectionUp -> currentPattern.options[2]
                            Key.Escape, Key.Back -> {
                                isRunning = false
                                stage = PositiveFusionTrainingStage.RESULT
                                return@onKeyEvent true
                            }
                            else -> null
                        }
                        
                        if (selectedPattern != null) {
                            totalCount++
                            if (selectedPattern == currentPattern.correctAnswer) {
                                correctCount++
                            }
                            // Move to next pattern
                            patternIndex++
                            currentPattern = generateRandomPattern()
                            true
                        } else {
                            false
                        }
                    }
                    PositiveFusionTrainingStage.RESULT -> {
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
            PositiveFusionTrainingStage.TRAINING -> {
                PositiveFusionTrainingView(
                    pattern = currentPattern,
                    animationProgress = animationProgress,
                    timeRemaining = timeRemaining,
                    onExit = {
                        isRunning = false
                        stage = PositiveFusionTrainingStage.RESULT
                    }
                )
            }
            PositiveFusionTrainingStage.RESULT -> {
                PositiveFusionTrainingResultView(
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

fun generateRandomPattern(): PatternData {
    val allTypes = PatternType.values().toList()
    val correctType = allTypes[Random.nextInt(allTypes.size)]
    
    // Generate 3 options including the correct answer
    val otherTypes = allTypes.filter { it != correctType }.shuffled()
    val options = (listOf(correctType) + otherTypes.take(2)).shuffled()
    
    return PatternData(
        type = correctType,
        correctAnswer = correctType,
        options = options
    )
}

fun getPatternName(patternType: PatternType): String {
    return when (patternType) {
        PatternType.TRAIN -> "火车"
        PatternType.JET_SKI -> "摩托艇"
        PatternType.SHIP -> "轮船"
        PatternType.CAR -> "汽车"
        PatternType.AIRPLANE -> "飞机"
        PatternType.BICYCLE -> "自行车"
        PatternType.HOUSE -> "房子"
        PatternType.TREE -> "树"
    }
}

@Composable
fun PositiveFusionTrainingView(
    pattern: PatternData,
    animationProgress: Float,
    timeRemaining: Int,
    onExit: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "正融像训练",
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
                        tint = Color(0xFF87CEEB),
                        modifier = Modifier.size(32.dp * scaleFactor)
                    )
                }
            }
            
            // Instructions
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    "仔细观察,上边图形和下方名字匹配的一个,并按下方向键!",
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
            
            // Center: Two patterns with animation (positive fusion: move closer)
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1.5f),
                contentAlignment = Alignment.Center
            ) {
                val maxOffset = 150.dp * scaleFactor
                val currentOffset = maxOffset * (1f - animationProgress) // Start far apart, move closer
                
                // Left pattern (Green)
                PatternShape(
                    patternType = pattern.type,
                    color = Color(0xFF00FF00), // Bright green
                    modifier = Modifier.offset(x = -currentOffset)
                )
                
                // Right pattern (Red)
                PatternShape(
                    patternType = pattern.type,
                    color = Color(0xFFFF0000), // Bright red
                    modifier = Modifier.offset(x = currentOffset)
                )
            }
            
            // Bottom: Three selection options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PatternOption(
                    label = getPatternName(pattern.options[0]),
                    keyHint = "←",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                PatternOption(
                    label = getPatternName(pattern.options[1]),
                    keyHint = "→",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                PatternOption(
                    label = getPatternName(pattern.options[2]),
                    keyHint = "↑",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
            }
        }
    }
}

@Composable
fun PatternShape(
    patternType: PatternType,
    color: Color,
    modifier: Modifier = Modifier
) {
    val drawableId = when (patternType) {
        PatternType.TRAIN -> R.drawable.ic_train
        PatternType.JET_SKI -> R.drawable.ic_jet_ski
        PatternType.SHIP -> R.drawable.ic_ship
        PatternType.CAR -> R.drawable.ic_car
        PatternType.AIRPLANE -> R.drawable.ic_airplane
        PatternType.BICYCLE -> R.drawable.ic_bicycle
        PatternType.HOUSE -> R.drawable.ic_house
        PatternType.TREE -> R.drawable.ic_tree
    }
    
    Icon(
        painter = painterResource(id = drawableId),
        contentDescription = getPatternName(patternType),
        modifier = modifier.size(200.dp, 150.dp),
        tint = color
    )
}

@Composable
fun PatternOption(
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
fun PositiveFusionTrainingResultView(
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

