# 语音助手快速集成指南

## 📋 概述

本指南帮助你将语音助手快速集成到现有的训练界面中。

## 🎯 支持的语音命令

| 语音命令 | 等价操作 |
|---------|---------|
| "开始训练" | 点击"开始"按钮 |
| "停止训练" | 点击"停止"按钮 |
| "暂停一下" | 点击"暂停"按钮 |
| "继续训练" | 点击"继续"按钮 |
| "重来一组" | 点击"重新开始"按钮 |

---

## ⚙️ 步骤1: 添加权限

### 1.1 修改 AndroidManifest.xml

在 `app/src/main/AndroidManifest.xml` 中添加:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    
    <!-- ========== 添加这两行 ========== -->
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.INTERNET" />
    <!-- =============================== -->
    
    <application
        ...>
        ...
    </application>
</manifest>
```

### 1.2 在MainActivity中请求权限

修改 `MainActivity.kt`:

```kotlin
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    
    private val RECORD_AUDIO_PERMISSION_CODE = 100
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // ========== 添加权限请求 ==========
        requestAudioPermission()
        // ==================================
        
        setContent {
            // ... 原有代码
        }
    }
    
    // ========== 添加这个方法 ==========
    private fun requestAudioPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                RECORD_AUDIO_PERMISSION_CODE
            )
        }
    }
    // ==================================
}
```

---

## 🔌 步骤2: 集成到现有界面

### 方法A: 最简单的集成方式(推荐)

在任意 `@Composable` Screen 中添加语音控制:

```kotlin
import com.example.eyefungemini.ui.utils.VoiceAssistant
import com.example.eyefungemini.ui.utils.VoiceCommand

@Composable
fun NraTestScreen(
    // ... 原有参数
    onExit: () -> Unit
) {
    // ... 原有状态定义
    var stage by remember { mutableStateOf(NraStage.SELECTION) }
    
    // ========== 定义控制函数 ==========
    fun startTraining() {
        stage = NraStage.TESTING
        // 其他初始化逻辑
    }
    
    fun stopTraining() {
        stage = NraStage.RESULT
        // 其他清理逻辑
    }
    
    fun restartTraining() {
        stage = NraStage.SELECTION
        // 重置状态
    }
    // ==================================
    
    Box(modifier = Modifier.fillMaxSize()...) {
        // ... 原有界面内容
        
        // ========== 添加语音助手(仅此一行!) ==========
        Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 60.dp)) {
            VoiceAssistant(
                onCommand = { command ->
                    when (command) {
                        VoiceCommand.START_TRAINING -> startTraining()
                        VoiceCommand.STOP_TRAINING -> stopTraining()
                        VoiceCommand.RESTART_TRAINING -> restartTraining()
                        else -> {} // 忽略其他命令
                    }
                },
                enabled = true,
                showIndicator = true
            )
        }
        // ============================================
    }
}
```

### 方法B: 更细粒度的控制

如果你的界面有复杂的状态管理,可以这样集成:

```kotlin
@Composable
fun YourComplexScreen() {
    var stage by remember { mutableStateOf(Stage.IDLE) }
    var isPaused by remember { mutableStateOf(false) }
    var isTrainingActive by remember { mutableStateOf(false) }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // 原有内容
        YourContent()
        
        // 语音控制
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            VoiceAssistant(
                onCommand = { command ->
                    when (command) {
                        VoiceCommand.START_TRAINING -> {
                            if (stage == Stage.IDLE) {
                                stage = Stage.TRAINING
                                isTrainingActive = true
                            } else if (isPaused) {
                                // 继续训练
                                isPaused = false
                                isTrainingActive = true
                            }
                        }
                        
                        VoiceCommand.STOP_TRAINING -> {
                            isTrainingActive = false
                            stage = Stage.RESULT
                        }
                        
                        VoiceCommand.PAUSE_TRAINING -> {
                            if (stage == Stage.TRAINING && isTrainingActive) {
                                isPaused = true
                                isTrainingActive = false
                            }
                        }
                        
                        VoiceCommand.RESUME_TRAINING -> {
                            if (isPaused) {
                                isPaused = false
                                isTrainingActive = true
                            }
                        }
                        
                        VoiceCommand.RESTART_TRAINING -> {
                            // 重置所有状态
                            stage = Stage.IDLE
                            isPaused = false
                            isTrainingActive = false
                            // ... 其他重置逻辑
                        }
                    }
                },
                enabled = true,
                showIndicator = true
            )
        }
    }
}
```

---

## 📦 完整示例: 修改 NraTestScreen.kt

以下是如何在你的 `NraTestScreen.kt` 中添加语音控制的完整示例:

```kotlin
// ========== 1. 添加导入 ==========
import com.example.eyefungemini.ui.utils.VoiceAssistant
import com.example.eyefungemini.ui.utils.VoiceCommand
// ==================================

