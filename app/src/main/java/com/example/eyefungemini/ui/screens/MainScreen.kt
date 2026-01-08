package com.example.eyefungemini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eyefungemini.ui.navigation.AppDestinations

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    
    // 使用 Row + NavigationRail 来适应横屏布局
    Row(modifier = Modifier.fillMaxSize()) {
        // 左侧导航栏
        NavigationRail(
            modifier = Modifier.width(80.dp)
        ) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            
            val items = listOf(
                NavigationItem.Home,
                NavigationItem.Test,
                NavigationItem.Game,
                NavigationItem.Control
            )
            
            Spacer(modifier = Modifier.weight(1f)) // 顶部留空

            items.forEach { item ->
                NavigationRailItem(
                    icon = { Icon(item.icon, contentDescription = item.label) },
                    label = { Text(item.label) },
                    selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                    onClick = {
                        if (item.route == currentDestination?.route) return@NavigationRailItem
                        
                        navController.navigate(item.route) {
                            // Pop up to the start destination of the graph to
                            // avoid building up a large stack of destinations
                            // on the back stack as users select items
                            popUpTo(navController.graph.findStartDestination().id) {
                                // Remove saveState/restoreState for simpler navigation
                            }
                            // Avoid multiple copies of the same destination when
                            // reselecting the same item
                            launchSingleTop = true
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            Spacer(modifier = Modifier.weight(1f)) // 底部留空
        }

        // 右侧内容区
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = AppDestinations.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(AppDestinations.Home.route) { HomeScreen(navController = navController) }
                composable(AppDestinations.VisionTest.route) { VisionTestScreen() }
                composable(AppDestinations.Game.route) { GameScreen() }
                composable(AppDestinations.Control.route) { ControlScreen() }
            }
        }
    }
}

sealed class NavigationItem(val route: String, val label: String, val icon: ImageVector) {
    object Home : NavigationItem(AppDestinations.Home.route, "主页", Icons.Filled.Home)
    object Test : NavigationItem(AppDestinations.VisionTest.route, "测试", Icons.Filled.Face)
    object Game : NavigationItem(AppDestinations.Game.route, "训练", Icons.Filled.PlayArrow)
    object Control : NavigationItem(AppDestinations.Control.route, "控制", Icons.Filled.Settings)
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navController: androidx.navigation.NavController
) {
    // 模仿图1的布局
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "视功能机器人", 
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(48.dp))

        // 状态显示区 (双眼、瞳距)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            InfoCard("选目", "双眼")
            Spacer(modifier = Modifier.width(32.dp))
            InfoCard("瞳距", "56mm")
        }

        Spacer(modifier = Modifier.height(64.dp))

        // 主要操作按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ActionButton("检测", MaterialTheme.colorScheme.primaryContainer) {
                 navController.navigate(AppDestinations.VisionTest.route) {
                    // Match the behavior of the Rail
                    popUpTo(navController.graph.findStartDestination().id) {
                        // Remove saveState/restoreState
                    }
                    launchSingleTop = true
                 }
            }
            ActionButton("训练", MaterialTheme.colorScheme.secondaryContainer) {
                 navController.navigate(AppDestinations.Game.route) {
                    popUpTo(navController.graph.findStartDestination().id)
                    launchSingleTop = true
                 }
            }
            ActionButton("重置", MaterialTheme.colorScheme.tertiaryContainer) {
                // TODO: Reset logic
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row {
               SmallButton("升 ↑")
               Spacer(modifier = Modifier.width(16.dp))
               SmallButton("降 ↓")
            }
            
            ActionButton("下一步", MaterialTheme.colorScheme.surfaceVariant) {
                // TODO: Next step
            }
        }
    }
}

@Composable
fun InfoCard(label: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.size(width = 200.dp, height = 80.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("$label  $value", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun ActionButton(text: String, color: androidx.compose.ui.graphics.Color, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(width = 180.dp, height = 80.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(text, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun SmallButton(text: String) {
    Button(
        onClick = {},
        modifier = Modifier.size(width = 100.dp, height = 60.dp)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}
