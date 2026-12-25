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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.sarvam.prototype.data.DictateResult
import com.sarvam.prototype.data.SarvamApiClient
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
fun DictateTestScreen(
    apiClient: SarvamApiClient,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { WavAudioRecorder() }

    var language by remember { mutableStateOf("en-IN") }
    var mode by remember { mutableStateOf("transcribe") }
    var contextNote by remember { mutableStateOf("Writing a quick Bengaluru delivery instruction note.") }
    var vocabularyText by remember { mutableStateOf("Sarvam, Indiranagar, Koramangala, Swalpa") }
    var stylePreset by remember { mutableStateOf("Clean prose") }

    var isRecording by remember { mutableStateOf(false) }
    var amplitude by remember { mutableFloatStateOf(0f) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<DictateResult?>(null) }
    var status by remember { mutableStateOf<String?>(null) }

    fun sendToDictate(file: File) {
        scope.launch {
            busy = true
            status = "Polishing dictation via /v2/dictate..."
            val vocab = vocabularyText.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            apiClient.dictate(
                audioFile = file,
                model = "dictate-v1",
                languageCode = language,
                mode = mode,
                context = contextNote.takeIf { it.isNotBlank() },
                vocabularyTerms = vocab,
                style = stylePreset
            ).onSuccess { res ->
                result = res
                status = "Done in ${res.latencyMs} ms"
            }.onFailure { err ->
                status = err.message ?: "Dictate request failed"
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
        val file = File(context.cacheDir, "dictate_clip.wav")
        scope.launch {
            isRecording = true
            status = "Recording live speech..."
            val rec = recorder.recordToFile(file) { amplitude = it }
            isRecording = false
            rec.onSuccess { sendToDictate(it) }
                .onFailure { status = it.message }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) toggleRecording() else status = "Microphone permission required."
    }

    fun runSampleDictation() {
        scope.launch {
            busy = true
            status = "Generating sample speech with fillers, then testing Dictate..."
            val tts = apiClient.textToSpeech(
                text = "Um, actually wait, please tell the rider to wait near Indiranagar gate two, oh sorry gate three, for five minutes.",
                languageCode = "en-IN",
                model = "bulbul:v3",
                speaker = "shubh"
            )
            tts.onSuccess { clip ->
                val sampleFile = File(context.cacheDir, "dictate_sample.wav")
                sampleFile.writeBytes(Base64.decode(clip.base64Wav, Base64.DEFAULT))
                sendToDictate(sampleFile)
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
        MinimalTopBar(title = "Dictate v2", onBack = onBack)
        Spacer(modifier = Modifier.height(6.dp))
        EyebrowLabel("Dictation · Clean Text")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Dictation: speech to clean text, live or from long recordings.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(14.dp))
        SolidCard(contentPadding = PaddingValues(14.dp)) {
            Text("Language", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("auto", "en-IN", "hi-IN", "kn-IN", "ta-IN"),
                selected = language,
                onSelect = { language = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Mode", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("transcribe", "codemix", "translit"),
                selected = mode,
                onSelect = { mode = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Output style", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("Clean prose", "Bullet list", "Formal message"),
                selected = stylePreset,
                onSelect = { stylePreset = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = contextNote,
                onValueChange = { contextNote = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                label = { Text("Context (optional)") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SwalpaColors.Background,
                    unfocusedContainerColor = SwalpaColors.Background
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = vocabularyText,
                onValueChange = { vocabularyText = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                label = { Text("Vocabulary keyterms (comma separated)") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SwalpaColors.Background,
                    unfocusedContainerColor = SwalpaColors.Background
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        SolidCard(contentPadding = PaddingValues(20.dp)) {
            RecordMicButton(
                isRecording = isRecording,
                amplitude = amplitude,
                label = if (isRecording) "Tap to finish dictation" else "Tap to dictate speech",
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
            text = "Run sample self-correction clip",
            icon = Icons.Rounded.AutoAwesome,
            enabled = !busy && !isRecording,
            onClick = ::runSampleDictation
        )

        status?.let {
            Spacer(modifier = Modifier.height(8.dp))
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
                    "CLEANED DICTATION TEXT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwalpaColors.Jade
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    res.cleanText.ifBlank { "(empty)" },
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    color = SwalpaColors.Ink,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            SolidCard(
                containerColor = SwalpaColors.SurfaceMuted,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    "RAW TRANSCRIPT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwalpaColors.SecondaryInk
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    res.rawTranscript.ifBlank { "(empty)" },
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Words: ${res.words ?: "-"} · Duration: ${res.audioDurationSec?.let { "%.1fs".format(it) } ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
    }
}
