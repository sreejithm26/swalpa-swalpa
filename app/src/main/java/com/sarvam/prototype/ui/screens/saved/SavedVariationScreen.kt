package com.sarvam.prototype.ui.screens.saved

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.ui.components.*
import com.sarvam.prototype.ui.screens.practice.Playback
import androidx.compose.foundation.layout.imePadding
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Screen 23: Try a new variation ("Listen and reply / A different pickup").
 */
@Composable
fun SavedVariationScreen(
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onExit: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val scope = rememberCoroutineScope()

    val drills = BengaluruPhraseCatalog.variationDrills
    var index by remember { mutableIntStateOf(0) }
    val current = drills[index]

    var showTypeBox by remember { mutableStateOf(false) }
    var typedAnswer by remember { mutableStateOf("") }
    var showPattern by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    var checking by remember { mutableStateOf(false) }
    val study = com.sarvam.prototype.ui.components.LocalStudy.current
    fun evaluateAnswer(answer: String) {
        val trimmed = answer.trim()
        if (trimmed.isEmpty() || checking) return
        checking = true
        scope.launch {
            feedback = "Checking your answer..."
            val service = apiClient.hosted
            if (service != null) {
                feedback = try {
                    val match = service.check(current.suggestedReplyKannada, current.suggestedReplyRoman,
                        current.suggestedReplyEnglish, trimmed)
                    if (match) "That works too!" else "Try saying: ${current.suggestedReplyRoman}"
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (_: Exception) {
                    "Suggested reply: ${current.suggestedReplyRoman}"
                } finally {
                    checking = false
                }
                return@launch
            }
            val res = apiClient.chatCompletions(
                messages = listOf(
                    JSONObject().put("role", "user").put(
                        "content",
                        "A Bengaluru Kannada learner heard '${current.audioEnglish}' and answered \"$trimmed\". Expected variation: '${current.suggestedReplyRoman}' (${current.suggestedReplyEnglish}). Give 1 short encouraging sentence of feedback."
                    )
                ),
                model = "sarvam-105b",
                reasoningEffort = "low"
            )
            val msg = res.getOrNull()?.content?.ifBlank { null }
                ?: "Great try! Suggested: ${current.suggestedReplyRoman}"
            feedback = msg
            checking = false
        }
    }

    val speech = com.sarvam.prototype.ui.screens.speak.rememberSpeechControls(apiClient, audioPlayer) { _, text ->
        study.log("speaking")
        typedAnswer = text
        showTypeBox = true
        evaluateAnswer(text)
    }
    val isPlaying = speech.playing
    val isRecording = speech.recording != null

    SwalpaPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize().imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            MinimalTopBar(
                title = "Listen and reply",
                onBack = onExit,
                trailingAction = {
                    TextButton(onClick = onExit) {
                        Text("Exit", color = charcoal, fontWeight = FontWeight.Bold)
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
            TrailProgress(index + 1, drills.size)
            Spacer(Modifier.height(16.dp))
            PromptCard("${current.situation}  ·  Guided", current.title, Mint, TrailSprite.HIKER)
            Spacer(Modifier.height(12.dp))
            Text(current.promptInstruction, color = TrailInk, fontSize = 15.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(14.dp))
            Playback(isPlaying, null) { speech.play(current.audioKannada, pace = it) }

            Spacer(modifier = Modifier.height(20.dp))

            BoldVioletButton(
                text = if (isRecording) "Listening... Tap to stop" else "Speak in Kannada",
                icon = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                enabled = !checking && !speech.transcribing,
                onClick = { speech.toggle(com.sarvam.prototype.ui.screens.speak.SpeechInput.Kannada) }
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
                        enabled = typedAnswer.isNotBlank() && !isRecording && !checking && !speech.transcribing
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = charcoal)
                    }
                }
            }

            speech.error?.let { Text(it, color = Color(0xFFD6286B)) }
            if (speech.transcribing) Text("Transcribing…")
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
                enabled = !isRecording && !checking && !speech.transcribing,
                onClick = {
                    speech.silence()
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
                    if (index + 1 < drills.size) "Next conversation" else "Finish review",
                    color = Color(0xFF7B7A85),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
