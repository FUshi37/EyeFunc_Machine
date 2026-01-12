# 🎤 语音助手模块

> 为 EyeFunGemini 视功能训练应用添加语音控制功能

---

## 📌 快速导航

| 文档 | 用途 | 适合人群 |
|------|------|---------|
| **[VOICE_CODE_SNIPPETS.md](VOICE_CODE_SNIPPETS.md)** | 快速复制粘贴代码 | ⭐ 推荐新手 |
| **[VOICE_ASSISTANT_INTEGRATION_GUIDE.md](VOICE_ASSISTANT_INTEGRATION_GUIDE.md)** | 详细集成步骤 | 需要详细说明 |
| **[ui/utils/VoiceAssistantGuide.md](app/src/main/java/com/example/eyefungemini/ui/utils/VoiceAssistantGuide.md)** | API文档和高级配置 | 开发者 |

---

## ✨ 功能特点

### 支持的语音命令

| 🗣️ 你说 | ⚡ 系统执行 |
|---------|-----------|
| "开始训练" | 开始新训练 |
| "停止训练" | 停止并显示结果 |
| "暂停一下" | 暂停训练 |
| "继续训练" | 恢复训练 |
| "重来一组" | 重新开始 |

### 核心特性

✅ **开箱即用** - 添加一个组件即可启用语音控制  
✅ **无侵入式** - 不影响现有代码,易于删除  
✅ **连续监听** - 自动重启,无需手动激活  
✅ **视觉反馈** - 实时显示监听状态和识别结果  
✅ **中文优化** - 针对中文语音识别优化  
✅ **模糊匹配** - 支持多种表达方式  

---

## 🚀 5分钟快速开始

### 第1步: 添加权限

编辑 `app/src/main/AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.INTERNET" />
```

### 第2步: 请求权限

在 `MainActivity.kt` 的 `onCreate` 中添加:

```kotlin
import android.Manifest
import androidx.core.app.ActivityCompat

// 在 onCreate 中添加
ActivityCompat.requestPermissions(
    this,
    arrayOf(Manifest.permission.RECORD_AUDIO),
    100
)
```

### 第3步: 添加语音控制

在你的训练界面中:

```kotlin
import com.example.eyefungemini.ui.utils.VoiceAssistant
import com.example.eyefungemini.ui.utils.VoiceCommand

@Composable
fun YourTrainingScreen() {
    Box(modifier = Modifier.fillMaxSize()) {
        YourContent()
        
        // ✨ 添加这个即可!
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            VoiceAssistant(
                onCommand = { command ->
                    when (command) {
                        VoiceCommand.START_TRAINING -> startTraining()
                        VoiceCommand.STOP_TRAINING -> stopTraining()
                        VoiceCommand.RESTART_TRAINING -> restartTraining()
                        else -> {}
                    }
                }
            )
        }
    }
}
```

### 第4步: 测试

1. 运行应用
2. 进入训练界面
3. 看到蓝色麦克风图标
4. 说"开始训练"
5. ✅ 成功!

---

## 📁 文件结构

```
EyeFunGemini/
├── VOICE_ASSISTANT_README.md              👈 本文件(总览)
├── VOICE_CODE_SNIPPETS.md                 👈 代码片段(快速复制)
├── VOICE_ASSISTANT_INTEGRATION_GUIDE.md   👈 集成指南(分步教程)
│
└── app/src/main/java/com/example/eyefungemini/
    └── ui/
        ├── utils/
        │   ├── VoiceCommand.kt                    # 命令定义
        │   ├── VoiceAssistantManager.kt          # 识别引擎
        │   ├── VoiceAssistantComposable.kt      # UI组件
        │   └── VoiceAssistantGuide.md            # API文档
        │
        └── screens/
            └── PositiveLensReadingTestScreenWithVoice.kt  # 完整示例
```

### 核心文件说明

