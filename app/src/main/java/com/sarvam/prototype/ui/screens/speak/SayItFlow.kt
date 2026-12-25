package com.sarvam.prototype.ui.screens.speak

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.audio.WavAudioRecorder
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.KannadaPhraseDisplayCard
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SayItFlowScreen(
    initialSituation: String,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    savedPhrases: List<SavedPhrase>,
    onToggleSave: (SavedPhrase) -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit,
    onListenReply: () -> Unit,
    onAwardXp: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { WavAudioRecorder() }

    var situation by remember { mutableStateOf(initialSituation) }
    var englishInput by remember { mutableStateOf("I'm near Gate 2.") }
    var activePhrase by remember {
        mutableStateOf(
            BengaluruPhraseCatalog.defaultSavedPhrases.firstOrNull { it.situation == initialSituation }
                ?: BengaluruPhraseCatalog.defaultSavedPhrases.first()
        )
    }
    var loading by remember { mutableStateOf(false) }
    var isDictating by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val mightHear = BengaluruPhraseCatalog.youMightHearFor(situation)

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
                    ?: "Tap Play aloud to hear pronunciation"
                activePhrase = SavedPhrase(
                    id = "custom_${System.currentTimeMillis()}",
                    situation = situation,
                    english = trimmed,
                    kannada = res.translatedText,
                    roman = roman
                )
                onAwardXp(10, situation)
                statusMessage = "+10 XP · Translated via Sarvam Mayura (${res.latencyMs} ms)"
            }.onFailure { err ->
                statusMessage = err.message ?: "Translation failed"
            }
            loading = false
        }
    }

    fun playKannada(kannadaText: String, pace: Float = 1.0f) {
        scope.launch {
            statusMessage = null
            apiClient.textToSpeech(
                text = kannadaText,
                languageCode = "kn-IN",
                model = "bulbul:v3",
                speaker = "shubh",
                pace = pace
            ).onSuccess { res ->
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

    fun toggleDictation() {
        if (isDictating) {
            recorder.stop()
            isDictating = false
            return
        }
        val audioFile = File(context.cacheDir, "say_it_dictate.wav")
        scope.launch {
            isDictating = true
            statusMessage = "Listening... tap mic again to finish dictation"
            val rec = recorder.recordToFile(audioFile)
            isDictating = false
            rec.onSuccess { wav ->
                loading = true
                statusMessage = "Polishing with Sarvam Dictate..."
                val dictated = apiClient.dictate(
                    audioFile = wav,
                    model = "dictate-v1",
                    languageCode = "en-IN",
                    context = "Short English request to translate into Bengaluru Kannada."
                )
                val cleanText = dictated.getOrNull()?.cleanText?.takeIf { it.isNotBlank() }
                    ?: apiClient.speechToText(wav, model = "saaras:v4", mode = "transcribe")
                        .getOrNull()?.transcript
                loading = false
                if (!cleanText.isNullOrBlank()) {
                    englishInput = cleanText
                    translateToKannada(cleanText)
                } else {
                    statusMessage = "Didn't catch speech. Try again or type."
                }
            }.onFailure { err ->
                statusMessage = err.message ?: "Mic error"
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) toggleDictation() else statusMessage = "Microphone permission needed to dictate."
    }

    SwalpaPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            MinimalTopBar(
                title = "Say it",
                onBack = onBack,
                trailingAction = { XpRewardBadge("+10 XP") }
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = buildAnnotatedString {
                    append("What do you want\n")
                    withStyle(SpanStyle(color = Color(0xFFF669A8))) {
                        append("to say?")
                    }
                },
                color = Color(0xFF141417),
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Speak or type a short request in English.",
                color = Color(0xFF7B7A85),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(14.dp))
            EyebrowLabel("Your situation")
            Spacer(modifier = Modifier.height(8.dp))
            MinimalChipGroup(
                options = BengaluruPhraseCatalog.situations,
                selected = situation,
                onSelect = { situation = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Input card with inline mic dictation button (Screen 05)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(if (isDictating) 2.dp else 1.dp, if (isDictating) Color(0xFFF669A8) else Color(0xFFE7E6EE))
            ) {
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    OutlinedTextField(
                        value = englishInput,
                        onValueChange = { englishInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        placeholder = { Text("e.g., Please drop me near Indiranagar metro") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        minLines = 2
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isDictating) "Dictating... tap mic to stop" else "Tap the mic to dictate",
                            color = if (isDictating) Color(0xFFD6286B) else Color(0xFF7B7A85),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isDictating) Color(0xFFF669A8) else Color(0xFF141417))
                                .clickable {
                                    val ok = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (ok) toggleDictation()
                                    else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDictating) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = "Dictate",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            BoldVioletButton(
                text = if (loading) "Translating..." else "Get Kannada",
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                enabled = !loading && !isDictating && englishInput.isNotBlank(),
                onClick = { translateToKannada(englishInput) }
            )

            if (loading) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Calling Sarvam Mayura + Transliterate...", style = MaterialTheme.typography.bodyMedium)
                }
            }

            statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(msg, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Violet, fontWeight = FontWeight.SemiBold))
            }

            Spacer(modifier = Modifier.height(18.dp))

            KannadaPhraseDisplayCard(
                phrase = activePhrase,
                isPlaying = isPlaying,
                isSaved = savedPhrases.any { it.kannada == activePhrase.kannada },
                onPlayNormal = { playKannada(activePhrase.kannada, 1.0f) },
                onPlaySlow = { playKannada(activePhrase.kannada, 0.78f) },
                onShowFullscreen = { onShowFullscreen(activePhrase) },
                onToggleSave = { onToggleSave(activePhrase) }
            )

            // Screen 06: "YOU MIGHT HEAR" + "Listen to a reply"
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "YOU MIGHT HEAR",
                style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF7B7A85))
            )
            Spacer(modifier = Modifier.height(8.dp))
            SolidCard(
                onClick = { playKannada(mightHear.kannada) },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFB5F2D6)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play", tint = Color(0xFF141417))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mightHear.roman, color = Color(0xFF141417), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(mightHear.english, color = Color(0xFF7B7A85), fontSize = 13.sp)
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF7B7A85))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            SecondaryPillButton(
                text = "Listen to a reply",
                icon = Icons.Rounded.Mic,
                onClick = onListenReply
            )

            Spacer(modifier = Modifier.height(20.dp))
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
                                Text(item.kannada, fontSize = 15.sp, color = SwalpaColors.Jade, fontWeight = FontWeight.SemiBold)
                                Text(item.roman, style = MaterialTheme.typography.bodyMedium)
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFBEAFFF),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = "Select",
                                    tint = Color(0xFF141417),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
