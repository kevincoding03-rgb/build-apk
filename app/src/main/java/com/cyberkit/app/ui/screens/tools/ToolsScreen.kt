package com.cyberkit.app.ui.screens.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pattern
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.cyberkit.app.LocalAppSettings
import com.cyberkit.app.ui.navigation.Screen
import com.cyberkit.app.ui.theme.BackgroundDark
import com.cyberkit.app.ui.theme.LocalAccentColor
import com.cyberkit.app.ui.theme.SurfaceDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import com.cyberkit.app.ui.theme.TextTertiary

data class ToolItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val isMainTab: Boolean = false
)

private fun NavController.openTool(route: String, isMainTab: Boolean) {
    if (isMainTab) {
        navigate(route) {
            popUpTo(graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    } else {
        navigate(route)
    }
}

@Composable
fun ToolsScreen(navController: NavController) {
    val accent = LocalAccentColor.current
    val settings = LocalAppSettings.current
    val tools = listOf(
        ToolItem("网络中心", "DNS、HTTP 探测", Icons.Default.Wifi, Screen.Network.route),
        ToolItem("编解码实验室", "Base64、Hash、URL 等", Icons.Default.Code, Screen.Codec.route),
        ToolItem("数据工坊", "JSON 美化 / 压缩 / 校验", Icons.Default.DataObject, Screen.DataWorkshop.route),
        ToolItem("正则实验室", "实时匹配、捕获组", Icons.Default.Pattern, Screen.RegexLab.route),
        ToolItem("API 测试台", "迷你 Postman", Icons.Default.Api, Screen.ApiTester.route),
        ToolItem("设计工具", "取色器、色值转换", Icons.Default.Palette, Screen.DesignTools.route),
        ToolItem("代码与 Git", "代码片段、提交助手", Icons.Default.Terminal, Screen.CodeGit.route),
        ToolItem("二维码工具", "开发者常用类型生成", Icons.Default.QrCode, Screen.QrTools.route),
        ToolItem("系统探针", "设备信息 + Root 深度数据", Icons.Default.Memory, Screen.SystemProbe.route, isMainTab = true)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp)
    ) {
        Text("全部工具", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(tools) { tool ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.openTool(tool.route, tool.isMainTab) },
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(tool.icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tool.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            if (settings.showToolSubtitles) {
                                Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextTertiary)
                    }
                }
            }
        }
    }
}
