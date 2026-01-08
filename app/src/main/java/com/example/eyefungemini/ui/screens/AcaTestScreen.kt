package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.background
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

enum class AcaTestStage {
    FIRST_TEST,      // First horizontal eye position test (normal)
    SECOND_TEST,     // Second horizontal eye position test (with -1.00D lens)
    RESULT           // Final AC/A result display
}

@Composable
fun AcaTestScreen(
    config: HorizontalEyePositionConfig = HorizontalEyePositionConfig(),
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(AcaTestStage.FIRST_TEST) }
    var firstTestBI by remember { mutableFloatStateOf(0f) }  // First test BI prism
    var firstTestBO by remember { mutableFloatStateOf(0f) }  // First test BO prism
    var secondTestBI by remember { mutableFloatStateOf(0f) }  // Second test BI prism
    var secondTestBO by remember { mutableFloatStateOf(0f) }  // Second test BO prism
    
    // Calculate AC/A value
    val acaValue: Float? = remember(firstTestBI, firstTestBO, secondTestBI, secondTestBO) {
        if (stage == AcaTestStage.RESULT) {
            // Convert BI/BO to phoria value (BI is positive, BO is negative)
            val phoria1 = firstTestBI - firstTestBO
            val phoria2 = secondTestBI - secondTestBO
            // AC/A = (隐斜2 - 隐斜1) / 1
            (phoria2 - phoria1) / 1.0f
        } else {
            null
        }
    }
    
    when (stage) {
        AcaTestStage.FIRST_TEST -> {
            AcaFirstTestView(
                config = config,
                currentBI = firstTestBI,
                currentBO = firstTestBO,
                onExit = onExit,
                onTestComplete = { bi, bo ->
                    // First test completed
                    firstTestBI = bi
                    firstTestBO = bo
                    stage = AcaTestStage.SECOND_TEST
                },
                onUpdateValues = { bi, bo ->
                    firstTestBI = bi
                    firstTestBO = bo
                }
            )
        }
        AcaTestStage.SECOND_TEST -> {
            AcaSecondTestView(
                config = config,
                currentBI = secondTestBI,
                currentBO = secondTestBO,
                onExit = onExit,
                onTestComplete = { bi, bo ->
                    // Second test completed
                    secondTestBI = bi
                    secondTestBO = bo
                    stage = AcaTestStage.RESULT
                    // Calculate and format result
                    val phoria1 = firstTestBI - firstTestBO
                    val phoria2 = secondTestBI - secondTestBO
                    val aca = (phoria2 - phoria1) / 1.0f
                    onResult?.invoke(String.format("%.2f", aca))
                },
                onUpdateValues = { bi, bo ->
                    secondTestBI = bi
                    secondTestBO = bo
                }
            )
        }
        AcaTestStage.RESULT -> {
            AcaResultView(
                firstTestBI = firstTestBI,
                firstTestBO = firstTestBO,
                secondTestBI = secondTestBI,
                secondTestBO = secondTestBO,
                acaValue = acaValue ?: 0f,
                onExit = onExit
            )
        }
    }
}

