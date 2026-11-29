package com.cyberkit.app.ui.screens.system

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cyberkit.app.ui.theme.BackgroundDark
import com.cyberkit.app.ui.theme.CyanPrimary
import com.cyberkit.app.ui.theme.ErrorRed
import com.cyberkit.app.ui.theme.SuccessGreen
import com.cyberkit.app.ui.theme.SurfaceDark
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import com.cyberkit.app.ui.theme.TextTertiary
import com.cyberkit.app.ui.theme.WarningOrange
import java.io.File

data class RootProbeResult(
    val likelyRooted: Boolean,
    val solutions: List<String>,
    val hints: List<String>
)

@Composable
fun SystemProbeScreen(navController: NavController) {
    val root = remember { probeRoot() }
    val arch = remember {
        Build.SUPPORTED_ABIS.joinToString(", ").ifBlank { Build.CPU_ABI }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("系统探针", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Text(
            text = "System Probe / Root Lab",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = CyanPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Root 状态", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (root.likelyRooted) "检测到可能的 Root 环境" else "未检测到常见 Root 特征",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (root.likelyRooted) SuccessGreen else TextSecondary
                )
                if (root.solutions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "疑似方案: ${root.solutions.joinToString(" / ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanPrimary
                    )
                }
                if (root.hints.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    root.hints.take(6).forEach {
                        Text("· $it", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                    }
                }
                Text(
                    text = "支持适配：SukiSU Ultra / Magisk / KernelSU / APatch（启发式检测，非授权请求）",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("基础信息（无需 Root）", style = MaterialTheme.typography.titleMedium, color = CyanPrimary, modifier = Modifier.padding(vertical = 8.dp))
        InfoCard("设备型号", "${Build.MANUFACTURER} ${Build.MODEL}")
        InfoCard("设备代号", Build.DEVICE)
        InfoCard("Android 版本", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        InfoCard("安全补丁", Build.VERSION.SECURITY_PATCH ?: "-")
        InfoCard("Build ID", Build.DISPLAY)
        InfoCard("指纹", Build.FINGERPRINT)
        InfoCard("CPU 架构", arch)
        InfoCard("硬件", Build.HARDWARE)
        InfoCard("主板", Build.BOARD)
        InfoCard("Bootloader", Build.BOOTLOADER)
        InfoCard("Tags", Build.TAGS ?: "-")

        Spacer(modifier = Modifier.height(16.dp))

        Text("深度数据（需要 Root）", style = MaterialTheme.typography.titleMedium, color = CyanPrimary, modifier = Modifier.padding(vertical = 8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = WarningOrange)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "内核详情、SELinux 强制模式、完整挂载表、进程列表、getprop、logcat 等会在后续版本以「有 root 增强、无 root 降级」方式接入。",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        if (!root.likelyRooted) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "提示：无 root 也可使用上方基础信息与其它工具页。",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary
            )
        }
    }
}

@Composable
fun InfoCard(label: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
    }
}

private fun probeRoot(): RootProbeResult {
    val solutions = mutableListOf<String>()
    val hints = mutableListOf<String>()

    val pathChecks = listOf(
        "/system/bin/su" to "su (system/bin)",
        "/system/xbin/su" to "su (system/xbin)",
        "/sbin/su" to "su (sbin)",
        "/data/local/tmp/su" to "su (local/tmp)",
        "/data/adb/magisk" to "Magisk",
        "/data/adb/ksu" to "KernelSU",
        "/data/adb/ksud" to "KernelSU",
        "/data/adb/ap" to "APatch",
        "/data/adb/modules" to "modules 目录",
        "/data/adb/SukiSU" to "SukiSU",
        "/data/adb/sukisu" to "SukiSU"
    )

    pathChecks.forEach { (path, label) ->
        if (File(path).exists()) {
            hints += "发现路径: $path ($label)"
            when {
                label.contains("Magisk", true) -> solutions += "Magisk"
                label.contains("KernelSU", true) -> solutions += "KernelSU"
                label.contains("APatch", true) -> solutions += "APatch"
                label.contains("SukiSU", true) -> solutions += "SukiSU"
            }
        }
    }

    if (Build.TAGS?.contains("test-keys") == true) {
        hints += "Build.TAGS 含 test-keys"
    }

    try {
        val process = Runtime.getRuntime().exec(arrayOf("which", "su"))
        val which = process.inputStream.bufferedReader().readText().trim()
        process.waitFor()
        if (which.isNotBlank()) {
            hints += "which su → $which"
        }
    } catch (_: Exception) {
    }

    val likely = hints.isNotEmpty() || solutions.isNotEmpty()
    return RootProbeResult(
        likelyRooted = likely,
        solutions = solutions.distinct(),
        hints = hints.distinct()
    )
}
