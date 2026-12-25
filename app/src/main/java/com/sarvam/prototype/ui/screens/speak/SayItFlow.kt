package com.sarvam.prototype.ui.screens.speak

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.KannadaPhraseDisplayCard
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.PrimaryPillButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch

@Composable
fun SayItFlowScreen(
    initialSituation: String,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    savedPhrases: List<SavedPhrase>,
    onToggleSave: (SavedPhrase) -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var situation by remember { mutableStateOf(initialSituation) }
    var englishInput by remember { mutableStateOf("I'm near Gate 2.") }
    var activePhrase by remember {
        mutableStateOf(
            BengaluruPhraseCatalog.defaultSavedPhrases.firstOrNull { it.situation == initialSituation }
                ?: BengaluruPhraseCatalog.defaultSavedPhrases.first()
        )
    }
    var loading by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun translateToKannada(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return
        scope.launch {
            loading = true
            statusMessage = null
            val translated = apiClient.translate(
                input = trimmed,
                sourceLanguageCode = "en-IN",
                targetLanguageCode = "kn-IN",
                model = "mayura:v1",
                mode = "modern-colloquial"
            )
            translated.onSuccess { res ->
                val romanRes = apiClient.transliterate(
                    input = res.translatedText,
                    sourceLanguageCode = "kn-IN",
                    targetLanguageCode = "en-IN"
                )
                val roman = romanRes.getOrNull()?.transliteratedText?.ifBlank { null }
                    ?: "Tap Play to hear pronunciation"
                activePhrase = SavedPhrase(
                    id = "custom_${System.currentTimeMillis()}",
                    situation = situation,
                    english = trimmed,
                    kannada = res.translatedText,
                    roman = roman
                )
                statusMessage = "Translated via Sarvam Mayura (${res.latencyMs} ms)"
            }.onFailure { err ->
                statusMessage = err.message ?: "Translation failed"
            }
            loading = false
        }
    }

    fun playKannada(phrase: SavedPhrase, pace: Float) {
        scope.launch {
            statusMessage = null
            val tts = apiClient.textToSpeech(
                text = phrase.kannada,
                languageCode = "kn-IN",
                model = "bulbul:v3",
                speaker = "shubh",
                pace = pace
            )
            tts.onSuccess { res ->
                audioPlayer.playBase64Wav(
                    base64Audio = res.base64Wav,
                    onStart = { isPlaying = true },
                    onComplete = { isPlaying = false },
                    onError = { msg ->
                        isPlaying = false
                        statusMessage = msg
                    }
                )
            }.onFailure { err ->
                statusMessage = err.message ?: "Bulbul TTS failed"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        MinimalTopBar(title = "Say it", onBack = onBack)

        Spacer(modifier = Modifier.height(10.dp))
        Text("What do you want to say?", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Type in English or pick a quick Bengaluru phrase.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(14.dp))
        MinimalChipGroup(
            options = BengaluruPhraseCatalog.situations,
            selected = situation,
            onSelect = { situation = it }
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = englishInput,
            onValueChange = { englishInput = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            placeholder = { Text("e.g., Please drop me near Indiranagar metro") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SwalpaColors.Surface,
                unfocusedContainerColor = SwalpaColors.Surface,
                focusedBorderColor = SwalpaColors.Violet,
                unfocusedBorderColor = SwalpaColors.Border
            ),
            minLines = 2
        )

        Spacer(modifier = Modifier.height(10.dp))

        PrimaryPillButton(
            text = if (loading) "Translating..." else "Get Kannada",
            icon = Icons.Rounded.AutoAwesome,
            enabled = !loading && englishInput.isNotBlank(),
            onClick = { translateToKannada(englishInput) }
        )

        if (loading) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.height(18.dp).width(18.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Calling Mayura + Transliterate...", style = MaterialTheme.typography.bodyMedium)
            }
        }

        statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(msg, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Violet))
        }

        Spacer(modifier = Modifier.height(16.dp))

        KannadaPhraseDisplayCard(
            phrase = activePhrase,
            isPlaying = isPlaying,
            isSaved = savedPhrases.any { it.kannada == activePhrase.kannada },
            onPlayNormal = { playKannada(activePhrase, 1.0f) },
            onPlaySlow = { playKannada(activePhrase, 0.78f) },
            onShowFullscreen = { onShowFullscreen(activePhrase) },
            onToggleSave = { onToggleSave(activePhrase) }
        )

        Spacer(modifier = Modifier.height(22.dp))
        Text("Quick phrases ($situation)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(10.dp))

        val filtered = BengaluruPhraseCatalog.defaultSavedPhrases.filter { it.situation == situation }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filtered.forEach { item ->
                SolidCard(
                    onClick = {
                        activePhrase = item
                        englishInput = item.english
                    },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.english, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                item.kannada,
                                fontSize = 15.sp,
                                color = SwalpaColors.Jade
                            )
                            Text(item.roman, style = MaterialTheme.typography.bodyMedium)
                        }
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = "Select",
                            tint = SwalpaColors.Violet
                        )
                    }
                }
            }
        }
    }
}