| 文件 | 大小 | 作用 | 可删除 |
|------|------|------|--------|
| `VoiceCommand.kt` | 80行 | 定义支持的语音命令 | ✅ |
| `VoiceAssistantManager.kt` | 250行 | 语音识别核心逻辑 | ✅ |
| `VoiceAssistantComposable.kt` | 150行 | Compose UI组件 | ✅ |
| `PositiveLensReadingTestScreenWithVoice.kt` | 260行 | 集成示例(可选) | ✅ |

**总代码量**: ~730行  
**新增依赖**: 0 (仅使用Android系统API)

---

## 🎯 使用场景

### 适合的场景 ✅

- ✅ 训练过程中双手被占用
- ✅ 用户离屏幕较远
- ✅ 提升用户体验和便捷性
- ✅ 适用于老年人或视力受限用户
- ✅ 多任务场景下的操作

### 不适合的场景 ❌

- ❌ 嘈杂环境(识别率低)
- ❌ 需要静音的场合
- ❌ 设备不支持语音识别
- ❌ 无网络连接(部分设备需要)

---

## 📊 技术架构

```
用户语音输入
    ↓
Android SpeechRecognizer (系统级API)
    ↓
VoiceAssistantManager (识别管理)
    ↓
VoiceCommand.fromText() (关键词匹配)
    ↓
onCommand回调 (业务逻辑)
    ↓
状态机更新
    ↓
UI响应
```

### 关键技术点

1. **连续监听机制**
   - 识别结束后自动重启
   - 300ms延迟防止频繁重启
   - 错误自动恢复

2. **智能匹配算法**
   - 精确匹配优先
   - 支持部分匹配
   - 不区分大小写

3. **生命周期管理**
   - 使用 `DisposableEffect` 自动清理
   - 页面离开时自动停止
   - 防止内存泄漏

---

## 🔧 配置选项

### 基础配置

```kotlin
VoiceAssistant(
    onCommand = { command -> /* 命令处理 */ },
    enabled = true,           // 是否启用
    showIndicator = true,     // 是否显示UI
    modifier = Modifier       // 位置修饰符
)
```

### 高级配置

修改 `VoiceCommand.kt` 添加自定义命令:

```kotlin
enum class VoiceCommand(...) {
    // 添加新命令
    NEXT_LEVEL(
        keywords = listOf("下一关", "下一个"),
        description = "下一关"
    )
}
```

修改 `VoiceAssistantManager.kt` 调整识别参数:

```kotlin
// 最小语音长度(毫秒)
putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 3000)

// 静音判断时长(毫秒)
putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1000)
```

---

## 📖 示例代码

### 示例1: 最简集成

```kotlin
Box {
    TrainingContent()
    VoiceAssistant(
        onCommand = { command ->
            when (command) {
                VoiceCommand.START_TRAINING -> startTraining()
                VoiceCommand.STOP_TRAINING -> stopTraining()
                else -> {}
            }
        }
    )
}
```

### 示例2: 完整功能

参见: `ui/screens/PositiveLensReadingTestScreenWithVoice.kt`

---

## 🧪 测试方法

### 功能测试

| 测试项 | 操作 | 预期结果 |
|-------|------|----------|
| 权限检查 | 首次运行 | 弹出权限请求 |
| UI显示 | 进入训练界面 | 显示蓝色麦克风 |
| 开始训练 | 说"开始训练" | 麦克风变红,训练开始 |
| 停止训练 | 说"停止" | 显示结果界面 |
| 错误命令 | 说"随便什么" | 无反应 |

### 日志调试

```bash
# 查看语音助手日志
adb logcat | grep VoiceAssistant

# 查看权限状态
adb shell dumpsys package com.example.eyefungemini | grep RECORD_AUDIO
```

---

## ⚠️ 注意事项

### 必须满足的条件

1. ✅ **权限已授予**: `RECORD_AUDIO` 权限
2. ✅ **设备支持**: 安装了语音识别服务
3. ✅ **网络连接**: 部分设备需要(如Google服务)

### 已知限制

- 🔴 **方言支持有限**: 主要支持普通话
- 🟡 **网络依赖**: 部分设备离线不可用
- 🟡 **性能消耗**: 连续监听会消耗电量
- 🟡 **环境要求**: 嘈杂环境识别率下降

