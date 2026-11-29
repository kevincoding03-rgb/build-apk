package com.cyberkit.app.ui.screens.data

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
import com.cyberkit.app.ui.theme.SuccessGreen
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataWorkshopScreen(navController: NavController) {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }
    var statusOk by remember { mutableStateOf(false) }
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

    fun parseJson(raw: String): Any {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("{") -> JSONObject(trimmed)
            trimmed.startsWith("[") -> JSONArray(trimmed)
            else -> throw IllegalArgumentException("请输入以 { 或 [ 开头的 JSON")
        }
    }

    fun formatPretty() {
        try {
            val parsed = parseJson(input)
            output = when (parsed) {
                is JSONObject -> parsed.toString(2)
                is JSONArray -> parsed.toString(2)
                else -> ""
            }
            status = "格式化成功"
            statusOk = true
        } catch (e: Exception) {
            output = ""
            status = e.message ?: "JSON 无效"
            statusOk = false
        }
    }

    fun minify() {
        try {
            val parsed = parseJson(input)
            output = when (parsed) {
                is JSONObject -> parsed.toString()
                is JSONArray -> parsed.toString()
                else -> ""
            }
            status = "压缩成功"
            statusOk = true
        } catch (e: Exception) {
            output = ""
            status = e.message ?: "JSON 无效"
            statusOk = false
        }
    }

    fun validateOnly() {
        try {
            parseJson(input)
            status = "JSON 合法"
            statusOk = true
            output = input.trim()
        } catch (e: Exception) {
            status = e.message ?: "JSON 无效"
            statusOk = false
            output = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("数据工坊 · JSON") },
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
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                label = { Text("JSON 输入") },
                placeholder = { Text("{\"hello\": \"cyber\"}") },
                colors = fieldColors
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { formatPretty() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = BackgroundDark)
                ) { Text("格式化") }
                OutlinedButton(onClick = { minify() }, modifier = Modifier.weight(1f)) {
                    Text("压缩", color = CyanPrimary)
                }
                OutlinedButton(onClick = { validateOnly() }, modifier = Modifier.weight(1f)) {
                    Text("校验", color = CyanPrimary)
                }
            }

            status?.let {
                Text(
                    it,
                    color = if (statusOk) SuccessGreen else ErrorRed,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = output,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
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

            Spacer(Modifier.height(4.dp))
            Text(
                "当前支持 JSON 对象与数组。YAML / XML 会在后续版本加入。",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
