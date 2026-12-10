package com.cyberkit.app.ui.screens.home

import android.content.pm.PackageManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pattern
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.cyberkit.app.LocalAppSettings
import com.cyberkit.app.settings.AccentOption
import com.cyberkit.app.ui.navigation.Screen
import com.cyberkit.app.ui.theme.BackgroundDark
import com.cyberkit.app.ui.theme.BorderSubtle
import com.cyberkit.app.ui.theme.LocalAccentColor
import com.cyberkit.app.ui.theme.SurfaceDark
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import com.cyberkit.app.ui.theme.TextTertiary
import kotlinx.coroutines.delay

data class QuickTool(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val description: String,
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
fun HomeScreen(navController: NavController) {
    val accent = LocalAccentColor.current
    val quickTools = listOf(
        QuickTool("网络中心", Icons.Default.Wifi, Screen.Network.route, "诊断与扫描"),
        QuickTool("编解码", Icons.Default.Code, Screen.Codec.route, "Base64 / Hash"),
        QuickTool("数据工坊", Icons.Default.DataObject, Screen.DataWorkshop.route, "JSON 工具"),
        QuickTool("正则实验室", Icons.Default.Pattern, Screen.RegexLab.route, "实时匹配"),
        QuickTool("API 测试", Icons.Default.Api, Screen.ApiTester.route, "迷你 Postman"),
        QuickTool("系统探针", Icons.Default.Memory, Screen.SystemProbe.route, "Root 深度数据", isMainTab = true),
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
            color = accent,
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
                Text("Root / 网络状态请在系统探针与网络中心查看", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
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
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            itemsIndexed(quickTools) { index, tool ->
                StaggeredToolCard(
                    index = index,
                    tool = tool,
                    accent = accent,
                    onClick = { navController.openTool(tool.route, tool.isMainTab) }
                )
            }
        }
    }
}

@Composable
private fun StaggeredToolCard(
    index: Int,
    tool: QuickTool,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 45L)
        progress.animateTo(
            1f,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        )
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .graphicsLayer {
                alpha = progress.value
                translationY = (1f - progress.value) * 24f
                scaleX = 0.96f + 0.04f * progress.value
                scaleY = 0.96f + 0.04f * progress.value
            }
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                tool.icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(tool.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(tool.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
fun ProfileScreen(navController: NavController) {
    val settings = LocalAppSettings.current
    val accent = LocalAccentColor.current
    val context = LocalContext.current
    var showAbout by remember { mutableStateOf(false) }

    val versionName = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.1.0"
        } catch (_: PackageManager.NameNotFoundException) {
            "0.1.0"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("我的", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("CK", color = accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("CyberKit", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("开发者工具箱  ·  v$versionName", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(context.packageName, style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        SectionTitle("个性化")

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("强调色", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text("影响导航栏、主题主色与首页高亮", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AccentOption.entries.forEach { option ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(option.color)
                                    .then(
                                        if (settings.accent == option) {
                                            Modifier.border(2.dp, TextPrimary, CircleShape)
                                        } else {
                                            Modifier.border(1.dp, BorderSubtle, CircleShape)
                                        }
                                    )
                                    .clickable { settings.updateAccent(option) }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                option.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (settings.accent == option) accent else TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("工具列表显示副标题", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text("关闭后工具页更紧凑", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = settings.showToolSubtitles,
                        onCheckedChange = { settings.updateShowToolSubtitles(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BackgroundDark,
                            checkedTrackColor = accent,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = SurfaceVariantDark
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { settings.resetDefaults() }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("恢复默认个性化", style = MaterialTheme.typography.bodyMedium, color = accent)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        SectionTitle("关于")

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column {
                ProfileMenuRow(
                    icon = Icons.Default.Info,
                    title = "关于应用",
                    subtitle = "介绍、设计理念与能力范围",
                    accent = accent,
                    onClick = { showAbout = true }
                )
                HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileMenuRow(
                    icon = Icons.Default.Memory,
                    title = "版本信息",
                    subtitle = "v$versionName  ·  package ${context.packageName}",
                    accent = accent,
                    onClick = { showAbout = true }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "有 Root 更好用，没有也能用大部分工具。\n适配 SukiSU Ultra / Magisk / KernelSU / APatch。",
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text("好的", color = accent)
                }
            },
            title = { Text("关于 CyberKit", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("面向开发者与折腾党的工具合集。", color = TextSecondary)
                    Text("已包含：编解码、JSON、正则、网络诊断、API 测试、取色、系统信息与 Root 启发式检测。", color = TextSecondary)
                    Text("设计：深色赛博风，强调色可在「个性化」中切换。", color = TextSecondary)
                    Text("版本 v$versionName", color = TextTertiary)
                }
            },
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = LocalAccentColor.current,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextTertiary)
    }
}
