package com.sarvam.prototype.ui.screens.speak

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.PrimaryPillButton
import com.sarvam.prototype.ui.components.RecordMicButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun UnderstandFlowScreen(
    startOnAskAgain: Boolean,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { WavAudioRecorder() }

    var isRecording by remember { mutableStateOf(false) }
    var amplitude by remember { mutableFloatStateOf(0f) }
    var manualKannada by remember { mutableStateOf("ಎಲ್ಲಿದ್ದೀರಾ?") }
    var englishMeaning by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun processAudioFile(file: File) {
        scope.launch {
            busy = true
            status = "Transcribing & translating with Saaras..."
            val stt = apiClient.speechToText(
                audioFile = file,
                model = "saaras:v4",
                mode = "translate",
                languageCode = "kn-IN"
            )
            stt.onSuccess { res ->
                englishMeaning = res.transcript.ifBlank { "No speech detected." }
                status = "Saaras STT (${res.latencyMs} ms)"
            }.onFailure { err ->
                status = err.message ?: "Speech recognition failed"
            }
            busy = false
        }
    }

    fun toggleRecording() {
        if (isRecording) {
            recorder.stop()
            isRecording = false
            return
        }
        val audioFile = File(context.cacheDir, "understand_clip.wav")
        scope.launch {
            isRecording = true
            status = "Listening to Kannada..."
            val result = recorder.recordToFile(audioFile) { amp -> amplitude = amp }
            isRecording = false
            result.onSuccess { file -> processAudioFile(file) }
                .onFailure { err -> status = err.message ?: "Recording failed" }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) toggleRecording() else status = "Microphone permission is needed to listen."
    }

    fun translateTypedKannada() {
        val text = manualKannada.trim()
        if (text.isEmpty()) return
        scope.launch {
            busy = true
            val res = apiClient.translate(
                input = text,
                sourceLanguageCode = "kn-IN",
                targetLanguageCode = "en-IN",
                model = "mayura:v1"
            )
            res.onSuccess {
                englishMeaning = it.translatedText
                status = "Translated in ${it.latencyMs} ms"
            }.onFailure {
                status = it.message ?: "Translation failed"
            }
            busy = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        MinimalTopBar(
            title = if (startOnAskAgain) "Ask again" else "Understand",
            onBack = onBack
        )

        if (!startOnAskAgain) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("What did they say?", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Record a short Kannada reply with their permission, or type what you heard.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(18.dp))

            SolidCard(contentPadding = PaddingValues(20.dp)) {
                RecordMicButton(
                    isRecording = isRecording,
                    amplitude = amplitude,
                    label = if (isRecording) "Tap to stop" else "Tap to listen (Saaras)",
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) toggleRecording()
                        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = manualKannada,
                onValueChange = { manualKannada = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                label = { Text("Or type Kannada / transliterated text") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SwalpaColors.Surface,
                    unfocusedContainerColor = SwalpaColors.Surface
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            PrimaryPillButton(
                text = if (busy) "Checking..." else "Translate to English",
                icon = Icons.Rounded.Translate,
                enabled = !busy,
                onClick = ::translateTypedKannada
            )

            status?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Violet))
            }

            englishMeaning?.let { meaning ->
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SwalpaColors.Jade
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            "THEY'RE SAYING",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            meaning,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
        } else {
            Spacer(modifier = Modifier.height(10.dp))
            Text("Keep it simple.", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Tap a phrase to play it aloud in Kannada.", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(14.dp))
        }

        Text("Ask again phrases", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BengaluruPhraseCatalog.askAgainPhrases.forEach { phrase ->
                SolidCard(
                    onClick = {
                        scope.launch {
                            apiClient.textToSpeech(
                                text = phrase.kannada,
                                languageCode = "kn-IN",
                                model = "bulbul:v3",
                                speaker = "shubh"
                            ).onSuccess { res ->
                                audioPlayer.playBase64Wav(res.base64Wav)
                            }.onFailure { err ->
                                status = err.message
                            }
                        }
                    },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(phrase.english, style = MaterialTheme.typography.titleMedium)
                            Text(phrase.kannada, color = SwalpaColors.Jade, fontSize = 15.sp)
                            Text(phrase.roman, style = MaterialTheme.typography.bodyMedium)
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = SwalpaColors.Violet)
                    }
                }
            }
        }
    }
}
