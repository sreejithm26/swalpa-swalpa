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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.audio.WavAudioRecorder
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.AmplitudeBarRow
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.DiamondKolamBorder
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.RangoliCornerMotif
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch
import java.io.File

private enum class UnderstandStep {
    CAPTURE,
    CHECK_WORDS,
    THEIR_REPLY,
    ASK_AGAIN
}

@Composable
fun UnderstandFlowScreen(
    startOnAskAgain: Boolean,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onSaveAndPractiseLater: (SavedPhrase) -> Unit,
    onOpenSayIt: () -> Unit,
    onAwardXp: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { WavAudioRecorder() }

    var step by remember {
        mutableStateOf(if (startOnAskAgain) UnderstandStep.ASK_AGAIN else UnderstandStep.CAPTURE)
    }
    var isRecording by remember { mutableStateOf(false) }
    var amplitude by remember { mutableFloatStateOf(0f) }
    var heardRoman by remember { mutableStateOf("Yellidira?") }
    var heardKannada by remember { mutableStateOf("ಎಲ್ಲಿದ್ದೀರಾ?") }
    var englishMeaning by remember { mutableStateOf("Where are you?") }
    var selectedReplyIdx by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf<String?>(null) }

    fun playKannada(text: String) {
        scope.launch {
            apiClient.textToSpeech(text, "kn-IN", "bulbul:v3", "shubh")
                .onSuccess { audioPlayer.playBase64Wav(it.base64Wav) }
                .onFailure { status = it.message }
        }
    }

    fun checkPhrase(spokenKannadaOverride: String? = null) {
        val trimmed = heardRoman.trim()
        if (trimmed.isEmpty()) return
        scope.launch {
            status = "Checking with Sarvam..."
            val tr = apiClient.translate(
                input = trimmed,
                sourceLanguageCode = "kn-IN",
                targetLanguageCode = "en-IN",
                model = "mayura:v1"
            )
            tr.onSuccess { res ->
                englishMeaning = res.translatedText.ifBlank { englishMeaning }
            }

            if (!spokenKannadaOverride.isNullOrBlank()) {
                heardKannada = spokenKannadaOverride
            } else if (trimmed.any { it in '\u0C80'..'\u0CFF' }) {
                heardKannada = trimmed
                apiClient.transliterate(trimmed, "kn-IN", "en-IN").onSuccess { r ->
                    if (r.transliteratedText.isNotBlank()) heardRoman = r.transliteratedText
                }
            } else {
                val toKn = apiClient.transliterate(trimmed, "en-IN", "kn-IN")
                toKn.onSuccess { r ->
                    if (r.transliteratedText.isNotBlank()) heardKannada = r.transliteratedText
                }
            }

            onAwardXp(15, "Delivery")
            status = null
            step = UnderstandStep.CHECK_WORDS
        }
    }

    fun processAudioFile(file: File) {
        scope.launch {
            status = "Transcribing with Saaras..."
            val stt = apiClient.speechToText(
                audioFile = file,
                model = "saaras:v4",
                mode = "transcribe",
                languageCode = "kn-IN"
            )
            stt.onSuccess { res ->
                if (res.transcript.isNotBlank()) {
                    val knText = res.transcript
                    val roman = apiClient.transliterate(knText, "kn-IN", "en-IN")
                        .getOrNull()?.transliteratedText?.ifBlank { null } ?: knText
                    heardRoman = roman
                    checkPhrase(spokenKannadaOverride = knText)
                } else {
                    status = "No speech detected. Try again or type below."
                }
            }.onFailure { err ->
                status = err.message ?: "Speech recognition failed"
            }
        }
    }

    fun toggleRecording() {
        if (isRecording) {
            recorder.stop()
            isRecording = false
            return
        }
        val audioFile = File(context.cacheDir, "understand_clip.wav")
        scope.launch {
            isRecording = true
            status = "Listening..."
            val result = recorder.recordToFile(audioFile) { amp -> amplitude = amp }
            isRecording = false
            result.onSuccess { processAudioFile(it) }
                .onFailure { status = it.message ?: "Recording failed" }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) toggleRecording() else status = "Microphone permission is needed to listen."
    }

    SwalpaPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            when (step) {
                UnderstandStep.CAPTURE -> {
                    MinimalTopBar(
                        title = "Understand",
                        onBack = onBack,
                        trailingAction = {
                            TextButton(onClick = { step = UnderstandStep.ASK_AGAIN }) {
                                Text("Help", color = SwalpaColors.Violet, fontWeight = FontWeight.Bold)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("What did they say?", style = MaterialTheme.typography.displaySmall.copy(fontSize = 28.sp))
                        XpRewardBadge("+15 XP")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Ask them to repeat it with their permission.\nRecord one short turn.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(152.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFBEAFFF).copy(alpha = 0.35f))
                        )
                        Box(
                            modifier = Modifier
                                .size(94.dp)
                                .clip(CircleShape)
                                .background(if (isRecording) Color(0xFFF669A8) else Color(0xFF141417))
                                .clickable {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) toggleRecording()
                                    else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = "Listen",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isRecording) "Listening..." else "Tap to listen",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Text(
                        text = "Kannada speech · Tap again to stop",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    if (isRecording) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                            AmplitudeBarRow(amplitude)
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        "OR TYPE WHAT YOU HEARD",
                        style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.Violet)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = heardRoman,
                        onValueChange = { heardRoman = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        trailingIcon = {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = SwalpaColors.Violet)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SwalpaColors.Surface,
                            unfocusedContainerColor = SwalpaColors.Surface,
                            focusedBorderColor = SwalpaColors.Violet,
                            unfocusedBorderColor = SwalpaColors.Border
                        )
                    )

                    status?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Violet))
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    BoldVioletButton(
                        text = "Check the phrase",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = { checkPhrase() }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { step = UnderstandStep.ASK_AGAIN },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("No mic? Use quick phrases", color = SwalpaColors.Violet, fontWeight = FontWeight.SemiBold)
                    }
                }

                UnderstandStep.CHECK_WORDS -> {
                    MinimalTopBar(
                        title = "Check the words",
                        onBack = { step = UnderstandStep.CAPTURE },
                        trailingAction = {
                            TextButton(onClick = onBack) {
                                Text("Cancel", color = SwalpaColors.Violet, fontWeight = FontWeight.Bold)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Does this sound right?", style = MaterialTheme.typography.displaySmall.copy(fontSize = 28.sp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Replay the phrase or pick the closest match below.", style = MaterialTheme.typography.bodyMedium)

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = Color(0xFFBEAFFF)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(heardKannada, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF141417))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(heardRoman, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF141417).copy(alpha = 0.85f))
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF141417))
                                    .clickable { playKannada(heardKannada) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play", tint = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SolidCard(
                        onClick = {
                            heardKannada = "ಯಾವ ಗೇಟ್?"
                            heardRoman = "Yaava gate?"
                            englishMeaning = "Which gate?"
                            playKannada(heardKannada)
                        },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SwalpaColors.MarigoldLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = SwalpaColors.Rose)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Yaava gate?", style = MaterialTheme.typography.titleMedium)
                                Text("Which gate?", style = MaterialTheme.typography.bodyMedium)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SwalpaColors.SecondaryInk)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SolidCard(
                        onClick = { step = UnderstandStep.CAPTURE },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SwalpaColors.JadeLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, tint = SwalpaColors.Jade)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Try again", style = MaterialTheme.typography.titleMedium)
                                Text("Record or type a correction", style = MaterialTheme.typography.bodyMedium)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SwalpaColors.SecondaryInk)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    BoldVioletButton(
                        text = "Use \"$heardRoman\"",
                        icon = Icons.Rounded.Check,
                        onClick = { step = UnderstandStep.THEIR_REPLY }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { step = UnderstandStep.ASK_AGAIN },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Still unsure? Ask them to repeat", color = SwalpaColors.Violet, fontWeight = FontWeight.SemiBold)
                    }
                }

                UnderstandStep.THEIR_REPLY -> {
                    MinimalTopBar(
                        title = "Their reply",
                        onBack = { step = UnderstandStep.CHECK_WORDS },
                        trailingAction = {
                            TextButton(onClick = onBack) {
                                Text("Done", color = SwalpaColors.Violet, fontWeight = FontWeight.Bold)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color(0xFF9FB8FF))
                            .padding(20.dp)
                    ) {
                        Column {
                            Text(
                                "THEY'RE ASKING",
                                color = Color(0xFF141417).copy(alpha = 0.65f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        englishMeaning,
                                        color = Color(0xFF141417),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(heardKannada, color = Color(0xFF141417), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(heardRoman, color = Color(0xFF141417).copy(alpha = 0.78f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF141417))
                                        .clickable { playKannada(heardKannada) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play", tint = Color.White)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "CHOOSE YOUR REPLY",
                        style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.Violet)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val replies = listOf(
                        Triple("I'm near Gate 2.", "ನಾನು ಗೇಟ್ ಎರಡರ ಹತ್ರ ಇದ್ದೀನಿ.", "Show or play in Kannada"),
                        Triple("I'm coming outside.", "ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.", "Show or play in Kannada"),
                        Triple("Say something else", "", "Speak or type in English")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        replies.forEachIndexed { idx, (title, kannada, sub) ->
                            val isSelected = selectedReplyIdx == idx
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        selectedReplyIdx = idx
                                        if (kannada.isNotBlank()) playKannada(kannada)
                                        else onOpenSayIt()
                                    },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) Color(0xFFBEAFFF) else Color.White,
                                border = BorderStroke(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) Color(0xFF141417) else Color(0xFFE7E6EE)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (idx) {
                                                    0 -> Color.White
                                                    1 -> SwalpaColors.JadeLight
                                                    else -> SwalpaColors.MarigoldLight
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (idx == 2) Icons.Rounded.Edit else Icons.Rounded.ChatBubbleOutline,
                                            contentDescription = null,
                                            tint = when (idx) {
                                                0 -> SwalpaColors.Violet
                                                1 -> SwalpaColors.Jade
                                                else -> SwalpaColors.Rose
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(title, style = MaterialTheme.typography.titleMedium)
                                        Text(sub, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF141417)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                    } else {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SwalpaColors.SecondaryInk)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    BoldVioletButton(
                        text = "Practise this later",
                        icon = Icons.Rounded.BookmarkBorder,
                        onClick = {
                            onSaveAndPractiseLater(
                                SavedPhrase(
                                    id = "heard_${System.currentTimeMillis()}",
                                    situation = "Delivery",
                                    english = englishMeaning,
                                    kannada = heardKannada,
                                    roman = heardRoman
                                )
                            )
                        }
                    )
                }

                UnderstandStep.ASK_AGAIN -> {
                    MinimalTopBar(title = "Ask again", onBack = onBack)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Keep it simple.", style = MaterialTheme.typography.displaySmall.copy(fontSize = 28.sp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Tap a phrase to play it in Kannada.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BengaluruPhraseCatalog.askAgainPhrases.forEach { phrase ->
                            SolidCard(
                                onClick = { playKannada(phrase.kannada) },
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(phrase.english, style = MaterialTheme.typography.titleMedium)
                                        Text(phrase.kannada, color = SwalpaColors.Jade, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                        Text(phrase.roman, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = SwalpaColors.Violet)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    BoldVioletButton(
                        text = "Try listening again",
                        icon = Icons.Rounded.Mic,
                        onClick = { step = UnderstandStep.CAPTURE }
                    )
                }
            }
        }
    }
}
