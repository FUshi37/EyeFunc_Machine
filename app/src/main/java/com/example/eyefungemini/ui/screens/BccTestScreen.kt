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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// BCC Test Configuration
data class BccConfig(
    val maxPositive: Float = 1.75f,  // Maximum +1.75D
    val maxNegative: Float = -1.00f  // Maximum -1.00D
)

enum class BccStage {
    TESTING,    // Main test phase
    RESULT      // Result display
}

enum class BccResponse {
    HORIZONTAL_CLEAR,  // 横线清晰 (Left)
    VERTICAL_CLEAR,    // 竖线清晰 (Right)
    EQUAL_CLEAR        // 一样清晰 (Up)
}

@Composable
fun BccTestScreen(
    config: BccConfig = BccConfig(),
    onExit: () -> Unit,
    onResult: ((Float) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(BccStage.TESTING) }
    var currentLensPower by remember { mutableFloatStateOf(0.0f) } // Current added lens power
    var finalResult by remember { mutableFloatStateOf(0.0f) }
    var lastResponse by remember { mutableStateOf<BccResponse?>(null) } // Track last response
    
    // Input Focus
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    // When result is finalized, call callback
    LaunchedEffect(finalResult) {
        if (stage == BccStage.RESULT && finalResult != 0f) {
            onResult?.invoke(finalResult)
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
                    BccStage.TESTING -> {
                        when (event.key) {
                            Key.DirectionLeft -> {
                                // 横线清晰 → 增加正镜片 (+0.25D)
                                val currentResponse = BccResponse.HORIZONTAL_CLEAR
                                
                                // Check if opposite to last response
                                if (lastResponse == BccResponse.VERTICAL_CLEAR) {
                                    // 上一步是竖线清，这一步是横线清 → 停止检测
                                    finalResult = currentLensPower
                                    stage = BccStage.RESULT
                                } else {
                                    // Normal processing
                                    if (currentLensPower < config.maxPositive) {
                                        currentLensPower += 0.25f
                                        lastResponse = currentResponse
                                    } else {
                                        // Already at max positive, end test
                                        finalResult = currentLensPower
                                        stage = BccStage.RESULT
                                    }
                                }
                                true
                            }
                            Key.DirectionRight -> {
                                // 竖线清晰 → 添加负镜片 (-0.25D)
                                val currentResponse = BccResponse.VERTICAL_CLEAR
                                
                                // Check if opposite to last response
                                if (lastResponse == BccResponse.HORIZONTAL_CLEAR) {
                                    // 上一步是横线清，这一步是竖线清 → 停止检测
                                    finalResult = currentLensPower
                                    stage = BccStage.RESULT
                                } else {
                                    // Normal processing
                                    if (currentLensPower > config.maxNegative) {
                                        val previousPower = currentLensPower
                                        currentLensPower -= 0.25f
                                        lastResponse = currentResponse
                                        
                                        // Special logic: If we were adding positive and now need negative,
                                        // it means we've crossed the equilibrium point
                                        // End test at previous value (before this subtraction)
                                        if (previousPower > 0f && currentLensPower < 0f) {
                                            // We just crossed from positive to negative
                                            finalResult = previousPower // Previous value
                                            stage = BccStage.RESULT
                                        } else if (currentLensPower <= config.maxNegative) {
                                            // Reached max negative
                                            finalResult = currentLensPower
                                            stage = BccStage.RESULT
                                        }
                                    } else {
                                        finalResult = currentLensPower
                                        stage = BccStage.RESULT
                                    }
                                }
                                true
                            }
                            Key.DirectionUp -> {
                                // 一样清晰 → 结束测试
                                finalResult = currentLensPower
                                stage = BccStage.RESULT
                                true
                            }
                            Key.Escape, Key.Back -> {
                                onExit()
                                true
                            }
                            else -> false
                        }
                    }
                    BccStage.RESULT -> {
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
            BccStage.TESTING -> {
                BccTestingView(
                    lens = currentLensPower
                )
            }
            BccStage.RESULT -> {
                BccResultView(bccValue = finalResult, onExit = onExit)
            }
        }
    }
}

@Composable
fun BccTestingView(
    lens: Float
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Calculate responsive sizes based on available height
        val availableHeight = maxHeight
        val availableWidth = maxWidth
        
        // Calculate scale factor based on available height
        // Target: fit all content in available height
        // Estimated content height: header(60) + instruction(40) + grid(400) + options(100) + spacing(80) = ~680dp
        val baseHeight = 680.dp
        val scaleFactor = (availableHeight / baseHeight).coerceIn(0.5f, 1.2f)
        
        // Calculate responsive sizes
        val headerPadding = (12.dp * scaleFactor).coerceAtLeast(8.dp)
        val gridSize = (availableHeight * 0.17f).coerceAtMost(availableWidth * 0.25f) * scaleFactor // Reduced by ~50% from 0.35/0.5 to 0.17/0.25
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
                    "BCC检测", 
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value * fontSizeScale).sp
                )
                Text(
                    "当前镜片度数: ${if (lens >= 0) "+" else ""}${String.format("%.2f", lens)} D",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            // Instructions - flexible spacing
            Text(
                "横线清晰按左键，竖线清晰按右键，横竖一样清晰按上键",
                style = MaterialTheme.typography.titleMedium,
                fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeScale).sp,
                modifier = Modifier.padding(horizontal = 8.dp),
                lineHeight = (20.sp * fontSizeScale)
            )
            
            // Cross cylinder grid display
            // Each line: left extension (1/3) + center intersection (1/3) + right extension (1/3) = total length
            // Center intersection area = gridSize, so total line length = gridSize * 3
            val intersectionSize = gridSize.value // Center intersection area size (Float)
            val totalLineLength = (intersectionSize * 3f).dp // Each line total length: 3x intersection size
            val lineSpacing = intersectionSize / 4f // Space between 5 lines in intersection area (4 spaces for 5 lines)
            
            Box(
                modifier = Modifier
                    .size(totalLineLength), // Container = 3x intersection size
                contentAlignment = Alignment.Center
            ) {
                // Draw 5 horizontal lines
                // Lines are evenly spaced in the center intersection area (from -intersectionSize/2 to +intersectionSize/2)
                // Each line extends left and right by intersectionSize (1/3 each side)
                // Since Box uses Alignment.Center, child elements are centered by default
                // So horizontal line center is at x=0, and width=totalLineLength extends from -1.5*intersectionSize to +1.5*intersectionSize
                repeat(5) { index ->
                    // Calculate y position: from -intersectionSize/2 to +intersectionSize/2, evenly spaced
                    val yPos = -intersectionSize / 2f + (index.toFloat() * lineSpacing)
                    Box(
                        modifier = Modifier
                            .offset(y = yPos.dp) // Only offset y position, x stays centered at 0
                            .width(totalLineLength) // Full width: 3*intersectionSize, centered at x=0
                            .height(2.dp)
                            .background(Color.Black)
                    )
                }
                
                // Draw 5 vertical lines
                // Lines are evenly spaced in the center intersection area (from -intersectionSize/2 to +intersectionSize/2)
                // Each line extends up and down by intersectionSize (1/3 each side)
                // Since Box uses Alignment.Center, child elements are centered by default
                // So vertical line center is at y=0, and height=totalLineLength extends from -1.5*intersectionSize to +1.5*intersectionSize
                repeat(5) { index ->
                    // Calculate x position: from -intersectionSize/2 to +intersectionSize/2, evenly spaced
                    val xPos = -intersectionSize / 2f + (index.toFloat() * lineSpacing)
                    Box(
                        modifier = Modifier
                            .offset(x = xPos.dp) // Only offset x position, y stays centered at 0
                            .width(2.dp)
                            .height(totalLineLength) // Full height: 3*intersectionSize, centered at y=0
                            .background(Color.Black)
                    )
                }
            }
            
            // Response options - fixed at bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // 横线清晰 (Left)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "横线清", 
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = (MaterialTheme.typography.titleSmall.fontSize.value * fontSizeScale).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "←", 
                        fontSize = (36.sp * fontSizeScale),
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // 竖线清晰 (Right)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "竖线清", 
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = (MaterialTheme.typography.titleSmall.fontSize.value * fontSizeScale).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "→", 
                        fontSize = (36.sp * fontSizeScale),
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // 一样清晰 (Up)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "一样清", 
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = (MaterialTheme.typography.titleSmall.fontSize.value * fontSizeScale).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "↑", 
                        fontSize = (36.sp * fontSizeScale),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun BccResultView(bccValue: Float, onExit: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("检测结束", style = MaterialTheme.typography.displayMedium)
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "BCC 结果: ${if (bccValue >= 0) "+" else ""}${String.format("%.2f", bccValue)} D",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(64.dp))
        Button(onClick = onExit) {
            Text("返回主菜单", style = MaterialTheme.typography.headlineSmall)
        }
    }
}
