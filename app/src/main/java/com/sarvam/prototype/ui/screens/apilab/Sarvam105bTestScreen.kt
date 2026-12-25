package com.sarvam.prototype.ui.screens.apilab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.ChatMessageItem
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SmallSolidChipButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun Sarvam105bTestScreen(
    apiClient: SarvamApiClient,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var model by remember { mutableStateOf("sarvam-105b") }
    var reasoningEffort by remember { mutableStateOf("medium") }
    var enableTools by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var metaLine by remember { mutableStateOf<String?>(null) }
    val messages = remember { mutableStateListOf<ChatMessageItem>() }

    fun sendPrompt(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || loading) return
        messages.add(ChatMessageItem(role = "user", content = trimmed))
        input = ""

        scope.launch {
            loading = true
            metaLine = null

            val apiMessages = mutableListOf(
                JSONObject().apply {
                    put("role", "system")
                    put("content", "You are Sarvam 105B, a concise, helpful assistant built for India.")
                }
            )
            messages.forEach { m ->
                apiMessages.add(
                    JSONObject().apply {
                        put("role", m.role)
                        put("content", m.content)
                    }
                )
            }

            val tools = if (enableTools) BengaluruPhraseCatalog.sampleToolsSchema() else null
            val first = apiClient.chatCompletions(
                messages = apiMessages,
                model = model,
                reasoningEffort = reasoningEffort,
                tools = tools
            )

            first.onSuccess { res ->
                if (res.toolCalls.isNotEmpty()) {
                    val toolTraces = StringBuilder()
                    val assistantMsg = JSONObject().apply {
                        put("role", "assistant")
                        put("content", res.content.ifBlank { JSONObject.NULL })
                        put(
                            "tool_calls",
                            JSONArray().apply {
                                res.toolCalls.forEach { tc ->
                                    put(
                                        JSONObject().apply {
                                            put("id", tc.id)
                                            put("type", "function")
                                            put(
                                                "function",
                                                JSONObject().apply {
                                                    put("name", tc.name)
                                                    put("arguments", tc.argumentsJson)
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        )
                    }
                    apiMessages.add(assistantMsg)

                    res.toolCalls.forEach { tc ->
                        val toolResult = BengaluruPhraseCatalog.executeSampleTool(tc.name, tc.argumentsJson)
                        toolTraces.append("${tc.name}(${tc.argumentsJson}) -> $toolResult\n")
                        apiMessages.add(
                            JSONObject().apply {
                                put("role", "tool")
                                put("tool_call_id", tc.id)
                                put("content", toolResult)
                            }
                        )
                    }

                    val followUp = apiClient.chatCompletions(
                        messages = apiMessages,
                        model = model,
                        reasoningEffort = reasoningEffort,
                        tools = tools
                    )
                    followUp.onSuccess { finalRes ->
                        messages.add(
                            ChatMessageItem(
                                role = "assistant",
                                content = finalRes.content,
                                reasoning = finalRes.reasoningContent ?: res.reasoningContent,
                                toolTrace = toolTraces.toString().trim()
                            )
                        )
                        metaLine = "${res.latencyMs + finalRes.latencyMs} ms · tokens: ${finalRes.totalTokens ?: "-"}"
                    }.onFailure { err ->
                        metaLine = err.message
                    }
                } else {
                    messages.add(
                        ChatMessageItem(
                            role = "assistant",
                            content = res.content,
                            reasoning = res.reasoningContent
                        )
                    )
                    metaLine = "${res.latencyMs} ms · tokens: ${res.totalTokens ?: "-"}"
                }
            }.onFailure { err ->
                metaLine = err.message ?: "Chat request failed"
            }

            loading = false
        }
    }

    SwalpaPatternBackground {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        MinimalTopBar(title = "Sarvam 105B", onBack = onBack)
        Spacer(modifier = Modifier.height(6.dp))
        EyebrowLabel("LLM · Chat · Reasoning · Tools")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Sarvam's own LLM for chat, reasoning and tool calling, built for India.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(14.dp))
        SolidCard(contentPadding = PaddingValues(14.dp)) {
            Text("Model", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("sarvam-105b", "sarvam-105b-conversations"),
                selected = model,
                onSelect = { model = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Reasoning effort", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("none", "low", "medium", "high"),
                selected = reasoningEffort,
                onSelect = { reasoningEffort = it }
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sample tool calling", style = MaterialTheme.typography.titleMedium)
                    Text("lookup_auto_fare & get_bengaluru_weather", style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = enableTools, onCheckedChange = { enableTools = it })
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallSolidChipButton(
                label = "Auto fare tool",
                backgroundColor = SwalpaColors.VioletLight,
                contentColor = SwalpaColors.Violet,
                onClick = { sendPrompt("Check auto fare from Indiranagar to Koramangala and suggest a Kannada phrase.") }
            )
            SmallSolidChipButton(
                label = "Weather tool",
                onClick = { sendPrompt("How is the weather in Jayanagar right now?") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            messages.forEach { msg ->
                val isUser = msg.role == "user"
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isUser) SwalpaColors.Violet else SwalpaColors.Surface,
                    border = if (isUser) null else androidx.compose.foundation.BorderStroke(1.dp, SwalpaColors.Border)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isUser) "YOU" else "SARVAM 105B",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isUser) Color.White.copy(alpha = 0.78f) else SwalpaColors.Violet
                        )
                        msg.toolTrace?.let { trace ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SwalpaColors.JadeLight
                            ) {
                                Text(
                                    text = "Tool call:\n$trace",
                                    modifier = Modifier.padding(10.dp),
                                    fontSize = 12.sp,
                                    color = SwalpaColors.Jade
                                )
                            }
                        }
                        msg.reasoning?.let { r ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SwalpaColors.SurfaceMuted
                            ) {
                                Text(
                                    text = "Reasoning: $r",
                                    modifier = Modifier.padding(10.dp),
                                    fontSize = 12.sp,
                                    color = SwalpaColors.SecondaryInk
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = msg.content,
                            color = if (isUser) Color.White else SwalpaColors.Ink,
                            fontSize = 15.sp,
                            lineHeight = 21.sp
                        )
                    }
                }
            }
        }

        if (loading) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.width(18.dp).height(18.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Thinking...", style = MaterialTheme.typography.bodyMedium)
            }
        }

        metaLine?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Violet))
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                placeholder = { Text("Ask Sarvam 105B...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SwalpaColors.Surface,
                    unfocusedContainerColor = SwalpaColors.Surface
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { sendPrompt(input) },
                enabled = !loading && input.isNotBlank()
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = SwalpaColors.Violet)
            }
        }
    }
    }
}
