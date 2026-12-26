package com.sarvam.prototype.ui.screens.practice

import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import com.sarvam.prototype.ui.screens.speak.PixelIcon
import com.sarvam.prototype.ui.screens.speak.situationIcon
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.*
import com.sarvam.prototype.ui.screens.speak.rememberSpeechControls

private data class Exchange(val topic: String, val question: String, val kn: String, val roman: String,
    val answer: String, val other: String, val third: String)

private val exchanges = listOf(
    Exchange("Auto", "You ask the driver to use the meter.", "ಮೀಟರ್ ಕೆಲಸ ಮಾಡ್ತಿಲ್ಲ.", "Meter kelasa maadtilla.",
        "The meter isn’t working.", "The meter is on.", "Pay by cash."),
    Exchange("Delivery", "You ask the courier where they are.", "ಮೇನ್ ಗೇಟ್ ಹತ್ರ ಇದ್ದೀನಿ.", "Main gate hatra iddeeni.",
        "At the main gate.", "Inside the lift.", "At the next building."),
    Exchange("Bus", "You ask if this bus goes to Majestic.", "ಇಲ್ಲ, ಮುಂದಿನ ಬಸ್ ಹತ್ತಿ.", "Illa, mundina bus hatti.",
        "No, take the next bus.", "Yes, get on.", "Get off at the next stop."),
    Exchange("Buying", "You order two dosas.", "ಇವತ್ತು ದೋಸೆ ಇಲ್ಲ. ಇಡ್ಲಿ ಬೇಕಾ?", "Ivattu dose illa. Idli bekaa?",
        "No dosas today. Want idli?", "The dosas are ready.", "There are no idlis today."),
    Exchange("Cab", "You ask how soon the driver will arrive.", "ಇನ್ನೂ ಐದು ನಿಮಿಷ ಆಗುತ್ತೆ.", "Innu aidu nimisha aagutte.",
        "Another five minutes.", "I arrived five minutes ago.", "Another ten minutes."),
    Exchange("Travelling", "You ask where to turn.", "ಸಿಗ್ನಲ್ ಆದ್ಮೇಲೆ ಬಲಕ್ಕೆ ತಿರುಗಿ.", "Signal aadmele balakke tirugi.",
        "Right after the signal.", "Right before the signal.", "Left after the signal."),
    Exchange("Buying", "You offer to pay by UPI.", "ನೆಟ್ವರ್ಕ್ ಇಲ್ಲ, ಕ್ಯಾಶ್ ಇದೆಯಾ?", "Network illa, cash ideyaa?",
        "No signal. Do you have cash?", "Scan this code.", "I don’t have change."),
    Exchange("Auto", "You ask to stop at the junction.", "ಇಲ್ಲಿ ನಿಲ್ಲಿಸೋಕೆ ಆಗಲ್ಲ. ಸ್ವಲ್ಪ ಮುಂದೆ ನಿಲ್ಲಿಸೋಣ.", "Illi nillisoke aagalla. Swalpa munde nillisona.",
        "We have to stop farther ahead.", "We just passed the stop.", "We can stop here.")
)

@Composable
fun ListenScreen(api: SarvamApiClient, player: AudioPlayer, award: (Int, String) -> Unit, back: () -> Unit) {
    val speech = rememberSpeechControls(api, player) { _, _ -> }
    val study = LocalStudy.current
    var index by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp)) {
        MinimalTopBar("Hear a reply", back) { XpRewardBadge("$score correct") }
        Spacer(Modifier.height(6.dp))
        TrailProgress(index + 1, exchanges.size)
        Spacer(Modifier.height(14.dp))
        key(index) {
            val item = exchanges[index]
            val choices = rememberSaveable { listOf(item.answer, item.other, item.third).shuffled().toTypedArray() }
            var heard by remember { mutableStateOf(false) }
            var choice by rememberSaveable { mutableStateOf("") }
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth().trailCard(Mango).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(Modifier.weight(1f)) {
                        EyebrowLabel(item.topic, color = TrailInk)
                        Spacer(Modifier.height(4.dp))
                        Text(item.question, fontWeight = FontWeight.Black, fontSize = 20.sp, lineHeight = 26.sp)
                    }
                    PixelIcon(situationIcon(item.topic), 58.dp)
                }
                Playback(speech.playing, speech.error) { speed ->
                    speech.play(item.kn, pace = speed, speaker = if (index % 2 == 0) "shubh" else "ritu") { heard = true }
                }
                if (choice.isBlank()) {
                    Text("What did they say?", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    choices.forEach { option ->
                        TrailButton(option, {
                            if (choice.isNotEmpty()) return@TrailButton
                            choice = option
                            if (choice == item.answer) {
                                score++
                                study.log("listened")
                                award(5, item.topic)
                            }
                        }, Modifier.fillMaxWidth(), enabled = heard, fill = Color.White)
                    }
                } else {
                    TrailFeedback(choice == item.answer, if (choice == item.answer) "Correct!  +5 XP" else "You chose “$choice”")
                    Reading(item.kn, item.roman, item.answer, englishFirst = true)
                    Text("$score of ${index + 1} understood")
                    PrimaryPillButton(if (index == exchanges.lastIndex) "Finish" else "Next reply", {
                        speech.silence()
                        if (index == exchanges.lastIndex) back() else index++
                    })
                }
            }
        }
    }
}
