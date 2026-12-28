package com.sarvam.prototype.ui.screens.speak

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun SayItFlowScreen(
    initialSituation: String,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    savedPhrases: List<SavedPhrase>,
    onToggleSave: (SavedPhrase) -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit,
    onListenReply: (SavedPhrase?, Boolean) -> Unit,
    onBack: () -> Unit,
    firstPhrase: SavedPhrase? = null
) {
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    var english by rememberSaveable { mutableStateOf(true) }
    var input by rememberSaveable { mutableStateOf(firstPhrase?.english.orEmpty()) }
    var phrase by rememberSaveable { mutableStateOf(firstPhrase) }
    var waiting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val examples = remember(initialSituation) {
        if (initialSituation == "General") BengaluruPhraseCatalog.askAgainPhrases
        else BengaluruPhraseCatalog.defaultSavedPhrases.filter { it.situation == initialSituation }
    }

    fun translate(value: String) {
        if (waiting || value.isBlank()) return
        focus.clearFocus()
        input = value
        error = null
        waiting = true
        scope.launch {
            try {
                val translated = apiClient.translatePhrase(value, english, initialSituation)
                phrase = translated
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.userMessage()
            } finally {
                waiting = false
            }
        }
    }
    val speech = rememberSpeechControls(apiClient, audioPlayer) { _, text ->
        phrase = null
        translate(text)
    }
    val listening = speech.recording != null
    val busy = waiting || speech.transcribing || listening
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MinimalTopBar("Translate", onBack) {
            TextButton(enabled = !busy, onClick = { onListenReply(phrase, english) }) { Text("Live talk") }
        }
        val keyboard = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        if (phrase == null && !keyboard && !busy) {
            CityBanner(if (english) "Speak or type" else "Kannada to English",
                if (english) "What would you like to say?" else "What did you hear?",
                fill = if (english) Mango else Sky)
        }
        Row(Modifier.fillMaxWidth().background(Color(0xFFF3F1F9), RoundedCornerShape(16.dp)).padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly) {
            Text(if (english) "Auto-detect" else "Kannada", fontWeight = FontWeight.Bold)
            FilledIconButton(colors = IconButtonDefaults.filledIconButtonColors(containerColor = TrailInk, contentColor = Color.White), enabled = !busy, onClick = {
                speech.silence()
                speech.error = null
                error = null
                english = !english
                input = phrase?.let { if (english) it.english else it.kannada } ?: input
                phrase = null
            }) { Icon(Icons.Rounded.SwapHoriz, "Swap languages") }
            Text(if (english) "Kannada" else "English", fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(
            value = input,
            onValueChange = { input = it; phrase = null; error = null; speech.error = null },
            modifier = Modifier.fillMaxWidth(), enabled = !busy, minLines = if (phrase != null || keyboard) 1 else 3, maxLines = 6,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = TrailInk),
            placeholder = { Text(if (english) "Type a phrase in English" else "Type Kannada or spell it in English") },
            trailingIcon = {
                if (input.isNotEmpty() && !busy) IconButton(onClick = {
                    input = ""
                    phrase = null
                    error = null
                    speech.silence()
                }) { Icon(Icons.Rounded.Close, "Clear") }
            }
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilledIconButton(
                modifier = Modifier.size(54.dp).trailCard(if (listening) Color(0xFFFFB3B0) else Mango, 16.dp), shape = RoundedCornerShape(16.dp), enabled = !waiting && !speech.transcribing,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (listening) Color(0xFFFFB3B0) else Color(0xFFFFC15A), contentColor = Color.Black),
                onClick = {
                    focus.clearFocus()
                    error = null
                    speech.toggle(if (english) SpeechInput.Auto else SpeechInput.Kannada)
                }
            ) { Icon(if (listening) Icons.Rounded.Stop else Icons.Rounded.Mic, if (listening) "Stop" else "Speak") }
            PrimaryPillButton(
                when {
                    listening -> "Listening… tap stop"
                    speech.transcribing -> "Processing speech…"
                    waiting -> "Translating…"
                    phrase != null -> "New translation"
                    else -> if (english) "Get Kannada" else "Get English"
                },
                onClick = {
                    speech.silence()
                    if (phrase == null) translate(input)
                    else { input = ""; phrase = null; speech.error = null }
                },
                enabled = !busy && input.isNotBlank(),
                modifier = Modifier.weight(1f)
            )
        }
        (error ?: speech.error)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        val result = phrase
        if (result != null) {
            KannadaPhraseDisplayCard(
                result, speech.playing, savedPhrases.any { it.kannada == result.kannada },
                showEnglishFirst = !english,
                onPlayNormal = { if (english) speech.play(result.kannada) else speech.play(result.english, "en-IN") },
                onPlaySlow = { if (english) speech.play(result.kannada, pace = .78f) else speech.play(result.english, "en-IN", .78f) },
                onShowFullscreen = { speech.silence(); onShowFullscreen(result) },
                onToggleSave = { onToggleSave(result) }
            )
            PrimaryPillButton("Continue in live talk", { onListenReply(result, english) })
            if (initialSituation in BengaluruPhraseCatalog.situations) {
                val reply = BengaluruPhraseCatalog.youMightHearFor(initialSituation)
                EyebrowLabel("You might hear")
                Text("${reply.roman} · ${reply.english}")
            }
        } else if (!busy) {
            EyebrowLabel("Quick phrases", color = Iris)
            examples.forEach { option ->
                Row(Modifier.fillMaxWidth().trailCard(edge = Outline, radius = 14.dp, depth = 2.dp).clickable {
                    input = if (english) option.english else option.kannada
                    phrase = option
                    error = null
                    focus.clearFocus()
                }.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (english) option.english else option.kannada, fontWeight = FontWeight.Bold)
                        Text(option.roman, fontSize = 14.sp, color = Color.DarkGray)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = Iris)
                }
            }
        }
    }
}
