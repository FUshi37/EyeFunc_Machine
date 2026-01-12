# 语音助手代码片段 - 快速复制粘贴

## 📋 代码片段清单

- [添加权限到 AndroidManifest.xml](#1-androidmanifestxml)
- [MainActivity 权限请求](#2-mainactivity-权限请求)
- [最简单的集成(推荐)](#3-最简单的集成推荐)
- [完整功能集成](#4-完整功能集成含暂停继续)
- [无UI版本](#5-无ui版本后台监听)
- [自定义命令关键词](#6-自定义命令关键词)

---

## 1. AndroidManifest.xml

**位置**: `app/src/main/AndroidManifest.xml`

**添加内容**:
```xml
<!-- 在 <manifest> 标签内,<application> 标签之前添加 -->
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.INTERNET" />
```

**完整示例**:
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    
    <!-- ===== 添加这两行 ===== -->
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.INTERNET" />
    <!-- ===================== -->
    
    <application
        android:name=".App"
        android:allowBackup="true"
        ...>
        <activity
            android:name=".MainActivity"
            ...>
        </activity>
    </application>
</manifest>
```

---

## 2. MainActivity 权限请求

**位置**: `MainActivity.kt`

**复制整个方法到你的 MainActivity 类中**:

```kotlin
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    
    private val RECORD_AUDIO_PERMISSION_CODE = 100
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // ===== 添加这一行 =====
        requestAudioPermission()
        // =====================
        
        setContent {
            EyeFunGeminiTheme {
                // ... 原有代码
            }
        }
    }
    
    // ===== 复制这个完整方法 =====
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
    // ===========================
}
```

---

## 3. 最简单的集成(推荐)

**适用场景**: 快速添加语音控制到任意训练界面

**步骤1**: 在文件顶部添加导入
```kotlin
import com.example.eyefungemini.ui.utils.VoiceAssistant
import com.example.eyefungemini.ui.utils.VoiceCommand
```

**步骤2**: 在你的 Composable 中添加语音助手
```kotlin
@Composable
fun YourTrainingScreen(
    onExit: () -> Unit
) {
    // 你的状态变量
    var stage by remember { mutableStateOf(Stage.IDLE) }
    
    // ===== 定义控制函数 =====
    fun startTraining() {
        stage = Stage.TRAINING
        // 其他初始化逻辑
    }
    
    fun stopTraining() {
        stage = Stage.RESULT
        // 其他停止逻辑
    }
    
    fun restartTraining() {
        stage = Stage.IDLE
        // 重置逻辑
    }
    // =========================
    
    Box(modifier = Modifier.fillMaxSize()) {
        // 你的界面内容
        YourContent()
        
        // ===== 添加语音助手(仅此几行!) =====
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 60.dp)
        ) {
            VoiceAssistant(
                onCommand = { command ->
                    when (command) {
                        VoiceCommand.START_TRAINING -> startTraining()
                        VoiceCommand.STOP_TRAINING -> stopTraining()
                        VoiceCommand.RESTART_TRAINING -> restartTraining()
                        else -> {}
                    }
                },
                enabled = true,
                showIndicator = true
            )
        }
        // ======================================
    }
}
```

---

## 4. 完整功能集成(含暂停/继续)

**适用场景**: 需要暂停/继续功能的训练界面

```kotlin
import com.example.eyefungemini.ui.utils.VoiceAssistant
import com.example.eyefungemini.ui.utils.VoiceCommand

@Composable
fun CompleteTrainingScreen() {
    var stage by remember { mutableStateOf(Stage.IDLE) }
    var isPaused by remember { mutableStateOf(false) }
    var isTrainingActive by remember { mutableStateOf(false) }
    
    // 控制函数
    fun startTraining() {
        if (stage == Stage.IDLE) {
            stage = Stage.TRAINING
            isTrainingActive = true
            isPaused = false
        }
    }
    
    fun stopTraining() {
        isTrainingActive = false
        isPaused = false
        stage = Stage.RESULT
    }
    
    fun pauseTraining() {
        if (stage == Stage.TRAINING && isTrainingActive) {
            isPaused = true
            isTrainingActive = false
        }
    }
    
    fun resumeTraining() {
        if (stage == Stage.TRAINING && isPaused) {
            isPaused = false
            isTrainingActive = true
        }
    }
    
    fun restartTraining() {
        stage = Stage.IDLE
        isPaused = false
        isTrainingActive = false
        // 其他重置逻辑
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        YourContent()
        
        // 语音助手 - 完整功能
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            VoiceAssistant(
                onCommand = { command ->
                    when (command) {
                        VoiceCommand.START_TRAINING -> {
                            if (stage == Stage.IDLE) {
                                startTraining()
                            } else if (isPaused) {
                                resumeTraining()
                            }
                        }
                        VoiceCommand.STOP_TRAINING -> stopTraining()
                        VoiceCommand.PAUSE_TRAINING -> pauseTraining()
                        VoiceCommand.RESUME_TRAINING -> resumeTraining()
                        VoiceCommand.RESTART_TRAINING -> restartTraining()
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

## 5. 无UI版本(后台监听)

**适用场景**: 不需要显示麦克风图标,仅需要语音控制功能

```kotlin
import com.example.eyefungemini.ui.utils.rememberVoiceAssistant
import com.example.eyefungemini.ui.utils.VoiceCommand

@Composable
fun YourScreen() {
    // 无UI版本 - 不显示任何指示器
    val voiceAssistant = rememberVoiceAssistant(
        onCommand = { command ->
            when (command) {
                VoiceCommand.START_TRAINING -> startTraining()
                VoiceCommand.STOP_TRAINING -> stopTraining()
                VoiceCommand.PAUSE_TRAINING -> pauseTraining()
                VoiceCommand.RESUME_TRAINING -> resumeTraining()
                VoiceCommand.RESTART_TRAINING -> restartTraining()
            }
        },
        enabled = true
    )
    
    // 你的界面(不会显示麦克风图标)
    YourContent()
}
```

---

## 6. 自定义命令关键词

**位置**: `ui/utils/VoiceCommand.kt`

**添加新命令**:
```kotlin
enum class VoiceCommand(
    val keywords: List<String>,
    val description: String
) {
    START_TRAINING(
        keywords = listOf("开始训练", "开始", "启动训练", "开始测试"),
        description = "开始训练"
    ),
    STOP_TRAINING(
        keywords = listOf("停止训练", "停止", "结束训练", "结束"),
        description = "停止训练"
    ),
    
    // ===== 添加你的自定义命令 =====
    MY_CUSTOM_COMMAND(
        keywords = listOf("自定义命令1", "自定义命令2", "命令别名"),
        description = "我的自定义命令"
    ),
    NEXT_LEVEL(
        keywords = listOf("下一关", "下一个", "继续下一个"),
        description = "下一关"
    );
    // ================================
    
    companion object {
        // ... 保持不变
    }
}
```

**使用自定义命令**:
```kotlin
VoiceAssistant(
    onCommand = { command ->
        when (command) {
            VoiceCommand.MY_CUSTOM_COMMAND -> {
                // 执行自定义操作
            }
            VoiceCommand.NEXT_LEVEL -> {
                // 进入下一关
            }
            else -> {}
        }
    }
)
```

---

## 7. 带开关的语音控制

**适用场景**: 让用户可以手动开启/关闭语音控制

```kotlin
@Composable
fun ScreenWithVoiceToggle() {
    var voiceEnabled by remember { mutableStateOf(true) }
    
    Column(modifier = Modifier.fillMaxSize()) {
        // 开关控件
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("语音控制", style = MaterialTheme.typography.titleMedium)
            Switch(
                checked = voiceEnabled,
                onCheckedChange = { voiceEnabled = it }
            )
        }
        
        Box(modifier = Modifier.fillMaxSize()) {
            YourContent()
            
            // 语音助手绑定到开关状态
            if (voiceEnabled) {
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    VoiceAssistant(
                        onCommand = { command -> /* 处理命令 */ },
                        enabled = voiceEnabled
                    )
                }
            }
        }
    }
}
```

---

## 8. 修改NraTestScreen示例

**完整的修改示例** - 直接复制到你的 `NraTestScreen.kt`:

```kotlin
// ===== 步骤1: 添加导入 =====
import com.example.eyefungemini.ui.utils.VoiceAssistant
import com.example.eyefungemini.ui.utils.VoiceCommand
// ===========================

@Composable
fun NraTestScreen(
    stepSize: Float = 0.25f,
    onExit: () -> Unit,
    hardware: NraHardwareCallback? = null,
    onResult: ((Float) -> Unit)? = null,
    enableVoice: Boolean = true  // ===== 步骤2: 添加参数 =====
) {
    var stage by remember { mutableStateOf(NraStage.SELECTION) }
    var currentLens by remember { mutableFloatStateOf(0.00f) }
    var currentAcuity by remember { mutableStateOf("0.8") }
    var currentOptotypeSize by remember { mutableFloatStateOf(1.0f) }
    var currentOptotypes by remember { mutableStateOf(List(5) { randomDirection() }) }
    var currentAnswerIndex by remember { mutableIntStateOf(0) }
    var wrongCount by remember { mutableIntStateOf(0) }
    var roundResults by remember { mutableStateOf(mutableListOf<Boolean>()) }
    
    val focusRequester = remember { FocusRequester() }
    
    // ===== 步骤3: 添加控制函数 =====
    fun startTest() {
        if (stage == NraStage.SELECTION) {
            currentAcuity = "0.8"
            currentOptotypeSize = 1.0f
            stage = NraStage.TESTING
        }
    }
    
    fun stopTest() {
        if (stage == NraStage.TESTING) {
            currentLens = (currentLens - stepSize).coerceAtLeast(0f)
            stage = NraStage.RESULT
        }
    }
    
    fun restartTest() {
        stage = NraStage.SELECTION
        currentLens = 0.00f
        currentAnswerIndex = 0
        wrongCount = 0
        roundResults.clear()
        currentOptotypes = List(5) { randomDirection() }
    }
    // ====================================
    
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    
    LaunchedEffect(currentLens) {
        hardware?.onLensChange(currentLens)
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                // ... 原有键盘事件处理代码保持不变
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                
                when (stage) {
                    NraStage.SELECTION -> {
                        // ... 原有代码
                        false
                    }
                    NraStage.TESTING -> {
                        // ... 原有代码
                        false
                    }
                    NraStage.RESULT -> {
                        // ... 原有代码
                        false
                    }
                }
            }
    ) {
        // 关闭按钮
        IconButton(
            onClick = onExit,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            Text("X", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
        
        // 原有界面
        when (stage) {
            NraStage.SELECTION -> SelectionView(rows)
            NraStage.TESTING -> TestingView(
                lens = currentLens,
                optotypes = currentOptotypes,
                currentIndex = currentAnswerIndex,
                baseSize = currentOptotypeSize,
                results = roundResults
            )
            NraStage.RESULT -> ResultView(nraValue = currentLens, onExit = onExit, onResult = onResult)
        }
        
        // ===== 步骤4: 添加语音助手 =====
        if (enableVoice) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 60.dp, end = 16.dp)
            ) {
                VoiceAssistant(
                    onCommand = { command ->
                        when (command) {
                            VoiceCommand.START_TRAINING -> startTest()
                            VoiceCommand.STOP_TRAINING -> stopTest()
                            VoiceCommand.RESTART_TRAINING -> restartTest()
                            else -> {} // 忽略其他命令
                        }
                    },
                    enabled = true,
                    showIndicator = true
                )
            }
        }
        // ====================================
    }
}
```

---

## 📝 快速检查清单

集成完成后,确认以下内容:

- [ ] ✅ AndroidManifest.xml 添加了权限
- [ ] ✅ MainActivity 添加了权限请求代码
- [ ] ✅ Screen 文件添加了导入语句
- [ ] ✅ 添加了 `VoiceAssistant` 组件
- [ ] ✅ 实现了命令处理逻辑
- [ ] ✅ 编译通过,无错误

---

## 🧪 快速测试

运行应用后:

1. 进入训练界面
2. 查看右上角是否有**蓝色麦克风图标**
3. 对着设备说:"**开始训练**"
4. 观察:
   - 麦克风变红(监听中)
   - 出现绿色提示框"✓ 开始训练"
   - 训练界面响应命令

如果以上都正常,说明集成成功! 🎉

---

## 🔗 相关文档

- 详细使用指南: `ui/utils/VoiceAssistantGuide.md`
- 集成指南: `VOICE_ASSISTANT_INTEGRATION_GUIDE.md`
- 完整示例: `ui/screens/PositiveLensReadingTestScreenWithVoice.kt`

---

**需要帮助?** 查看故障排查部分或参考详细文档。

