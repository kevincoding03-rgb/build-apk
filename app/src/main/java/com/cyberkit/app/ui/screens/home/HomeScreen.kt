package com.cyberkit.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cyberkit.app.ui.navigation.Screen
import com.cyberkit.app.ui.theme.*

data class QuickTool(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val description: String
)

@Composable
fun HomeScreen(navController: NavController) {
    val quickTools = listOf(
        QuickTool("网络中心", Icons.Default.Wifi, Screen.Network.route, "诊断与扫描"),
        QuickTool("编解码", Icons.Default.Code, Screen.Codec.route, "Base64 / Hash / JWT"),
        QuickTool("数据工坊", Icons.Default.DataObject, Screen.DataWorkshop.route, "JSON / YAML"),
        QuickTool("正则实验室", Icons.Default.Pattern, Screen.RegexLab.route, "实时匹配"),
        QuickTool("API 测试", Icons.Default.Api, Screen.ApiTester.route, "迷你 Postman"),
        QuickTool("系统探针", Icons.Default.Memory, Screen.SystemProbe.route, "Root 深度数据"),
        QuickTool("设计工具", Icons.Default.Palette, Screen.DesignTools.route, "取色与色板"),
        QuickTool("代码与 Git", Icons.Default.Terminal, Screen.CodeGit.route, "片段与提交")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp)
    ) {
        Text(
            text = "CyberKit",
            style = MaterialTheme.typography.headlineLarge,
            color = CyanPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "开发者工具箱",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("系统状态", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Root 状态：检测中…", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text("网络：准备就绪", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "快速入口",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(quickTools) { tool ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clickable { navController.navigate(tool.route) },
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(tool.icon, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(28.dp))
                        Column {
                            Text(tool.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(tool.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp)
    ) {
        Text("我的", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(16.dp))
        Text("设置、关于等功能将在后续版本完善。", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(24.dp))
        Text("CyberKit v0.1.0", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
    }
}