@Composable
fun AcaFirstTestView(
    config: HorizontalEyePositionConfig,
    currentBI: Float,
    currentBO: Float,
    onExit: () -> Unit,
    onTestComplete: (Float, Float) -> Unit,
    onUpdateValues: (Float, Float) -> Unit
) {
    var stage by remember { mutableStateOf(HorizontalEyePositionStage.TESTING) }
    var localBI by remember { mutableFloatStateOf(currentBI) }
    var localBO by remember { mutableFloatStateOf(currentBO) }
    var lastResponse by remember { mutableStateOf<HorizontalEyePositionResponse?>(null) }
    var consecutiveSameResponse by remember { mutableIntStateOf(0) }
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    // Sync local state with parent
    LaunchedEffect(localBI, localBO) {
        onUpdateValues(localBI, localBO)
    }
    
    fun finishTest() {
        stage = HorizontalEyePositionStage.RESULT
        onTestComplete(localBI, localBO)
    }
    
    fun handleResponse(response: HorizontalEyePositionResponse) {
        when (response) {
            HorizontalEyePositionResponse.LINE_LEFT -> {
                if (localBI < config.maxBI) {
                    localBI += config.stepSize
                }
            }
            HorizontalEyePositionResponse.LINE_RIGHT -> {
                if (localBO < config.maxBO) {
                    localBO += config.stepSize
                }
            }
            HorizontalEyePositionResponse.LINE_CENTER -> {
                finishTest()
                return
            }
        }
        
        if (lastResponse == response) {
            consecutiveSameResponse++
            if (consecutiveSameResponse >= 2) {
                finishTest()
                return
            }
        } else {
            consecutiveSameResponse = 1
        }
        
        lastResponse = response
    }
    
    val onKeyEvent: (androidx.compose.ui.input.key.KeyEvent) -> Boolean = { event ->
        if (stage != HorizontalEyePositionStage.TESTING) {
            false
        } else {
            when {
                event.type == KeyEventType.KeyDown && event.key == Key.DirectionLeft -> {
                    handleResponse(HorizontalEyePositionResponse.LINE_LEFT)
                    true
                }
                event.type == KeyEventType.KeyDown && event.key == Key.DirectionRight -> {
                    handleResponse(HorizontalEyePositionResponse.LINE_RIGHT)
                    true
                }
                event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp -> {
                    handleResponse(HorizontalEyePositionResponse.LINE_CENTER)
                    true
                }
                else -> false
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent(onKeyEvent)
    ) {
        when (stage) {
            HorizontalEyePositionStage.TESTING -> {
                AcaFirstTestingView(
                    currentBI = localBI,
                    currentBO = localBO
                )
            }
            HorizontalEyePositionStage.RESULT -> {
                // Should not reach here, but keep for safety
                ResultView(
                    biPrism = localBI,
                    boPrism = localBO,
                    onExit = onExit
                )
            }
        }
    }
}

@Composable
fun AcaFirstTestingView(
    currentBI: Float,
    currentBO: Float
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val availableHeight = maxHeight
        val baseHeight = 390.dp
        val scaleFactor = (availableHeight / baseHeight).coerceIn(0.6f, 1.3f)
        
        val headerPadding = (12.dp * scaleFactor).coerceAtLeast(8.dp)
        val fontSizeScale = scaleFactor.coerceIn(0.7f, 1.0f)
        val dotSize = (24.dp * scaleFactor).coerceAtLeast(16.dp)
        val optionFontSizeValue = (48f * fontSizeScale).coerceAtLeast(32f)
        val optionFontSize = optionFontSizeValue.sp
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Title and BI/BO info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AC/A 检测 (第一次)",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                // BI/BO info in top right
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val prismFontSizeValue = (14f * fontSizeScale).coerceAtLeast(10f)
                    Text(
                        text = "BI: ${String.format("%.1f", currentBI)}",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = prismFontSizeValue.sp
                    )
                    Text(
                        text = "BO: ${String.format("%.1f", currentBO)}",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = prismFontSizeValue.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Center: Point (dot) - bright green/yellowish
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .background(Color(0xFF00FF00), CircleShape)
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Bottom: Three selection options (same as horizontal eye position)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SelectionOption(
                    type = "line_left",
                    label = "竖线在左",
                    keyHint = "←",
                    symbolSize = optionFontSize
                )
                
                SelectionOption(
                    type = "line_right",
                    label = "竖线在右",
                    keyHint = "→",
                    symbolSize = optionFontSize
                )
                
                SelectionOption(
                    type = "line_center",
                    label = "竖线居中",
                    keyHint = "↑",
                    symbolSize = optionFontSize
                )
            }
        }
    }
}

