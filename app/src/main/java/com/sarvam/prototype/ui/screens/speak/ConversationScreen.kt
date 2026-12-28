package com.sarvam.prototype.ui.screens.speak

import androidx.activity.compose.BackHandler
import com.sarvam.prototype.ui.components.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.LocalDensity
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
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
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
    val study = LocalStudy.current
    var recap by remember { mutableStateOf(false) }
    var mic by remember { mutableStateOf("Mixed") }
    var coach by remember { mutableStateOf(true) }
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
                    val result = apiClient.translatePhrase(text, fromEnglish, situation, cacheResult = false)
                    turns.add(ChatTurn(fromEnglish, result))
                    english = !fromEnglish
                    if (autoPlay) {
                        if (fromEnglish) speech.play(result.kannada)
                        else speech.play(result.english, "en-IN")
                    }
                } else {
                    val reply = apiClient.practiceReply(scene, turns.toList(), text)
                    turns.add(ChatTurn(true, said = text, suggestion = reply.suggestion, outcome = reply.outcome))
                    turns.add(ChatTurn(false, reply.answer))
                    study.log("turns")
                    if (autoPlay) speech.play(reply.answer.kannada)
                }
                submitted++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                draft = text
                english = fromEnglish
                problem = if (e.message?.startsWith("No clear reply") == true) e.message else e.userMessage()
            } finally {
                pending = ""
            }
        }
    }

    lateinit var speech: SpeechControls
    speech = rememberSpeechControls(apiClient, audioPlayer) { language, text ->
        if (practice) study.log("speaking")
        send(text, language == SpeechInput.Auto || language == SpeechInput.English, speech)
    }
    val recording = speech.recording
    val processing = pending.isNotEmpty() || speech.transcribing
    val busy = processing || recording != null
    fun exit() {
        speech.stop()
        if (submitted > 0 || draft.isNotBlank() || processing) end = true else onBack()
    }
    BackHandler { if (recap) recap = false else exit() }
    if (recap && scene != null) {
        val mine = turns.filter { it.mine }
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            MinimalTopBar("Practice recap", { recap = false })
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    CityBanner("$submitted " + (if (submitted == 1) "reply" else "replies"), scene.title, TrailSprite.CUP, win = true)
                    Spacer(Modifier.height(10.dp))
                    Text(scene.context)
                }
                val outcomes = mine.map { it.outcome }.filter { it.isNotBlank() }.distinct()
                if (outcomes.isNotEmpty()) item {
                    Text("What came across · AI feedback", fontWeight = FontWeight.Bold)
                    outcomes.takeLast(3).forEach { Text("• $it") }
                }
                if (outcomes.isEmpty()) item {
                    Text("What you said", fontWeight = FontWeight.Bold)
                    mine.takeLast(2).forEach { Text(it.said) }
                }
                val suggestions = mine.filter { it.suggestion.isNotBlank() }.takeLast(2)
                items(suggestions) {
                    Column(Modifier.fillMaxWidth().trailCard(Color(0xFFFFEAC7)).padding(14.dp)) {
                        Text(it.said, color = Color.DarkGray)
                        Text("Try “${it.suggestion}”", fontWeight = FontWeight.Bold)
                    }
                }
                item { Text("Keep practising", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                val examples = (listOfNotNull(scene.target) + turns.mapNotNull { it.phrase }.asReversed()).distinctBy { it.kannada }.take(2)
                items(examples) { p ->
                    Reading(p.kannada, p.roman, p.english, compact = true)
                    Row {
                        TextButton(onClick = { speech.play(p.kannada) }) { Text("Listen") }
                        TextButton(onClick = { onToggleSave(p) }) {
                            Text(if (savedPhrases.any { it.kannada == p.kannada }) "Remove bookmark" else "Save")
                        }
                    }
                }
                item { speech.error?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
            }
            com.sarvam.prototype.ui.components.PrimaryPillButton("Finish practice", {
                if (submitted >= 3 && mine.any { it.outcome.isNotBlank() }) {
                    study.log("scenario:" + scene.title)
                    onAwardXp(10, scene.situation)
                }
                onBack()
            }, modifier = Modifier.padding(vertical = 12.dp))
        }
        return
    }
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
        val keyboard = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        if (!keyboard && scene != null) {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).trailCard(Lilac, 16.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                PixelIcon(situationIcon(scene.situation), 44.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    scene.target?.let { Text("Try “${it.english}”", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp) }
                    Text(scene.context, color = TrailInk, fontSize = 14.sp, lineHeight = 19.sp)
                }
            }
        }
        if (turns.isEmpty() && pending.isEmpty()) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                if (!keyboard) {
                    Box(Modifier.fillMaxWidth().trailCard(Sky, 22.dp)) {
                        CityStrip(Modifier.matchParentSize())
                        Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 16.dp),
                            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Sprite(TrailSprite.HIKER, 92.dp)
                            Box(Modifier.padding(bottom = 42.dp).trailCard(Color.White, 10.dp, depth = 2.dp)
                                .padding(horizontal = 10.dp, vertical = 4.dp)) {
                                if (recording != null || speech.playing) SoundBars(true, Modifier.width(42.dp))
                                else Icon(Icons.Rounded.SwapHoriz, null, tint = TrailInk)
                            }
                            Sprite(TrailSprite.BIRD, 86.dp, bounce = true)
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(if (practice) "Start the conversation" else "Take turns speaking",
                        fontSize = 24.sp, fontWeight = FontWeight.Black, lineHeight = 30.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(if (practice) "Speak or type your first line. Use English, Kannada or a mix."
                        else "Tap “To Kannada” for your turn and “To English” when they reply in Kannada.",
                        Modifier.padding(horizontal = 18.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = Color.DarkGray)
                }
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
                items(turns.toList().asReversed()) { turn ->
                    ConversationBubble(
                        if (coach) turn else turn.copy(suggestion = ""), practice, savedPhrases.any { it.kannada == turn.phrase?.kannada },
                        onSave = onToggleSave,
                        onEnglish = { speech.play(it.english, "en-IN") },
                        onShow = { speech.silence(); onShowFullscreen(it) },
                        onPlay = { phrase, slow ->
                            speech.play(phrase.kannada, pace = if (slow) .78f else 1f)
                        }
                    )
                }
                if (practice && turns.size == 1 && submitted == 0 && !keyboard && !busy) {
                    item { StreetScene(situation) }
                }
            }
        }
        (problem ?: speech.error)?.let {
            Text(it, color = MaterialTheme.colorScheme.error, maxLines = 3, fontSize = 13.sp, lineHeight = 18.sp)
        }
        if (problem != null && draft.isNotBlank()) TextButton(enabled = !busy, onClick = { send(draft, english, speech) }) {
            Text("Retry this message")
        }
        if (speech.transcribing) {
            Text("Processing speech…")
            LinearProgressIndicator(Modifier.fillMaxWidth())
        } else if (recording != null) Text("Listening… pause or tap Stop", color = Color(0xFF06534D))
        if (practice && !busy && draft.isBlank()) {
            MinimalChipGroup(listOf("Mixed", "Kannada", "English"), mic, { mic = it })
            Spacer(Modifier.height(10.dp))
        }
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
            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = TrailInk),
            maxLines = 3,
            placeholder = { Text(if (practice) "Type your reply" else "Type a phrase") },
            trailingIcon = {
                IconButton(enabled = draft.isNotBlank() && !busy, onClick = { send(draft, english, speech) }) {
                    Icon(Icons.AutoMirrored.Rounded.Send, if (practice) "Send" else "Translate")
                }
            }
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val languages = if (practice) listOf(when (mic) { "English" -> SpeechInput.English; "Kannada" -> SpeechInput.Kannada; else -> SpeechInput.Practice }) else listOf(SpeechInput.Auto, SpeechInput.Kannada)
            languages.forEach { language ->
                val active = recording == language
                TrailButton(
                    text = when {
                        active -> "Stop"
                        practice -> "Speak your reply"
                        language == SpeechInput.Auto -> "To Kannada"
                        else -> "To English"
                    },
                    onClick = {
                        focus.clearFocus()
                        problem = null
                        speech.toggle(language)
                    },
                    enabled = !processing && draft.isBlank() && (recording == null || active),
                    icon = if (active) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    fill = if (active) Color(0xFFFFADA2) else if (language == SpeechInput.Kannada) blue else amber,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (help) {
        ModalBottomSheet(onDismissRequest = { help = false }, containerColor = Color.White) {
            LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Sprite(TrailSprite.BIRD, 46.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(if (practice) "Try a reply" else "Ask again", fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                    Text(if (practice) "Choose a line to edit before sending." else "Tap to play a phrase in Kannada.")
                    speech.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
                if (practice) item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Show tips as I talk", Modifier.weight(1f))
                        Switch(checked = coach, onCheckedChange = { coach = it })
                    }
                }
                val relevant = if (practice) listOfNotNull(scene?.target) + trailStops.flatten()
                    .filter { it.practiceFor(it.phrases().first()).title == scene?.title }
                    .flatMap { it.phrases() }.filter { it.situation != "Counting" }.take(5) else emptyList()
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
        icon = { Sprite(TrailSprite.BIRD, 54.dp) },
        containerColor = Color.White,
        onDismissRequest = { end = false },
        title = { Text(if (practice) "End practice?" else "End conversation?") },
        text = { Text(if (practice && submitted > 0 && !processing) "Review your replies and save useful phrases before leaving." else "This closes the conversation. Your bookmarks will stay in Saved.") },
        confirmButton = {
            val review = practice && submitted > 0 && !processing
            TextButton(onClick = {
                if (review) { end = false; recap = true } else onBack()
            }) { Text(if (review) "View recap" else "End") }
        },
        dismissButton = { TextButton(onClick = { end = false }) { Text("Keep talking") } }
    )
}

@Composable
private fun ConversationBubble(
    turn: ChatTurn, practice: Boolean, saved: Boolean,
    onSave: (SavedPhrase) -> Unit, onEnglish: (SavedPhrase) -> Unit, onShow: (SavedPhrase) -> Unit, onPlay: (SavedPhrase, Boolean) -> Unit
) {
    val phrase = turn.phrase
    val foregroundEnglish = !practice && !turn.mine
    Box(Modifier.fillMaxWidth(), contentAlignment = if (turn.mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(Modifier.fillMaxWidth(.93f).trailCard(
            if (turn.mine) Color(0xFFFFE3AC) else Color(0xFFD9E5FF), 16.dp, depth = 2.dp
        ).padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)) {
            Text(
                if (practice) { if (turn.mine) "You" else "Practice partner" }
                else if (turn.mine) "To Kannada" else "Kannada → English",
                color = TrailInk, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp
            )
            if (phrase == null) {
                Text(turn.said, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (turn.suggestion.isNotBlank()) Text("Try saying “${turn.suggestion}”", fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
            } else {
                if (practice) Reading(phrase.kannada, phrase.roman, phrase.english)
                else {
                    Text(if (foregroundEnglish) phrase.english else phrase.kannada,
                        fontSize = 21.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
                    if (phrase.roman.isNotBlank()) Text(phrase.roman, fontSize = 15.sp)
                    Text(if (foregroundEnglish) phrase.kannada else phrase.english, color = Color.DarkGray)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (practice) IconButton(onClick = { onPlay(phrase, false) }) { Icon(Icons.Rounded.PlayArrow, "Play translation") }
                    else {
                        TextButton(onClick = { onEnglish(phrase) }, modifier = Modifier.width(46.dp), contentPadding = PaddingValues(0.dp)) { Text("EN") }
                        TextButton(onClick = { onPlay(phrase, false) }, modifier = Modifier.width(46.dp), contentPadding = PaddingValues(0.dp)) { Text("ಕ") }
                    }
                    TextButton(onClick = { onPlay(phrase, true) }) { Text("Slow ಕ") }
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
