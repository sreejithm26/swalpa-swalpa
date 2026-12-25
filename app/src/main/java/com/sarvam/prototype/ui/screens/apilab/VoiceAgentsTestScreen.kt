package com.sarvam.prototype.ui.screens.apilab

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.audio.WavAudioRecorder
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.RecordMicButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private data class AgentTurnLog(
    val speaker: String,
    val message: String,
    val metrics: String? = null
)

@Composable
fun VoiceAgentsTestScreen(
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { WavAudioRecorder() }

    var section by remember { mutableStateOf("Deploy & Test") }

    // Build config
    var agentName by remember { mutableStateOf("Swalpa Concierge") }
    var systemPrompt by remember {
        mutableStateOf(
            "You are a concise Bengaluru voice assistant. Reply in 1-2 natural sentences in the user's language."
        )
    }
    var language by remember { mutableStateOf("kn-IN") }
    var speaker by remember { mutableStateOf("shubh") }
    var toolsEnabled by remember { mutableStateOf(true) }

    // Live session + telemetry
    var agentState by remember { mutableStateOf("Idle") }
    var isRecording by remember { mutableStateOf(false) }
    var amplitude by remember { mutableFloatStateOf(0f) }
    var textInput by remember { mutableStateOf("") }
    var turnCount by remember { mutableIntStateOf(0) }
    var totalLatencyMs by remember { mutableLongStateOf(0L) }
    var toolCallsCount by remember { mutableIntStateOf(0) }
    var errorCount by remember { mutableIntStateOf(0) }
    val logs = remember { mutableStateListOf<AgentTurnLog>() }

    // Samvaad remote monitor
    var orgId by remember { mutableStateOf("") }
    var workspaceId by remember { mutableStateOf("") }
    var remoteMonitorOutput by remember { mutableStateOf<String?>(null) }

    fun runAgentTurn(userText: String, sttMs: Long = 0L) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return
        logs.add(AgentTurnLog("User", trimmed, if (sttMs > 0) "Saaras STT: ${sttMs} ms" else null))
        textInput = ""

        scope.launch {
            agentState = "Thinking (Sarvam 105B)..."
            val apiMessages = mutableListOf(
                JSONObject().apply {
                    put("role", "system")
                    put("content", "$systemPrompt Preferred response language code: $language.")
                }
            )
            logs.forEach { entry ->
                apiMessages.add(
                    JSONObject().apply {
                        put("role", if (entry.speaker == "User") "user" else "assistant")
                        put("content", entry.message)
                    }
                )
            }

            val tools = if (toolsEnabled) BengaluruPhraseCatalog.sampleToolsSchema() else null
            val llmStart = apiClient.chatCompletions(
                messages = apiMessages,
                model = "sarvam-105b-conversations",
                reasoningEffort = "none",
                tools = tools
            )

            llmStart.onSuccess { res ->
                var finalContent = res.content
                var llmLatency = res.latencyMs

                if (res.toolCalls.isNotEmpty()) {
                    toolCallsCount += res.toolCalls.size
                    apiMessages.add(
                        JSONObject().apply {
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
                    )
                    res.toolCalls.forEach { tc ->
                        val toolOut = BengaluruPhraseCatalog.executeSampleTool(tc.name, tc.argumentsJson)
                        apiMessages.add(
                            JSONObject().apply {
                                put("role", "tool")
                                put("tool_call_id", tc.id)
                                put("content", toolOut)
                            }
                        )
                    }
                    val follow = apiClient.chatCompletions(
                        messages = apiMessages,
                        model = "sarvam-105b-conversations",
                        reasoningEffort = "none",
                        tools = tools
                    )
                    follow.onSuccess { f ->
                        finalContent = f.content
                        llmLatency += f.latencyMs
                    }
                }

                agentState = "Speaking (Bulbul)..."
                val tts = apiClient.textToSpeech(
                    text = finalContent.ifBlank { "I am ready to help." },
                    languageCode = language,
                    model = "bulbul:v3",
                    speaker = speaker
                )
                val ttsLatency = tts.getOrNull()?.latencyMs ?: 0L
                val combined = sttMs + llmLatency + ttsLatency
                turnCount += 1
                totalLatencyMs += combined

                logs.add(
                    AgentTurnLog(
                        speaker = agentName,
                        message = finalContent,
                        metrics = "LLM ${llmLatency}ms · TTS ${ttsLatency}ms · Total ${combined}ms"
                    )
                )

                tts.onSuccess { clip ->
                    audioPlayer.playBase64Wav(
                        base64Audio = clip.base64Wav,
                        onComplete = { agentState = "Idle" },
                        onError = { agentState = "Idle" }
                    )
                }.onFailure {
                    errorCount += 1
                    agentState = "Idle"
                }
            }.onFailure { err ->
                errorCount += 1
                agentState = "Error: ${err.message}"
            }
        }
    }

    fun toggleMicTurn() {
        if (isRecording) {
            recorder.stop()
            isRecording = false
            return
        }
        val file = File(context.cacheDir, "agent_turn.wav")
        scope.launch {
            isRecording = true
            agentState = "Listening (Saaras)..."
            val rec = recorder.recordToFile(file) { amplitude = it }
            isRecording = false
            rec.onSuccess { wav ->
                val stt = apiClient.speechToText(wav, model = "saaras:v4", mode = "transcribe")
                stt.onSuccess { s ->
                    if (s.transcript.isNotBlank()) runAgentTurn(s.transcript, s.latencyMs)
                    else agentState = "No speech captured"
                }.onFailure { err ->
                    errorCount += 1
                    agentState = "STT error: ${err.message}"
                }
            }.onFailure { err ->
                errorCount += 1
                agentState = err.message ?: "Mic error"
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) toggleMicTurn() else agentState = "Microphone permission needed."
    }

    SwalpaPatternBackground {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        MinimalTopBar(title = "Voice Agents", onBack = onBack)
        Spacer(modifier = Modifier.height(6.dp))
        EyebrowLabel("Samvaad · Voice Pipeline")
        Spacer(modifier = Modifier.height(4.dp))
        Text("Build, deploy and monitor voice agents.", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(14.dp))
        MinimalChipGroup(
            options = listOf("Build", "Deploy & Test", "Monitor"),
            selected = section,
            onSelect = { section = it }
        )

        Spacer(modifier = Modifier.height(14.dp))

        when (section) {
            "Build" -> {
                SolidCard(contentPadding = PaddingValues(14.dp)) {
                    OutlinedTextField(
                        value = agentName,
                        onValueChange = { agentName = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Agent name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SwalpaColors.Background,
                            unfocusedContainerColor = SwalpaColors.Background
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = systemPrompt,
                        onValueChange = { systemPrompt = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("System instructions") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SwalpaColors.Background,
                            unfocusedContainerColor = SwalpaColors.Background
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Agent language", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
                    Spacer(modifier = Modifier.height(6.dp))
                    MinimalChipGroup(
                        options = listOf("kn-IN", "hi-IN", "en-IN", "ta-IN", "te-IN"),
                        selected = language,
                        onSelect = { language = it }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Bulbul voice", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
                    Spacer(modifier = Modifier.height(6.dp))
                    MinimalChipGroup(
                        options = BengaluruPhraseCatalog.bulbulSpeakers.take(6),
                        selected = speaker,
                        onSelect = { speaker = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable agent tools", style = MaterialTheme.typography.titleMedium)
                            Text("Auto fare & weather lookup", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(checked = toolsEnabled, onCheckedChange = { toolsEnabled = it })
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    BoldVioletButton(
                        text = "Deploy to live test sandbox",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { section = "Deploy & Test" }
                    )
                }
            }

            "Deploy & Test" -> {
                SolidCard(
                    containerColor = SwalpaColors.SurfaceMuted,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text("$agentName · $language · $speaker", style = MaterialTheme.typography.titleMedium)
                    Text("State: $agentState", style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Violet))
                }

                Spacer(modifier = Modifier.height(12.dp))

                SolidCard(contentPadding = PaddingValues(18.dp)) {
                    RecordMicButton(
                        isRecording = isRecording,
                        amplitude = amplitude,
                        label = if (isRecording) "Tap to send voice turn" else "Tap to talk to agent",
                        onClick = {
                            val ok = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (ok) toggleMicTurn() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        placeholder = { Text("Or send text turn to agent...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SwalpaColors.Surface,
                            unfocusedContainerColor = SwalpaColors.Surface
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { runAgentTurn(textInput) },
                        enabled = textInput.isNotBlank()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = SwalpaColors.Violet)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    logs.forEach { entry ->
                        val isUser = entry.speaker == "User"
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isUser) SwalpaColors.Violet else SwalpaColors.Surface,
                            border = if (isUser) null else androidx.compose.foundation.BorderStroke(1.dp, SwalpaColors.Border)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    entry.speaker.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUser) Color.White.copy(alpha = 0.8f) else SwalpaColors.Jade
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    entry.message,
                                    color = if (isUser) Color.White else SwalpaColors.Ink,
                                    fontSize = 15.sp
                                )
                                entry.metrics?.let { m ->
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        m,
                                        fontSize = 11.sp,
                                        color = if (isUser) Color.White.copy(alpha = 0.75f) else SwalpaColors.SecondaryInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val avgLatency = if (turnCount > 0) totalLatencyMs / turnCount else 0L
                SolidCard(contentPadding = PaddingValues(16.dp)) {
                    Text("Live Session Telemetry", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricColumn("Turns", turnCount.toString())
                        MetricColumn("Avg Latency", "${avgLatency}ms")
                        MetricColumn("Tool Calls", toolCallsCount.toString())
                        MetricColumn("Errors", errorCount.toString())
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                SolidCard(contentPadding = PaddingValues(16.dp)) {
                    Text("Samvaad Workspace Monitor", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Query /v1/orgs/{org_id}/workspaces/{workspace_id}/deployments",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = orgId,
                        onValueChange = { orgId = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Org ID") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SwalpaColors.Background,
                            unfocusedContainerColor = SwalpaColors.Background
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = workspaceId,
                        onValueChange = { workspaceId = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Workspace ID") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SwalpaColors.Background,
                            unfocusedContainerColor = SwalpaColors.Background
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BoldVioletButton(
                        text = "Fetch deployments",
                        enabled = orgId.isNotBlank() && workspaceId.isNotBlank(),
                        onClick = {
                            scope.launch {
                                val res = apiClient.fetchSamvaadEndpoint(
                                    "/v1/orgs/${orgId.trim()}/workspaces/${workspaceId.trim()}/deployments"
                                )
                                remoteMonitorOutput = res.fold(
                                    onSuccess = { "HTTP ${it.statusCode} (${it.latencyMs}ms)\n${it.rawJson.take(800)}" },
                                    onFailure = { "Error: ${it.message}" }
                                )
                            }
                        }
                    )
                    remoteMonitorOutput?.let { out ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = SwalpaColors.SurfaceMuted) {
                            Text(
                                text = out,
                                modifier = Modifier.padding(12.dp),
                                fontSize = 12.sp,
                                color = SwalpaColors.Ink
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun MetricColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SwalpaColors.Violet)
        Text(label, fontSize = 12.sp, color = SwalpaColors.SecondaryInk)
    }
}
