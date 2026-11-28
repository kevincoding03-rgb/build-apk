package com.cyberkit.app.ui.screens.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cyberkit.app.ui.navigation.Screen
import com.cyberkit.app.ui.theme.*

data class ToolItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun ToolsScreen(navController: NavController) {
    val tools = listOf(
        ToolItem("网络中心", "Ping、端口扫描、DNS、公网IP", Icons.Default.Wifi, Screen.Network.route),
        ToolItem("编解码实验室", "Base64、Hash、JWT、URL 等", Icons.Default.Code, Screen.Codec.route),
        ToolItem("数据工坊", "JSON / YAML / XML 美化与对比", Icons.Default.DataObject, Screen.DataWorkshop.route),
        ToolItem("正则实验室", "实时匹配、捕获组、预设", Icons.Default.Pattern, Screen.RegexLab.route),
        ToolItem("API 测试台", "迷你 Postman，支持历史记录", Icons.Default.Api, Screen.ApiTester.route),
        ToolItem("设计工具", "取色器、色板生成、对比度", Icons.Default.Palette, Screen.DesignTools.route),
        ToolItem("代码与 Git", "代码片段、Conventional Commits", Icons.Default.Terminal, Screen.CodeGit.route),
        ToolItem("二维码工具", "开发者常用类型生成", Icons.Default.QrCode, Screen.QrTools.route),
        ToolItem("系统探针", "设备信息 + Root 深度数据", Icons.Default.Memory, Screen.SystemProbe.route)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp)
    ) {
        Text("全部工具", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(tools) { tool ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(tool.route) },
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(tool.icon, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tool.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextTertiary)
                    }
                }
            }
        }
    }
}
