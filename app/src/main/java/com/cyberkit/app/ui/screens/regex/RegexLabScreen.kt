package com.cyberkit.app.ui.screens.regex

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cyberkit.app.ui.theme.BackgroundDark
import com.cyberkit.app.ui.theme.BorderSubtle
import com.cyberkit.app.ui.theme.ErrorRed
import com.cyberkit.app.ui.theme.LocalAccentColor
import com.cyberkit.app.ui.theme.SuccessGreen
import com.cyberkit.app.ui.theme.SurfaceElevated
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary

data class RegexMatchItem(
    val index: Int,
    val value: String,
    val range: String,
    val groups: List<String>
)

private data class RegexPreset(val label: String, val pattern: String, val sample: String)

private val presets = listOf(
    RegexPreset("邮箱", "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", "hello@cyberkit.dev\nuser+tag@example.com"),
    RegexPreset("URL", "https?://[^\\s]+", "See https://example.com/path and http://test.io"),
    RegexPreset("IPv4", "\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b", "Gateway 192.168.1.1 DNS 8.8.8.8"),
    RegexPreset("Hex 色", "#(?:[0-9a-fA-F]{3}|[0-9a-fA-F]{6})\\b", "accent #00E5FF bg #0A0E17"),
    RegexPreset("数字", "-?\\d+(?:\\.\\d+)?", "temp 36.5 count -3 id 42")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegexLabScreen(navController: NavController) {
    val accent = LocalAccentColor.current
    var pattern by remember { mutableStateOf("") }
    var sample by remember { mutableStateOf("") }
    var ignoreCase by remember { mutableStateOf(false) }
    var multiline by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var matches by remember { mutableStateOf<List<RegexMatchItem>>(emptyList()) }
    var summary by remember { mutableStateOf("") }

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

    fun runMatch() {
        error = null
        matches = emptyList()
        summary = ""
        if (pattern.isBlank()) {
            error = "请输入正则表达式"
            return
        }
        try {
            val options = buildSet {
                if (ignoreCase) add(RegexOption.IGNORE_CASE)
                if (multiline) add(RegexOption.MULTILINE)
            }
            val regex = if (options.isEmpty()) Regex(pattern) else Regex(pattern, options)
            val found = regex.findAll(sample).toList()
            matches = found.mapIndexed { index, match ->
                RegexMatchItem(
                    index = index + 1,
                    value = match.value,
                    range = "[${match.range.first}, ${match.range.last}]",
                    groups = match.groupValues.drop(1)
                )
            }
            summary = if (found.isEmpty()) "无匹配" else "共 ${found.size} 处匹配"
        } catch (e: Exception) {
            error = e.message ?: "正则无效"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("正则实验室") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("预设", color = accent, style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = pattern == preset.pattern,
                        onClick = {
                            pattern = preset.pattern
                            sample = preset.sample
                            error = null
                            matches = emptyList()
                            summary = ""
                        },
                        label = { Text(preset.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.2f),
                            selectedLabelColor = accent,
                            containerColor = SurfaceVariantDark,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            OutlinedTextField(
                value = pattern,
                onValueChange = { pattern = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("正则表达式") },
                placeholder = { Text("例如: \\b\\w+@\\w+\\.\\w+\\b") },
                singleLine = true,
                colors = fieldColors
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = ignoreCase,
                    onClick = { ignoreCase = !ignoreCase },
                    label = { Text("忽略大小写") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.25f),
                        selectedLabelColor = accent,
                        containerColor = SurfaceVariantDark,
                        labelColor = TextSecondary
                    )
                )
                FilterChip(
                    selected = multiline,
                    onClick = { multiline = !multiline },
                    label = { Text("多行模式") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.25f),
                        selectedLabelColor = accent,
                        containerColor = SurfaceVariantDark,
                        labelColor = TextSecondary
                    )
                )
            }

            OutlinedTextField(
                value = sample,
                onValueChange = { sample = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                label = { Text("测试文本") },
                placeholder = { Text("在此输入待匹配的文本…") },
                colors = fieldColors
            )

            Button(
                onClick = { runMatch() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = BackgroundDark)
            ) {
                Text("匹配")
            }

            error?.let {
                Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
            }

            if (summary.isNotEmpty()) {
                Text(
                    summary,
                    color = if (matches.isEmpty()) TextSecondary else SuccessGreen,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            matches.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "#${item.index}  ${item.range}",
                            color = accent,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(item.value, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                        if (item.groups.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            item.groups.forEachIndexed { i, g ->
                                Text(
                                    "group ${i + 1}: $g",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                "Kotlin Regex。点预设可快速填入表达式与示例文本。",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
