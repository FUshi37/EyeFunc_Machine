package com.example.eyefungemini.ui.games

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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * 融合视训练游戏
 * 通过显示左右两个不同颜色的图案，训练双眼融合能力
 */
@Composable
fun FusionVisionGameScreen(
    config: VisionGameConfig = VisionGamePresets.getConfigForGame(VisionGameType.FUSION_VISION),
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    // 融合图案状态
    var leftPattern by remember { mutableStateOf(generatePattern()) }
    var rightPattern by remember { mutableStateOf(generatePattern()) }
    var targetPattern by remember { mutableStateOf(leftPattern) }
    var options by remember { mutableStateOf(generateOptions(targetPattern)) }
    
    // 动画状态
    var animationProgress by remember { mutableFloatStateOf(0f) }
    val infiniteTransition = rememberInfiniteTransition(label = "fusion")
    val animatedProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )
    
    val focusRequester = remember { FocusRequester() }
    
    // 设置棱镜
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
    }
    
    // 更新动画进度
    LaunchedEffect(animatedProgress) {
        animationProgress = animatedProgress
    }
    
    // 倒计时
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
                        val selected = options[0]
                        val isCorrect = selected == targetPattern
                        totalCount++
                        if (isCorrect) correctCount++
                        score = (correctCount * 100 / totalCount.coerceAtLeast(1))
                        
                        // 生成新的图案
                        leftPattern = generatePattern()
                        rightPattern = generatePattern()
                        targetPattern = leftPattern
                        options = generateOptions(targetPattern)
                        true
                    }
                    Key.DirectionRight -> {
                        val selected = options[1]
                        val isCorrect = selected == targetPattern
                        totalCount++
                        if (isCorrect) correctCount++
                        score = (correctCount * 100 / totalCount.coerceAtLeast(1))
                        
                        // 生成新的图案
                        leftPattern = generatePattern()
                        rightPattern = generatePattern()
                        targetPattern = leftPattern
                        options = generateOptions(targetPattern)
                        true
                    }
                    Key.DirectionUp -> {
                        val selected = options[2]
                        val isCorrect = selected == targetPattern
                        totalCount++
                        if (isCorrect) correctCount++
                        score = (correctCount * 100 / totalCount.coerceAtLeast(1))
                        
                        // 生成新的图案
                        leftPattern = generatePattern()
                        rightPattern = generatePattern()
                        targetPattern = leftPattern
                        options = generateOptions(targetPattern)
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
            // 标题栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "返回",
                        tint = Color(0xFF87CEEB)
                    )
                }
                Text(
                    "融合视训练",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "倒计时: $timeRemaining",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 融合图案显示区域
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 左眼图案（绿色）
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        drawPattern(leftPattern, Color.Green, animationProgress)
                    }
                    
                    // 右眼图案（红色）
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        drawPattern(rightPattern, Color.Red, animationProgress)
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 选项
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                options.forEachIndexed { index, pattern ->
                    val keyHint = when (index) {
                        0 -> "←"
                        1 -> "→"
                        2 -> "↑"
                        else -> ""
                    }
                    PatternOption(
                        label = getPatternName(pattern),
                        keyHint = keyHint,
                        fontSize = 18.sp
                    )
                }
            }
            
            // 分数显示
            Text(
                "正确: $correctCount / 总数: $totalCount",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

// 这个函数需要在Composable中实现，所以移除了

private fun generatePattern(): FusionPattern {
    return FusionPattern.values().random()
}

private fun generateOptions(correct: FusionPattern): List<FusionPattern> {
    val allPatterns = FusionPattern.values().toList()
    val wrongOptions = allPatterns.filter { it != correct }.shuffled().take(2)
    return listOf(wrongOptions[0], wrongOptions[1], correct).shuffled()
}

private fun getPatternName(pattern: FusionPattern): String {
    return when (pattern) {
        FusionPattern.CIRCLE -> "圆形"
        FusionPattern.SQUARE -> "方形"
        FusionPattern.TRIANGLE -> "三角形"
        FusionPattern.STAR -> "星形"
        FusionPattern.HEART -> "心形"
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPattern(
    pattern: FusionPattern,
    color: Color,
    progress: Float
) {
    val center = Offset(size.width / 2, size.height / 2)
    val size = minOf(size.width, size.height) * 0.3f * (0.8f + 0.2f * progress)
    
    when (pattern) {
        FusionPattern.CIRCLE -> {
            drawCircle(color, size / 2, center)
        }
        FusionPattern.SQUARE -> {
            drawRect(
                color = color,
                topLeft = Offset(center.x - size / 2, center.y - size / 2),
                size = Size(size, size)
            )
        }
        FusionPattern.TRIANGLE -> {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(center.x, center.y - size / 2)
                lineTo(center.x - size / 2, center.y + size / 2)
                lineTo(center.x + size / 2, center.y + size / 2)
                close()
            }
            drawPath(path, color)
        }
        FusionPattern.STAR -> {
            // 简化的星形
            val path = androidx.compose.ui.graphics.Path()
            val points = 5
            val outerRadius = size / 2
            val innerRadius = size / 4
            for (i in 0 until points * 2) {
                val angle = (i * Math.PI / points) - Math.PI / 2
                val radius = if (i % 2 == 0) outerRadius else innerRadius
                val x = center.x + radius * kotlin.math.cos(angle).toFloat()
                val y = center.y + radius * kotlin.math.sin(angle).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color)
        }
        FusionPattern.HEART -> {
            // 简化的心形
            val path = androidx.compose.ui.graphics.Path()
            val scale = size / 2
            path.moveTo(center.x, center.y + scale * 0.3f)
            path.cubicTo(
                center.x, center.y,
                center.x - scale * 0.5f, center.y - scale * 0.3f,
                center.x - scale * 0.5f, center.y
            )
            path.cubicTo(
                center.x - scale * 0.5f, center.y + scale * 0.3f,
                center.x, center.y + scale * 0.5f,
                center.x, center.y + scale * 0.8f
            )
            path.cubicTo(
                center.x, center.y + scale * 0.5f,
                center.x + scale * 0.5f, center.y + scale * 0.3f,
                center.x + scale * 0.5f, center.y
            )
            path.cubicTo(
                center.x + scale * 0.5f, center.y - scale * 0.3f,
                center.x, center.y,
                center.x, center.y + scale * 0.3f
            )
            path.close()
            drawPath(path, color)
        }
    }
}

enum class FusionPattern {
    CIRCLE, SQUARE, TRIANGLE, STAR, HEART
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

