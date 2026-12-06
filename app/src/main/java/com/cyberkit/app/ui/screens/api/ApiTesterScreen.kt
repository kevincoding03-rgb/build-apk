package com.cyberkit.app.ui.screens.api

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

private enum class HttpMethod { GET, POST, PUT, DELETE, PATCH }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiTesterScreen(navController: NavController) {
    val accent = LocalAccentColor.current
    var method by remember { mutableStateOf(HttpMethod.GET) }
    var url by remember { mutableStateOf("https://httpbin.org/get") }
    var headersText by remember { mutableStateOf("Accept: application/json") }
    var body by remember { mutableStateOf("") }
    var responseText by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("API 测试台") },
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HttpMethod.entries.forEach { m ->
                    FilterChip(
                        selected = method == m,
                        onClick = { method = m },
                        label = { Text(m.name) },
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
                value = url,
                onValueChange = { url = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("URL") },
                singleLine = true,
                colors = fieldColors
            )

            OutlinedTextField(
                value = headersText,
                onValueChange = { headersText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                label = { Text("Headers（每行 Key: Value）") },
                colors = fieldColors
            )

            if (method == HttpMethod.POST || method == HttpMethod.PUT || method == HttpMethod.PATCH) {
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    label = { Text("Body") },
                    colors = fieldColors
                )
            }

            Button(
                onClick = {
                    loading = true
                    responseText = ""
                    scope.launch {
                        responseText = withContext(Dispatchers.IO) {
                            sendRequest(method, url.trim(), headersText, body)
                        }
                        loading = false
                    }
                },
                enabled = !loading && url.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = BackgroundDark)
            ) {
                if (loading) CircularProgressIndicator(modifier = Modifier.height(18.dp), color = BackgroundDark, strokeWidth = 2.dp)
                else Text("发送")
            }

            if (responseText.isNotEmpty()) {
                OutlinedTextField(
                    value = responseText,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                    label = { Text("响应") },
                    trailingIcon = {
                        IconButton(onClick = { clipboard.setText(AnnotatedString(responseText)) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "复制", tint = accent)
                        }
                    },
                    colors = fieldColors
                )
                Text(
                    if (responseText.startsWith("错误")) "请求失败" else "请求完成",
                    color = if (responseText.startsWith("错误")) ErrorRed else SuccessGreen,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                "支持 GET/POST/PUT/DELETE/PATCH，自定义 Header。默认示例为 httpbin。",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

private fun parseHeaders(raw: String): List<Pair<String, String>> {
    return raw.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .mapNotNull { line ->
            val idx = line.indexOf(':')
            if (idx <= 0) null
            else line.substring(0, idx).trim() to line.substring(idx + 1).trim()
        }
        .filter { it.first.isNotEmpty() }
        .toList()
}

private fun sendRequest(method: HttpMethod, url: String, headersRaw: String, body: String): String {
    return try {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val builder = Request.Builder().url(url)
        parseHeaders(headersRaw).forEach { (k, v) -> builder.header(k, v) }

        val request = when (method) {
            HttpMethod.GET -> builder.get().build()
            HttpMethod.DELETE -> builder.delete().build()
            HttpMethod.POST -> builder.post(body.toRequestBody(mediaType)).build()
            HttpMethod.PUT -> builder.put(body.toRequestBody(mediaType)).build()
            HttpMethod.PATCH -> builder.patch(body.toRequestBody(mediaType)).build()
        }
        val start = System.currentTimeMillis()
        client.newCall(request).execute().use { resp ->
            val ms = System.currentTimeMillis() - start
            val respBody = resp.body?.string().orEmpty()
            buildString {
                appendLine("${resp.code} ${resp.message}  ·  ${ms} ms")
                appendLine("URL: ${resp.request.url}")
                appendLine("--- Headers ---")
                resp.headers.forEach { (k, v) -> appendLine("$k: $v") }
                appendLine("--- Body ---")
                append(respBody.ifBlank { "(empty)" })
            }
        }
    } catch (e: Exception) {
        "错误: ${e.message}"
    }
}
