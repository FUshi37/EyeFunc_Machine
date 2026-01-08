package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.util.Locale

// Define a data class to hold button state
data class VisionTestItem(
    val id: String,
    val name: String,
    val initialValue: String? = null, // e.g., "+0.25"
    val color: Color
)

// Common Component: Function Group Panel
@Composable
fun FunctionGroupPanel(
    title: String,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(IntrinsicSize.Min)
    ) {
        // Left Title
        Surface(
            modifier = Modifier
                .width(100.dp)
                .fillMaxHeight(),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
            shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = title.map { it.toString() }.reduce { acc, s -> "$acc\n$s" },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary),
                    lineHeight = 30.sp
                )
            }
        }

        // Right Content Grid
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            color = Color.Transparent,
            shape = RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ) {
            Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.CenterStart) {
                content()
            }
        }
    }
}

// Adjustable Button Component
@Composable
fun AdjustableFunctionTag(
    item: VisionTestItem,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onValueChange: (String) -> Unit,
    onLongPress: () -> Unit = {}
) {
    var showDialog by remember { mutableStateOf(false) }
    var currentValue by remember { mutableStateOf(item.initialValue ?: "") }

    // Parsing logic that handles "+" correctly
    fun updateValue(delta: Float) {
        val rawNumberString = currentValue.replace("+", "").replace("-", "")
        val currentSign = if (currentValue.startsWith("-")) -1f else 1f
        val numericValue = (rawNumberString.toFloatOrNull() ?: 0f) * currentSign
        val newValue = numericValue + delta
        
        val formattedValue = if (newValue > 0) {
            "+" + String.format(Locale.US, "%.2f", newValue)
        } else {
            String.format(Locale.US, "%.2f", newValue)
        }
        
        currentValue = formattedValue
        onValueChange(currentValue)
    }

    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Card(
                modifier = Modifier.width(300.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("调节 ${item.name}", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("当前值: $currentValue", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(onClick = { updateValue(-0.25f) }) { Text("-0.25") }
                        Button(onClick = { updateValue(0.25f) }) { Text("+0.25") }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { showDialog = false }) {
                        Text("确定")
                    }
                }
            }
        }
    }

    Button(
        onClick = {
            onSelect()
            if (item.initialValue != null && isSelected) {
                showDialog = true
            }
        },
        modifier = Modifier
            .height(50.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        onSelect()
                        onLongPress()
                    },
                    onTap = {
                        onSelect()
                        if (item.initialValue != null && isSelected) {
                            showDialog = true
                        }
                    }
                )
            },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else item.color,
            contentColor = if (isSelected) Color.White else Color.Black
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(item.name + (if (currentValue.isNotEmpty()) " $currentValue" else ""), style = MaterialTheme.typography.bodyLarge)
    }
}

// Common Component: Right Side Bar
@Composable
fun RightSideBar(
    isTest: Boolean = true, 
    onResultClick: () -> Unit = {},
    onVoiceClick: () -> Unit = {},
    onPrintClick: () -> Unit = {},
    onStartClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(180.dp)
            .padding(start = 16.dp)
    ) {
        // Scrollable upper part for functional buttons
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!isTest) {
                SideBarButton("视频种类", Color(0xFF4CAF50))
                SideBarButton("视频视频", Color(0xFF4CAF50))
            }

            SideBarButton(if (isTest) "检测结果" else "训练结果", Color(0xFF4CAF50), icon = Icons.Default.List, onClick = onResultClick)
            
            SideBarButton("0 / 1", Color(0xFF81C784), icon = Icons.Default.Info)
            
            SideBarButton("语音", Color(0xFF8BC34A), icon = Icons.Default.Notifications, onClick = onVoiceClick)

            if (isTest) {
                SideBarButton("打印", Color(0xFF66BB6A), icon = Icons.Default.Share, onClick = onPrintClick)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Pinned Start button at bottom
        SideBarButton(if (isTest) "开始" else "开始", Color(0xFF43A047), icon = Icons.Default.PlayArrow, onClick = onStartClick)
    }
}

