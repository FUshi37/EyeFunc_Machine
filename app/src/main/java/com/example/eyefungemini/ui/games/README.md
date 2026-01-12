# 视觉训练游戏框架

这个框架提供了创建各种视觉训练游戏的基础设施，支持根据不同的训练项目设置不同的棱镜值。

## 文件结构

- `VisionGameConfig.kt` - 游戏配置数据类和预设
- `VisionGameBase.kt` - 游戏基础接口和状态定义
- `FusionVisionGame.kt` - 融合视训练游戏示例实现

## 使用方法

### 1. 创建新游戏

创建一个新的游戏屏幕，参考 `FusionVisionGame.kt` 的实现：

```kotlin
@Composable
fun YourGameScreen(
    config: VisionGameConfig = VisionGamePresets.getConfigForGame(VisionGameType.YOUR_GAME),
    onExit: () -> Unit,
    onResult: ((String) -> Unit)? = null
) {
    // 游戏实现
    // 使用 config.biPrism 和 config.boPrism 设置棱镜
    // 使用 config.duration 设置训练时长
    // 使用 config.difficulty 调整难度
}
```

### 2. 设置棱镜值

在游戏开始时，通过硬件接口设置棱镜：

```kotlin
LaunchedEffect(Unit) {
    println("Hardware: Set Prism to BI ${config.biPrism} BO ${config.boPrism}")
    // 实际应该调用硬件API，例如：
    // hardwareController.setPrism(config.biPrism, config.boPrism)
}
```

### 3. 添加游戏配置预设

在 `VisionGameConfig.kt` 的 `VisionGamePresets` 对象中添加新游戏的配置：

```kotlin
VisionGameType.YOUR_GAME -> VisionGameConfig(
    biPrism = 2f,      // Base In 棱镜值
    boPrism = 2f,      // Base Out 棱镜值
    duration = 120,     // 训练时长（秒）
    difficulty = 2     // 难度等级 1-5
)
```

### 4. 集成到主界面

在 `VisionTestScreen.kt` 的 `when (activeSessionItem?.name)` 块中添加新游戏：

```kotlin
"你的游戏名称" -> {
    YourGameScreen(
        config = VisionGamePresets.getConfigForGame(VisionGameType.YOUR_GAME),
        onExit = { activeSessionItem = null },
        onResult = { result ->
            testResults = testResults + ("你的游戏名称" to result)
        }
    )
}
```

## 游戏类型

当前支持的游戏类型：

- `FUSION_VISION` - 融合视训练
- `STEREO_VISION` - 立体视训练
- `SUPPRESSION_RELIEF` - 脱抑制训练
- `EYE_MUSCLE` - 眼周肌训练
- `VISUAL_STIMULATION` - 视觉刺激训练
- `FINE_TRACING` - 精细描图训练
- `PUZZLE_GAME` - 趣味益智训练
- `HAND_EYE_COORDINATION` - 手眼协调训练

## 游戏设计建议

1. **使用Canvas绘制**：对于需要精确控制的视觉元素，使用 `Canvas` 进行绘制
2. **支持摇杆输入**：使用 `onKeyEvent` 处理方向键输入
3. **倒计时显示**：显示剩余时间，让用户了解训练进度
4. **分数统计**：记录正确率和完成情况
5. **难度调整**：根据 `config.difficulty` 调整游戏难度

## 棱镜设置说明

- **BI (Base In)**：内收棱镜，用于训练双眼内聚能力
- **BO (Base Out)**：外展棱镜，用于训练双眼外展能力
- 不同训练项目需要不同的棱镜组合，具体值在配置中设置

## 示例：融合视游戏

`FusionVisionGame.kt` 是一个完整的示例，展示了如何：
- 显示左右两个不同颜色的图案（红绿分视）
- 训练双眼融合能力
- 通过选择融合后的图案来测试融合效果
- 统计正确率和分数

## 扩展建议

1. **添加更多游戏类型**：参考融合视游戏的实现，创建其他类型的训练游戏
2. **难度系统**：实现动态难度调整，根据用户表现自动调整
3. **进度保存**：保存用户的训练进度和成绩
4. **数据可视化**：显示训练历史和改进趋势







