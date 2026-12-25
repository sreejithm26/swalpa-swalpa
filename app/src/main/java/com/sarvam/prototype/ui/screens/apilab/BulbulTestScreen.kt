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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.ui.unit.dp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SmallSolidChipButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch

@Composable
fun BulbulTestScreen(
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var model by remember { mutableStateOf("bulbul:v3") }
    var language by remember { mutableStateOf("kn-IN") }
    var speaker by remember { mutableStateOf("shubh") }
    var pace by remember { mutableFloatStateOf(1.0f) }
    var text by remember { mutableStateOf("ನಮಸ್ಕಾರ, ಬೆಂಗಳೂರಿಗೆ ಸ್ವಾಗತ.") }
    var busy by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    fun synthesizeAndPlay() {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        scope.launch {
            busy = true
            status = "Synthesizing speech via $model ($speaker)..."
            apiClient.textToSpeech(
                text = trimmed,
                languageCode = language,
                model = model,
                speaker = speaker,
                pace = pace
            ).onSuccess { res ->
                status = "Generated in ${res.latencyMs} ms"
                audioPlayer.playBase64Wav(
                    base64Audio = res.base64Wav,
                    onStart = { isPlaying = true },
                    onComplete = { isPlaying = false },
                    onError = { msg ->
                        isPlaying = false
                        status = msg
                    }
                )
            }.onFailure { err ->
                status = err.message ?: "Bulbul TTS failed"
            }
            busy = false
        }
    }

    SwalpaPatternBackground {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        MinimalTopBar(title = "Bulbul TTS", onBack = onBack)
        Spacer(modifier = Modifier.height(6.dp))
        EyebrowLabel("Text-to-Speech · 11 Languages")
        Spacer(modifier = Modifier.height(4.dp))
        Text("Natural text-to-speech in Indian languages.", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallSolidChipButton(
                label = "Kannada",
                backgroundColor = SwalpaColors.JadeLight,
                contentColor = SwalpaColors.Jade,
                onClick = {
                    language = "kn-IN"
                    text = "ನಮಸ್ಕಾರ, ನಾನು ಗೇಟ್ ಎರಡರ ಹತ್ರ ಇದ್ದೀನಿ."
                }
            )
            SmallSolidChipButton(
                label = "Hindi",
                onClick = {
                    language = "hi-IN"
                    text = "नमस्ते! सर्वम एआई में आपका स्वागत है।"
                }
            )
            SmallSolidChipButton(
                label = "Tamil",
                onClick = {
                    language = "ta-IN"
                    text = "வணக்கம், நீங்கள் எப்படி இருக்கிறீர்கள்?"
                }
            )
            SmallSolidChipButton(
                label = "English-IN",
                onClick = {
                    language = "en-IN"
                    text = "Welcome to Bengaluru! Please drop me near the metro."
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            label = { Text("Text to speak") },
            minLines = 3,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SwalpaColors.Surface,
                unfocusedContainerColor = SwalpaColors.Surface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        SolidCard(contentPadding = PaddingValues(14.dp)) {
            Text("Model", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("bulbul:v3", "bulbul:v4-flash"),
                selected = model,
                onSelect = { model = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Language", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = BengaluruPhraseCatalog.supportedLanguages.map { it.code },
                selected = language,
                onSelect = { language = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Speaker", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = BengaluruPhraseCatalog.bulbulSpeakers,
                selected = speaker,
                onSelect = { speaker = it }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Pace", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(6.dp))
            MinimalChipGroup(
                options = listOf("0.8", "1.0", "1.2"),
                selected = pace.toString(),
                labelMapper = { "${it}x" },
                onSelect = { pace = it.toFloatOrNull() ?: 1.0f }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        BoldVioletButton(
            text = if (busy) "Synthesizing..." else "Synthesize & Play",
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            enabled = !busy && text.isNotBlank(),
            onClick = ::synthesizeAndPlay
        )

        if (isPlaying) {
            Spacer(modifier = Modifier.height(8.dp))
            SecondaryPillButton(
                text = "Stop playback",
                icon = Icons.Rounded.Stop,
                onClick = {
                    audioPlayer.stop()
                    isPlaying = false
                }
            )
        }

        status?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Violet))
        }
    }
    }
}
