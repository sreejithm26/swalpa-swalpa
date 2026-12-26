package com.sarvam.prototype.ui.screens.speak

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File

// Kept only on the navigation stack so returning from Live Talk restores the same cards.
internal class SnapSession {
    var photo by mutableStateOf<SnapPhoto?>(null)
    var result by mutableStateOf<SnapScene?>(null)
    var intent by mutableIntStateOf(0)
    var example by mutableStateOf(false)
    val questions = mutableStateListOf<SnapTurn>()
    var draft by mutableStateOf("")

    fun show(scene: SnapScene?, sample: Boolean = false) {
        if (scene == null || result != null) {
            questions.clear()
            draft = ""
        }
        result = scene
        intent = 0
        example = sample
    }
}

@Composable
internal fun SnapScreen(
    session: SnapSession, api: SarvamApiClient, player: AudioPlayer, saved: List<SavedPhrase>,
    onSave: (SavedPhrase) -> Unit, onShow: (SavedPhrase) -> Unit, onLive: (SavedPhrase) -> Unit,
    onAsk: () -> Unit, onPractice: (RoleplayScenario) -> Unit, onReview: (List<SavedPhrase>) -> Unit, onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val scroll = rememberScrollState()
    val speech = rememberSpeechControls(api, player) { _, _ -> }
    var playing by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var description by rememberSaveable { mutableStateOf("") }
    var editing by rememberSaveable { mutableStateOf(false) }
    var capture by rememberSaveable { mutableStateOf<String?>(null) }
    val scene = session.result
    val photo = session.photo

    fun resetAudio() {
        speech.silence()
        speech.error = null
    }
    @Composable
    fun AskButton() {
        TrailButton(if (photo != null) "Ask about this photo" else "Ask about this scene",
            { resetAudio(); focus.clearFocus(); onAsk() }, Modifier.fillMaxWidth(),
            Icons.Rounded.QuestionAnswer, fill = Mint, compact = true)
    }
    fun clear() {
        resetAudio()
        focus.clearFocus()
        session.photo = null
        session.show(null)
        description = ""
        error = null
        editing = false
        scope.launch { scroll.scrollTo(0) }
    }
    fun prepare(uri: Uri, temporary: File? = null) {
        error = null
        loading = "Preparing your photo…"
        scope.launch {
            try {
                session.photo = context.readSnap(uri)
                session.show(null)
                editing = false
                description = ""
                scroll.scrollTo(0)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error = "Couldn’t open this photo. Try another image or describe the scene."
            } finally {
                temporary?.delete()
                loading = ""
            }
        }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val file = capture?.let { File(it) }
        capture = null
        if (ok && file != null) prepare(Uri.fromFile(file), file) else file?.delete()
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) prepare(uri)
    }
    fun generate() {
        val textOnly = editing
        val text = description.trim()
        if (loading.isNotEmpty() || (if (textOnly) text.isEmpty() else photo == null)) return
        focus.clearFocus()
        resetAudio()
        error = null
        loading = if (textOnly) "Finding useful phrases…" else "Looking at your scene…"
        scope.launch {
            try {
                if (!textOnly) {
                    description = api.identifyScene(requireNotNull(photo).jpeg)
                    editing = true
                    loading = "Finding phrases for $description…"
                }
                val result = api.snapConversation(description.trim())
                session.show(result)
                editing = false
                scroll.scrollTo(0)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e is UnclearScene) {
                    description = ""
                    editing = true
                }
                error = when {
                    e is UnclearScene -> "What would you like to do here? Pick a situation or type a few words."
                    e is InvalidPhrases || e is org.json.JSONException -> "I couldn’t get reliable Kannada phrases. Check the description and try again."
                    e.message?.startsWith("HTTP 400") == true || e.message?.startsWith("HTTP 422") == true ->
                        "Sarvam couldn’t read this request. Try another photo or describe the scene."
                    else -> e.userMessage()
                }
            } finally {
                loading = ""
            }
        }
    }

    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 18.dp, vertical = 8.dp)) {
        MinimalTopBar("Snap & Speak", onBack) {
            if (loading.isBlank() && (photo != null || scene != null || editing)) {
                TextButton(onClick = ::clear) { Text("Start over", color = Iris, fontWeight = FontWeight.Bold) }
            }
        }
        Column(Modifier.fillMaxWidth().verticalScroll(scroll).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (photo != null && scene == null && !editing) {
                Box(Modifier.fillMaxWidth().height(248.dp).trailCard(TrailInk),
                    contentAlignment = Alignment.Center) {
                    Image(photo.bitmap.asImageBitmap(), "Selected photo", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                }
            }
            if (loading.isNotEmpty()) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = Iris)
                Text(loading, fontWeight = FontWeight.Bold)
            } else if (editing) {
                PromptCard("Text only", "Where are you and what do you need?", Mint)
                error?.let { Text(it, color = TrailInk) }
                MinimalChipGroup(listOf("Auto ride", "Café", "Shopping", "Bus stop", "Directions", "At work"),
                    description, { description = it; error = null })
                OutlinedTextField(description, { description = it.take(180) }, Modifier.fillMaxWidth(),
                    minLines = 2, maxLines = 5, shape = RoundedCornerShape(16.dp),
                    placeholder = { Text("I’m at a fruit stall buying mangoes") })
                Text("Only this description goes to Sarvam.", color = Color.DarkGray, fontSize = 14.sp)
                PrimaryPillButton("Get phrases", ::generate, enabled = description.isNotBlank())
                if (photo != null) AskButton()
                TextButton(onClick = { editing = false; error = null; focus.clearFocus() }) { Text("Cancel") }
            } else if (scene == null) {
                if (photo == null) {
                    Box(Modifier.fillMaxWidth().trailCard(Mint)) {
                        CityStrip(Modifier.matchParentSize())
                        Column(Modifier.padding(start = 18.dp, end = 116.dp, top = 22.dp, bottom = 56.dp)) {
                            EyebrowLabel("Bengaluru", color = TrailInk)
                            Spacer(Modifier.height(6.dp))
                            Text("What can I say here?", color = TrailInk, fontWeight = FontWeight.Black,
                                fontSize = 26.sp, lineHeight = 30.sp)
                        }
                        Box(Modifier.align(Alignment.CenterEnd).padding(end = 14.dp, bottom = 20.dp)) { PixelCamera(92.dp) }
                    }
                    Text("Show a menu, a bus stop or a shop. Get short Kannada lines and replies you might hear.")
                } else {
                    Text("Ready to find phrases?", fontSize = 21.sp, fontWeight = FontWeight.Black)
                    Text("Tap below to send a smaller copy to Sarvam. Leave out faces, IDs and private details.")
                    PrimaryPillButton("Send photo & get phrases", ::generate, icon = Icons.Rounded.AutoAwesome)
                    AskButton()
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TrailButton("Camera", {
                        try {
                            val file = context.newSnapCapture()
                            capture = file.absolutePath
                            camera.launch(FileProvider.getUriForFile(context, context.packageName + ".snap", file))
                        } catch (_: Exception) {
                            capture?.let { File(it).delete() }
                            capture = null
                            error = "Camera unavailable. Choose a photo instead."
                        }
                    }, Modifier.weight(1f), Icons.Rounded.PhotoCamera, fill = Mango, compact = true)
                    TrailButton("Gallery", {
                        try {
                            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } catch (_: Exception) {
                            error = "No photo picker available. Try the camera or type a description."
                        }
                    }, Modifier.weight(1f), Icons.Rounded.PhotoLibrary, fill = Sky, compact = true)
                }
                if (photo == null) Text("You’ll preview the photo before sending it to Sarvam.",
                    color = Color.DarkGray, fontSize = 14.sp)
                SecondaryPillButton("Describe the scene", { editing = true; error = null }, icon = Icons.Rounded.Edit)
                if (photo == null) {
                    HorizontalDivider(color = Outline)
                    EyebrowLabel("Try it without a photo")
                    TrailButton("Explore a café example", { session.show(cafeExample, true); error = null },
                        Modifier.fillMaxWidth(), Icons.Rounded.LocalCafe, fill = Lilac)
                }
            } else {
                val pick = scene.exchanges[session.intent]
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (photo != null) {
                        Image(photo.bitmap.asImageBitmap(), "Scene thumbnail",
                            Modifier.size(66.dp).clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.Crop)
                    }
                    Column(Modifier.weight(1f)) {
                        EyebrowLabel(if (session.example) "Example scene" else "Suggested scene", color = Iris)
                        Text(scene.title, fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Black)
                    }
                    TextButton(onClick = {
                        resetAudio()
                        description = scene.title
                        editing = true
                    }) { Text("Edit scene", color = Iris, fontWeight = FontWeight.Bold) }
                }
                AskButton()
                MinimalChipGroup(scene.exchanges.map { it.intent }, pick.intent, { intent ->
                    resetAudio()
                    session.intent = scene.exchanges.indexOfFirst { it.intent == intent }
                })
                listOfNotNull(pick.say, pick.hear).forEachIndexed { index, phrase ->
                    val mine = index == 0
                    val bookmarked = saved.any { it.kannada == phrase.kannada }
                    Column(Modifier.fillMaxWidth().trailCard(if (mine) Color(0xFFFFE7B9) else Color(0xFFDCE7FF))
                        .padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EyebrowLabel(if (mine) "You can say" else "You might hear", Modifier.weight(1f), TrailInk)
                            IconButton(onClick = { resetAudio(); onShow(phrase) }) {
                                Icon(Icons.Rounded.Fullscreen, "Show full screen")
                            }
                            IconButton(onClick = { onSave(phrase) }) {
                                Icon(if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    if (bookmarked) "Remove bookmark" else "Save phrase")
                            }
                        }
                        Reading(phrase.kannada, phrase.roman, phrase.english, compact = true)
                        Row {
                            listOf(1f, .78f).forEach { speed ->
                                TextButton(onClick = {
                                    playing = phrase.id + speed
                                    speech.play(phrase.kannada, pace = speed)
                                }) {
                                    Icon(Icons.Rounded.PlayArrow, null, tint = TrailInk)
                                    Text(if (speech.playing && playing == phrase.id + speed) "Playing…"
                                        else if (speed == 1f) "Listen" else "Slow", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                speech.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                PrimaryPillButton("Start live talk", { resetAudio(); onLive(pick.say) }, icon = Icons.Rounded.Mic)
                SecondaryPillButton("Practise this scene", {
                    resetAudio()
                    onPractice(RoleplayScenario("Custom", scene.title, "${scene.title} · ${pick.intent}", target = pick.say))
                })
                TrailButton("Review these phrases", {
                    resetAudio()
                    onReview(listOf(pick.say) + scene.exchanges.filter { it != pick }.map { it.say })
                }, Modifier.fillMaxWidth(), fill = Mint)
                if (!session.example) Text("AI suggestions can be inaccurate. Check the scene before speaking.",
                    color = Color.DarkGray, fontSize = 13.sp)
            }
            if (!editing) error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
}

