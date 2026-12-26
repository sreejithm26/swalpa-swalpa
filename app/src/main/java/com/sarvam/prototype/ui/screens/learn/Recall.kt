package com.sarvam.prototype.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.*
import com.sarvam.prototype.ui.screens.speak.*

private fun String.spokenKey() = lowercase().replace(Regex("[^\\p{L}\\p{M}\\p{N}]"), "")
    .replace("aa", "a").replace("ee", "i").replace("oo", "u")

private fun matches(input: String, p: SavedPhrase, voice: Boolean): Boolean {
    val key = input.spokenKey().map { if (it.isDigit()) it.digitToInt().digitToChar() else it }.joinToString("")
    val numericLabel = listOf("Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven",
        "Eight", "Nine", "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen",
        "Sixteen", "Seventeen", "Eighteen", "Nineteen", "Twenty").indexOf(p.english)
    val value = if (numericLabel >= 0) numericLabel else when (p.english) {
        "Thirty" -> 30
        "Forty" -> 40
        "Fifty" -> 50
        "Sixty" -> 60
        "Seventy" -> 70
        "Eighty" -> 80
        "Ninety" -> 90
        "One hundred" -> 100
        else -> p.english.toIntOrNull()
    }
    if (key.isBlank()) return false
    return key == p.kannada.spokenKey() || key == p.roman.spokenKey() ||
        (voice && p.situation == "Money" && p.english.startsWith("₹") &&
            key.removeSuffix("ರೂಪಾಯಿ") == p.english.spokenKey()) ||
        (voice && p.situation == "Counting" && value != null && key.toIntOrNull() == value)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BuildPhrase(target: SavedPhrase, next: () -> Unit) {
    val roman = LocalReading.current == ReadingMode.ROMAN && target.roman.contains(' ')
    val words = (if (roman) target.roman else target.kannada).trimEnd('.', '?', '!').split(' ')
    val order = rememberSaveable(target.id) {
        words.indices.shuffled().let { if (it == words.indices.toList()) it.reversed() else it }.toIntArray()
    }
    var picked by rememberSaveable(target.id) { mutableStateOf(intArrayOf()) }
    val sentence = picked.map { words[it] }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PromptCard("Put the words in order", target.english, Sky, TrailSprite.HIKER)
        Column(Modifier.fillMaxWidth().trailCard(Color(0xFFF4F1FF), edge = Outline).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(sentence.joinToString(" ").ifEmpty { "Tap a word to begin" }, fontSize = 19.sp,
                lineHeight = 27.sp, color = if (picked.isEmpty()) Color(0xFF625B77) else TrailInk)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                words.indices.forEach { index ->
                    Box(Modifier.weight(1f).height(5.dp).background(if (index < picked.size) Iris else Outline, RoundedCornerShape(4.dp)))
                }
            }
        }
        EyebrowLabel("Word bank", color = Iris)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            order.forEach { i ->
                TrailButton(words[i], { picked += i }, enabled = i !in picked, fill = Mango)
            }
        }
        if (sentence == words) {
            TrailFeedback(true, "That’s the right order!")
            PrimaryPillButton("Try from memory", next)
        } else {
            if (sentence.size == words.size) TrailFeedback(false, "Try the order you heard in the lesson.")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TrailButton("Undo", { picked = picked.dropLast(1).toIntArray() }, Modifier.weight(1f),
                    enabled = picked.isNotEmpty(), fill = Color.White, compact = true)
                TrailButton("Start over", { picked = intArrayOf() }, Modifier.weight(1f),
                    enabled = picked.isNotEmpty(), fill = Color.White, compact = true)
            }
            TextButton(onClick = next, modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)) {
                Text("Try from memory", color = Iris, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun Recall(
    phrase: SavedPhrase, api: SarvamApiClient, player: AudioPlayer,
    onResult: (Boolean) -> Unit, nextLabel: String, next: () -> Unit
) {
    val study = LocalStudy.current
    val focus = LocalFocusManager.current
    var draft by rememberSaveable(phrase.id) { mutableStateOf("") }
    var checked by rememberSaveable(phrase.id) { mutableStateOf<String?>(null) }
    var aided by rememberSaveable(phrase.id) { mutableStateOf(false) }
    var correct by rememberSaveable(phrase.id) { mutableStateOf(false) }
    var counted by rememberSaveable(phrase.id) { mutableStateOf(false) }
    fun assess(text: String, voice: Boolean) {
        checked = text
        correct = matches(text, phrase, voice)
        if (voice) {
            study.log("speaking")
            if (correct) study.log("spokenMatches")
        }
        if (!counted) {
            counted = true
            onResult(correct && !aided)
        }
        if (!correct) aided = true
        focus.clearFocus()
    }
    val speech = rememberSpeechControls(api, player) { _, text -> draft = text; assess(text, true) }
    val active = speech.recording != null
    val busy = active || speech.transcribing
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (checked == null) {
            CityBanner("Say this in Kannada", phrase.english, fill = Mango)
            PrimaryPillButton(when {
                active -> "Listening… tap to stop"
                speech.transcribing -> "Checking your words…"
                else -> "Speak in Kannada"
            }, {
                focus.clearFocus()
                speech.toggle(SpeechInput.Kannada)
            }, icon = if (active) Icons.Rounded.Stop else Icons.Rounded.Mic, enabled = !speech.transcribing)
            speech.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                HorizontalDivider(Modifier.weight(1f), color = Outline)
                EyebrowLabel("Or type your answer")
                HorizontalDivider(Modifier.weight(1f), color = Outline)
            }
            OutlinedTextField(draft, { draft = it }, Modifier.fillMaxWidth(), enabled = !busy, minLines = 2, maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = TrailInk),
                placeholder = { Text("Kannada or Roman letters") }, shape = RoundedCornerShape(16.dp))
            PrimaryPillButton("Check answer", { assess(draft, false) }, enabled = !busy && draft.isNotBlank(), containerColor = Mint)
            TextButton(enabled = !busy, onClick = { aided = true; assess("", false) },
                modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)) {
                Text("Show answer", color = Iris, fontWeight = FontWeight.Bold)
            }
        } else {
            PromptCard("Say this in Kannada", phrase.english, Mango)
            if (!checked.isNullOrBlank()) Text("Your words · $checked", fontWeight = FontWeight.Bold)
            TrailFeedback(correct, when {
                correct && !aided -> "You got it!"
                correct -> "That matches. Try it again later without a hint."
                checked.isNullOrBlank() -> "Listen, then try saying it yourself."
                else -> "I got different words. Compare with the example below. Other ways to say it may also work."
            })
            Column(Modifier.fillMaxWidth().trailCard(Color(0xFFE2EBFF), edge = Outline).padding(16.dp)) {
                Reading(phrase.kannada, phrase.roman, phrase.english)
                Row {
                    TextButton(onClick = { speech.play(phrase.kannada) }) { Text("Listen") }
                    TextButton(onClick = { speech.play(phrase.kannada, pace = .78f) }) { Text("Slow") }
                }
                speech.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            Text("Feedback compares words. It doesn’t grade your accent.", fontSize = 13.sp, color = Color.DarkGray)
            PrimaryPillButton(nextLabel, { speech.silence(); next() })
            TextButton(onClick = { speech.silence(); checked = null; draft = ""; aided = true }) { Text("Try again") }
        }
    }
}
