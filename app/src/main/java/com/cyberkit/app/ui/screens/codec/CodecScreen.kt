package com.cyberkit.app.ui.screens.codec

import android.util.Base64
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cyberkit.app.ui.theme.BackgroundDark
import com.cyberkit.app.ui.theme.BorderSubtle
import com.cyberkit.app.ui.theme.CyanPrimary
import com.cyberkit.app.ui.theme.ErrorRed
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

private enum class CodecMode(val label: String) {
    Base64("Base64"),
    Url("URL"),
    Md5("MD5"),
    Sha1("SHA-1"),
    Sha256("SHA-256")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodecScreen(navController: NavController) {
    var mode by remember { mutableStateOf(CodecMode.Base64) }
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current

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

    fun hash(algorithm: String, text: String): String {
        val digest = MessageDigest.getInstance(algorithm).digest(text.toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun runEncode() {
        error = null
        try {
            output = when (mode) {
                CodecMode.Base64 -> Base64.encodeToString(
                    input.toByteArray(StandardCharsets.UTF_8),
                    Base64.NO_WRAP
                )
                CodecMode.Url -> URLEncoder.encode(input, StandardCharsets.UTF_8.name())
                CodecMode.Md5 -> hash("MD5", input)
                CodecMode.Sha1 -> hash("SHA-1", input)
                CodecMode.Sha256 -> hash("SHA-256", input)
            }
        } catch (e: Exception) {
            error = e.message ?: "编码失败"
            output = ""
        }
    }

    fun runDecode() {
        error = null
        try {
            output = when (mode) {
                CodecMode.Base64 -> String(Base64.decode(input.trim(), Base64.DEFAULT), StandardCharsets.UTF_8)
                CodecMode.Url -> URLDecoder.decode(input, StandardCharsets.UTF_8.name())
                CodecMode.Md5, CodecMode.Sha1, CodecMode.Sha256 -> {
                    error = "哈希不可逆，无法解码"
                    ""
                }
            }
        } catch (e: Exception) {
            error = e.message ?: "解码失败"
            output = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("编解码实验室") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CodecMode.entries.forEach { item ->
                    FilterChip(
                        selected = mode == item,
                        onClick = {
                            mode = item
                            error = null
                        },
                        label = { Text(item.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary,
                            containerColor = SurfaceVariantDark,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                label = { Text("输入") },
                placeholder = { Text("在此粘贴文本…") },
                colors = fieldColors
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { runEncode() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = BackgroundDark)
                ) {
                    Text(if (mode == CodecMode.Base64 || mode == CodecMode.Url) "编码" else "计算")
                }
                if (mode == CodecMode.Base64 || mode == CodecMode.Url) {
                    OutlinedButton(
                        onClick = { runDecode() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("解码", color = CyanPrimary)
                    }
                }
            }

            error?.let {
                Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
            }

            OutlinedTextField(
                value = output,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                label = { Text("输出") },
                trailingIcon = {
                    if (output.isNotEmpty()) {
                        IconButton(onClick = { clipboard.setText(AnnotatedString(output)) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "复制", tint = CyanPrimary)
                        }
                    }
                },
                colors = fieldColors
            )

            Spacer(Modifier.height(8.dp))
            Text(
                "提示：哈希（MD5 / SHA）只能单向计算，无法解码。",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
