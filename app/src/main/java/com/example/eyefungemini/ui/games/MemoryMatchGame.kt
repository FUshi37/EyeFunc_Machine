package com.example.eyefungemini.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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

/**
 * 记忆匹配游戏
 */
@Composable
fun MemoryMatchGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow, Color.Magenta, Color.Cyan)
    var cards by remember { mutableStateOf(generateCards(colors)) }
    var selectedFirst by remember { mutableStateOf<Int?>(null) }
    var selectedSecond by remember { mutableStateOf<Int?>(null) }
    var matchedPairs by remember { mutableIntStateOf(0) }
    
    val focusRequester = remember { FocusRequester() }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
    }
    
    LaunchedEffect(selectedFirst, selectedSecond) {
        if (selectedFirst != null && selectedSecond != null) {
            val first = selectedFirst!!
            val second = selectedSecond!!
            if (cards[first].color == cards[second].color) {
                correctCount++
                matchedPairs++
                cards = cards.mapIndexed { index, card ->
                    if (index == first || index == second) card.copy(matched = true) else card
                }
            }
            totalCount++
            delay(1000)
            selectedFirst = null
            selectedSecond = null
        }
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
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (gameState != GameState.RUNNING) return@onKeyEvent false
                
                when (event.key) {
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
                Text("记忆匹配", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("找出相同的颜色对", style = MaterialTheme.typography.titleLarge, color = Color.White)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 卡片网格
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cards.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEachIndexed { index, card ->
                            val globalIndex = cards.indexOf(card)
                            val isSelected = selectedFirst == globalIndex || selectedSecond == globalIndex
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(
                                        if (card.matched) card.color.copy(alpha = 0.5f)
                                        else if (isSelected) card.color
                                        else Color.Gray,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(2.dp, if (isSelected) Color.White else Color.Transparent, RoundedCornerShape(8.dp))
                            ) {
                                // 卡片内容
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("匹配: $matchedPairs / 6", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

data class MemoryCard(val color: Color, val matched: Boolean = false)

fun generateCards(colors: List<Color>): List<MemoryCard> {
    val pairs = colors.take(6).flatMap { listOf(it, it) }
    return pairs.shuffled().map { MemoryCard(it) }
}

