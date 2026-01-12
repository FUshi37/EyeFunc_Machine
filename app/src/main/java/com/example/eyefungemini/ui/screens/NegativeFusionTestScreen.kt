package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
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

enum class NegativeFusionStage {
    TESTING,    // Main test phase
    RESULT      // Result display
}

enum class FusionResponse {
    BROKEN,     // 破裂 (Broken) - Left arrow
    RESTORE     // 恢复 (Restore) - Right arrow
}

// BI值档位序列：BI3 → BI4 → BI6 → BI8 → BI12
private val BI_LEVELS = listOf(3f, 4f, 6f, 8f, 12f)

@Composable
fun NegativeFusionTestScreen(
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null // Callback to update UI button value
) {
    var stage by remember { mutableStateOf(NegativeFusionStage.TESTING) }
    var currentBILevelIndex by remember { mutableIntStateOf(0) }  // 当前BI档位索引
    var currentBI by remember { mutableFloatStateOf(BI_LEVELS[0]) }  // Current BI prism value
    var maxBI by remember { mutableFloatStateOf(BI_LEVELS[0]) }  // Maximum BI reached
    var currentOptotype by remember { mutableStateOf(randomDirection()) }
    var isBroken by remember { mutableStateOf(false) }  // 是否已破裂
    var timeSinceLastAction by remember { mutableIntStateOf(0) }  // 距离上次操作的时间（秒）
    var userHasSelected by remember { mutableStateOf(false) }  // 用户是否在当前档位做出过选择
    
    // Timer state
    var isRunning by remember { mutableStateOf(true) }
    
    // Input Focus
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        // Initialize hardware to BI3
        currentBI = BI_LEVELS[0]
        println("Hardware: Set Initial Prism to BI ${String.format("%.0f", currentBI)}")
    }
    
    // 每3秒自动递增BI值，如果3秒内没有选择则上升一个档位
    // 破裂后如果3秒内没有选择恢复，也继续提升
    LaunchedEffect(isRunning) {
        while (isRunning && stage == NegativeFusionStage.TESTING) {
            delay(1000)
            timeSinceLastAction++
            if (timeSinceLastAction >= 3) {
                // 3秒到了
                if (isBroken) {
                    // 破裂后3秒内没有选择恢复，继续提升
                    if (currentBILevelIndex < BI_LEVELS.size - 1) {
                        currentBILevelIndex++
                        currentBI = BI_LEVELS[currentBILevelIndex]
                    }
                    isBroken = false  // 重置破裂状态，继续测试
                } else {
                    // 未破裂状态
                    if (!userHasSelected) {
                        // 3秒内没有选择，上升一个档位
                        if (currentBILevelIndex < BI_LEVELS.size - 1) {
                            currentBILevelIndex++
                            currentBI = BI_LEVELS[currentBILevelIndex]
                        }
                    } else {
                        // 有选择（选择恢复表示还没破裂），也上升一个档位
                        if (currentBILevelIndex < BI_LEVELS.size - 1) {
                            currentBILevelIndex++
                            currentBI = BI_LEVELS[currentBILevelIndex]
                        }
                    }
                }
                // 重置计时器和选择标志
                timeSinceLastAction = 0
                userHasSelected = false
            }
        }
    }
    
    // Hardware sync effect
    LaunchedEffect(currentBI) {
        println("Hardware: Set Prism to BI ${String.format("%.0f", currentBI)}")
        if (currentBI > maxBI) {
            maxBI = currentBI
        }
    }
    
    // When result is finalized, call callback
    LaunchedEffect(maxBI) {
        if (stage == NegativeFusionStage.RESULT) {
            onResult?.invoke("BI ${String.format("%.0f", maxBI)}")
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
                    NegativeFusionStage.TESTING -> {
                        if (!isRunning) return@onKeyEvent false
                        
                        val response = when (event.key) {
                            Key.DirectionLeft -> FusionResponse.BROKEN
                            Key.DirectionRight -> FusionResponse.RESTORE
                            Key.Escape, Key.Back -> { onExit(); return@onKeyEvent true }
                            else -> null
                        }

                        if (response != null) {
                            when (response) {
                                FusionResponse.BROKEN -> {
                                    // 破裂：BI值下降一个档位
                                    if (currentBILevelIndex > 0) {
                                        currentBILevelIndex--
                                        currentBI = BI_LEVELS[currentBILevelIndex]
                                    }
                                    isBroken = true
                                    timeSinceLastAction = 0  // 重置计时器，开始3秒倒计时
                                    currentOptotype = randomDirection() // Change optotype
                                }
                                FusionResponse.RESTORE -> {
                                    if (isBroken) {
                                        // 破裂后选择恢复：测试结束
                                        stage = NegativeFusionStage.RESULT
                                        isRunning = false
                                    } else {
                                        // 未破裂时选择恢复：继续测试，标记为已选择
                                        userHasSelected = true
                                        timeSinceLastAction = 0
                                        currentOptotype = randomDirection()
                                    }
                                }
                            }
                            true
                        } else false
                    }
                    NegativeFusionStage.RESULT -> {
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
            NegativeFusionStage.TESTING -> {
                NegativeFusionTestingView(
                    currentBI = currentBI,
                    optotype = currentOptotype,
                    countdownSeconds = 3 - timeSinceLastAction  // 显示3秒倒计时
                )
            }
            NegativeFusionStage.RESULT -> {
                NegativeFusionResultView(
                    maxBI = maxBI,
                    onExit = onExit
                )
            }
        }
    }
}

