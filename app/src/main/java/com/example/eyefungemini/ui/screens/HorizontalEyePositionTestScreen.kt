package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

// Horizontal Eye Position Test Configuration
data class HorizontalEyePositionConfig(
    val stepSize: Float = 0.5f,  // Prism step size in PD (prism diopters)
    val maxBI: Float = 20f,      // Maximum BI prism
    val maxBO: Float = 20f       // Maximum BO prism
)

enum class HorizontalEyePositionStage {
    TESTING,    // Main test phase
    RESULT      // Result display
}

enum class HorizontalEyePositionResponse {
    LINE_LEFT,   // 竖线在点的左边 (Left arrow - b)
    LINE_RIGHT,  // 竖线在点的右边 (Right arrow - d)
    LINE_CENTER  // 竖线和点对齐 (Up arrow - φ)
}

@Composable
fun HorizontalEyePositionTestScreen(
    config: HorizontalEyePositionConfig = HorizontalEyePositionConfig(),
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(HorizontalEyePositionStage.TESTING) }
    var currentBI by remember { mutableFloatStateOf(0f) }  // Base In prism
    var currentBO by remember { mutableFloatStateOf(0f) }  // Base Out prism
    var lastResponse by remember { mutableStateOf<HorizontalEyePositionResponse?>(null) }
    var consecutiveSameResponse by remember { mutableIntStateOf(0) }
    
    val focusRequester = remember { FocusRequester() }
    
    // Request focus when screen appears
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    // Finish test function
    fun finishTest() {
        stage = HorizontalEyePositionStage.RESULT
        val resultText = when {
            currentBI > 0f && currentBO == 0f -> "BI ${String.format("%.1f", currentBI)}"
            currentBO > 0f && currentBI == 0f -> "BO ${String.format("%.1f", currentBO)}"
            currentBI > 0f && currentBO > 0f -> "BI ${String.format("%.1f", currentBI)} / BO ${String.format("%.1f", currentBO)}"
            else -> "0"
        }
        onResult?.invoke(resultText)
    }
    
    // Handle response function
    fun handleResponse(response: HorizontalEyePositionResponse) {
        when (response) {
            HorizontalEyePositionResponse.LINE_LEFT -> {
                // 竖线在左边，加BI棱镜
                if (currentBI < config.maxBI) {
                    currentBI += config.stepSize
                }
            }
            HorizontalEyePositionResponse.LINE_RIGHT -> {
                // 竖线在右边，加BO棱镜
                if (currentBO < config.maxBO) {
                    currentBO += config.stepSize
                }
            }
            HorizontalEyePositionResponse.LINE_CENTER -> {
                // 竖线和点对齐，测试结束
                finishTest()
                return
            }
        }
        
        // Check if we have consecutive same responses (indicating stable position)
        if (lastResponse == response) {
            consecutiveSameResponse++
            if (consecutiveSameResponse >= 2) {
                // Two consecutive same responses, test ends
                finishTest()
                return
            }
        } else {
            consecutiveSameResponse = 1
        }
        
        lastResponse = response
    }
    
    // Handle keyboard input
    val onKeyEvent: (androidx.compose.ui.input.key.KeyEvent) -> Boolean = { event ->
        if (stage != HorizontalEyePositionStage.TESTING) {
            false
        } else {
            when {
                event.type == KeyEventType.KeyDown && event.key == Key.DirectionLeft -> {
                    // Left arrow: 竖线在点的左边，加BI棱镜
                    handleResponse(HorizontalEyePositionResponse.LINE_LEFT)
                    true
                }
                event.type == KeyEventType.KeyDown && event.key == Key.DirectionRight -> {
                    // Right arrow: 竖线在点的右边，加BO棱镜
                    handleResponse(HorizontalEyePositionResponse.LINE_RIGHT)
                    true
                }
                event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp -> {
                    // Up arrow: 竖线和点对齐，测试结束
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
                TestingView(
                    currentBI = currentBI,
                    currentBO = currentBO
                )
            }
            HorizontalEyePositionStage.RESULT -> {
                ResultView(
                    biPrism = currentBI,
                    boPrism = currentBO,
                    onExit = onExit
                )
            }
        }
    }
}

