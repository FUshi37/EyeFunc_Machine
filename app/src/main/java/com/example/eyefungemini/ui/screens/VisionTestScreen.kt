package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.Box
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
    onLongPress: () -> Unit = {},
    testResult: String? = null, // Result from test, overrides initialValue
    shouldShowDialogOnClick: Boolean = true // Whether to show dialog on click when selected
) {
    var showDialog by remember { mutableStateOf(false) }
    // Use test result if available, otherwise use initial value
    var currentValue by remember { mutableStateOf(testResult ?: item.initialValue ?: "") }
    
    // Update when testResult changes
    LaunchedEffect(testResult) {
        if (testResult != null) {
            currentValue = testResult
        }
    }
    
    // Update when item.initialValue changes (e.g., when BI/BO values are updated)
    LaunchedEffect(item.initialValue) {
        if (testResult == null) {
            currentValue = item.initialValue ?: ""
        }
    }

    // Parsing logic that handles "+" correctly
    fun updateValue(delta: Float) {
        val rawNumberString = currentValue.replace("+", "").replace("-", "")
        val currentSign = if (currentValue.startsWith("-")) -1f else 1f
        val numericValue = (rawNumberString.toFloatOrNull() ?: 0f) * currentSign
        var newValue = numericValue + delta
        
        // Limit positive lens reading: min 0.25, max 2.50
        if (item.name == "正镜阅读") {
            if (newValue < 0.25f) {
                newValue = 0.25f
            } else if (newValue > 2.50f) {
                newValue = 2.50f
            }
        }
        // Limit negative lens reading: min -8.00, max -0.50
        if (item.name == "负镜阅读") {
            if (newValue < -8.00f) {
                newValue = -8.00f
            } else if (newValue > -0.50f) {
                newValue = -0.50f
            }
        }
        // Limit accommodation lead: min 0.25, max 2.50 (same as positive lens reading)
        if (item.name == "调节超前") {
            if (newValue < 0.25f) {
                newValue = 0.25f
            } else if (newValue > 2.50f) {
                newValue = 2.50f
            }
        }
        // Limit accommodation lag: min -8.00, max -0.50 (same as negative lens reading)
        if (item.name == "调节滞后") {
            if (newValue < -8.00f) {
                newValue = -8.00f
            } else if (newValue > -0.50f) {
                newValue = -0.50f
            }
        }
        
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
                        val stepSize = when (item.name) {
                            "负镜阅读", "调节滞后" -> 0.50f
                            else -> 0.25f
                        }
                        val stepText = when (item.name) {
                            "负镜阅读", "调节滞后" -> "0.50"
                            else -> "0.25"
                        }
                        Button(onClick = { updateValue(-stepSize) }) { Text("-$stepText") }
                        Button(onClick = { updateValue(stepSize) }) { Text("+$stepText") }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { showDialog = false }) {
                        Text("确定")
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .pointerInput(item.id) {
                detectTapGestures(
                    onLongPress = {
                        // Long press: call onLongPress callback (for settings)
                        // This works for both selected and unselected buttons
                        // For 聚散灵敏度, this opens settings dialog
                        onLongPress()
                    }
                )
            }
    ) {
        Button(
            onClick = {
                        onSelect()
                if (shouldShowDialogOnClick && item.initialValue != null && isSelected) {
                            showDialog = true
                        }
            },
            modifier = Modifier.height(50.dp),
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
    var selectedGameCategory by remember { mutableStateOf<String?>(null) }
    var selectedGame by remember { mutableStateOf<com.example.eyefungemini.ui.games.GameInfo?>(null) }
    
    // Store test results to update button values
    var testResults by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    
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

    // PRA Settings
    var showPRASettings by remember { mutableStateOf(false) }
    var praConfig by remember { mutableStateOf(PraConfig()) }

    if (showPRASettings) {
        Dialog(onDismissRequest = { showPRASettings = false }) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PRA 参数设置", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("递增区间 (Step Size)")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = praConfig.stepSize == 0.25f, onClick = { praConfig = praConfig.copy(stepSize = 0.25f) })
                        Text("0.25 D")
                        Spacer(modifier = Modifier.width(16.dp))
                        RadioButton(selected = praConfig.stepSize == 0.50f, onClick = { praConfig = praConfig.copy(stepSize = 0.50f) })
                        Text("0.50 D")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { showPRASettings = false }) { Text("确定") }
                }
            }
        }
    }

    // Positive Lens Reading Settings
    var showPositiveLensReadingSettings by remember { mutableStateOf(false) }
    var positiveLensReadingPower by remember { mutableFloatStateOf(0.25f) } // Default +0.25

    // Accommodation Lead Settings (same as positive lens reading)
    var showAccommodationLeadSettings by remember { mutableStateOf(false) }
    var accommodationLeadPower by remember { mutableFloatStateOf(0.25f) } // Default +0.25

    // Convergence Sensitivity Settings
    var showConvergenceSensitivitySettings by remember { mutableStateOf(false) }
    var convergenceSensitivityConfig by remember { mutableStateOf(ConvergenceSensitivityConfig()) }

    if (showConvergenceSensitivitySettings) {
        Dialog(onDismissRequest = { showConvergenceSensitivitySettings = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.8f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        // Header with title and back button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "聚散灵敏度",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF2196F3)
                            )
                            IconButton(
                                onClick = { showConvergenceSensitivitySettings = false }
                            ) {
                                Icon(
                                    Icons.Default.ArrowBack,
                                    contentDescription = "返回",
                                    tint = Color(0xFF87CEEB)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // BI Options Grid
                        val biOptions = listOf(3f, 4f, 6f, 8f, 12f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            biOptions.forEach { value ->
                                val isSelected = convergenceSensitivityConfig.biValue == value
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                        .background(
                                            if (isSelected) Color(0xFFC8E6C9) else Color.Transparent,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) Color(0xFF4CAF50) else Color.Gray.copy(alpha = 0.5f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .pointerInput(value) {
                                            detectTapGestures {
                                                convergenceSensitivityConfig = convergenceSensitivityConfig.copy(biValue = value)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "BI${value.toInt()}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) Color(0xFF2E7D32) else Color.Gray
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // BO Options Grid - First Row
                        val boOptionsRow1 = listOf(3f, 4f, 5f, 6f, 7f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            boOptionsRow1.forEach { value ->
                                val isSelected = convergenceSensitivityConfig.boValue == value
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                        .background(
                                            if (isSelected) Color(0xFFC8E6C9) else Color.Transparent,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) Color(0xFF4CAF50) else Color.Gray.copy(alpha = 0.5f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .pointerInput(value) {
                                            detectTapGestures {
                                                convergenceSensitivityConfig = convergenceSensitivityConfig.copy(boValue = value)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "BO${value.toInt()}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) Color(0xFF2E7D32) else Color.Gray
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // BO Options Grid - Second Row
                        val boOptionsRow2 = listOf(8f, 10f, 12f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            boOptionsRow2.forEach { value ->
                                val isSelected = convergenceSensitivityConfig.boValue == value
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                        .background(
                                            if (isSelected) Color(0xFFC8E6C9) else Color.Transparent,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) Color(0xFF4CAF50) else Color.Gray.copy(alpha = 0.5f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .pointerInput(value) {
                                            detectTapGestures {
                                                convergenceSensitivityConfig = convergenceSensitivityConfig.copy(boValue = value)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "BO${value.toInt()}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) Color(0xFF2E7D32) else Color.Gray
                                    )
                                }
                            }
                            // Add empty spaces to align with first row
                            Spacer(modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    
                    // Confirm button at bottom right
                    Button(
                        onClick = { showConvergenceSensitivitySettings = false },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) {
                        Text("确定", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }

    if (showPositiveLensReadingSettings) {
        Dialog(onDismissRequest = { showPositiveLensReadingSettings = false }) {
            Card(
                modifier = Modifier.width(400.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "设置镜片度数",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Lens power options: +0.25 to +2.50, step 0.25 (10 options)
                    val lensOptions = remember {
                        (1..10).map { it * 0.25f } // 0.25, 0.50, ..., 2.50
                    }
                    
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        lensOptions.forEach { power ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (positiveLensReadingPower == power) 
                                            MaterialTheme.colorScheme.primaryContainer 
                                        else 
                                            Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = positiveLensReadingPower == power,
                                    onClick = { positiveLensReadingPower = power }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "+${String.format("%.2f", power)}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(onClick = { showPositiveLensReadingSettings = false }) {
                            Text("取消")
                        }
                        Button(
                            onClick = { showPositiveLensReadingSettings = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
                        ) {
                            Text("确定")
                        }
                    }
                }
            }
        }
    }

    // Negative Lens Reading Settings
    var showNegativeLensReadingSettings by remember { mutableStateOf(false) }
    var negativeLensReadingPower by remember { mutableFloatStateOf(-0.50f) } // Default -0.50

    if (showNegativeLensReadingSettings) {
        Dialog(onDismissRequest = { showNegativeLensReadingSettings = false }) {
            Card(
                modifier = Modifier.width(400.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "设置镜片度数",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Lens power options: -0.50 to -8.00, step 0.50 (16 options: -0.50, -1.00, ..., -8.00)
                    val lensOptions = remember {
                        (1..16).map { -it * 0.50f } // -0.50, -1.00, ..., -8.00
                    }
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        lensOptions.forEach { power ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (negativeLensReadingPower == power) 
                                            MaterialTheme.colorScheme.primaryContainer 
                                        else 
                                            Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = negativeLensReadingPower == power,
                                    onClick = { negativeLensReadingPower = power }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    String.format("%.2f", power),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(onClick = { showNegativeLensReadingSettings = false }) {
                            Text("取消")
                        }
                        Button(
                            onClick = { showNegativeLensReadingSettings = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
                        ) {
                            Text("确定")
                        }
                    }
                }
            }
        }
    }

    // Accommodation Lead Settings (same as positive lens reading)
    if (showAccommodationLeadSettings) {
        Dialog(onDismissRequest = { showAccommodationLeadSettings = false }) {
            Card(
                modifier = Modifier.width(400.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "设置镜片度数",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Lens power options: +0.25 to +2.50, step 0.25 (10 options)
                    val lensOptions = remember {
                        (1..10).map { it * 0.25f } // 0.25, 0.50, ..., 2.50
                    }
                    
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        lensOptions.forEach { power ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (accommodationLeadPower == power) 
                                            MaterialTheme.colorScheme.primaryContainer 
                                        else 
                                            Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = accommodationLeadPower == power,
                                    onClick = { accommodationLeadPower = power }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "+${String.format("%.2f", power)}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(onClick = { showAccommodationLeadSettings = false }) {
                            Text("取消")
                        }
                        Button(
                            onClick = { showAccommodationLeadSettings = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF43A047))
                        ) {
                            Text("确定")
                        }
                    }
                }
            }
        }
    }

    // 显示游戏选择界面
    if (selectedGameCategory != null && selectedGame == null) {
        com.example.eyefungemini.ui.games.GameSelectionScreen(
            categoryName = selectedGameCategory!!,
            games = com.example.eyefungemini.ui.games.GameLibrary.getGamesForCategory(selectedGameCategory!!),
            onGameSelected = { game ->
                selectedGame = game
            },
            onExit = {
                selectedGameCategory = null
            }
        )
    }
    // 显示选中的游戏
    else if (selectedGame != null) {
        when (selectedGame!!.id) {
            // 同时视游戏
            "simultaneous_1", "fusion_1" -> {
                com.example.eyefungemini.ui.games.FusionVisionGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "simultaneous_2" -> {
                com.example.eyefungemini.ui.games.ColorRecognitionGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            // 融合视游戏
            "fusion_2" -> {
                com.example.eyefungemini.ui.games.FusionVisionGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "fusion_3" -> {
                com.example.eyefungemini.ui.games.IconFusionGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            // 立体视游戏
            "stereo_1" -> {
                com.example.eyefungemini.ui.games.RandomDotStereogramGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "stereo_2" -> {
                com.example.eyefungemini.ui.games.DepthPerceptionGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            // 脱抑制游戏
            "suppression_1" -> {
                com.example.eyefungemini.ui.games.RedGreenSuppressionGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "suppression_2" -> {
                com.example.eyefungemini.ui.games.FlashingSuppressionGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            // 眼周肌游戏
            "eyemuscle_1" -> {
                com.example.eyefungemini.ui.games.EyeTrackingGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "eyemuscle_2" -> {
                com.example.eyefungemini.ui.games.SaccadeTrainingGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            // 视觉刺激游戏
            "stimulation_1" -> {
                com.example.eyefungemini.ui.games.MemoryMatchGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "stimulation_2" -> {
                com.example.eyefungemini.ui.games.FindDifferenceGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "stimulation_3" -> {
                com.example.eyefungemini.ui.games.VisualSearchGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            // 精细描图游戏
            "tracing_1" -> {
                com.example.eyefungemini.ui.games.PathTracingGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "tracing_2" -> {
                com.example.eyefungemini.ui.games.ShapeTracingGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            // 趣味益智游戏
            "puzzle_1" -> {
                com.example.eyefungemini.ui.games.Game2048Screen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "puzzle_2" -> {
                com.example.eyefungemini.ui.games.NumberMemoryGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "puzzle_3" -> {
                com.example.eyefungemini.ui.games.SlidingPuzzleGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            // 手眼协调游戏
            "coordination_1" -> {
                com.example.eyefungemini.ui.games.CatchBallGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            "coordination_2" -> {
                com.example.eyefungemini.ui.games.TargetClickGameScreen(
                    config = selectedGame!!.config,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
            // 默认游戏界面（用于未实现的游戏）
            else -> {
                com.example.eyefungemini.ui.games.SimpleVisionGameScreen(
                    gameInfo = selectedGame!!,
                    onExit = {
                        selectedGame = null
                        selectedGameCategory = null
                    },
                    onResult = { result ->
                        testResults = testResults + (selectedGameCategory!! to result)
                    }
                )
            }
        }
    }
    // 显示其他训练项目
    else if (activeSessionItem != null) {
        // Check test type and route to appropriate screen
        when (activeSessionItem?.name) {
            "NRA" -> {
                NraTestScreen(
                    stepSize = nraConfig.stepSize,
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("NRA" to "+${String.format("%.2f", result)}")
                    }
                )
            }
            "PRA" -> {
                PraTestScreen(
                    stepSize = praConfig.stepSize,
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("PRA" to "${String.format("%.2f", result)}")
                    }
                )
            }
            "BCC" -> {
                BccTestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("BCC" to "${if (result >= 0) "+" else ""}${String.format("%.2f", result)}")
                    }
                )
            }
            "AMP" -> {
                AmpTestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("AMP" to "${String.format("%.2f", result)}")
                    }
                )
            }
            "调节灵敏度" -> {
                SensitivityTestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("调节灵敏度" to "$result 次")
                    }
                )
            }
            "水平眼位" -> {
                HorizontalEyePositionTestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("水平眼位" to result)
                    }
                )
            }
            "AC/A" -> {
                AcaTestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("AC/A" to result)
                    }
                )
            }
            "聚散灵敏度" -> {
                ConvergenceSensitivityTestScreen(
                    config = if (!isTest) convergenceSensitivityConfig else ConvergenceSensitivityConfig(),
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("聚散灵敏度" to "$result 次")
                    }
                )
            }
            "负融像" -> {
                NegativeFusionTestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("负融像" to result)
                    }
                )
            }
            "正融像" -> {
                PositiveFusionTestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("正融像" to result)
                    }
                )
            }
            "同时视" -> {
                SimultaneousVisionTestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("同时视" to result)
                    }
                )
            }
            "Worth4点" -> {
                Worth4TestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("Worth4点" to result)
                    }
                )
            }
            "立体视" -> {
                StereoscopicVisionTestScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("立体视" to result)
                    }
                )
            }
            "正镜阅读" -> {
                PositiveLensReadingTestScreen(
                    initialLensPower = positiveLensReadingPower,
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("正镜阅读" to result)
                    }
                )
            }
            "负镜阅读" -> {
                NegativeLensReadingTestScreen(
                    initialLensPower = negativeLensReadingPower,
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("负镜阅读" to result)
                    }
                )
            }
            "调节幅度" -> {
                AccommodationAmplitudeTrainingScreen(
                    initialLensPower = -1.00f, // Default -1.00
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("调节幅度" to result)
                    }
                )
            }
            "调节超前" -> {
                AccommodationLeadTrainingScreen(
                    initialLensPower = accommodationLeadPower,
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("调节超前" to result)
                    }
                )
            }
            "调节滞后" -> {
                AccommodationLagTrainingScreen(
                    initialLensPower = negativeLensReadingPower, // Use same settings as negative lens reading
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("调节滞后" to result)
                    }
                )
            }
            "调节灵敏度" -> {
                AccommodationSensitivityTrainingScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("调节灵敏度" to "$result 次")
                    }
                )
            }
            "正融像训练" -> {
                PositiveFusionTrainingScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("正融像训练" to result)
                    }
                )
            }
            "负融像训练" -> {
                NegativeFusionTrainingScreen(
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("负融像训练" to result)
                    }
                )
            }
            "融合视" -> {
                com.example.eyefungemini.ui.games.FusionVisionGameScreen(
                    config = com.example.eyefungemini.ui.games.VisionGamePresets.getConfigForGame(
                        com.example.eyefungemini.ui.games.VisionGameType.FUSION_VISION
                    ),
                    onExit = { activeSessionItem = null },
                    onResult = { result ->
                        testResults = testResults + ("融合视" to result)
                    }
                )
            }
            else -> {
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
                                // Get display value - for training mode, only show initial value or config value, not test results
                                // For test mode, show test results if available
                                val displayValue = when {
                                    // Training mode: only show initial value or config value, never test results
                                    !isTest -> {
                                        when {
                                            item.name == "聚散灵敏度" -> "BI${convergenceSensitivityConfig.biValue.toInt()}/BO${convergenceSensitivityConfig.boValue.toInt()}"
                                            else -> item.initialValue
                                        }
                                    }
                                    // Test mode: show test result if available, otherwise initial value
                                    testResults[item.name] != null -> testResults[item.name]
                                    else -> item.initialValue
                                }
                                
                                // Special handling for 聚散灵敏度: long press opens settings, click selects
                                val isConvergenceSensitivity = item.name == "聚散灵敏度" && !isTest
                                
                                AdjustableFunctionTag(
                                    item = item.copy(initialValue = displayValue),
                                    isSelected = selectedItemId == item.id,
                                    onSelect = { 
                                        // For 聚散灵敏度 in training mode, if already selected, open settings dialog
                                        if (isConvergenceSensitivity && selectedItemId == item.id) {
                                            showConvergenceSensitivitySettings = true
                                        } else {
                                            selectedItemId = item.id
                                        }
                                    },
                                    onValueChange = { /* Handle value update logic if needed globally */ },
                                    onLongPress = {
                                        if (item.name == "NRA") {
                                            showNRASettings = true
                                        } else if (item.name == "PRA") {
                                            showPRASettings = true
                                        } else if (item.name == "正镜阅读") {
                                            showPositiveLensReadingSettings = true
                                        } else if (item.name == "负镜阅读") {
                                            showNegativeLensReadingSettings = true
                                        } else if (item.name == "调节超前") {
                                            showAccommodationLeadSettings = true
                                        } else if (item.name == "调节滞后") {
                                            showNegativeLensReadingSettings = true // Use same settings as negative lens reading
                                        } else if (item.name == "聚散灵敏度" && !isTest) {
                                            // Long press also opens settings dialog for 聚散灵敏度 when selected
                                            if (selectedItemId == item.id) {
                                                showConvergenceSensitivitySettings = true
                                            }
                                        }
                                    },
                                    testResult = null, // We're using initialValue instead
                                    shouldShowDialogOnClick = !isConvergenceSensitivity // Don't show default dialog for 聚散灵敏度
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
                        // 如果是视功能框里的项目，打开游戏选择界面
                        if (item != null) {
                            if (!isTest && item.name in listOf("同时视", "融合视", "立体视", "脱抑制", "眼周肌", "视觉刺激", "精细描图", "趣味益智", "手眼协调")) {
                                selectedGameCategory = item.name
                            } else {
                        activeSessionItem = item
                            }
                        }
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
            VisionTestItem("t6", "水平眼位", null, Color(0xFFFFCC80)),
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
            VisionTestItem("g5", "调节滞后", "-0.50", Color(0xFF7986CB)),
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
