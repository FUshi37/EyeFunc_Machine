package com.example.eyefungemini.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.view.KeyEvent as AndroidKeyEvent
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * 视觉搜索（高完成度的经典“视觉注意力/扫视”训练玩法）
 * - 方向键移动光标
 * - Enter 选择当前格子
 */
@Composable
fun VisualSearchGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    var correct by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var level by remember { mutableIntStateOf(1) }

    // 网格参数（随等级变化）
    val columns = (6 + level).coerceAtMost(10)
    val rows = (4 + level / 2).coerceAtMost(7)
    val cellCount = columns * rows

    // 目标/干扰图标
    var targetIconIndex by remember { mutableIntStateOf(Random.nextInt(GameIconCatalog.all.size)) }
    var distractorIconIndex by remember { mutableIntStateOf(Random.nextInt(GameIconCatalog.all.size)) }
    var targetCell by remember { mutableIntStateOf(Random.nextInt(cellCount)) }

    // 光标位置
    var cursor by remember { mutableIntStateOf(0) }

    val focusRequester = remember { FocusRequester() }

    fun newRound() {
        total++
        // 难度：提升网格密度 & 更“相似”的图标组合（这里用随机近邻模拟）
        val base = Random.nextInt(GameIconCatalog.all.size)
        targetIconIndex = base
        distractorIconIndex = (base + Random.nextInt(1, 6)).mod(GameIconCatalog.all.size)
        targetCell = Random.nextInt(columns * rows)
        cursor = Random.nextInt(columns * rows)
    }

    fun submitSelection() {
        if (gameState != GameState.RUNNING) return
        if (cursor == targetCell) {
            correct++
            if (correct % 6 == 0) level = (level + 1).coerceAtMost(6)
        }
        newRound()
    }

    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
        newRound()
    }

    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(1000)
                timeRemaining--
            }
            if (timeRemaining == 0) {
                gameState = GameState.FINISHED
                onResult?.invoke("$correct/$total")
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

                val x = cursor % columns
                val y = cursor / columns
                val native = event.nativeKeyEvent
                if (native.action != AndroidKeyEvent.ACTION_DOWN) return@onKeyEvent false
                when (native.keyCode) {
                    AndroidKeyEvent.KEYCODE_DPAD_LEFT -> { cursor = (y * columns + (x - 1).coerceAtLeast(0)); true }
                    AndroidKeyEvent.KEYCODE_DPAD_RIGHT -> { cursor = (y * columns + (x + 1).coerceAtMost(columns - 1)); true }
                    AndroidKeyEvent.KEYCODE_DPAD_UP -> { cursor = (((y - 1).coerceAtLeast(0)) * columns + x); true }
                    AndroidKeyEvent.KEYCODE_DPAD_DOWN -> { cursor = (((y + 1).coerceAtMost(rows - 1)) * columns + x); true }
                    AndroidKeyEvent.KEYCODE_ENTER,
                    AndroidKeyEvent.KEYCODE_DPAD_CENTER -> { submitSelection(); true }
                    AndroidKeyEvent.KEYCODE_ESCAPE,
                    AndroidKeyEvent.KEYCODE_BACK -> { onExit(); true }
                    else -> false
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB))
                }
                Text("视觉搜索", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("目标：", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = GameIconCatalog.all[targetIconIndex],
                        contentDescription = null,
                        tint = Color.Yellow,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text("等级: $level", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("正确: $correct/$total", color = Color.White, style = MaterialTheme.typography.titleLarge)
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0 until columns) {
                            val idx = r * columns + c
                            val icon = if (idx == targetCell) GameIconCatalog.all[targetIconIndex] else GameIconCatalog.all[distractorIconIndex]
                            val isCursor = idx == cursor
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(Color(0xFF1E272E), RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isCursor) 3.dp else 1.dp,
                                        color = if (isCursor) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            Text("方向键移动光标，Enter 选择", color = Color.White.copy(alpha = 0.7f))
            Spacer(Modifier.height(16.dp))
        }
    }
}



