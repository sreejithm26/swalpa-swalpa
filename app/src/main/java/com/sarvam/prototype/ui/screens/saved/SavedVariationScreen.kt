package com.sarvam.prototype.ui.screens.saved

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

/**
 * Screen 23: Try a new variation ("Today's practice / A different pickup").
 */
@Composable
fun SavedVariationScreen(
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onAwardXp: (Int, String) -> Unit,
    onExit: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { WavAudioRecorder() }

    val drills = BengaluruPhraseCatalog.variationDrills
    var index by remember { mutableIntStateOf(0) }
    val current = drills[index]

    var isPlaying by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var showTypeBox by remember { mutableStateOf(false) }
    var typedAnswer by remember { mutableStateOf("") }
    var showPattern by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    fun playPrompt() {
        scope.launch {
            apiClient.textToSpeech(current.audioKannada, "kn-IN", "bulbul:v3", "shubh")
                .onSuccess { res ->
                    audioPlayer.playBase64Wav(
                        base64Audio = res.base64Wav,
                        onStart = { isPlaying = true },
                        onComplete = { isPlaying = false },
                        onError = { isPlaying = false }
                    )
                }.onFailure { err ->
                    feedback = err.message
                }
        }
    }

    fun evaluateAnswer(answer: String) {
        val trimmed = answer.trim()
        if (trimmed.isEmpty()) return
        scope.launch {
            feedback = "Checking with Sarvam 105B..."
            val res = apiClient.chatCompletions(
                messages = listOf(
                    JSONObject().put("role", "user").put(
                        "content",
                        "A Bengaluru Kannada learner heard '${current.audioEnglish}' and answered \"$trimmed\". Expected variation: '${current.suggestedReplyRoman}' (${current.suggestedReplyEnglish}). Give 1 short encouraging sentence of feedback."
                    )
                ),
                model = "sarvam-105b",
                reasoningEffort = "none"
            )
            onAwardXp(20, current.situation)
            val msg = res.getOrNull()?.content?.ifBlank { null }
                ?: "Great try! Suggested: ${current.suggestedReplyRoman}"
            feedback = "+20 XP · $msg"
        }
    }

    fun toggleSpeak() {
        if (isRecording) {
            recorder.stop()
            isRecording = false
            return
        }
        val file = File(context.cacheDir, "variation_turn.wav")
        scope.launch {
            isRecording = true
            feedback = "Listening..."
            val rec = recorder.recordToFile(file)
            isRecording = false
            rec.onSuccess { wav ->
                val stt = apiClient.speechToText(wav, model = "saaras:v4", mode = "transcribe")
                stt.onSuccess { s ->
                    if (s.transcript.isNotBlank()) evaluateAnswer(s.transcript)
                    else feedback = "No speech caught. Try again or type."
                }.onFailure { err ->
                    feedback = err.message
                }
            }.onFailure { err ->
                feedback = err.message
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) toggleSpeak() else feedback = "Microphone permission needed."
    }

    SwalpaPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            MinimalTopBar(
                title = "Today's practice",
                onBack = onExit,
                trailingAction = {
                    TextButton(onClick = onExit) {
                        Text("Exit", color = charcoal, fontWeight = FontWeight.Bold)
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EyebrowLabel("${index + 1} of ${drills.size} / ${current.situation}")
                XpRewardBadge("+20 XP")
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(current.title, color = charcoal, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(current.promptInstruction, color = Color(0xFF7B7A85), fontSize = 14.sp, lineHeight = 20.sp)

            Spacer(modifier = Modifier.height(18.dp))

            // Flat Lavender audio waveform card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(94.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFBEAFFF))
                    .clickable { playPrompt() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(charcoal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    val heights = listOf(12, 24, 18, 36, 22, 44, 28, 38, 20, 32, 16, 28, 18, 24, 14)
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        heights.forEachIndexed { idx, h ->
                            val activeH = if (isPlaying && idx % 3 == 0) (h + 8).coerceAtMost(50) else h
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(activeH.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (idx % 2 == 0) charcoal else Color.White)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            BoldVioletButton(
                text = if (isRecording) "Listening... Tap to stop" else "Speak in Kannada",
                icon = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                onClick = {
                    val ok = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (ok) toggleSpeak() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            SecondaryPillButton(
                text = "Type my answer",
                icon = Icons.Rounded.Keyboard,
                onClick = { showTypeBox = !showTypeBox }
            )

            if (showTypeBox) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = typedAnswer,
                        onValueChange = { typedAnswer = it },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        placeholder = { Text("Type in Kannada or Roman...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = charcoal,
                            unfocusedBorderColor = Color(0xFFE7E6EE)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { evaluateAnswer(typedAnswer) },
                        enabled = typedAnswer.isNotBlank()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = charcoal)
                    }
                }
            }

            feedback?.let { msg ->
                Spacer(modifier = Modifier.height(12.dp))
                SolidCard(containerColor = Color(0xFFE7FAF4), borderColor = Color(0xFF8BE2CB)) {
                    Text(msg, color = charcoal, fontWeight = FontWeight.Medium)
                }
            }

            if (showPattern) {
                Spacer(modifier = Modifier.height(12.dp))
                SolidCard(containerColor = Color(0xFFFFECC2), borderColor = Color(0xFFFFD58D)) {
                    Text(current.patternHint, fontWeight = FontWeight.SemiBold, color = charcoal)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Suggested: ${current.suggestedReplyKannada} (${current.suggestedReplyRoman})",
                        color = Color(0xFF0E7C73),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = { showPattern = !showPattern },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    if (showPattern) "Hide pattern hint" else "Remind me of the pattern",
                    color = charcoal,
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(
                onClick = {
                    if (index + 1 < drills.size) {
                        index += 1
                        feedback = null
                        showPattern = false
                        typedAnswer = ""
                    } else {
                        onExit()
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    if (index + 1 < drills.size) "Skip for now -> Next variation" else "Finish review",
                    color = Color(0xFF7B7A85),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
