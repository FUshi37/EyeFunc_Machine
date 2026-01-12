package com.example.eyefungemini.ui.games

/**
 * 视觉训练游戏配置
 * 用于配置不同训练项目的棱镜设置
 */
data class VisionGameConfig(
    val biPrism: Float = 0f,      // Base In 棱镜值
    val boPrism: Float = 0f,      // Base Out 棱镜值
    val lensPower: Float = 0f,   // 镜片度数（正镜或负镜）
    val duration: Int = 60,        // 训练时长（秒）
    val difficulty: Int = 1       // 难度等级 1-5
)

/**
 * 游戏类型枚举
 */
enum class VisionGameType {
    // 视功能训练
    FUSION_VISION,          // 融合视
    STEREO_VISION,          // 立体视
    SUPPRESSION_RELIEF,     // 脱抑制
    EYE_MUSCLE,             // 眼周肌
    VISUAL_STIMULATION,     // 视觉刺激
    FINE_TRACING,           // 精细描图
    PUZZLE_GAME,            // 趣味益智
    HAND_EYE_COORDINATION   // 手眼协调
}

/**
 * 游戏配置预设
 */
object VisionGamePresets {
    fun getConfigForGame(gameType: VisionGameType): VisionGameConfig {
        return when (gameType) {
            VisionGameType.FUSION_VISION -> VisionGameConfig(
                biPrism = 0f,
                boPrism = 0f,
                duration = 60,
                difficulty = 1
            )
            VisionGameType.STEREO_VISION -> VisionGameConfig(
                biPrism = 0f,
                boPrism = 0f,
                duration = 90,
                difficulty = 2
            )
            VisionGameType.SUPPRESSION_RELIEF -> VisionGameConfig(
                biPrism = 2f,
                boPrism = 2f,
                duration = 120,
                difficulty = 2
            )
            VisionGameType.EYE_MUSCLE -> VisionGameConfig(
                biPrism = 0f,
                boPrism = 0f,
                duration = 60,
                difficulty = 1
            )
            VisionGameType.VISUAL_STIMULATION -> VisionGameConfig(
                biPrism = 0f,
                boPrism = 0f,
                duration = 90,
                difficulty = 1
            )
            VisionGameType.FINE_TRACING -> VisionGameConfig(
                biPrism = 0f,
                boPrism = 0f,
                duration = 180,
                difficulty = 3
            )
            VisionGameType.PUZZLE_GAME -> VisionGameConfig(
                biPrism = 0f,
                boPrism = 0f,
                duration = 300,
                difficulty = 2
            )
            VisionGameType.HAND_EYE_COORDINATION -> VisionGameConfig(
                biPrism = 0f,
                boPrism = 0f,
                duration = 120,
                difficulty = 2
            )
        }
    }
}







