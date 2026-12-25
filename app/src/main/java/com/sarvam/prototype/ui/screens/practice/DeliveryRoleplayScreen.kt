package com.sarvam.prototype.ui.screens.practice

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
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.RecordMicButton
import com.sarvam.prototype.ui.components.SmallSolidChipButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

private data class RoleplayTurn(
    val speaker: String,
    val text: String,
    val kannadaHint: String? = null
)

@Composable
fun DeliveryRoleplayScreen(
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { WavAudioRecorder() }

    val turns = remember {
        mutableStateListOf(
            RoleplayTurn(
                speaker = "Rider",
                text = "ನಮಸ್ಕಾರ ಸರ್, ಆರ್ಡರ್ ತಗೊಂಡು ಬಂದಿದ್ದೀನಿ. ನೀವು ಎಲ್ಲಿದ್ದೀರಾ? (Namaskara sir, I have your order. Where are you?)"
            )
        )
    }

    var replyInput by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var amplitude by remember { mutableFloatStateOf(0f) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Tap a hint or reply in English/Kannada.") }
    var showHint by remember { mutableStateOf(false) }

    fun speakLine(line: String) {
        val kannadaPart = line.substringBefore("(").trim().ifBlank { line }
        scope.launch {
            apiClient.textToSpeech(
                text = kannadaPart,
                languageCode = "kn-IN",
                model = "bulbul:v3",
                speaker = "aditya"
            ).onSuccess { res ->
                audioPlayer.playBase64Wav(res.base64Wav)
            }
        }
    }

    fun sendUserReply(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || busy) return
        turns.add(RoleplayTurn("You", trimmed))
        replyInput = ""

        scope.launch {
            busy = true
            status = "Rider is replying via Sarvam 105B..."
            val messages = buildList {
                add(
                    JSONObject().apply {
                        put("role", "system")
                        put(
                            "content",
                            "You are a polite Bengaluru delivery rider calling a customer who is learning Kannada. " +
                                "Reply naturally in 1 short Bengaluru Kannada sentence followed by its short English meaning in parentheses."
                        )
                    }
                )
                turns.forEach { t ->
                    add(
                        JSONObject().apply {
                            put("role", if (t.speaker == "You") "user" else "assistant")
                            put("content", t.text)
                        }
                    )
                }
            }

            val res = apiClient.chatCompletions(
                messages = messages,
                model = "sarvam-105b",
                reasoningEffort = "none"
            )
            res.onSuccess { chat ->
                val reply = chat.content.ifBlank { "ಸರಿ ಸರ್, ಗೇಟ್ ಹತ್ರ ಬರ್ತೀನಿ. (Okay sir, coming to the gate.)" }
                turns.add(RoleplayTurn("Rider", reply))
                status = "Reply in ${chat.latencyMs} ms"
                speakLine(reply)
            }.onFailure { err ->
                status = err.message ?: "Roleplay request failed"
            }
            busy = false
        }
    }

    fun toggleRecord() {
        if (isRecording) {
            recorder.stop()
            isRecording = false
            return
        }
        val file = File(context.cacheDir, "roleplay_turn.wav")
        scope.launch {
            isRecording = true
            status = "Listening..."
            val rec = recorder.recordToFile(file) { amplitude = it }
            isRecording = false
            rec.onSuccess { f ->
                busy = true
                val stt = apiClient.speechToText(f, model = "saaras:v4", mode = "transcribe")
                busy = false
                stt.onSuccess { s ->
                    if (s.transcript.isNotBlank()) sendUserReply(s.transcript)
                    else status = "Didn't catch any audio."
                }.onFailure { err ->
                    status = err.message ?: "Speech recognition failed"
                }
            }.onFailure { err ->
                status = err.message ?: "Recording failed"
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) toggleRecord() else status = "Microphone permission needed."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        MinimalTopBar(
            title = "Delivery rider",
            onBack = onExit,
            trailingAction = {
                TextButton(onClick = onExit) {
                    Text("End", color = SwalpaColors.Rose, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        Spacer(modifier = Modifier.height(6.dp))
        EyebrowLabel("Practice · Live Sarvam 105B")
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            turns.forEach { turn ->
                val isRider = turn.speaker == "Rider"
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isRider) SwalpaColors.Night else SwalpaColors.VioletLight
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = turn.speaker.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRider) SwalpaColors.MarigoldLight else SwalpaColors.Violet
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = turn.text,
                                color = if (isRider) Color.White else SwalpaColors.Ink,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )
                        }
                        if (isRider) {
                            IconButton(onClick = { speakLine(turn.text) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Replay", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SolidCard(contentPadding = PaddingValues(16.dp)) {
            RecordMicButton(
                isRecording = isRecording,
                amplitude = amplitude,
                label = if (isRecording) "Tap to send voice" else "Tap to answer by voice",
                onClick = {
                    val ok = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (ok) toggleRecord() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = replyInput,
                onValueChange = { replyInput = it },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                placeholder = { Text("Type a reply...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SwalpaColors.Surface,
                    unfocusedContainerColor = SwalpaColors.Surface
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { sendUserReply(replyInput) },
                enabled = !busy && replyInput.isNotBlank()
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send", tint = SwalpaColors.Violet)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallSolidChipButton(
                label = if (showHint) "Hide hint" else "Show a hint",
                onClick = { showHint = !showHint }
            )
            SmallSolidChipButton(
                label = "Use \"Gate 2\"",
                backgroundColor = SwalpaColors.VioletLight,
                contentColor = SwalpaColors.Violet,
                onClick = { sendUserReply("ನಾನು ಗೇಟ್ ಎರಡರ ಹತ್ರ ಇದ್ದೀನಿ.") }
            )
        }

        if (showHint) {
            Spacer(modifier = Modifier.height(10.dp))
            SolidCard(containerColor = SwalpaColors.MarigoldLight) {
                Text(
                    "Try saying: \"Naanu gate eradara hatra iddeeni\" (I am near Gate 2) or \"Naanu horage barteeni\" (I'll come outside).",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Ink)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(status, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.SecondaryInk))
    }
}
