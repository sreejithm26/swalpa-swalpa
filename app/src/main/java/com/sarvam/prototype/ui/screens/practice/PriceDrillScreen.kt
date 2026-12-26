package com.sarvam.prototype.ui.screens.practice

import androidx.compose.material.icons.Icons
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.*
import com.sarvam.prototype.ui.screens.speak.rememberSpeechControls

private fun price(n: Int): SavedPhrase {
    val (kn, roman) = when (n) {
        100 -> "ನೂರು" to "Nooru"
        in 101..199 -> numberWord(n - 100).let { "ನೂರ " + it.first to "Noora " + it.second.lowercase() }
        200 -> "ಇನ್ನೂರು" to "Innooru"
        500 -> "ಐನೂರು" to "Ainooru"
        else -> numberWord(n)
    }
    return SavedPhrase("price_$n", "Money", "₹$n", "$kn ರೂಪಾಯಿ", "$roman roopaayi")
}

private val amounts = listOf(
    listOf(20, 30, 40, 50, 70, 80, 90, 100),
    listOf(25, 35, 45, 55, 65, 75, 85, 95),
    listOf(120, 125, 135, 145, 150, 155, 175, 185, 200, 500)
)

@Composable
fun PriceDrillScreen(
    apiClient: SarvamApiClient, audioPlayer: AudioPlayer, onSavePair: (SavedPhrase) -> Unit,
    onAwardXp: (Int) -> Unit, onExit: () -> Unit
) {
    val study = LocalStudy.current
    var level by rememberSaveable { mutableIntStateOf((study.count("prices") / 4).coerceAtMost(2)) }
    var streak by rememberSaveable { mutableIntStateOf(0) }
    var round by rememberSaveable { mutableIntStateOf(0) }
    val stages = listOf("Tens", "Similar prices", "Larger fares")
    val speech = rememberSpeechControls(apiClient, audioPlayer) { _, _ -> }
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 20.dp, vertical = 10.dp)) {
        MinimalTopBar("Catch the price", onExit) { Text("$streak in a row", fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(10.dp))
        MinimalChipGroup(stages, stages[level], {
            speech.silence()
            level = stages.indexOf(it)
            streak = 0
        })
        key(round, level) {
            val options = rememberSaveable { amounts[level].shuffled().take(3).toIntArray() }
            val amount = rememberSaveable { options.random() }
            val phrase = price(amount)
            val context = when {
                level == 2 -> "Ask an auto driver about the fare."
                round % 2 == 0 -> "Ask the price of a kilo of tomatoes."
                else -> "Ask for the total at a café."
            }
            var heard by remember { mutableStateOf(false) }
            var input by rememberSaveable { mutableStateOf("") }
            var submitted by rememberSaveable { mutableStateOf(false) }
            var saved by rememberSaveable { mutableStateOf(false) }
            fun check(value: Int) {
                if (submitted || !heard) return
                input = value.toString()
                submitted = true
                speech.silence()
                if (value == amount) {
                    streak++
                    study.log("prices")
                    onAwardXp(5)
                } else streak = 0
            }
            Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                PromptCard("Round ${round + 1}  ·  ${stages[level]}", context, Mango, TrailSprite.RUPEE)
                Playback(speech.playing, speech.error) { pace ->
                    speech.play(phrase.kannada, pace = pace, speaker = if (round % 2 == 0) "shubh" else "ritu") { heard = true }
                }
                if (!submitted) {
                    Text("How many rupees did you hear?", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (level < 2) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        options.forEach { value ->
                            TrailButton("₹$value", { check(value) }, Modifier.weight(1f), enabled = heard, fill = Mango)
                        }
                    }
                    OutlinedTextField(input, { input = it.filter(Char::isDigit).take(3) }, singleLine = true,
                        label = { Text("Enter rupees") }, shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = TrailInk), modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    PrimaryPillButton("Check amount", { check(input.toInt()) }, enabled = heard && input.toIntOrNull() != null)
                } else {
                    val correct = input == amount.toString()
                    TrailFeedback(correct, if (correct) "Correct!  +5 XP" else "You entered ₹$input. The price was ₹$amount.")
                    Reading(phrase.kannada, phrase.roman, phrase.english)
                    val comparison = input.toIntOrNull()?.takeIf { it != amount && (it in 20..100 || it in 120..199 || it == 200 || it == 500) }
                        ?: options.first { it != amount }
                    val other = price(comparison)
                    TextButton({ speech.play(other.kannada) }) { Text("Compare with ${other.english} · ${other.roman}") }
                    val advance = streak >= 4 && level < stages.lastIndex
                    PrimaryPillButton(if (advance) "Next level" else "Next price", {
                        speech.silence()
                        if (advance) { level++; streak = 0 }
                        round++
                    })
                    TextButton({ onSavePair(phrase); onSavePair(other); saved = true }, enabled = !saved) {
                        Text(if (saved) "Both prices saved" else "Save both prices")
                    }
                }
            }
        }
    }
}

@Composable
internal fun Playback(playing: Boolean, error: String?, play: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().trailCard(Sky).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Sprite(TrailSprite.BIRD, 54.dp, bounce = playing)
            SoundBars(playing, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TrailButton(if (playing) "Playing…" else "Play reply", { play(1f) }, Modifier.weight(1.5f),
                Icons.Rounded.PlayArrow, enabled = !playing, fill = TrailInk, compact = true)
            TrailButton("Slow", { play(.78f) }, Modifier.weight(1f), enabled = !playing, fill = Color.White, compact = true)
        }
        if (error != null) Text("Audio unavailable. Check your connection or replay a cached line.")
    }
}
