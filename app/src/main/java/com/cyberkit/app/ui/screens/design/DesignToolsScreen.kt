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
import com.cyberkit.app.ui.theme.CyanPrimary
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignToolsScreen(navController: NavController) {
    var r by remember { mutableFloatStateOf(0f) }
    var g by remember { mutableFloatStateOf(229f) }
    var b by remember { mutableFloatStateOf(255f) }
    var hexInput by remember { mutableStateOf("00E5FF") }
    val clipboard = LocalClipboardManager.current

    val color = Color(
        red = (r / 255f).coerceIn(0f, 1f),
        green = (g / 255f).coerceIn(0f, 1f),
        blue = (b / 255f).coerceIn(0f, 1f)
    )
    val hex = String.format("%02X%02X%02X", r.roundToInt(), g.roundToInt(), b.roundToInt())
    val rgbText = "rgb(${r.roundToInt()}, ${g.roundToInt()}, ${b.roundToInt()})"
    val argbText = "#FF$hex"

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanPrimary,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = CyanPrimary,
        focusedLabelColor = CyanPrimary,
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
                    navigationIconContentColor = CyanPrimary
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
                label = { Text("HEX") },
                prefix = { Text("#", color = TextSecondary) },
                singleLine = true,
                colors = fieldColors
            )

            CopyRow("HEX", "#$hex", clipboard)
            CopyRow("RGB", rgbText, clipboard)
            CopyRow("Compose", "Color(0xFF$hex)", clipboard)
            CopyRow("ARGB", argbText, clipboard)

            Text(
                "拖动滑条或输入 HEX 即可换算。后续可加色板生成 / 对比度检查。",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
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
private fun CopyRow(label: String, value: String, clipboard: androidx.compose.ui.platform.ClipboardManager) {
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
            Icon(Icons.Default.ContentCopy, contentDescription = "复制", tint = CyanPrimary, modifier = Modifier.size(20.dp))
        }
    }
}
