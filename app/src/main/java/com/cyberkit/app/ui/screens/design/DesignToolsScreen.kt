package com.cyberkit.app.ui.screens.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cyberkit.app.ui.theme.BackgroundDark
import com.cyberkit.app.ui.theme.BorderSubtle
import com.cyberkit.app.ui.theme.ErrorRed
import com.cyberkit.app.ui.theme.LocalAccentColor
import com.cyberkit.app.ui.theme.SuccessGreen
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import com.cyberkit.app.ui.theme.WarningOrange
import kotlin.math.pow
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignToolsScreen(navController: NavController) {
    val accent = LocalAccentColor.current
    var r by remember { mutableFloatStateOf(0f) }
    var g by remember { mutableFloatStateOf(229f) }
    var b by remember { mutableFloatStateOf(255f) }
    var hexInput by remember { mutableStateOf("00E5FF") }
    var bgHex by remember { mutableStateOf("0A0E17") }
    val clipboard = LocalClipboardManager.current

    val color = Color(
        red = (r / 255f).coerceIn(0f, 1f),
        green = (g / 255f).coerceIn(0f, 1f),
        blue = (b / 255f).coerceIn(0f, 1f)
    )
    val hex = String.format("%02X%02X%02X", r.roundToInt(), g.roundToInt(), b.roundToInt())
    val rgbText = "rgb(${r.roundToInt()}, ${g.roundToInt()}, ${b.roundToInt()})"
    val argbText = "#FF$hex"

    val bgColor = parseHexColor(bgHex) ?: BackgroundDark
    val contrast = contrastRatio(color, bgColor)
    val contrastLabel = when {
        contrast >= 7f -> "AAA 通过 (≥7)"
        contrast >= 4.5f -> "AA 通过 (≥4.5)"
        contrast >= 3f -> "大字 AA (≥3)"
        else -> "对比不足"
    }
    val contrastColor = when {
        contrast >= 4.5f -> SuccessGreen
        contrast >= 3f -> WarningOrange
        else -> ErrorRed
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = accent,
        focusedLabelColor = accent,
        unfocusedLabelColor = TextSecondary,
        focusedContainerColor = SurfaceVariantDark,
        unfocusedContainerColor = SurfaceVariantDark
    )

    fun applyHex(raw: String) {
        val cleaned = raw.trim().removePrefix("#").uppercase()
        if (cleaned.length == 6 && cleaned.all { it in "0123456789ABCDEF" }) {
            r = cleaned.substring(0, 2).toInt(16).toFloat()
            g = cleaned.substring(2, 4).toInt(16).toFloat()
            b = cleaned.substring(4, 6).toInt(16).toFloat()
            hexInput = cleaned
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设计工具 · 取色") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundDark,
                    titleContentColor = TextPrimary,
                    navigationIconContentColor = accent
                )
            )
        },
        containerColor = BackgroundDark
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(color)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            )

            ColorSlider("R", r, Color(0xFFFF5252)) { r = it; hexInput = hex }
            ColorSlider("G", g, Color(0xFF00E676)) { g = it; hexInput = hex }
            ColorSlider("B", b, Color(0xFF40C4FF)) { b = it; hexInput = hex }

            OutlinedTextField(
                value = hexInput,
                onValueChange = {
                    hexInput = it.uppercase().filter { c -> c in "0123456789ABCDEF#" }.take(7)
                    applyHex(hexInput)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("前景 HEX") },
                prefix = { Text("#", color = TextSecondary) },
                singleLine = true,
                colors = fieldColors
            )

            CopyRow("HEX", "#$hex", clipboard, accent)
            CopyRow("RGB", rgbText, clipboard, accent)
            CopyRow("Compose", "Color(0xFF$hex)", clipboard, accent)
            CopyRow("ARGB", argbText, clipboard, accent)

            Spacer(Modifier.height(4.dp))
            Text("对比度检查", color = accent, style = MaterialTheme.typography.titleSmall)

            OutlinedTextField(
                value = bgHex,
                onValueChange = {
                    bgHex = it.uppercase().filter { c -> c in "0123456789ABCDEF#" }.take(7)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("背景 HEX") },
                prefix = { Text("#", color = TextSecondary) },
                singleLine = true,
                colors = fieldColors
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("示例文字 Aa", color = color, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("对比度 ${"%.2f".format(contrast)}", color = color)
                    Text(contrastLabel, color = contrastColor, style = MaterialTheme.typography.bodySmall)
                }
            }

            Text(
                "WCAG：正文建议 ≥4.5，大字 ≥3，增强 AAA ≥7。",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

private fun parseHexColor(raw: String): Color? {
    val cleaned = raw.trim().removePrefix("#")
    if (cleaned.length != 6 || cleaned.any { it !in "0123456789ABCDEFabcdef" }) return null
    return try {
        val v = cleaned.toLong(16)
        Color(
            red = ((v shr 16) and 0xFF) / 255f,
            green = ((v shr 8) and 0xFF) / 255f,
            blue = (v and 0xFF) / 255f
        )
    } catch (_: Exception) {
        null
    }
}

private fun relativeLuminance(c: Color): Float {
    fun channel(v: Float): Float =
        if (v <= 0.03928f) v / 12.92f else ((v + 0.055f) / 1.055f).toDouble().pow(2.4).toFloat()
    val r = channel(c.red)
    val g = channel(c.green)
    val b = channel(c.blue)
    return 0.2126f * r + 0.7152f * g + 0.0722f * b
}

private fun contrastRatio(a: Color, b: Color): Float {
    val l1 = relativeLuminance(a)
    val l2 = relativeLuminance(b)
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05f) / (darker + 0.05f)
}

@Composable
private fun ColorSlider(label: String, value: Float, tint: Color, onChange: (Float) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = TextSecondary)
            Text(value.roundToInt().toString(), color = TextPrimary)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(
                thumbColor = tint,
                activeTrackColor = tint,
                inactiveTrackColor = BorderSubtle
            )
        )
    }
}

@Composable
private fun CopyRow(
    label: String,
    value: String,
    clipboard: androidx.compose.ui.platform.ClipboardManager,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
        IconButton(onClick = { clipboard.setText(AnnotatedString(value)) }) {
            Icon(Icons.Default.ContentCopy, contentDescription = "复制", tint = accent, modifier = Modifier.size(20.dp))
        }
    }
}
