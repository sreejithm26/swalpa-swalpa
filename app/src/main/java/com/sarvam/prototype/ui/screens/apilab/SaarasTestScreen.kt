package com.sarvam.prototype.ui.screens.apilab

import android.Manifest
import android.content.pm.PackageManager
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sarvam.prototype.audio.WavAudioRecorder
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SttResult
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.RecordMicButton
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SaarasTestScreen(
    apiClient: SarvamApiClient,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { WavAudioRecorder() }

    var model by remember { mutableStateOf("saaras:v4") }
    var mode by remember { mutableStateOf("transcribe") }
    var language by remember { mutableStateOf("auto") }
    var isRecording by remember { mutableStateOf(false) }
    var amplitude by remember { mutableFloatStateOf(0f) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<SttResult?>(null) }
    var status by remember { mutableStateOf<String?>(null) }

    fun sendClip(file: File) {
        scope.launch {
            busy = true
            status = "Sending audio to Saaras ($model / $mode)..."
            apiClient.speechToText(
                audioFile = file,
                model = model,
                mode = mode,
                languageCode = language
            ).onSuccess { res ->
                result = res
                status = "Completed in ${res.latencyMs} ms"
            }.onFailure { err ->
                status = err.message ?: "Saaras request failed"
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
        val file = File(context.cacheDir, "saaras_test.wav")
        scope.launch {
            isRecording = true
            status = "Recording 16kHz WAV..."
            val rec = recorder.recordToFile(file) { amplitude = it }
            isRecording = false
            rec.onSuccess { sendClip(it) }
                .onFailure { status = it.message }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) toggleRecording() else status = "Microphone permission required."
    }

    fun runSyntheticSample() {
        scope.launch {
            busy = true
            status = "Generating sample Kannada WAV via Bulbul, then testing Saaras..."
            val tts = apiClient.textToSpeech(
                text = "ನಮಸ್ಕಾರ, ನಾನು ಬೆಂಗಳೂರಿನ ಇಂದಿರಾನಗರ ಹತ್ರ ಇದ್ದೀನಿ.",
                languageCode = "kn-IN",
                model = "bulbul:v3",
                speaker = "shubh"
            )
            tts.onSuccess { clip ->
                val sampleFile = File(context.cacheDir, "saaras_sample.wav")
                sampleFile.writeBytes(Base64.decode(clip.base64Wav, Base64.DEFAULT))
                sendClip(sampleFile)
            }.onFailure { err ->
                busy = false
                status = err.message
            }
        }
    }

    SwalpaPatternBackground {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        MinimalTopBar(title = "Saaras STT", onBack = onBack)
        Spacer(modifier = Modifier.height(6.dp))
        EyebrowLabel("Speech-to-Text · Translation")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Speech-to-text and speech translation in Indian languages.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(14.dp))
        SolidCard(contentPadding = PaddingValues(14.dp)) {
            Text("Model", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("saaras:v4", "saaras:v3"),
                selected = model,
                onSelect = { model = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Mode", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("transcribe", "translate", "codemix", "translit", "verbatim"),
                selected = mode,
                onSelect = { mode = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Language", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("auto", "kn-IN", "hi-IN", "ta-IN", "te-IN", "ml-IN", "en-IN"),
                selected = language,
                onSelect = { language = it }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        SolidCard(contentPadding = PaddingValues(20.dp)) {
            RecordMicButton(
                isRecording = isRecording,
                amplitude = amplitude,
                label = if (isRecording) "Tap to stop & transcribe" else "Tap to record speech",
                onClick = {
                    val ok = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (ok) toggleRecording() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        SecondaryPillButton(
            text = "Run sample Kannada audio test",
            icon = Icons.Rounded.AutoAwesome,
            enabled = !busy && !isRecording,
            onClick = ::runSyntheticSample
        )

        status?.let {
            Spacer(modifier = Modifier.height(10.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Violet))
        }

        result?.let { res ->
            Spacer(modifier = Modifier.height(14.dp))
            SolidCard(
                containerColor = SwalpaColors.JadeLight,
                borderColor = SwalpaColors.Jade,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    "TRANSCRIPT (${res.languageCode ?: language})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwalpaColors.Jade
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    res.transcript.ifBlank { "(empty transcript)" },
                    fontSize = 17.sp,
                    lineHeight = 25.sp,
                    color = SwalpaColors.Ink,
                    fontWeight = FontWeight.Medium
                )
                res.requestId?.let { id ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Request ID: $id", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
    }
}