@Composable
fun NraTestScreen(
    stepSize: Float = 0.25f,
    onExit: () -> Unit,
    hardware: NraHardwareCallback? = null,
    onResult: ((Float) -> Unit)? = null,
    enableVoice: Boolean = true  // ========== 2. 添加参数 ==========
) {
    var stage by remember { mutableStateOf(NraStage.SELECTION) }
    var currentLens by remember { mutableFloatStateOf(0.00f) }
    // ... 其他状态
    
    // ========== 3. 定义控制函数 ==========
    fun restartTest() {
        stage = NraStage.SELECTION
        currentLens = 0.00f
        currentAnswerIndex = 0
        wrongCount = 0
        roundResults.clear()
        currentOptotypes = List(5) { randomDirection() }
    }
    
    fun stopTest() {
        stage = NraStage.RESULT
    }
    // ==================================
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                // ... 原有键盘事件处理
            }
    ) {
        // ... 原有界面内容
        when (stage) {
            NraStage.SELECTION -> SelectionView(rows)
            NraStage.TESTING -> TestingView(...)
            NraStage.RESULT -> ResultView(...)
        }
        
        // ========== 4. 添加语音助手 ==========
        if (enableVoice) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 60.dp)
            ) {
                VoiceAssistant(
                    onCommand = { command ->
                        when (command) {
                            VoiceCommand.START_TRAINING -> {
                                if (stage == NraStage.SELECTION) {
                                    // 可以设置默认视力等级并开始
                                    currentAcuity = "0.8"
                                    currentOptotypeSize = 1.0f
                                    stage = NraStage.TESTING
                                }
                            }
                            VoiceCommand.STOP_TRAINING -> {
                                stopTest()
                            }
                            VoiceCommand.RESTART_TRAINING -> {
                                restartTest()
                            }
                            else -> {} // 其他命令暂时忽略
                        }
                    },
                    enabled = true,
                    showIndicator = true
                )
            }
        }
        // ==================================
    }
}
```

---

## 🎨 自定义UI位置

### 默认位置(右上角):
```kotlin
Box(modifier = Modifier.align(Alignment.TopEnd)) {
    VoiceAssistant(...)
}
```

### 左上角:
```kotlin
Box(modifier = Modifier.align(Alignment.TopStart)) {
    VoiceAssistant(...)
}
```

### 右下角:
```kotlin
Box(modifier = Modifier.align(Alignment.BottomEnd)) {
    VoiceAssistant(...)
}
```

### 自定义位置:
```kotlin
Box(
    modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 80.dp, end = 20.dp)  // 调整具体位置
) {
    VoiceAssistant(...)
}
```

---

## 🔧 高级配置

### 隐藏UI指示器(仅保留功能)

```kotlin
import com.example.eyefungemini.ui.utils.rememberVoiceAssistant

