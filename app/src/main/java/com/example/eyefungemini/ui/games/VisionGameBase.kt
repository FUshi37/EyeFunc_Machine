package com.example.eyefungemini.ui.games

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState

/**
 * 视觉训练游戏基础接口
 */
interface VisionGameBase {
    /**
     * 游戏名称
     */
    val gameName: String
    
    /**
     * 游戏配置
     */
    val config: VisionGameConfig
    
    /**
     * 初始化游戏
     */
    fun initialize()
    
    /**
     * 开始游戏
     */
    fun start()
    
    /**
     * 暂停游戏
     */
    fun pause()
    
    /**
     * 停止游戏
     */
    fun stop()
    
    /**
     * 获取游戏分数
     */
    fun getScore(): Int
    
    /**
     * 获取游戏状态
     */
    fun getGameState(): GameState
    
    /**
     * 设置棱镜值
     */
    fun setPrism(bi: Float, bo: Float)
}

/**
 * 游戏状态
 */
enum class GameState {
    INITIALIZED,    // 已初始化
    RUNNING,        // 运行中
    PAUSED,         // 已暂停
    FINISHED,       // 已完成
    STOPPED         // 已停止
}

/**
 * 游戏结果
 */
data class GameResult(
    val score: Int,
    val accuracy: Float,      // 准确率 0-1
    val timeSpent: Int,       // 花费时间（秒）
    val level: Int            // 完成的关卡
)