@Composable
fun NegativeFusionTestingView(
    currentBI: Float,
    optotype: E_Direction,
    countdownSeconds: Int
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        // Calculate responsive sizes based on available height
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
            // Header Info - fixed at top
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = headerPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "负融像检测 BI${String.format("%.0f", currentBI)}", 
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = (MaterialTheme.typography.headlineSmall.fontSize.value * fontSizeScale).sp
                )
                Text(
                    "倒计时 ${countdownSeconds.coerceAtLeast(0)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp,
                    color = Color.Blue
                )
            }
            
            // Instructions - flexible spacing
            Text(
                "请注意观察视标会出现破裂、恢复现象",
                style = MaterialTheme.typography.titleMedium,
                fontSize = (MaterialTheme.typography.titleMedium.fontSize.value * fontSizeScale).sp,
                modifier = Modifier.padding(horizontal = 8.dp),
                color = Color.Gray
            )

            // Center: E Optotype
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                val optotypeSizeScale = (0.3f * scaleFactor).coerceIn(0.2f, 0.4f)
                OptotypeE(
                    direction = optotype,
                    sizeScale = optotypeSizeScale,
                    color = Color.Black
                )
            }

            // Bottom: Two response options (破裂 and 恢复)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FusionResponseOption(
                    label = "破裂",
                    keyHint = "←",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
                
                FusionResponseOption(
                    label = "恢复",
                    keyHint = "→",
                    fontSize = (MaterialTheme.typography.titleLarge.fontSize.value * fontSizeScale).sp
                )
            }
        }
    }
}

@Composable
fun FusionResponseOption(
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
            color = Color.Black
        )
        Text(
            text = keyHint,
            style = MaterialTheme.typography.headlineMedium,
            fontSize = (fontSize.value * 1.5f).sp,
            fontWeight = FontWeight.Bold,
            color = Color.Blue
        )
    }
}

@Composable
fun NegativeFusionResultView(
    maxBI: Float,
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
            "负融像结果",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "最大BI值: ${String.format("%.0f", maxBI)}",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(64.dp))
        Button(onClick = onExit) {
            Text("返回主菜单", style = MaterialTheme.typography.headlineSmall)
        }
    }
}























