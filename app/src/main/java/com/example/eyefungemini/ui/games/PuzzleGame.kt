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
 * 拼图游戏（滑块拼图 / 2048 / 数字记忆）
 */
@Composable
fun SlidingPuzzleGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    var moves by remember { mutableIntStateOf(0) }
    var pieces by remember { mutableStateOf(generateSolvable3x3()) } // 0 表示空位
    
    val focusRequester = remember { FocusRequester() }
    
    fun isSolved(): Boolean = pieces == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    fun tryMoveEmpty(dx: Int, dy: Int) {
        if (gameState != GameState.RUNNING) return
        val emptyIndex = pieces.indexOf(0)
        val ex = emptyIndex % 3
        val ey = emptyIndex / 3
        val nx = ex + dx
        val ny = ey + dy
        if (nx !in 0..2 || ny !in 0..2) return
        val fromIndex = ny * 3 + nx
        val newList = pieces.toMutableList()
        newList[emptyIndex] = newList[fromIndex]
        newList[fromIndex] = 0
        pieces = newList
        moves++
        if (isSolved()) {
            gameState = GameState.FINISHED
            onResult?.invoke("完成(步数$moves)")
        }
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
                onResult?.invoke("完成")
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
                when (event.key) {
                    Key.DirectionLeft -> { tryMoveEmpty(dx = 1, dy = 0); true }   // 空位向左 = 交换右侧块
                    Key.DirectionRight -> { tryMoveEmpty(dx = -1, dy = 0); true }
                    Key.DirectionUp -> { tryMoveEmpty(dx = 0, dy = 1); true }
                    Key.DirectionDown -> { tryMoveEmpty(dx = 0, dy = -1); true }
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
                Text("滑块拼图", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("用方向键移动方块，把数字排成 1~8", style = MaterialTheme.typography.titleLarge, color = Color.White)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 拼图网格 3x3
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pieces.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { piece ->
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .background(
                                        if (piece == 0) Color(0xFF263238) else Color(0xFF4FC3F7).copy(alpha = 0.85f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(2.dp, Color.White, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (piece != 0) {
                                    Text(
                                        piece.toString(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("步数: $moves", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

/**
 * 2048 挑战（高完成度经典小游戏，适合“趣味益智/视觉刺激”）
 */
@Composable
fun Game2048Screen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    var score by remember { mutableIntStateOf(0) }
    var board by remember { mutableStateOf(List(16) { 0 }) }

    val focusRequester = remember { FocusRequester() }

    fun spawnTile(current: List<Int>): List<Int> {
        val empties = current.withIndex().filter { it.value == 0 }.map { it.index }
        if (empties.isEmpty()) return current
        val idx = empties.random()
        val value = if (Random.nextFloat() < 0.9f) 2 else 4
        return current.toMutableList().also { it[idx] = value }
    }

    fun compressAndMerge(line: List<Int>): Pair<List<Int>, Int> {
        val nums = line.filter { it != 0 }.toMutableList()
        var gained = 0
        var i = 0
        while (i < nums.size - 1) {
            if (nums[i] == nums[i + 1]) {
                nums[i] = nums[i] * 2
                gained += nums[i]
                nums.removeAt(i + 1)
                i++
            } else {
                i++
            }
        }
        val out = nums + List(4 - nums.size) { 0 }
        return out to gained
    }

    fun move(dir: Direction): Boolean {
        if (gameState != GameState.RUNNING) return false
        val old = board
        var gainedTotal = 0
        val newBoard = MutableList(16) { 0 }

        fun getRow(r: Int) = (0..3).map { c -> old[r * 4 + c] }
        fun setRow(r: Int, values: List<Int>) { values.forEachIndexed { c, v -> newBoard[r * 4 + c] = v } }
        fun getCol(c: Int) = (0..3).map { r -> old[r * 4 + c] }
        fun setCol(c: Int, values: List<Int>) { values.forEachIndexed { r, v -> newBoard[r * 4 + c] = v } }

        when (dir) {
            Direction.LEFT -> {
                for (r in 0..3) {
                    val (out, gained) = compressAndMerge(getRow(r))
                    gainedTotal += gained
                    setRow(r, out)
                }
            }
            Direction.RIGHT -> {
                for (r in 0..3) {
                    val reversed = getRow(r).reversed()
                    val (out, gained) = compressAndMerge(reversed)
                    gainedTotal += gained
                    setRow(r, out.reversed())
                }
            }
            Direction.UP -> {
                for (c in 0..3) {
                    val (out, gained) = compressAndMerge(getCol(c))
                    gainedTotal += gained
                    setCol(c, out)
                }
            }
            Direction.DOWN -> {
                for (c in 0..3) {
                    val reversed = getCol(c).reversed()
                    val (out, gained) = compressAndMerge(reversed)
                    gainedTotal += gained
                    setCol(c, out.reversed())
                }
            }
        }

        if (newBoard == old) return false
        score += gainedTotal
        board = spawnTile(newBoard)
        return true
    }

    fun canMoveAny(b: List<Int>): Boolean {
        if (b.any { it == 0 }) return true
        // 相邻可合并
        for (r in 0..3) for (c in 0..3) {
            val v = b[r * 4 + c]
            if (c < 3 && v == b[r * 4 + (c + 1)]) return true
            if (r < 3 && v == b[(r + 1) * 4 + c]) return true
        }
        return false
    }

    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
        board = spawnTile(spawnTile(List(16) { 0 }))
    }

    LaunchedEffect(gameState) {
        if (gameState == GameState.RUNNING) {
            while (timeRemaining > 0 && gameState == GameState.RUNNING) {
                delay(1000)
                timeRemaining--
                if (!canMoveAny(board)) {
                    gameState = GameState.FINISHED
                    onResult?.invoke("得分$score")
                }
            }
            if (timeRemaining == 0) {
                gameState = GameState.FINISHED
                onResult?.invoke("得分$score")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101418))
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (event.key) {
                    Key.DirectionLeft -> { move(Direction.LEFT); true }
                    Key.DirectionRight -> { move(Direction.RIGHT); true }
                    Key.DirectionUp -> { move(Direction.UP); true }
                    Key.DirectionDown -> { move(Direction.DOWN); true }
                    Key.Escape, Key.Back -> { onExit(); true }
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
                IconButton(onClick = onExit) { Icon(Icons.Default.ArrowBack, "返回", tint = Color(0xFF87CEEB)) }
                Text("2048", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }

            Text("得分: $score", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0..3) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0..3) {
                            val v = board[r * 4 + c]
                            val bg = when (v) {
                                0 -> Color(0xFF263238)
                                2 -> Color(0xFF546E7A)
                                4 -> Color(0xFF455A64)
                                8 -> Color(0xFF00838F)
                                16 -> Color(0xFF00695C)
                                32 -> Color(0xFF2E7D32)
                                64 -> Color(0xFF9E9D24)
                                128 -> Color(0xFFF9A825)
                                256 -> Color(0xFFEF6C00)
                                512 -> Color(0xFFD84315)
                                1024 -> Color(0xFF6A1B9A)
                                else -> Color(0xFF283593)
                            }
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .background(bg, RoundedCornerShape(12.dp))
                                    .border(2.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (v != 0) {
                                    // 用扩展图标当“素材库”，比纯数字更丰富
                                    val icon = GameIconCatalog.all[(kotlin.math.abs(v.hashCode()) % GameIconCatalog.all.size)]
                                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                    Text(
                                        v.toString(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Text("方向键移动，合并相同数字", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.75f))
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private enum class Direction { LEFT, RIGHT, UP, DOWN }

private fun generateSolvable3x3(): List<Int> {
    // 经典 8-puzzle：随机打乱直到可解且不是已完成状态
    fun inversionCount(arr: List<Int>): Int {
        val nums = arr.filter { it != 0 }
        var inv = 0
        for (i in nums.indices) for (j in i + 1 until nums.size) {
            if (nums[i] > nums[j]) inv++
        }
        return inv
    }
    while (true) {
        val candidate = (0..8).toList().shuffled()
        if (candidate == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)) continue
        // 3x3: inversion 为偶数可解
        if (inversionCount(candidate) % 2 == 0) return candidate
    }
}

/**
 * 数字记忆游戏
 */
@Composable
fun NumberMemoryGameScreen(
    config: VisionGameConfig,
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    var gameState by remember { mutableStateOf(GameState.INITIALIZED) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var timeRemaining by remember { mutableIntStateOf(config.duration) }
    
    var sequence by remember { mutableStateOf<List<Int>>(emptyList()) }
    var showSequence by remember { mutableStateOf(true) }
    var userInput by remember { mutableStateOf<List<Int>>(emptyList()) }
    
    val focusRequester = remember { FocusRequester() }
    
    fun generateNewSequence() {
        sequence = (1..5).map { Random.nextInt(1, 10) }
        showSequence = true
        userInput = emptyList()
    }
    
    fun checkAnswer() {
        if (userInput.size == sequence.size) {
            totalCount++
            if (userInput == sequence) {
                correctCount++
                score = (correctCount * 100 / totalCount)
            }
            generateNewSequence()
        }
    }
    
    LaunchedEffect(Unit) {
        println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
        focusRequester.requestFocus()
        gameState = GameState.RUNNING
        generateNewSequence()
    }
    
    LaunchedEffect(showSequence) {
        if (showSequence && sequence.isNotEmpty()) {
            delay(2000)
            showSequence = false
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
                if (gameState != GameState.RUNNING || showSequence) return@onKeyEvent false
                
                when (event.key) {
                    Key.DirectionLeft -> {
                        userInput = userInput + 1
                        checkAnswer()
                        true
                    }
                    Key.DirectionRight -> {
                        userInput = userInput + 2
                        checkAnswer()
                        true
                    }
                    Key.DirectionUp -> {
                        userInput = userInput + 3
                        checkAnswer()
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
                Text("数字记忆", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("倒计时: $timeRemaining", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            if (showSequence) {
                Text("记住这个序列", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                    sequence.joinToString(" "),
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.Yellow,
                    modifier = Modifier.padding(32.dp)
                )
            } else {
                Text("输入你看到的序列", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                    userInput.joinToString(" "),
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    modifier = Modifier.padding(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text("正确: $correctCount / 总数: $totalCount", style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.padding(16.dp))
        }
    }
}

