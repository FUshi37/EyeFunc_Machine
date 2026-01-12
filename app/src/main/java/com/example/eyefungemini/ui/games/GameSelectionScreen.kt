package com.example.eyefungemini.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 游戏选择界面
 * 显示某个视功能训练类别下的所有可用游戏
 */
@Composable
fun GameSelectionScreen(
    categoryName: String,
    games: List<GameInfo>,
    onGameSelected: (GameInfo) -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // 标题栏
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                    categoryName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(48.dp)) // 平衡布局
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 游戏列表
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                games.forEach { game ->
                    GameCard(
                        game = game,
                        onClick = { onGameSelected(game) }
                    )
                }
            }
        }
    }
}

/**
 * 游戏卡片
 */
@Composable
fun GameCard(
    game: GameInfo,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = game.color.copy(alpha = 0.8f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    game.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    game.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            Text(
                "开始",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}

/**
 * 游戏信息
 */
data class GameInfo(
    val id: String,
    val name: String,
    val description: String,
    val color: Color,
    val gameType: VisionGameType,
    val config: VisionGameConfig
)

/**
 * 获取指定类别的游戏列表
 */
object GameLibrary {
    fun getGamesForCategory(category: String): List<GameInfo> {
        return when (category) {
            "同时视" -> listOf(
                GameInfo(
                    id = "simultaneous_1",
                    name = "红绿点融合",
                    description = "训练双眼同时视能力",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.FUSION_VISION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.FUSION_VISION)
                ),
                GameInfo(
                    id = "simultaneous_2",
                    name = "颜色识别",
                    description = "识别不同颜色的图案",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.VISUAL_STIMULATION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.VISUAL_STIMULATION)
                )
            )
            "融合视" -> listOf(
                GameInfo(
                    id = "fusion_1",
                    name = "图案融合训练",
                    description = "训练双眼融合不同图案",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.FUSION_VISION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.FUSION_VISION)
                ),
                GameInfo(
                    id = "fusion_2",
                    name = "立体融合",
                    description = "通过立体视觉训练融合能力",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.STEREO_VISION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.STEREO_VISION)
                ),
                GameInfo(
                    id = "fusion_3",
                    name = "图标融合",
                    description = "用丰富图标素材进行红绿融合训练",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.FUSION_VISION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.FUSION_VISION)
                )
            )
            "立体视" -> listOf(
                GameInfo(
                    id = "stereo_1",
                    name = "随机点立体图",
                    description = "识别随机点立体图中的图案",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.STEREO_VISION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.STEREO_VISION)
                ),
                GameInfo(
                    id = "stereo_2",
                    name = "深度感知训练",
                    description = "训练深度感知能力",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.STEREO_VISION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.STEREO_VISION)
                )
            )
            "脱抑制" -> listOf(
                GameInfo(
                    id = "suppression_1",
                    name = "红绿分视训练",
                    description = "通过红绿分视训练脱抑制",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.SUPPRESSION_RELIEF,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.SUPPRESSION_RELIEF)
                ),
                GameInfo(
                    id = "suppression_2",
                    name = "闪烁训练",
                    description = "通过闪烁刺激训练脱抑制",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.SUPPRESSION_RELIEF,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.SUPPRESSION_RELIEF)
                )
            )
            "眼周肌" -> listOf(
                GameInfo(
                    id = "eyemuscle_1",
                    name = "眼球追踪",
                    description = "追踪移动的目标训练眼周肌",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.EYE_MUSCLE,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.EYE_MUSCLE)
                ),
                GameInfo(
                    id = "eyemuscle_2",
                    name = "扫视训练",
                    description = "快速扫视不同位置的目标",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.EYE_MUSCLE,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.EYE_MUSCLE)
                )
            )
            "视觉刺激" -> listOf(
                GameInfo(
                    id = "stimulation_1",
                    name = "记忆匹配",
                    description = "记忆并匹配相同的图案",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.VISUAL_STIMULATION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.VISUAL_STIMULATION)
                ),
                GameInfo(
                    id = "stimulation_2",
                    name = "找不同",
                    description = "找出两幅图中的不同之处",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.VISUAL_STIMULATION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.VISUAL_STIMULATION)
                ),
                GameInfo(
                    id = "stimulation_3",
                    name = "视觉搜索",
                    description = "在干扰中快速找出目标图标",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.VISUAL_STIMULATION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.VISUAL_STIMULATION)
                )
            )
            "精细描图" -> listOf(
                GameInfo(
                    id = "tracing_1",
                    name = "路径描图",
                    description = "沿着路径描图训练精细视觉",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.FINE_TRACING,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.FINE_TRACING)
                ),
                GameInfo(
                    id = "tracing_2",
                    name = "形状描图",
                    description = "描画各种形状",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.FINE_TRACING,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.FINE_TRACING)
                )
            )
            "趣味益智" -> listOf(
                GameInfo(
                    id = "puzzle_1",
                    name = "2048 挑战",
                    description = "方向键合并数字，训练注意与规划",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.PUZZLE_GAME,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.PUZZLE_GAME)
                ),
                GameInfo(
                    id = "puzzle_2",
                    name = "数字记忆",
                    description = "记忆数字序列",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.PUZZLE_GAME,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.PUZZLE_GAME)
                ),
                GameInfo(
                    id = "puzzle_3",
                    name = "滑块拼图",
                    description = "移动方块把数字排成 1~8",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.PUZZLE_GAME,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.PUZZLE_GAME)
                )
            )
            "手眼协调" -> listOf(
                GameInfo(
                    id = "coordination_1",
                    name = "接球游戏",
                    description = "控制移动接住下落的球",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.HAND_EYE_COORDINATION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.HAND_EYE_COORDINATION)
                ),
                GameInfo(
                    id = "coordination_2",
                    name = "目标点击",
                    description = "快速点击出现的目标",
                    color = Color(0xFF4FC3F7),
                    gameType = VisionGameType.HAND_EYE_COORDINATION,
                    config = VisionGamePresets.getConfigForGame(VisionGameType.HAND_EYE_COORDINATION)
                )
            )
            else -> emptyList()
        }
    }
}


