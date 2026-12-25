package com.sarvam.prototype.ui.screens.speak

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.R
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.MinimalTopBar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val amber = Color(0xFFFFC15A)
private val blue = Color(0xFF9FB8FF)

/** Live interprets each speaker. Practice replies in character using the previous conversation. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    savedPhrases: List<SavedPhrase>,
    onToggleSave: (SavedPhrase) -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit,
    onAwardXp: (Int, String) -> Unit,
    onBack: () -> Unit,
    scene: RoleplayScenario? = null,
    firstPhrase: SavedPhrase? = null,
    firstFromEnglish: Boolean = true,
    showHelpInitially: Boolean = false
) {
    val practice = scene != null
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val list = rememberLazyListState()
    val turns = remember {
        mutableStateListOf<ChatTurn>().apply {
            scene?.opening?.let { add(ChatTurn(false, it)) }
            firstPhrase?.let { add(ChatTurn(firstFromEnglish, it)) }
        }
    }
    val situation = scene?.situation ?: firstPhrase?.situation ?: "Conversation"
    var english by remember { mutableStateOf(if (firstPhrase == null) firstFromEnglish else !firstFromEnglish) }
    var autoPlay by remember { mutableStateOf(true) }
    var draft by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf("") }
    var help by remember { mutableStateOf(showHelpInitially) }
    var end by remember { mutableStateOf(false) }
    var submitted by remember { mutableIntStateOf(0) }

    fun send(raw: String, fromEnglish: Boolean, speech: SpeechControls) {
        val text = raw.trim()
        if (text.isEmpty() || pending.isNotEmpty()) return
        focus.clearFocus()
        speech.silence()
        speech.error = null
        draft = ""
        problem = null
        pending = text
        scope.launch {
            try {
                if (scene == null) {
                    val result = apiClient.translatePhrase(text, fromEnglish, situation)
                    turns.add(ChatTurn(fromEnglish, result))
                    english = !fromEnglish
                    onAwardXp(15, result.situation)
                    if (autoPlay) {
                        if (fromEnglish) speech.play(result.kannada)
                        else speech.play(result.english, "en-IN")
                    }
                } else {
                    val reply = apiClient.practiceReply(scene, turns.toList(), text)
                    turns.add(ChatTurn(true, said = text, suggestion = reply.suggestion))
                    turns.add(ChatTurn(false, reply.answer))
                    if (submitted == 0) onAwardXp(25, scene.situation)
                    if (autoPlay) speech.play(reply.answer.kannada)
                }
                submitted++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                draft = text
                english = fromEnglish
                problem = if (e.message?.startsWith("HTTP") == true)
                    "Couldn’t reach the service. Check your connection or API key and retry."
                else e.message ?: "Couldn’t get a reply. Try again."
            } finally {
                pending = ""
            }
        }
    }

    lateinit var speech: SpeechControls
    speech = rememberSpeechControls(apiClient, audioPlayer) { language, text ->
        send(text, language == SpeechInput.English, speech)
    }
    val recording = speech.recording
    val processing = pending.isNotEmpty() || speech.transcribing
    val busy = processing || recording != null
    fun exit() {
        speech.stop()
        if (submitted > 0 || draft.isNotBlank() || processing) end = true else onBack()
    }
    BackHandler { exit() }
    LaunchedEffect(turns.size, pending) {
        if (turns.isNotEmpty() || pending.isNotEmpty()) list.scrollToItem(0)
    }
    Column(Modifier.fillMaxSize().background(Color.White).imePadding().padding(horizontal = 16.dp)) {
        MinimalTopBar(scene?.title ?: "Live talk", ::exit) {
            TextButton(onClick = { help = true }, enabled = !busy) { Text(if (practice) "Hints" else "Help") }
            IconButton(onClick = {
                autoPlay = !autoPlay
                if (!autoPlay) speech.silence()
            }) {
                if (autoPlay) Icon(Icons.AutoMirrored.Rounded.VolumeUp, "Mute automatic playback")
                else Icon(Icons.AutoMirrored.Rounded.VolumeOff, "Enable automatic playback")
            }
        }
        Text(scene?.context ?: "English ↔ Kannada  ·  Take turns speaking",
            color = Color.DarkGray, fontSize = 14.sp, lineHeight = 19.sp, maxLines = 3,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.padding(vertical = 6.dp))
        if (turns.isEmpty() && pending.isEmpty()) {
            Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                PixelIcon(if (practice) R.drawable.home_mic else R.drawable.home_headphones, 48.dp)
                Spacer(Modifier.height(16.dp))
                Text(if (practice) "Start the conversation" else "Who’s speaking?",
                    fontSize = 22.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                Text(
                    if (practice) "Speak or type your first line. Use English, Kannada or a mix."
                    else "Tap the speaker’s language below. Pause or tap stop to hear the translation.",
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = Color.DarkGray
                )
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(), state = list, reverseLayout = true,
                contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom)
            ) {
                if (pending.isNotEmpty()) item {
                    Text(pending, fontWeight = FontWeight.Bold)
                    Text(if (practice) "Getting a reply…" else "Translating…", color = Color.DarkGray)
                }
                items(turns.asReversed()) { turn ->
                    ConversationBubble(
                        turn, practice, savedPhrases.any { it.kannada == turn.phrase?.kannada },
                        onSave = onToggleSave,
                        onShow = { speech.silence(); onShowFullscreen(it) },
                        onPlay = { phrase, slow ->
                            if (!practice && !turn.mine && !slow) speech.play(phrase.english, "en-IN")
                            else speech.play(phrase.kannada, pace = if (slow) .78f else 1f)
                        }
                    )
                }
            }
        }
        (problem ?: speech.error)?.let {
            Text(it, color = MaterialTheme.colorScheme.error, maxLines = 3, fontSize = 13.sp, lineHeight = 18.sp)
        }
        if (speech.transcribing) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (!practice) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(if (english) "Typing in English" else "Typing in Kannada",
                    Modifier.weight(1f), fontSize = 13.sp, color = Color.DarkGray)
                TextButton(onClick = { english = !english }, enabled = !busy) {
                    Icon(Icons.Rounded.SwapHoriz, null)
                    Text("Swap")
                }
            }
        }
        OutlinedTextField(
            value = draft, onValueChange = { draft = it; problem = null; speech.error = null },
            enabled = !busy, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
            maxLines = 3,
            placeholder = { Text(if (practice) "Type your reply" else "Type a phrase") },
            trailingIcon = {
                IconButton(enabled = draft.isNotBlank() && !busy, onClick = { send(draft, english, speech) }) {
                    Icon(Icons.AutoMirrored.Rounded.Send, if (practice) "Send" else "Translate")
                }
            }
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val languages = if (practice) listOf(SpeechInput.Practice) else listOf(SpeechInput.English, SpeechInput.Kannada)
            languages.forEach { language ->
                val active = recording == language
                Button(
                    onClick = {
                        focus.clearFocus()
                        problem = null
                        speech.toggle(language)
                    },
                    enabled = !processing && draft.isBlank() && (recording == null || active),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (active) Color(0xFFFFADA2) else if (language == SpeechInput.Kannada) blue else amber,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(18.dp), modifier = Modifier.weight(1f).heightIn(min = 58.dp)
                ) {
                    Icon(if (active) Icons.Rounded.Stop else Icons.Rounded.Mic, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (active) "Stop" else if (practice) "Speak your reply" else language.name,
                        fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }

    if (help) {
        ModalBottomSheet(onDismissRequest = { help = false }, containerColor = Color.White) {
            LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
                item {
                    Text(if (practice) "Try a reply" else "Ask again", fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Text(if (practice) "Choose a line to edit before sending." else "Tap to play a phrase in Kannada.")
                    speech.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
                val relevant = if (practice) phraseBook.filter { it.situation == situation }.take(5) else emptyList()
                items((relevant + BengaluruPhraseCatalog.askAgainPhrases).distinctBy { it.kannada }) { p ->
                    Column(Modifier.fillMaxWidth().clickable {
                        if (practice) { draft = p.roman; help = false }
                        else speech.play(p.kannada)
                    }.padding(vertical = 12.dp)) {
                        Text(p.english, fontWeight = FontWeight.Bold)
                        Text(p.kannada, color = Color(0xFF0E7C73))
                        Text(p.roman, color = Color.DarkGray)
                    }
                    HorizontalDivider()
                }
                item {
                    TextButton(onClick = { help = false }) { Text(if (practice) "Back to practice" else "Continue in live talk") }
                }
            }
        }
    }
    if (end) AlertDialog(
        onDismissRequest = { end = false },
        title = { Text(if (practice) "End practice?" else "End conversation?") },
        text = { Text("Only phrases you bookmarked will be kept on this device.") },
        confirmButton = { TextButton(onClick = onBack) { Text("End") } },
        dismissButton = { TextButton(onClick = { end = false }) { Text("Keep talking") } }
    )
}

@Composable
private fun ConversationBubble(
    turn: ChatTurn, practice: Boolean, saved: Boolean,
    onSave: (SavedPhrase) -> Unit, onShow: (SavedPhrase) -> Unit, onPlay: (SavedPhrase, Boolean) -> Unit
) {
    val phrase = turn.phrase
    val foregroundEnglish = !practice && !turn.mine
    Box(Modifier.fillMaxWidth(), contentAlignment = if (turn.mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(Modifier.fillMaxWidth(.93f).background(
            if (turn.mine) Color(0xFFFFE7BE) else Color(0xFFE2EBFF), RoundedCornerShape(20.dp)
        ).padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)) {
            Text(
                if (practice) { if (turn.mine) "You" else "Practice partner" }
                else if (turn.mine) "English → Kannada" else "Kannada → English",
                color = Color.DarkGray, fontWeight = FontWeight.SemiBold, fontSize = 12.sp
            )
            if (phrase == null) {
                Text(turn.said, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (turn.suggestion.isNotBlank()) Text("Try saying “${turn.suggestion}”", fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
            } else {
                Text(if (foregroundEnglish) phrase.english else phrase.kannada,
                    fontSize = 21.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
                if (phrase.roman.isNotBlank()) Text(phrase.roman, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(if (foregroundEnglish) phrase.kannada else phrase.english, color = Color.DarkGray)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onPlay(phrase, false) }) { Icon(Icons.Rounded.PlayArrow, "Play translation") }
                    TextButton(onClick = { onPlay(phrase, true) }) { Text("Slow ಕನ್ನಡ") }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { onShow(phrase) }) { Icon(Icons.Rounded.Fullscreen, "Show full screen") }
                    IconButton(onClick = { onSave(phrase) }) {
                        Icon(if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            if (saved) "Remove bookmark" else "Bookmark phrase")
                    }
                }
            }
        }
    }
}