### 隐私说明

⚠️ 语音数据可能会发送到设备制造商的服务器进行识别。  
📌 建议在隐私政策中说明此功能。

---

## 🗑️ 卸载指南

### 完全卸载(5分钟)

1. **删除文件**(4个):
   ```
   ui/utils/VoiceCommand.kt
   ui/utils/VoiceAssistantManager.kt
   ui/utils/VoiceAssistantComposable.kt
   ui/screens/PositiveLensReadingTestScreenWithVoice.kt
   ```

2. **删除代码引用**:
   - 搜索 `import com.example.eyefungemini.ui.utils.Voice`
   - 删除所有 `VoiceAssistant` 组件调用

3. **删除权限**(可选):
   ```xml
   <!-- 从 AndroidManifest.xml 删除 -->
   <uses-permission android:name="android.permission.RECORD_AUDIO" />
   ```

4. **清理文档**:
   ```
   VOICE_ASSISTANT_README.md
   VOICE_CODE_SNIPPETS.md
   VOICE_ASSISTANT_INTEGRATION_GUIDE.md
   ui/utils/VoiceAssistantGuide.md
   ```

---

## 🤝 维护和扩展

### 添加新命令

1. 在 `VoiceCommand.kt` 中添加枚举项
2. 在界面的 `onCommand` 中处理新命令
3. 更新文档

### 优化识别准确度

1. 收集用户常用表达方式
2. 在 `VoiceCommand.kt` 中添加关键词
3. 调整匹配算法

### 支持更多语言

修改 `VoiceAssistantManager.kt`:

```kotlin
putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.ENGLISH.toString())  // 英语
putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-TW")  // 繁体中文
```

---

## 📚 相关资源

### 官方文档

- [Android SpeechRecognizer](https://developer.android.com/reference/android/speech/SpeechRecognizer)
- [RecognizerIntent](https://developer.android.com/reference/android/speech/RecognizerIntent)

### 项目文档

- 📋 [快速代码片段](VOICE_CODE_SNIPPETS.md)
- 📖 [集成指南](VOICE_ASSISTANT_INTEGRATION_GUIDE.md)
- 🔧 [API文档](app/src/main/java/com/example/eyefungemini/ui/utils/VoiceAssistantGuide.md)
- 💡 [完整示例](app/src/main/java/com/example/eyefungemini/ui/screens/PositiveLensReadingTestScreenWithVoice.kt)

---

## 📞 支持

### 常见问题

**Q: 为什么没有反应?**  
A: 检查权限、设备支持、网络连接,查看日志

**Q: 识别率低怎么办?**  
A: 提高音量、减少噪音、添加更多关键词

**Q: 如何禁用语音控制?**  
A: 设置 `enabled = false` 或删除 `VoiceAssistant` 组件

**Q: 消耗电量大吗?**  
A: 连续监听会消耗一定电量,建议提供开关选项

### 获取帮助

1. 查看相关文档
2. 检查Logcat日志
3. 参考示例代码

---

## 📝 变更日志

### v1.0.0 (2026-01-08)

- ✨ 初始版本
- ✅ 支持5个基础命令
- ✅ 连续监听机制
- ✅ 视觉反馈UI
- ✅ 完整文档

---

## 📄 许可

本模块是 EyeFunGemini 项目的一部分,遵循项目整体许可协议。

---

## 🎉 开始使用

**推荐路径**:

1. 👉 先看 **[VOICE_CODE_SNIPPETS.md](VOICE_CODE_SNIPPETS.md)** - 5分钟快速集成
2. 遇到问题看 **[VOICE_ASSISTANT_INTEGRATION_GUIDE.md](VOICE_ASSISTANT_INTEGRATION_GUIDE.md)**
3. 需要定制看 **[VoiceAssistantGuide.md](app/src/main/java/com/example/eyefungemini/ui/utils/VoiceAssistantGuide.md)**

**祝你使用愉快! 🚀**

---

*最后更新: 2026-01-08*  
*版本: 1.0.0*