@Composable
fun SideBarButton(
    text: String,
    color: Color,
    icon: ImageVector? = null,
    onClick: () -> Unit = {}
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(60.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}

// Generic Screen Content Wrapper for handling selection state
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisionScreenContent(
    title: String,
    groups: List<Pair<String, List<VisionTestItem>>>,
    isTest: Boolean
) {
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var activeSessionItem by remember { mutableStateOf<VisionTestItem?>(null) }
    
    // NRA Settings
    var showNRASettings by remember { mutableStateOf(false) }
    var nraConfig by remember { mutableStateOf(NraConfig()) }

    if (showNRASettings) {
        Dialog(onDismissRequest = { showNRASettings = false }) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NRA 参数设置", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("递增区间 (Step Size)")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = nraConfig.stepSize == 0.25f, onClick = { nraConfig = nraConfig.copy(stepSize = 0.25f) })
                        Text("0.25 D")
                        Spacer(modifier = Modifier.width(16.dp))
                        RadioButton(selected = nraConfig.stepSize == 0.50f, onClick = { nraConfig = nraConfig.copy(stepSize = 0.50f) })
                        Text("0.50 D")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { showNRASettings = false }) { Text("确定") }
                }
            }
        }
    }

    if (activeSessionItem != null) {
        // Check if it's NRA
        if (activeSessionItem?.name == "NRA") {
            NraTestSession(
                config = nraConfig,
                onExit = { activeSessionItem = null }
            )
        } else {
            // Default Running Session Screen for others
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("正在进行: ${activeSessionItem!!.name}", style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(32.dp))
                CircularProgressIndicator(modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { activeSessionItem = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("停止 / 返回", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    } else {
        // Selection Screen
        Row(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Left Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF2196F3))
                Spacer(modifier = Modifier.height(16.dp))

                groups.forEach { (groupTitle, items) ->
                    FunctionGroupPanel(groupTitle) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            maxItemsInEachRow = if(groupTitle == "视功能") 4 else 3
                        ) {
                            items.forEach { item ->
                                AdjustableFunctionTag(
                                    item = item,
                                    isSelected = selectedItemId == item.id,
                                    onSelect = { selectedItemId = item.id },
                                    onValueChange = { /* Handle value update logic if needed globally */ },
                                    onLongPress = {
                                        if (item.name == "NRA") {
                                            showNRASettings = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Right Sidebar
            RightSideBar(
                isTest = isTest,
                onStartClick = {
                    if (selectedItemId != null) {
                        // Find the item
                        val item = groups.flatMap { it.second }.find { it.id == selectedItemId }
                        activeSessionItem = item
                    }
                }
            )
        }
    }
}

@Composable
fun VisionTestScreen(modifier: Modifier = Modifier) {
    val testGroups = listOf(
        "测调节" to listOf(
            VisionTestItem("t1", "NRA", "+0.25", Color(0xFF5C6BC0)),
            VisionTestItem("t2", "BCC", null, Color(0xFF5C6BC0)),
            VisionTestItem("t3", "PRA", "-0.25", Color(0xFF5C6BC0)),
            VisionTestItem("t4", "调节灵敏度", "+1.00/-1.00", Color(0xFF5C6BC0)),
            VisionTestItem("t5", "AMP", "-0.50", Color(0xFF5C6BC0))
        ),
        "测集合" to listOf(
            VisionTestItem("t6", "水平眼位", null, Color(0xFFEF9A9A)),
            VisionTestItem("t7", "AC/A", null, Color(0xFFFFCC80)),
            VisionTestItem("t8", "聚散灵敏度", "BI3/BO6", Color(0xFFFFCC80)),
            VisionTestItem("t9", "负融像", null, Color(0xFFFFAB91)),
            VisionTestItem("t10", "正融像", null, Color(0xFFFFAB91))
        ),
        "视功能" to listOf(
            VisionTestItem("t11", "同时视", null, Color(0xFF29B6F6)),
            VisionTestItem("t12", "Worth4点", null, Color(0xFF29B6F6)),
            VisionTestItem("t13", "立体视", null, Color(0xFF29B6F6))
        )
    )
    
    VisionScreenContent("视功能机器人 (检测)", testGroups, isTest = true)
}

@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    val gameGroups = listOf(
        "练调节" to listOf(
            VisionTestItem("g1", "正镜阅读", "+0.25", Color(0xFF7986CB)), 
            VisionTestItem("g2", "负镜阅读", "-0.50", Color(0xFF7986CB)),
            VisionTestItem("g3", "调节幅度", "-1.00", Color(0xFF7986CB)),
            VisionTestItem("g4", "调节超前", "+0.25", Color(0xFF7986CB)),
            VisionTestItem("g5", "调节滞后", "-0.25", Color(0xFF7986CB)),
            VisionTestItem("g6", "调节灵敏度", "+0.50/-0.50", Color(0xFF7986CB))
        ),
        "练集合" to listOf(
            VisionTestItem("g7", "正融像训练", null, Color(0xFFFFCC80)),
            VisionTestItem("g8", "负融像训练", null, Color(0xFFFFCC80)),
            VisionTestItem("g9", "聚散灵敏度", "BI3/BO3", Color(0xFFFFCC80))
        ),
        "视功能" to listOf(
            VisionTestItem("g10", "同时视", null, Color(0xFF4FC3F7)),
            VisionTestItem("g11", "融合视", null, Color(0xFF4FC3F7)),
            VisionTestItem("g12", "立体视", null, Color(0xFF4FC3F7)),
            VisionTestItem("g13", "脱抑制", null, Color(0xFF4FC3F7)),
            VisionTestItem("g14", "眼周肌", null, Color(0xFF4FC3F7)),
            VisionTestItem("g15", "视觉刺激", null, Color(0xFF4FC3F7)),
            VisionTestItem("g16", "精细描图", null, Color(0xFF4FC3F7)),
            VisionTestItem("g17", "趣味益智", null, Color(0xFF4FC3F7)),
            VisionTestItem("g18", "手眼协调", null, Color(0xFF4FC3F7)),
            VisionTestItem("g19", "间隔设置", null, Color(0xFFAED581)),
            VisionTestItem("g20", "屈光选择", "+0.25/-0.25", Color(0xFFAED581))
        )
    )

    VisionScreenContent("视功能机器人 (训练)", gameGroups, isTest = false)
}
