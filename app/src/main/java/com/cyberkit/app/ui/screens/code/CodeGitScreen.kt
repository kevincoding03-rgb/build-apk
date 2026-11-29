package com.cyberkit.app.ui.screens.code

import android.content.Context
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
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cyberkit.app.ui.theme.BackgroundDark
import com.cyberkit.app.ui.theme.BorderSubtle
import com.cyberkit.app.ui.theme.LocalAccentColor
import com.cyberkit.app.ui.theme.SurfaceDark
import com.cyberkit.app.ui.theme.SurfaceElevated
import com.cyberkit.app.ui.theme.SurfaceVariantDark
import com.cyberkit.app.ui.theme.TextPrimary
import com.cyberkit.app.ui.theme.TextSecondary
import org.json.JSONArray
import org.json.JSONObject

private enum class CommitType(val key: String) {
    Feat("feat"),
    Fix("fix"),
    Docs("docs"),
    Style("style"),
    Refactor("refactor"),
    Test("test"),
    Chore("chore")
}

data class Snippet(val id: Long, val title: String, val body: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeGitScreen(navController: NavController) {
    val accent = LocalAccentColor.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var commitType by remember { mutableStateOf(CommitType.Feat) }
    var scope by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var commitMsg by remember { mutableStateOf("") }

    var snippetTitle by remember { mutableStateOf("") }
    var snippetBody by remember { mutableStateOf("") }
    var snippets by remember { mutableStateOf(loadSnippets(context)) }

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

    fun buildCommit() {
        val desc = description.trim()
        if (desc.isEmpty()) {
            commitMsg = ""
            return
        }
        val sc = scope.trim()
        commitMsg = if (sc.isEmpty()) {
            "${commitType.key}: $desc"
        } else {
            "${commitType.key}($sc): $desc"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("代码与 Git") },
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
            Text("Conventional Commits", color = accent, style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommitType.entries.forEach { t ->
                    FilterChip(
                        selected = commitType == t,
                        onClick = { commitType = t },
                        label = { Text(t.key) },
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
                value = scope,
                onValueChange = { scope = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("scope（可选）") },
                placeholder = { Text("api / ui / auth") },
                singleLine = true,
                colors = fieldColors
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("描述") },
                placeholder = { Text("add root probe heuristics") },
                singleLine = true,
                colors = fieldColors
            )

            Button(
                onClick = { buildCommit() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = BackgroundDark)
            ) {
                Text("生成提交信息")
            }

            if (commitMsg.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            commitMsg,
                            modifier = Modifier.weight(1f),
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        IconButton(onClick = { clipboard.setText(AnnotatedString(commitMsg)) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "复制", tint = accent)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("代码片段", color = accent, style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = snippetTitle,
                onValueChange = { snippetTitle = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("标题") },
                singleLine = true,
                colors = fieldColors
            )
            OutlinedTextField(
                value = snippetBody,
                onValueChange = { snippetBody = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                label = { Text("内容") },
                colors = fieldColors
            )
            OutlinedButton(
                onClick = {
                    val title = snippetTitle.trim()
                    val body = snippetBody.trim()
                    if (title.isEmpty() || body.isEmpty()) return@OutlinedButton
                    val next = snippets + Snippet(System.currentTimeMillis(), title, body)
                    snippets = next
                    saveSnippets(context, next)
                    snippetTitle = ""
                    snippetBody = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("保存片段", color = accent)
            }

            snippets.asReversed().forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                item.title,
                                modifier = Modifier.weight(1f),
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleSmall
                            )
                            IconButton(onClick = { clipboard.setText(AnnotatedString(item.body)) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "复制", tint = accent)
                            }
                            IconButton(
                                onClick = {
                                    val next = snippets.filterNot { it.id == item.id }
                                    snippets = next
                                    saveSnippets(context, next)
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "删除", tint = TextSecondary)
                            }
                        }
                        Text(item.body, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (snippets.isEmpty()) {
                Text("还没有保存的片段", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

private fun loadSnippets(context: Context): List<Snippet> {
    val raw = context.getSharedPreferences("cyberkit_snippets", Context.MODE_PRIVATE)
        .getString("items", "[]") ?: "[]"
    return try {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(Snippet(o.getLong("id"), o.getString("title"), o.getString("body")))
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveSnippets(context: Context, items: List<Snippet>) {
    val arr = JSONArray()
    items.forEach {
        arr.put(
            JSONObject()
                .put("id", it.id)
                .put("title", it.title)
                .put("body", it.body)
        )
    }
    context.getSharedPreferences("cyberkit_snippets", Context.MODE_PRIVATE)
        .edit()
        .putString("items", arr.toString())
        .apply()
}
