package com.sarvam.prototype.ui.screens.practice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.audio.WavAudioRecorder
import com.sarvam.prototype.data.RoleplayScenario
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SmallSolidChipButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

private enum class DeliveryCallStage {
    BRIEF,
    TURN_1,
    TURN_2,
    REVIEW
}

@Composable
fun DeliveryRoleplayScreen(
    scenario: RoleplayScenario,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onSavePhrase: (SavedPhrase) -> Unit = {},
    onAwardXp: (Int, String) -> Unit = { _, _ -> },
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember { WavAudioRecorder() }

    var stage by remember { mutableStateOf(DeliveryCallStage.BRIEF) }
    var isRecording by remember { mutableStateOf(false) }
    var isPlayingRider by remember { mutableStateOf(false) }
    var amplitude by remember { mutableFloatStateOf(0.45f) }
    var showTypeBox by remember { mutableStateOf(false) }
    var typedReply by remember { mutableStateOf("") }
    var showHint by remember { mutableStateOf(false) }
    var usedHintTurn2 by remember { mutableStateOf(false) }
    var turn1UserSummary by remember { mutableStateOf(scenario.turn1DefaultSummary) }
    var busy by remember { mutableStateOf(false) }
    var statusNote by remember { mutableStateOf<String?>(null) }
    var savedReviewPhrase by remember { mutableStateOf(false) }
    var awardedReviewXp by remember { mutableStateOf(false) }

    fun playPrompt(forTurn2: Boolean) {
        val text = if (forTurn2) scenario.turn2PromptKannada else scenario.turn1PromptKannada
        scope.launch {
            statusNote = null
            apiClient.textToSpeech(
                text = text,
                languageCode = "kn-IN",
                model = "bulbul:v3",
                speaker = "aditya"
            ).onSuccess { res ->
                audioPlayer.playBase64Wav(
                    base64Audio = res.base64Wav,
                    onStart = { isPlayingRider = true },
                    onComplete = { isPlayingRider = false },
                    onError = { isPlayingRider = false }
                )
            }.onFailure { err ->
                statusNote = err.message
            }
        }
    }

    fun startTurn1(typingFirst: Boolean) {
        showTypeBox = typingFirst
        showHint = false
        stage = DeliveryCallStage.TURN_1
        playPrompt(forTurn2 = false)
    }

    fun handleUserTurnSubmission(answer: String) {
        val trimmed = answer.trim()
        if (trimmed.isEmpty() || busy) return
        val currentTurn = stage
        typedReply = ""
        showTypeBox = false

        scope.launch {
            busy = true
            statusNote = "Checking with Sarvam 105B..."
            val prompt = if (currentTurn == DeliveryCallStage.TURN_1) {
                "Learner is practising '${scenario.title}' in Bengaluru. Goal: '${scenario.turn1Goal}'. Learner answered: \"$trimmed\". Reply with a concise 4-7 word summary like '${scenario.turn1DefaultSummary}'."
            } else {
                "Learner completed turn 2 of '${scenario.title}'. Answer: \"$trimmed\". Reply 'OK'."
            }

            apiClient.chatCompletions(
                messages = listOf(
                    JSONObject().put("role", "user").put("content", prompt)
                ),
                model = "sarvam-105b",
                reasoningEffort = "none"
            ).onSuccess { res ->
                if (currentTurn == DeliveryCallStage.TURN_1 && res.content.isNotBlank()) {
                    turn1UserSummary = res.content.trim().take(48)
                }
            }

            busy = false
            statusNote = null
            showHint = false
            if (currentTurn == DeliveryCallStage.TURN_1) {
                stage = DeliveryCallStage.TURN_2
                playPrompt(forTurn2 = true)
            } else {
                if (!awardedReviewXp) {
                    awardedReviewXp = true
                    onAwardXp(25, scenario.situation)
                }
                stage = DeliveryCallStage.REVIEW
            }
        }
    }

    fun toggleVoiceAnswer() {
        if (isRecording) {
            recorder.stop()
            isRecording = false
            return
        }
        val file = File(context.cacheDir, "delivery_call_turn.wav")
        scope.launch {
            isRecording = true
            statusNote = "Listening..."
            val rec = recorder.recordToFile(file) { amplitude = it }
            isRecording = false
            rec.onSuccess { wav ->
                busy = true
                statusNote = "Transcribing with Saaras..."
                val stt = apiClient.speechToText(wav, model = "saaras:v4", mode = "transcribe")
                busy = false
                stt.onSuccess { s ->
                    if (s.transcript.isNotBlank()) {
                        handleUserTurnSubmission(s.transcript)
                    } else {
                        statusNote = "No speech detected. Try again or type a reply."
                    }
                }.onFailure { err ->
                    statusNote = err.message ?: "Speech recognition failed"
                }
            }.onFailure { err ->
                statusNote = err.message ?: "Recording failed"
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) toggleVoiceAnswer()
        else statusNote = "Microphone permission needed to answer by voice."
    }

    fun requestOrToggleMic() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) toggleVoiceAnswer() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    when (stage) {
        DeliveryCallStage.BRIEF -> {
            NightPracticeBackground {
                CenteredRangoliMandala(
                    modifier = Modifier.align(Alignment.Center).padding(top = 60.dp),
                    size = 330.dp,
                    color = Color.White.copy(alpha = 0.08f)
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier
                                .size(42.dp)
                                .align(Alignment.CenterStart),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                        ) {
                            IconButton(onClick = onExit) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.align(Alignment.Center),
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = "PRACTICE CALL · +25 XP",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(0.6f))

                    Box(contentAlignment = Alignment.Center) {
                        CenteredRangoliMandala(
                            size = 240.dp,
                            color = Color(0xFFFFCC71).copy(alpha = 0.16f)
                        )
                        DeliveryRiderVectorEmblem(size = 148.dp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFC15A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Call,
                                contentDescription = null,
                                tint = Color(0xFF141417),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = scenario.title,
                        color = Color.White,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Simulation · Two turns in Kannada",
                        color = Color(0xFFFFCC71),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = scenario.briefDescription,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    MintAnswerCallButton(
                        text = "Answer practice call",
                        icon = Icons.Rounded.Call,
                        onClick = { startTurn1(typingFirst = false) }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = { startTurn1(typingFirst = true) }) {
                        Text(
                            text = "Practise by typing",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        DeliveryCallStage.TURN_1, DeliveryCallStage.TURN_2 -> {
            val isTurn2 = stage == DeliveryCallStage.TURN_2
            NightPracticeBackground {
                CenteredRangoliMandala(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 60.dp),
                    size = 360.dp,
                    color = Color.White.copy(alpha = 0.1f)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                        ) {
                            IconButton(
                                onClick = {
                                    audioPlayer.stop()
                                    stage = if (isTurn2) DeliveryCallStage.TURN_1 else DeliveryCallStage.BRIEF
                                }
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = scenario.title,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                audioPlayer.stop()
                                onExit()
                            }
                        ) {
                            Text("End", color = Color(0xFFFFCC71), fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isTurn2) "PRACTICE / TURN 2 OF 2" else "PRACTICE / TURN 1 OF 2",
                        color = Color(0xFFE6D4FA),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    DeliveryRiderVectorEmblem(size = 148.dp)
                    Spacer(modifier = Modifier.height(18.dp))

                    MultiColorVoiceWaveform(
                        isActive = isRecording || isPlayingRider,
                        amplitude = amplitude
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { playPrompt(forTurn2 = isTurn2) }) {
                        Icon(
                            Icons.Rounded.Replay,
                            contentDescription = null,
                            tint = Color(0xFFFFCC71),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Replay question",
                            color = Color(0xFFFFCC71),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (!isTurn2) {
                                Text(
                                    text = "Your turn",
                                    color = Color.White,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 25.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = scenario.turn1Goal,
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF7DE6E2),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = scenario.turn2UnderstoodLabel,
                                        color = Color(0xFF7DE6E2),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = scenario.turn2Goal,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            TangerineActionButton(
                                text = when {
                                    isRecording -> "Listening... Tap to stop"
                                    busy -> "Checking..."
                                    isTurn2 -> "Say my answer"
                                    else -> "Tap to answer"
                                },
                                icon = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                enabled = !busy,
                                onClick = ::requestOrToggleMic
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            NightFrostedPillButton(
                                text = "Type a reply",
                                icon = Icons.Rounded.Keyboard,
                                onClick = { showTypeBox = !showTypeBox }
                            )

                            if (showTypeBox) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = typedReply,
                                        onValueChange = { typedReply = it },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        placeholder = { Text("Type in Kannada or English...") },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedTextColor = SwalpaColors.Ink,
                                            unfocusedTextColor = SwalpaColors.Ink
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { handleUserTurnSubmission(typedReply) },
                                        enabled = !busy && typedReply.isNotBlank()
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = "Send",
                                            tint = Color(0xFFFFCC71)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                val quickSample = if (isTurn2) scenario.turn2HintRoman else scenario.turn1HintRoman
                                SmallSolidChipButton(
                                    label = "Use \"$quickSample\"",
                                    backgroundColor = Color.White.copy(alpha = 0.2f),
                                    contentColor = Color.White,
                                    onClick = { handleUserTurnSubmission(quickSample) }
                                )
                            }

                            statusNote?.let { note ->
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = note,
                                    color = Color(0xFFFFCC71),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    if (showHint) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFFFD37F).copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color(0xFFFFCC71).copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                val kHint = if (isTurn2) scenario.turn2HintKannada else scenario.turn1HintKannada
                                val rHint = if (isTurn2) scenario.turn2HintRoman else scenario.turn1HintRoman
                                val eHint = if (isTurn2) scenario.turn2HintEnglish else scenario.turn1HintEnglish
                                Text(
                                    text = "$kHint ($rHint)",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Means: $eHint",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = {
                            showHint = !showHint
                            if (isTurn2 && showHint) usedHintTurn2 = true
                        }
                    ) {
                        Text(
                            text = if (showHint) "Hide hint" else "Show a hint",
                            color = Color(0xFFFFCC71),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        DeliveryCallStage.REVIEW -> {
            SwalpaPatternBackground {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    MinimalTopBar(
                        title = "Call review",
                        onBack = { stage = DeliveryCallStage.TURN_2 },
                        trailingAction = {
                            TextButton(onClick = onExit) {
                                Text("Done", color = Color(0xFF141417), fontWeight = FontWeight.Bold)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CenteredRangoliMandala(
                            size = 152.dp,
                            color = Color(0xFF141417).copy(alpha = 0.08f)
                        )
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFB5F2D6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Completed",
                                tint = Color(0xFF141417),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        XpRewardBadge("+25 XP Earned!")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = scenario.reviewHeadline,
                        color = Color(0xFF141417),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (usedHintTurn2) {
                            "You nailed the first turn and used a hint\nto practise the follow-up."
                        } else {
                            "You handled both turns in Kannada!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    SolidCard(
                        onClick = { stage = DeliveryCallStage.TURN_1 },
                        contentPadding = PaddingValues(15.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFB5F2D6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF141417))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Turn 1 understood", style = MaterialTheme.typography.titleMedium)
                                Text(turn1UserSummary, style = MaterialTheme.typography.bodyMedium)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SwalpaColors.SecondaryInk)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SolidCard(
                        onClick = { stage = DeliveryCallStage.TURN_2 },
                        contentPadding = PaddingValues(15.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFC15A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null, tint = Color(0xFF141417))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(scenario.reviewTrySayingEnglish, style = MaterialTheme.typography.titleMedium)
                                Text("Practise this turn again.", style = MaterialTheme.typography.bodyMedium)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SwalpaColors.SecondaryInk)
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        "TRY SAYING",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF7B7A85))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        scenario.reviewTrySayingRoman,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        modifier = Modifier.clickable {
                            scope.launch {
                                apiClient.textToSpeech(scenario.reviewTrySayingKannada, "kn-IN", "bulbul:v3", "shubh")
                                    .onSuccess { audioPlayer.playBase64Wav(it.base64Wav) }
                            }
                        }
                    )
                    Text(scenario.reviewTrySayingEnglish, style = MaterialTheme.typography.bodyMedium)

                    Spacer(modifier = Modifier.height(20.dp))
                    BoldVioletButton(
                        text = "Retry the second turn",
                        icon = Icons.Rounded.Replay,
                        onClick = { stage = DeliveryCallStage.TURN_2 }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = {
                            onSavePhrase(
                                SavedPhrase(
                                    id = "sim_${scenario.id}",
                                    situation = scenario.situation,
                                    english = scenario.reviewTrySayingEnglish,
                                    kannada = scenario.reviewTrySayingKannada,
                                    roman = scenario.reviewTrySayingRoman
                                )
                            )
                            savedReviewPhrase = true
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = if (savedReviewPhrase) "Saved to My Kannada" else "Save this phrase",
                            color = if (savedReviewPhrase) Color(0xFF0E7C73) else Color(0xFF141417),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
