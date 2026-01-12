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
 * 随机点立体图游戏
 */
@Composable
fun RandomDotStereogramGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    val shapes = listOf("圆形", "方形", "三角形", "星形")
    var currentShape by remember { mutableStateOf(shapes.random()) }
    var options by remember { mutableStateOf(generateShapeOptions(currentShape, shapes)) }
    var level by remember { mutableIntStateOf(1) }
    var dots by remember { mutableStateOf(generateRdsDots(count = 1400)) }
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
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
            .background(Color(0xFFFFF176))
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (gameState != GameState.RUNNING) return@onKeyEvent false
                
                when (event.key) {
                    Key.DirectionLeft -> {
                        totalCount++
                        if (options[0] == currentShape) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                            if (correctCount % 5 == 0) level = (level + 1).coerceAtMost(6)
                        }
                        currentShape = shapes.random()
                        options = generateShapeOptions(currentShape, shapes)
                        dots = generateRdsDots(count = (1200 + level * 250).coerceAtMost(2600))
                        true
                    }
                    Key.DirectionRight -> {
                        totalCount++
                        if (options[1] == currentShape) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                            if (correctCount % 5 == 0) level = (level + 1).coerceAtMost(6)
                        }
                        currentShape = shapes.random()
                        options = generateShapeOptions(currentShape, shapes)
                        dots = generateRdsDots(count = (1200 + level * 250).coerceAtMost(2600))
                        true
                    }
                    Key.DirectionUp -> {
                        totalCount++
                        if (options[2] == currentShape) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                            if (correctCount % 5 == 0) level = (level + 1).coerceAtMost(6)
                        }
                        currentShape = shapes.random()
                        options = generateShapeOptions(currentShape, shapes)
                        dots = generateRdsDots(count = (1200 + level * 250).coerceAtMost(2600))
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB))
                }
                Text("随机点立体图", style = MaterialTheme.typography.headlineMedium, color = Color.Black, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.Black)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("请识别立体图中的形状", style = MaterialTheme.typography.titleLarge, color = Color.Black, modifier = Modifier.padding(16.dp))
            
            // 随机点立体图显示区域
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(Color(0xFFFFF176)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 经典红绿互补（Anaglyph）随机点立体图：
                    // 绿色=左眼，红色=右眼；形状区域内点产生视差，让大脑“看到深度”。
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val shapeSize = size.minDimension * 0.55f
                    // 难度越高：视差越小（更难看出来）
                    val disparityPx = (14f - (level - 1) * 2f).coerceIn(4f, 14f)
                    val radius = (2.4f - (level - 1) * 0.15f).coerceIn(1.6f, 2.4f)

                    dots.forEach { dot ->
                        val x = dot.x * size.width
                        val y = dot.y * size.height
                        val inside = isPointInStereoShape(
                            shape = currentShape,
                            point = Offset(x, y),
                            center = center,
                            size = shapeSize
                        )
                        val shift = if (inside) disparityPx else 0f
                        // 左眼（绿）向左，右眼（红）向右，产生相对位移
                        drawCircle(Color.Green, radius, Offset(x - shift / 2f, y))
                        drawCircle(Color.Red, radius, Offset(x + shift / 2f, y))
                    }

                    // 轻量融合框（不影响内容，帮助对齐）
                    val frameColor = Color.Black.copy(alpha = 0.15f)
                    drawRect(frameColor, topLeft = Offset(8f, 8f), size = androidx.compose.ui.geometry.Size(size.width - 16f, size.height - 16f))
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // 选项
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                options.forEachIndexed { index, shape ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(shape, style = MaterialTheme.typography.titleLarge, color = Color.Black)
                        Text(
                            when (index) {
                                0 -> "←"
                                1 -> "→"
                                2 -> "↑"
                                else -> ""
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("正确: $correctCount / 总数: $totalCount", style = MaterialTheme.typography.titleLarge, color = Color.Black, modifier = Modifier.padding(16.dp))
        }
    }
}

fun generateShapeOptions(correct: String, allShapes: List<String>): List<String> {
    val wrong = allShapes.filter { it != correct }.shuffled().take(2)
    return listOf(wrong[0], wrong[1], correct).shuffled()
}

private data class RdsDot(val x: Float, val y: Float)

private fun generateRdsDots(count: Int): List<RdsDot> =
    List(count.coerceIn(600, 3200)) { RdsDot(Random.nextFloat(), Random.nextFloat()) }

private fun isPointInStereoShape(shape: String, point: Offset, center: Offset, size: Float): Boolean {
    val dx = point.x - center.x
    val dy = point.y - center.y
    val r = size / 2f
    return when (shape) {
        "圆形" -> (dx * dx + dy * dy) <= r * r
        "方形" -> kotlin.math.abs(dx) <= r && kotlin.math.abs(dy) <= r
        "三角形" -> {
            // 等腰三角形（顶点向上）
            val yTop = -r
            val yBottom = r
            if (dy < yTop || dy > yBottom) return false
            val t = (dy - yTop) / (yBottom - yTop) // 0..1
            val halfWidth = (1f - t) * r
            kotlin.math.abs(dx) <= halfWidth
        }
        "星形" -> {
            // 简化星形：用两个三角形叠加的近似（足够用于训练识别）
            val inUp = run {
                val yTop = -r
                val yBottom = r * 0.2f
                if (dy < yTop || dy > yBottom) false else {
                    val t = (dy - yTop) / (yBottom - yTop)
                    val halfWidth = (1f - t) * r
                    kotlin.math.abs(dx) <= halfWidth
                }
            }
            val inDown = run {
                val yTop = -r * 0.2f
                val yBottom = r
                if (dy < yTop || dy > yBottom) false else {
                    val t = (dy - yTop) / (yBottom - yTop)
                    val halfWidth = t * r
                    kotlin.math.abs(dx) <= halfWidth
                }
            }
            inUp || inDown
        }
        else -> false
    }
}

/**
 * 深度感知训练游戏
 */
@Composable
fun DepthPerceptionGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    var ballPosition by remember { mutableFloatStateOf(0.5f) } // 0-1, 0=近, 1=远
    var selectedDepth by remember { mutableStateOf<Float?>(null) }
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
    }
    
    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(1000)
                timeRemaining--
                // 随机改变球的位置
                ballPosition = Random.nextFloat()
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
                        selectedDepth = 0.3f // 近
                        totalCount++
                        val actualDepth = when {
                            ballPosition < 0.33f -> 0.3f
                            ballPosition < 0.67f -> 0.5f
                            else -> 0.7f
                        }
                        if (kotlin.math.abs(selectedDepth!! - actualDepth) < 0.2f) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                        }
                        ballPosition = Random.nextFloat()
                        selectedDepth = null
                        true
                    }
                    Key.DirectionRight -> {
                        selectedDepth = 0.7f // 远
                        totalCount++
                        val actualDepth = when {
                            ballPosition < 0.33f -> 0.3f
                            ballPosition < 0.67f -> 0.5f
                            else -> 0.7f
                        }
                        if (kotlin.math.abs(selectedDepth!! - actualDepth) < 0.2f) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                        }
                        ballPosition = Random.nextFloat()
                        selectedDepth = null
                        true
                    }
                    Key.DirectionUp -> {
                        selectedDepth = 0.5f // 中
                        totalCount++
                        val actualDepth = when {
                            ballPosition < 0.33f -> 0.3f
                            ballPosition < 0.67f -> 0.5f
                            else -> 0.7f
                        }
                        if (kotlin.math.abs(selectedDepth!! - actualDepth) < 0.2f) {
                            correctCount++
                            score = (correctCount * 100 / totalCount)
                        }
                        ballPosition = Random.nextFloat()
                        selectedDepth = null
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB))
                }
                Text("深度感知训练", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("判断球的距离", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
            
            // 显示球（根据深度调整大小）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                contentAlignment = Alignment.Center
            ) {
                val size = (100f * (1f - ballPosition * 0.5f)).coerceAtLeast(50f) // 近大远小
                Canvas(modifier = Modifier.size(size.dp)) {
                    drawCircle(Color.Yellow, size / 2, Offset(size / 2, size / 2))
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // 选项
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("近", "中", "远").forEachIndexed { index, label ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            when (index) {
                                0 -> "←"
                                1 -> "↑"
                                2 -> "→"
                                else -> ""
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("正确: $correctCount / 总数: $totalCount", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

