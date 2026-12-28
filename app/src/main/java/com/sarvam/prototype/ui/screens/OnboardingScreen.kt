package com.sarvam.prototype.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.R
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.data.translatePhrase
import com.sarvam.prototype.data.userMessage
import com.sarvam.prototype.ui.components.*
import com.sarvam.prototype.ui.screens.speak.PixelIcon
import com.sarvam.prototype.ui.screens.speak.SpeechInput
import com.sarvam.prototype.ui.screens.speak.rememberSpeechControls
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun OnboardingScreen(
    destination: EntryPoint,
    api: SarvamApiClient,
    player: AudioPlayer,
    onBack: () -> Unit,
    onContinue: (SavedPhrase?) -> Unit
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    var result by rememberSaveable { mutableStateOf<SavedPhrase?>(null) }
    var translating by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val speech = rememberSpeechControls(api, player) { _, meaning ->
        translating = true
        scope.launch {
            try {
                result = api.translatePhrase(meaning, fromEnglish = true, situation = "General", cacheResult = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.userMessage()
            } finally {
                translating = false
            }
        }
    }
    val recording = speech.recording != null
    val processing = speech.transcribing || translating
    val example = remember { BengaluruPhraseCatalog.defaultSavedPhrases.first { it.id == "p_where_metro" } }
    val phrase = result ?: example
    val next = when (destination) {
        EntryPoint.HOME -> "Go to Home"
        EntryPoint.LEARN -> "Start learning"
        EntryPoint.TRANSLATE -> "Open Translate"
        EntryPoint.LIVE -> "Open Live talk"
    }
    Box(Modifier.fillMaxSize().background(Color(0xFFFFFAF3)).safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 460.dp).fillMaxSize().padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TrailInk) }
                Spacer(Modifier.weight(1f))
                SaMark(Modifier.size(30.dp))
                Spacer(Modifier.width(8.dp))
                Text("Swalpa", color = TrailInk, fontWeight = FontWeight.Black, fontSize = 21.sp)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(48.dp))
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                CityBanner("Your first phrase", "Say it your way", fill = Mint)
                Text("Tap the mic and speak naturally. Pause to see your phrase in Kannada.",
                    color = TrailInk, fontSize = 17.sp, lineHeight = 24.sp)
                Column(Modifier.fillMaxWidth().trailCard().padding(18.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PixelIcon(if (result == null) R.drawable.home_metro else R.drawable.home_mic, 50.dp)
                        Column(Modifier.weight(1f)) {
                            EyebrowLabel(if (result == null) "Example" else "Your phrase", color = Iris)
                            Text(phrase.english, color = TrailInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Outline)
                    Text(phrase.kannada, color = TrailInk, fontWeight = FontWeight.Bold, fontSize = 23.sp, lineHeight = 34.sp)
                    if (phrase.roman.isNotBlank()) {
                        Text(phrase.roman, color = Iris, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    TrailButton(if (speech.playing) "Stop audio" else "Hear it in Kannada",
                        { if (speech.playing) speech.silence() else speech.play(phrase.kannada) },
                        Modifier.fillMaxWidth(),
                        if (speech.playing) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        enabled = !recording && !processing, fill = Lilac, compact = true)
                }
                TrailButton(
                    when {
                        recording -> "Listening… tap to stop"
                        processing -> "Translating…"
                        result != null -> "Try another phrase"
                        else -> "Try the mic"
                    },
                    onClick = {
                        if (!recording) result = null
                        error = null
                        speech.error = null
                        speech.toggle(SpeechInput.Auto)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    icon = if (recording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    enabled = !processing, fill = if (recording) Color(0xFFFFADA2) else Mango
                )
                val problem = error ?: speech.error
                if (problem != null) {
                    Text(problem, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                } else {
                    Text(if (api.hosted != null) "Optional. Swalpa sends voice clips to Sarvam for translation."
                        else if (api.hasKey()) "Optional. Voice clips go to Sarvam for translation."
                        else "For voice and audio, add your Sarvam key in Home → Preferences.",
                        fontSize = 13.sp, lineHeight = 18.sp, color = Color(0xFF574C68))
                }
                Spacer(Modifier.height(2.dp))
            }
            TrailButton(next, { onContinue(result) }, Modifier.fillMaxWidth().padding(vertical = 16.dp),
                Icons.AutoMirrored.Rounded.ArrowForward, fill = TrailInk)
        }
    }
}