@Composable
fun AcaSecondTestView(
    config: HorizontalEyePositionConfig,
    currentBI: Float,
    currentBO: Float,
    onExit: () -> Unit,
    onTestComplete: (Float, Float) -> Unit,
    onUpdateValues: (Float, Float) -> Unit
) {
    var stage by remember { mutableStateOf(HorizontalEyePositionStage.TESTING) }
    var localBI by remember { mutableFloatStateOf(currentBI) }
    var localBO by remember { mutableFloatStateOf(currentBO) }
    var lastResponse by remember { mutableStateOf<HorizontalEyePositionResponse?>(null) }
    var consecutiveSameResponse by remember { mutableIntStateOf(0) }
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    // Sync local state with parent
    LaunchedEffect(localBI, localBO) {
        onUpdateValues(localBI, localBO)
    }
    
    fun finishTest() {
        stage = HorizontalEyePositionStage.RESULT
        onTestComplete(localBI, localBO)
    }
    
    fun handleResponse(response: HorizontalEyePositionResponse) {
        when (response) {
            HorizontalEyePositionResponse.LINE_LEFT -> {
                if (localBI < config.maxBI) {
                    localBI += config.stepSize
                }
            }
            HorizontalEyePositionResponse.LINE_RIGHT -> {
                if (localBO < config.maxBO) {
                    localBO += config.stepSize
                }
            }
            HorizontalEyePositionResponse.LINE_CENTER -> {
                finishTest()
                return
            }
        }
        
        if (lastResponse == response) {
            consecutiveSameResponse++
            if (consecutiveSameResponse >= 2) {
                finishTest()
                return
            }
        } else {
            consecutiveSameResponse = 1
        }
        
        lastResponse = response
    }
    
    val onKeyEvent: (androidx.compose.ui.input.key.KeyEvent) -> Boolean = { event ->
        if (stage != HorizontalEyePositionStage.TESTING) {
            false
        } else {
            when {
                event.type == KeyEventType.KeyDown && event.key == Key.DirectionLeft -> {
                    handleResponse(HorizontalEyePositionResponse.LINE_LEFT)
                    true
                }
                event.type == KeyEventType.KeyDown && event.key == Key.DirectionRight -> {
                    handleResponse(HorizontalEyePositionResponse.LINE_RIGHT)
                    true
                }
                event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp -> {
                    handleResponse(HorizontalEyePositionResponse.LINE_CENTER)
                    true
                }
                else -> false
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent(onKeyEvent)
    ) {
        when (stage) {
            HorizontalEyePositionStage.TESTING -> {
                AcaSecondTestingView(
                    currentBI = localBI,
                    currentBO = localBO
                )
            }
            HorizontalEyePositionStage.RESULT -> {
                // Should not reach here, but keep for safety
                ResultView(
                    biPrism = localBI,
                    boPrism = localBO,
                    onExit = onExit
                )
            }
        }
    }
}

@Composable
fun AcaSecondTestingView(
    currentBI: Float,
    currentBO: Float
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val availableHeight = maxHeight
        val baseHeight = 390.dp
        val scaleFactor = (availableHeight / baseHeight).coerceIn(0.6f, 1.3f)
        
        val headerPadding = (12.dp * scaleFactor).coerceAtLeast(8.dp)
        val fontSizeScale = scaleFactor.coerceIn(0.7f, 1.0f)
        val dotSize = (24.dp * scaleFactor).coerceAtLeast(16.dp)
        val optionFontSizeValue = (48f * fontSizeScale).coerceAtLeast(32f)
        val optionFontSize = optionFontSizeValue.sp
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Title and lens info and BI/BO info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AC/A 检测 (第二次)",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                // BI/BO info and lens info in top right
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val prismFontSizeValue = (14f * fontSizeScale).coerceAtLeast(10f)
                        Text(
                            text = "BI: ${String.format("%.1f", currentBI)}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = prismFontSizeValue.sp
                        )
                        Text(
                            text = "BO: ${String.format("%.1f", currentBO)}",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = prismFontSizeValue.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "已添加 -1.00D 镜片",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = (MaterialTheme.typography.bodySmall.fontSize.value * fontSizeScale * 0.9f).sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Center: Point (dot) - bright green/yellowish
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .background(Color(0xFF00FF00), CircleShape)
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Bottom: Three selection options (same as horizontal eye position)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SelectionOption(
                    type = "line_left",
                    label = "竖线在左",
                    keyHint = "←",
                    symbolSize = optionFontSize
                )
                
                SelectionOption(
                    type = "line_right",
                    label = "竖线在右",
                    keyHint = "→",
                    symbolSize = optionFontSize
                )
                
                SelectionOption(
                    type = "line_center",
                    label = "竖线居中",
                    keyHint = "↑",
                    symbolSize = optionFontSize
                )
            }
        }
    }
}

@Composable
fun AcaResultView(
    firstTestBI: Float,
    firstTestBO: Float,
    secondTestBI: Float,
    secondTestBO: Float,
    acaValue: Float,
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
            text = "AC/A 检测结果",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Card(
            modifier = Modifier.width(500.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "检测结果",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // First test result
                Text(
                    text = "第一次检测（正常）:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                when {
                    firstTestBI > 0f && firstTestBO == 0f -> {
                        Text(
                            text = "BI 棱镜: ${String.format("%.1f", firstTestBI)} PD",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    firstTestBO > 0f && firstTestBI == 0f -> {
                        Text(
                            text = "BO 棱镜: ${String.format("%.1f", firstTestBO)} PD",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    firstTestBI > 0f && firstTestBO > 0f -> {
                        Text(
                            text = "BI ${String.format("%.1f", firstTestBI)} / BO ${String.format("%.1f", firstTestBO)} PD",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    else -> {
                        Text(
                            text = "无眼位偏斜",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Second test result
                Text(
                    text = "第二次检测（-1.00D）:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                when {
                    secondTestBI > 0f && secondTestBO == 0f -> {
                        Text(
                            text = "BI 棱镜: ${String.format("%.1f", secondTestBI)} PD",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    secondTestBO > 0f && secondTestBI == 0f -> {
                        Text(
                            text = "BO 棱镜: ${String.format("%.1f", secondTestBO)} PD",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    secondTestBO > 0f && secondTestBI > 0f -> {
                        Text(
                            text = "BI ${String.format("%.1f", secondTestBI)} / BO ${String.format("%.1f", secondTestBO)} PD",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    else -> {
                        Text(
                            text = "无眼位偏斜",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Divider()
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // AC/A value
                Text(
                    text = "AC/A 值",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = String.format("%.2f", acaValue),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = onExit,
            modifier = Modifier.width(200.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("返回", style = MaterialTheme.typography.titleLarge)
        }
    }
}

