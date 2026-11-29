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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cyberkit.app.ui.theme.BackgroundDark
import com.cyberkit.app.ui.theme.LocalAccentColor
import com.cyberkit.app.ui.theme.SuccessGreen
import com.cyberkit.app.ui.theme.SurfaceDark
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import com.cyberkit.app.ui.theme.TextTertiary
import com.cyberkit.app.ui.theme.WarningOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

data class RootProbeResult(
    val likelyRooted: Boolean,
    val solutions: List<String>,
    val hints: List<String>
)

data class SystemSnapshot(
    val root: RootProbeResult,
    val kernel: String,
    val memory: String,
    val uptime: String,
    val cpuCount: String,
    val selinux: String,
    val uname: String,
    val idLine: String,
    val rootShellOk: Boolean,
    val mountsPreview: String,
    val propsPreview: String
)

@Composable
fun SystemProbeScreen(navController: NavController) {
    val accent = LocalAccentColor.current
    var refreshKey by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var snapshot by remember { mutableStateOf<SystemSnapshot?>(null) }

    LaunchedEffect(refreshKey) {
        loading = true
        snapshot = withContext(Dispatchers.IO) { collectSnapshot() }
        loading = false
    }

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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("系统探针", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    text = "System Probe / Root Lab",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Button(
                onClick = { refreshKey++ },
                enabled = !loading,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = BackgroundDark)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = BackgroundDark,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Refresh, contentDescription = "刷新", modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val root = snapshot?.root
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = accent)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Root 状态", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (root == null) {
                    Text("检测中…", color = TextSecondary)
                } else {
                    Text(
                        text = when {
                            snapshot?.rootShellOk == true -> "Root Shell 可用（su -c 成功）"
                            root.likelyRooted -> "检测到可能的 Root 环境"
                            else -> "未检测到常见 Root 特征"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (root.likelyRooted || snapshot?.rootShellOk == true) SuccessGreen else TextSecondary
                    )
                    if (root.solutions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "疑似方案: ${root.solutions.joinToString(" / ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = accent
                        )
                    }
                    root.hints.take(8).forEach {
                        Text("· $it", style = MaterialTheme.typography.bodySmall, color = TextTertiary)
                    }
                }
                Text(
                    text = "支持：SukiSU Ultra / Magisk / KernelSU / APatch（启发式 + 可选 su）",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        SectionHeader("基础信息（无需 Root）", accent)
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
        SectionHeader("运行时 /proc（尽量无 Root）", accent)
        if (snapshot != null) {
            InfoCard("内核 (/proc/version)", snapshot!!.kernel)
            InfoCard("内存", snapshot!!.memory)
            InfoCard("运行时间", snapshot!!.uptime)
            InfoCard("CPU 核心数", snapshot!!.cpuCount)
            InfoCard("SELinux", snapshot!!.selinux)
            InfoCard("uname", snapshot!!.uname)
        } else {
            Text("采集中…", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(16.dp))
        SectionHeader("深度数据（有 Root 更好）", accent)

        if (snapshot?.rootShellOk == true) {
            InfoCard("id", snapshot!!.idLine.ifBlank { "(空)" })
            InfoCard("挂载点预览", snapshot!!.mountsPreview.ifBlank { "(无输出)" })
            InfoCard("部分 getprop", snapshot!!.propsPreview.ifBlank { "(无输出)" })
            Text(
                "已通过 su -c 读取。完整 logcat / 全量属性可在后续版本继续扩展。",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = WarningOrange)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "当前无法执行 su -c。无 Root 时仍可查看上方 Build 与 /proc 信息；授予 Root 后点刷新可尝试读取挂载表、id、getprop。",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            snapshot?.let {
                if (it.idLine.isNotBlank()) InfoCard("普通 id", it.idLine)
                if (it.propsPreview.isNotBlank()) InfoCard("可读属性", it.propsPreview)
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, accent: androidx.compose.ui.graphics.Color) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = accent,
        modifier = Modifier.padding(vertical = 8.dp)
    )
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

private fun collectSnapshot(): SystemSnapshot {
    val root = probeRoot()
    val kernel = readTextFile("/proc/version")?.trim()?.take(300) ?: "不可读"
    val memory = parseMemInfo()
    val uptime = parseUptime()
    val cpuCount = Runtime.getRuntime().availableProcessors().toString()

    var selinux = readTextFile("/sys/fs/selinux/enforce")?.trim()?.let {
        when (it) {
            "1" -> "Enforcing"
            "0" -> "Permissive"
            else -> it
        }
    } ?: shell(arrayOf("getenforce"))?.trim().orEmpty().ifBlank { "未知 / 不可读" }

    val uname = shell(arrayOf("uname", "-a"))?.trim().orEmpty().ifBlank { "不可用" }

    var rootShellOk = false
    var idLine = shell(arrayOf("id"))?.trim().orEmpty()
    var mounts = ""
    var props = readableProps()

    val suId = shell(arrayOf("su", "-c", "id"), 2500)?.trim().orEmpty()
    if (suId.isNotBlank() && !suId.contains("not found", true)) {
        rootShellOk = true
        idLine = suId
        mounts = shell(arrayOf("su", "-c", "mount | head -n 25"), 3000)?.trim().orEmpty()
        val suSelinux = shell(arrayOf("su", "-c", "getenforce"), 2000)?.trim().orEmpty()
        if (suSelinux.isNotBlank()) selinux = suSelinux
        val suProps = shell(
            arrayOf(
                "su", "-c",
                "getprop ro.build.version.release; getprop ro.product.cpu.abi; getprop ro.secure; getprop ro.debuggable; getprop ro.boot.verifiedbootstate"
            ),
            3000
        )?.trim().orEmpty()
        if (suProps.isNotBlank()) props = suProps
    }

    return SystemSnapshot(
        root = root,
        kernel = kernel,
        memory = memory,
        uptime = uptime,
        cpuCount = cpuCount,
        selinux = selinux,
        uname = uname,
        idLine = idLine,
        rootShellOk = rootShellOk,
        mountsPreview = mounts,
        propsPreview = props
    )
}

private fun parseMemInfo(): String {
    val text = readTextFile("/proc/meminfo") ?: return "不可读"
    val map = text.lineSequence()
        .mapNotNull { line ->
            val parts = line.split(':')
            if (parts.size >= 2) parts[0].trim() to parts[1].trim() else null
        }
        .toMap()
    val total = map["MemTotal"] ?: "-"
    val avail = map["MemAvailable"] ?: map["MemFree"] ?: "-"
    return "Total $total  ·  Available $avail"
}

private fun parseUptime(): String {
    val raw = readTextFile("/proc/uptime")?.trim()?.split(" ")?.firstOrNull() ?: return "不可读"
    val seconds = raw.toDoubleOrNull() ?: return raw
    val total = seconds.toLong()
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return "%dh %dm %ds".format(h, m, s)
}

private fun readableProps(): String {
    val keys = listOf(
        "ro.build.version.release",
        "ro.product.cpu.abi",
        "ro.secure",
        "ro.debuggable"
    )
    return keys.mapNotNull { key ->
        shell(arrayOf("getprop", key))?.trim()?.takeIf { it.isNotEmpty() }?.let { "$key=$it" }
    }.joinToString("\n").ifBlank { "" }
}

private fun readTextFile(path: String): String? = try {
    File(path).takeIf { it.exists() && it.canRead() }?.readText()
} catch (_: Exception) {
    null
}

private fun shell(cmd: Array<String>, timeoutMs: Long = 2000): String? {
    return try {
        val process = Runtime.getRuntime().exec(cmd)
        val finished = process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
        if (!finished) {
            process.destroyForcibly()
            return null
        }
        val out = process.inputStream.bufferedReader().readText()
        val err = process.errorStream.bufferedReader().readText()
        when {
            out.isNotBlank() -> out
            err.isNotBlank() -> err
            else -> null
        }
    } catch (_: Exception) {
        null
    }
}

private fun probeRoot(): RootProbeResult {
    val solutions = mutableListOf<String>()
    val hints = mutableListOf<String>()

    val pathChecks = listOf(
        "/system/bin/su" to "su (system/bin)",
        "/system/xbin/su" to "su (system/xbin)",
        "/sbin/su" to "su (sbin)",
        "/system/bin/magisk" to "Magisk",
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
        val which = shell(arrayOf("which", "su"))?.trim().orEmpty()
        if (which.isNotBlank()) hints += "which su → $which"
    } catch (_: Exception) {
    }

    val likely = hints.isNotEmpty() || solutions.isNotEmpty()
    return RootProbeResult(
        likelyRooted = likely,
        solutions = solutions.distinct(),
        hints = hints.distinct()
    )
}