@Composable
fun YourScreen() {
    // 不显示任何UI,仅在后台监听
    val voiceAssistant = rememberVoiceAssistant(
        onCommand = { command ->
            // 处理命令
        },
        enabled = true
    )
    
    // 你的界面
}
```

### 动态启用/禁用

```kotlin
@Composable
fun YourScreen() {
    var voiceEnabled by remember { mutableStateOf(true) }
    
    Column {
        // 添加开关
        Row {
            Text("语音控制")
            Switch(
                checked = voiceEnabled,
                onCheckedChange = { voiceEnabled = it }
            )
        }
        
        Box {
            YourContent()
            
            VoiceAssistant(
                onCommand = { /* ... */ },
                enabled = voiceEnabled  // 绑定到开关状态
            )
        }
    }
}
```

### 监听识别状态

```kotlin
@Composable
fun YourScreen() {
    val context = LocalContext.current
    val voiceAssistant = remember { VoiceAssistantManager(context) }
    var statusText by remember { mutableStateOf("待机中") }
    
    DisposableEffect(voiceAssistant) {
        voiceAssistant.setCommandHandler { command ->
            statusText = "执行: ${command.description}"
        }
        
        voiceAssistant.setListeningStateListener { listening ->
            statusText = if (listening) "监听中..." else "待机中"
        }
        
        voiceAssistant.setErrorListener { error ->
            statusText = "错误: $error"
        }
        
        voiceAssistant.startListening()
        
        onDispose {
            voiceAssistant.destroy()
        }
    }
    
    Column {
        Text("状态: $statusText")
        YourContent()
    }
}
```

---

## 🧪 测试语音控制

### 测试步骤:

1. 启动应用并进入训练界面
2. 观察右上角是否出现蓝色麦克风图标
3. 说出测试命令:"开始训练"
4. 观察:
   - 麦克风变红色(正在监听)
   - 出现绿色提示框显示命令
   - 训练开始执行

### 测试用例:

| 说的话 | 预期结果 |
|-------|---------|
| "开始训练" | 训练开始 |
| "停止" | 训练停止并显示结果 |
| "暂停一下" | 训练暂停 |
| "继续" | 训练继续 |
| "重来一组" | 重新开始 |
| "随便说点什么" | 无反应(未匹配) |

---

## ❌ 故障排查

### 问题1: 看不到麦克风图标

**检查清单:**
- [ ] 是否添加了 `VoiceAssistant` 组件?
- [ ] `enabled` 参数是否为 `true`?
- [ ] `showIndicator` 参数是否为 `true`?
- [ ] 是否被其他UI元素遮挡?

### 问题2: 说话没有反应

**检查清单:**
- [ ] 是否授予了录音权限?
- [ ] 设备是否支持语音识别?
- [ ] 是否有网络连接?(部分设备需要)
- [ ] Logcat中是否有错误日志?

**查看日志:**
```bash
adb logcat | grep VoiceAssistant
```

### 问题3: 命令识别不准

**解决方案:**
1. 说话清晰,语速适中
2. 减少环境噪音
3. 在 `VoiceCommand.kt` 中添加更多关键词变体

---

## 📝 注意事项

1. **第一次使用**: 系统会弹出权限请求,必须允许
2. **网络连接**: 部分设备需要网络才能使用语音识别
3. **后台运行**: 语音助手会持续监听,消耗一定资源
4. **方言支持**: 目前主要支持普通话

---

## 🗑️ 快速卸载

如果不需要语音功能,删除以下内容:

### 1. 删除文件:
```
ui/utils/VoiceCommand.kt
ui/utils/VoiceAssistantManager.kt
ui/utils/VoiceAssistantComposable.kt
```

### 2. 删除代码引用:
在你的Screen中删除:
```kotlin
import com.example.eyefungemini.ui.utils.VoiceAssistant
import com.example.eyefungemini.ui.utils.VoiceCommand

// 删除 VoiceAssistant { ... } 组件
```

### 3. 删除权限:
从 AndroidManifest.xml 删除:
```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
```

---

## 📚 更多信息

详细文档请参考: `ui/utils/VoiceAssistantGuide.md`

完整示例请参考: `ui/screens/PositiveLensReadingTestScreenWithVoice.kt`

---

**祝你使用愉快! 🎉**

