package com.sarvam.prototype.ui.screens.speak

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun SnapChatScreen(
    session: SnapSession, api: SarvamApiClient, player: AudioPlayer, saved: List<SavedPhrase>,
    onSave: (SavedPhrase) -> Unit, onShow: (SavedPhrase) -> Unit, onLive: (SavedPhrase) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val list = rememberLazyListState()
    val photo = session.photo
    val scene = session.result
    val selected = scene?.exchanges?.getOrNull(session.intent)
    val turns = session.questions
    var pending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var playing by remember { mutableStateOf("") }
    val speech = rememberSpeechControls(api, player) { _, transcript ->
        session.draft = (session.draft.trimEnd() + " " + transcript).trim().take(500)
        error = null
    }
    val recording = speech.recording != null
    val busy = pending || recording || speech.transcribing
    val keyboard = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    fun ask() {
        val question = session.draft.trim()
        if (busy || question.isEmpty()) return
        focus.clearFocus()
        speech.silence()
        speech.error = null
        error = null
        pending = true
        val history = turns.takeLast(6)
        scope.launch {
            try {
                val turn = api.askAboutScene(photo?.jpeg, scene?.title, selected, history, question)
                turns.add(turn)
                session.draft = ""
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = if (e is InvalidPhrases || e is org.json.JSONException)
                    "I couldn’t read the answer. Try asking in a shorter sentence." else e.userMessage()
            } finally {
                pending = false
            }
        }
    }

    LaunchedEffect(turns.size, pending) {
        if (turns.isNotEmpty() || pending) list.scrollToItem(0)
    }
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
        MinimalTopBar(if (photo != null) "Ask about this photo" else "Ask about this scene", onBack)
        if (!keyboard) {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).trailCard(Mint, 16.dp)
                .padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (photo == null) PixelCamera(52.dp) else Image(photo.bitmap.asImageBitmap(), "Selected photo",
                    Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                Column(Modifier.weight(1f)) {
                    EyebrowLabel(selected?.intent ?: "Snap & Speak", color = TrailInk)
                    Text(scene?.title ?: "Your photo", fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
                Sprite(TrailSprite.BIRD, 42.dp, bounce = pending)
            }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = list, reverseLayout = true,
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Top)) {
            if (pending) item {
                Text(session.draft, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = Iris)
                Text("Finding an answer…", color = TrailInk, modifier = Modifier.padding(top = 8.dp))
            }
            items(turns.asReversed()) { turn ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(turn.question, Modifier.align(Alignment.End).widthIn(max = 310.dp)
                        .background(Lilac, RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp))
                        .padding(12.dp), color = TrailInk, fontWeight = FontWeight.SemiBold)
                    Text(turn.answer, color = TrailInk, fontSize = 16.sp, lineHeight = 23.sp)
                    turn.line?.let { line ->
                        val bookmarked = saved.any { it.kannada == line.kannada }
                        Column(Modifier.fillMaxWidth().trailCard(Color(0xFFFFE7B9)).padding(horizontal = 14.dp, vertical = 6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EyebrowLabel("You can say", Modifier.weight(1f), TrailInk)
                                IconButton(enabled = !busy, onClick = { speech.silence(); onShow(line) }) {
                                    Icon(Icons.Rounded.Fullscreen, "Show full screen")
                                }
                                IconButton(onClick = { onSave(line) }) {
                                    Icon(if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        if (bookmarked) "Remove bookmark" else "Save phrase")
                                }
                            }
                            Reading(line.kannada, line.roman, line.english, compact = true)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                listOf(1f, .78f).forEach { speed ->
                                    TextButton(enabled = !busy, onClick = {
                                        playing = line.id + speed
                                        speech.play(line.kannada, pace = speed)
                                    }) {
                                        Icon(Icons.Rounded.PlayArrow, null, tint = TrailInk)
                                        Text(if (speech.playing && playing == line.id + speed) "Playing…"
                                            else if (speed == 1f) "Listen" else "Slow", fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                IconButton(enabled = !busy, onClick = { speech.silence(); onLive(line) }) {
                                    Icon(Icons.Rounded.Forum, "Start live talk with this phrase")
                                }
                            }
                        }
                    }
                }
            }
            if (turns.isEmpty() && !pending) item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EyebrowLabel("Try a question", color = Iris)
                    val prompts = listOf(
                        if (photo != null) "What can you see in this photo?" else "What might they ask me?",
                        if (selected != null) "How can I say this more politely?" else "How do I start a conversation here?",
                        if (selected != null) "What could I say in reply?" else "How do I ask for help here?"
                    )
                    prompts.forEach { prompt ->
                        Row(Modifier.fillMaxWidth().trailCard(edge = Outline, radius = 14.dp, depth = 2.dp)
                            .clickable(role = Role.Button, enabled = !busy) { session.draft = prompt; error = null }
                            .padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(prompt, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Iris)
                        }
                    }
                }
            }
        }
        (error ?: speech.error)?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp) }
        Text(when {
            recording -> "Listening… pause or tap stop to review."
            speech.transcribing -> "Transcribing…"
            photo != null -> "Each send shares the photo and recent chat with Sarvam."
            else -> "Each send shares the scene and recent chat with Sarvam."
        }, Modifier.padding(vertical = 6.dp), color = Color.DarkGray, fontSize = 13.sp, lineHeight = 17.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(enabled = !pending && !speech.transcribing && (recording || session.draft.length < 500),
                modifier = Modifier.size(46.dp).trailCard(if (recording) Color(0xFFFF9999) else Mango, 14.dp),
                onClick = { focus.clearFocus(); error = null; speech.toggle(SpeechInput.Practice) }) {
                Icon(if (recording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    if (recording) "Stop recording" else "Dictate question", tint = TrailInk)
            }
            OutlinedTextField(session.draft, { session.draft = it.take(500); error = null; speech.error = null },
                Modifier.weight(1f), enabled = !busy, shape = RoundedCornerShape(16.dp), maxLines = 4,
                placeholder = { Text(if (turns.isEmpty()) "Ask a question" else "Ask a follow-up") })
            val ready = session.draft.isNotBlank() && !busy
            IconButton(enabled = ready, onClick = ::ask,
                modifier = Modifier.size(46.dp).trailCard(if (ready) Iris else Lilac, 14.dp)) {
                Icon(Icons.AutoMirrored.Rounded.Send, "Send question", tint = if (ready) Color.White else TrailInk)
            }
        }
    }
}

