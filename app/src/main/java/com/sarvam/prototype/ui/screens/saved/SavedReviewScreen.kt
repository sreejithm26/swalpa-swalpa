package com.sarvam.prototype.ui.screens.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.*
import com.sarvam.prototype.ui.screens.speak.rememberSpeechControls

@Composable
fun SavedReviewScreen(
    phrases: List<SavedPhrase>,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onAwardXp: (Int, String) -> Unit,
    onExit: () -> Unit
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var revealed by rememberSaveable { mutableStateOf(false) }
    val speech = rememberSpeechControls(apiClient, audioPlayer) { _, _ -> }
    val current = phrases.getOrNull(index)
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
        MinimalTopBar("Review saved phrases", onExit)
        if (current == null) {
            Text("No phrases left to review.")
            return@Column
        }
        key(index) {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Spacer(Modifier.height(4.dp))
                EyebrowLabel("${index + 1} of ${phrases.size} · ${current.situation}")
                Text("How would you say this in Kannada?", fontSize = 23.sp, lineHeight = 30.sp, fontWeight = FontWeight.Black)
                Column(Modifier.fillMaxWidth().background(Color(0xFFFFE9C4), RoundedCornerShape(22.dp)).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(current.english, fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                    if (revealed) {
                        Text(current.kannada, fontSize = 24.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
                        Text(current.roman, fontSize = 17.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SmallSolidChipButton("Play", Icons.Rounded.PlayArrow, Color.Black, Color.White) {
                                speech.play(current.kannada)
                            }
                            SmallSolidChipButton("Slow", backgroundColor = Color.White) {
                                speech.play(current.kannada, pace = .78f)
                            }
                        }
                    }
                }
                speech.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (!revealed) PrimaryPillButton("Show answer", { revealed = true })
                else PrimaryPillButton(if (index == phrases.lastIndex) "Finish review" else "Next phrase", {
                    if (!revealed) return@PrimaryPillButton
                    speech.silence()
                    speech.error = null
                    revealed = false
                    onAwardXp(5, current.situation)
                    if (index == phrases.lastIndex) onExit() else index++
                })
            }
        }
    }
}
