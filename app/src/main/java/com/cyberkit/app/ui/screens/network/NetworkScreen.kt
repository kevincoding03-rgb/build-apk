package com.cyberkit.app.ui.screens.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cyberkit.app.ui.theme.BackgroundDark
import com.cyberkit.app.ui.theme.BorderSubtle
import com.cyberkit.app.ui.theme.CyanPrimary
import com.cyberkit.app.ui.theme.ErrorRed
import com.cyberkit.app.ui.theme.SuccessGreen
import com.cyberkit.app.ui.theme.SurfaceDark
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetAddress
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var host by remember { mutableStateOf("dns.google") }
    var httpUrl by remember { mutableStateOf("https://www.google.com/generate_204") }
    var dnsResult by remember { mutableStateOf("") }
    var httpResult by remember { mutableStateOf("") }
    var loadingDns by remember { mutableStateOf(false) }
    var loadingHttp by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val networkInfo = remember { currentNetworkSummary(context) }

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("网络中心") },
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("当前连接", color = CyanPrimary, style = MaterialTheme.typography.titleSmall)
                    Text(networkInfo, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Text("DNS 查询", color = CyanPrimary, style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = host,
                onValueChange = { host = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("主机名") },
                singleLine = true,
                colors = fieldColors
            )
            Button(
                onClick = {
                    loadingDns = true
                    error = null
                    dnsResult = ""
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                val start = System.currentTimeMillis()
                                val addrs = InetAddress.getAllByName(host.trim())
                                val ms = System.currentTimeMillis() - start
                                buildString {
                                    appendLine("耗时 ${ms} ms")
                                    addrs.forEach { appendLine(it.hostAddress) }
                                }.trim()
                            }.getOrElse { "失败: ${it.message}" }
                        }
                        dnsResult = result
                        loadingDns = false
                    }
                },
                enabled = !loadingDns && host.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary, contentColor = BackgroundDark)
            ) {
                if (loadingDns) CircularProgressIndicator(modifier = Modifier.height(18.dp), color = BackgroundDark, strokeWidth = 2.dp)
                else Text("解析 DNS")
            }
            if (dnsResult.isNotEmpty()) {
                ResultBox(dnsResult)
            }

            Text("HTTP 探测", color = CyanPrimary, style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = httpUrl,
                onValueChange = { httpUrl = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("URL") },
                singleLine = true,
                colors = fieldColors
            )
            OutlinedButton(
                onClick = {
                    loadingHttp = true
                    error = null
                    httpResult = ""
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                val client = OkHttpClient.Builder()
                                    .connectTimeout(8, TimeUnit.SECONDS)
                                    .readTimeout(8, TimeUnit.SECONDS)
                                    .followRedirects(true)
                                    .build()
                                val request = Request.Builder().url(httpUrl.trim()).head().build()
                                val start = System.currentTimeMillis()
                                client.newCall(request).execute().use { resp ->
                                    val ms = System.currentTimeMillis() - start
                                    buildString {
                                        appendLine("状态: ${resp.code} ${resp.message}")
                                        appendLine("耗时: ${ms} ms")
                                        appendLine("最终 URL: ${resp.request.url}")
                                        appendLine("Server: ${resp.header("Server") ?: "-"}")
                                        appendLine("Content-Type: ${resp.header("Content-Type") ?: "-"}")
                                    }.trim()
                                }
                            }.getOrElse { "失败: ${it.message}" }
                        }
                        httpResult = result
                        loadingHttp = false
                    }
                },
                enabled = !loadingHttp && httpUrl.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (loadingHttp) CircularProgressIndicator(modifier = Modifier.height(18.dp), color = CyanPrimary, strokeWidth = 2.dp)
                else Text("HEAD 请求", color = CyanPrimary)
            }
            if (httpResult.isNotEmpty()) {
                ResultBox(httpResult)
            }

            error?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }

            Text(
                "模拟器网络可能受限。真机测试更准。ICMP Ping 在多数 Android 上不可用，已用 DNS + HTTP 替代。",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ResultBox(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp),
            color = if (text.startsWith("失败")) ErrorRed else SuccessGreen,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private fun currentNetworkSummary(context: Context): String {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return "无网络连接"
    val caps = cm.getNetworkCapabilities(network) ?: return "未知网络"
    val type = when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "蜂窝网络"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "以太网"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
        else -> "其他"
    }
    val validated = if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "已验证" else "未验证"
    return "$type · $validated"
}
