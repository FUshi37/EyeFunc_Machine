package com.example.eyefungemini.ui.games

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
 * 图标融合训练：用更丰富的图标素材替代“圆/方/三角”
 * - 红/绿两眼图标逐渐靠近（融合）
 * - 选择底部 3 个候选图标之一
 */
@Composable
fun IconFusionGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    var correct by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    var level by remember { mutableIntStateOf(1) }

    var target by remember { mutableIntStateOf(Random.nextInt(GameIconCatalog.all.size)) }
    var options by remember { mutableStateOf(generateIconOptions(target)) }

    val focusRequester = remember { FocusRequester() }

    val transition = rememberInfiniteTransition(label = "fusion_anim")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (3200 - (level - 1) * 350).coerceIn(1400, 3200), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    fun nextRound() {
        total++
        target = Random.nextInt(GameIconCatalog.all.size)
        options = generateIconOptions(target)
    }

    fun choose(index: Int) {
        if (gameState != GameState.RUNNING) return
        if (options.getOrNull(index) == target) {
            correct++
            if (correct % 6 == 0) level = (level + 1).coerceAtMost(6)
        }
        nextRound()
    }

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
                val native = event.nativeKeyEvent
                if (native.action != AndroidKeyEvent.ACTION_DOWN) return@onKeyEvent false
                when (native.keyCode) {
                    AndroidKeyEvent.KEYCODE_DPAD_LEFT -> { choose(0); true }
                    AndroidKeyEvent.KEYCODE_DPAD_RIGHT -> { choose(1); true }
                    AndroidKeyEvent.KEYCODE_DPAD_UP -> { choose(2); true }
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
                IconButton(onClick = onExit) { Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB)) }
                Text("图标融合", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("等级: $level", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("正确: $correct/$total", color = Color.White, style = MaterialTheme.typography.titleLarge)
            }

            Spacer(Modifier.weight(1f))

            // 融合显示：两眼图标从分离到靠近
            val baseOffset = (220f - (level - 1) * 25f).coerceAtLeast(90f)
            val offsetX = baseOffset * (1f - progress)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = GameIconCatalog.all[target],
                    contentDescription = null,
                    tint = Color.Green,
                    modifier = Modifier.size(140.dp).offset(x = (-offsetX).dp)
                )
                Icon(
                    imageVector = GameIconCatalog.all[target],
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier.size(140.dp).offset(x = (offsetX).dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // 选项：直接显示图标预览（素材更丰富）
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                options.forEachIndexed { idx, iconIndex ->
                    val keyHint = when (idx) { 0 -> "←"; 1 -> "→"; else -> "↑" }
                    FusionOptionCard(iconIndex = iconIndex, keyHint = keyHint)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FusionOptionCard(iconIndex: Int, keyHint: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E272E)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.size(width = 120.dp, height = 92.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(GameIconCatalog.all[iconIndex], contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(8.dp))
            Text(keyHint, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

private fun generateIconOptions(target: Int): List<Int> {
    val all = GameIconCatalog.all.indices.toList()
    val wrong = all.filter { it != target }.shuffled().take(2)
    return listOf(wrong[0], wrong[1], target).shuffled()
}