@Composable
fun TestingView(
    currentBI: Float,
    currentBO: Float
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Calculate responsive sizes based on available height
        val availableHeight = maxHeight
        val availableWidth = maxWidth
        
        // Calculate scale factor based on available height
        // Estimated content height: header(60) + center dot(50) + options(150) + prism info(30) + spacing(100) = ~390dp
        val baseHeight = 390.dp
        val scaleFactor = (availableHeight / baseHeight).coerceIn(0.6f, 1.3f)
        
        // Calculate responsive sizes
        val headerPadding = (12.dp * scaleFactor).coerceAtLeast(8.dp)
        val fontSizeScale = scaleFactor.coerceIn(0.7f, 1.0f)
        val dotSize = (24.dp * scaleFactor).coerceAtLeast(16.dp)
        val optionFontSizeValue = (48f * fontSizeScale).coerceAtLeast(32f)
        val optionFontSize = optionFontSizeValue.sp
        val arrowFontSizeValue = (32f * fontSizeScale).coerceAtLeast(24f)
        val arrowFontSize = arrowFontSizeValue.sp
        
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
                    text = "水平眼位检测",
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
            
            // Bottom: Three selection options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Left option: 圆形在竖线左边（相切）
                SelectionOption(
                    type = "line_left",
                    label = "竖线在左",
                    keyHint = "←",
                    symbolSize = optionFontSize
                )
                
                // Middle option: 圆形在竖线右边（相切）
                SelectionOption(
                    type = "line_right",
                    label = "竖线在右",
                    keyHint = "→",
                    symbolSize = optionFontSize
                )
                
                // Right option: 竖线在圆形中间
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
fun SelectionOption(
    type: String,
    label: String,
    keyHint: String,
    symbolSize: androidx.compose.ui.unit.TextUnit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Draw circle and vertical line based on type
        Box(
            modifier = Modifier.size(symbolSize.value.dp),
            contentAlignment = Alignment.Center
        ) {
            when (type) {
                "line_left" -> {
                    // 圆形在竖线左边（相切）
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Hollow circle on the left
                        Box(
                            modifier = Modifier
                                .size(symbolSize.value.dp * 0.6f)
                                .border(2.dp, Color.White, CircleShape)
                        )
                        // Vertical line on the right (touching the circle)
                        Box(
                            modifier = Modifier
                                .width(symbolSize.value.dp * 0.15f)
                                .height(symbolSize.value.dp * 0.8f)
                                .background(Color.White)
                        )
                    }
                }
                "line_right" -> {
                    // 圆形在竖线右边（相切）
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Vertical line on the left
                        Box(
                            modifier = Modifier
                                .width(symbolSize.value.dp * 0.15f)
                                .height(symbolSize.value.dp * 0.8f)
                                .background(Color.White)
                        )
                        // Hollow circle on the right (touching the line)
                        Box(
                            modifier = Modifier
                                .size(symbolSize.value.dp * 0.6f)
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }
                }
                "line_center" -> {
                    // 竖线贯穿空心圆中心
                    Box(
                        modifier = Modifier.size(symbolSize.value.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Vertical line that extends through the circle
                        Box(
                            modifier = Modifier
                                .width(symbolSize.value.dp * 0.12f)
                                .height(symbolSize.value.dp * 1.0f)
                                .background(Color.White)
                        )
                        // Hollow circle in the center (the line goes through it)
                        Box(
                            modifier = Modifier
                                .size(symbolSize.value.dp * 0.8f)
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }
                }
            }
        }
        
        // Label
        val labelFontSizeValue = (12f * (symbolSize.value / 48f)).coerceAtLeast(8f)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = labelFontSizeValue.sp
        )
        
        // Key hint (direction arrow)
        val keyHintFontSizeValue = (16f * (symbolSize.value / 48f)).coerceAtLeast(12f)
        Text(
            text = keyHint,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontSize = keyHintFontSizeValue.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ResultView(
    biPrism: Float,
    boPrism: Float,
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
            text = "水平眼位检测结果",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Card(
            modifier = Modifier.width(400.dp),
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
                
                if (biPrism > 0f) {
                    Text(
                        text = "BI 棱镜: ${String.format("%.1f", biPrism)} PD",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                
                if (boPrism > 0f) {
                    if (biPrism > 0f) {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    Text(
                        text = "BO 棱镜: ${String.format("%.1f", boPrism)} PD",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                
                if (biPrism == 0f && boPrism == 0f) {
                    Text(
                        text = "无眼位偏斜",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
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

