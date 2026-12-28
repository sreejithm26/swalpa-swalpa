package com.sarvam.prototype.ui.screens.saved

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.sarvam.prototype.ui.screens.speak.rememberSpeechControls
import com.sarvam.prototype.ui.components.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.ReadingMode
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import com.sarvam.prototype.data.SarvamConfigStore
import com.sarvam.prototype.data.SavedPhrase

@Composable
fun SavedScreen(
    phrases: List<SavedPhrase>,
    onTranslate: () -> Unit,
    configStore: SarvamConfigStore,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    showPreferences: Boolean,
    onPreferences: () -> Unit,
    onBack: () -> Unit,
    onPhrasesChanged: () -> Unit,
    onStartReviewSession: (List<SavedPhrase>) -> Unit,
    onMode: (ReadingMode) -> Unit,
    dueCount: Int,
    onDue: () -> Unit,
    onLab: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit
) {
    val scope = rememberCoroutineScope()
    val study = configStore.study
    val charcoal = TrailInk
    var clear by remember { mutableStateOf(false) }
    var apiKeyInput by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }

    SwalpaPatternBackground {
        if (showPreferences) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                MinimalTopBar(
                    title = "Preferences",
                    onBack = onBack,
                    trailingAction = {
                        TextButton(onClick = onBack) {
                            Text("Done", color = charcoal, fontWeight = FontWeight.Bold)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))
                val hostedBuild = com.sarvam.prototype.BuildConfig.SWALPA_ENDPOINT.isNotBlank()
                val hasDefault = hostedBuild || com.sarvam.prototype.BuildConfig.SARVAM_API_KEY.isNotBlank()
                var editingKey by rememberSaveable { mutableStateOf(!hasDefault && !configStore.hasCustomApiKey()) }
                SecondaryPillButton(
                    text = if (editingKey) "Hide API settings" else if (hostedBuild) "Use a personal key (optional)" else "Sarvam API key",
                    icon = Icons.Rounded.Key, onClick = { editingKey = !editingKey }
                )
                if (editingKey) {
                    Spacer(Modifier.height(12.dp))
                    EyebrowLabel("Sarvam API Key")
                    Spacer(modifier = Modifier.height(8.dp))

                    SolidCard(contentPadding = PaddingValues(16.dp)) {
                        Text(
                            if (hostedBuild && !configStore.hasCustomApiKey()) "Swalpa online" else "Active key: ${configStore.getMaskedKey()}",
                            color = charcoal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (configStore.hasCustomApiKey()) "Using custom key saved on device."
                            else if (hostedBuild) "Online features are included. No personal key needed."
                            else if (hasDefault) "Using the default key." else "Add your key to use online features.",
                            color = Color(0xFF5E5972),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = { apiKeyInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            label = { Text("Sarvam API subscription key") },
                            visualTransformation = PasswordVisualTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFFAFAFC),
                                unfocusedContainerColor = Color(0xFFFAFAFC),
                                focusedBorderColor = charcoal,
                                unfocusedBorderColor = Color(0xFFE7E6EE)
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BoldVioletButton(
                            text = "Save custom key",
                            icon = Icons.Rounded.Key,
                            enabled = apiKeyInput.isNotBlank(),
                            onClick = {
                                configStore.setCustomApiKey(apiKeyInput)
                                apiKeyInput = ""
                                editingKey = false
                                status = "Custom API key saved locally."
                            }
                        )
                        if (configStore.hasCustomApiKey()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            SecondaryPillButton(
                                text = if (hostedBuild) "Use Swalpa online" else if (hasDefault) "Use default key" else "Remove key",
                                onClick = {
                                    configStore.clearCustomApiKey()
                                    status = "Custom key removed."
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                PromptCard("Reading practice", "How do you like to read?", Lilac)
                Spacer(Modifier.height(14.dp))
                ReadingMode.entries.forEach { mode ->
                    val chosen = LocalReading.current == mode
                    Row(Modifier.fillMaxWidth().trailCard(if (chosen) Mint else Color.White, 14.dp,
                        if (chosen) TrailInk else Outline, 2.dp).clickable { onMode(mode) }
                        .padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = chosen, onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = TrailInk))
                        Spacer(Modifier.width(12.dp))
                        Text(mode.label, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Text("Applies to lessons, phrase cards and practice. Live translations always show the meaning.", fontSize = 14.sp)
                Spacer(modifier = Modifier.height(18.dp))
                EyebrowLabel("Privacy & Storage", color = Iris)
                Spacer(modifier = Modifier.height(8.dp))

                SolidCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        "Bookmarks and review history stay on this device. Online requests share text, voice or photos with Sarvam through Swalpa unless you use a personal key. Recently translated text and played lesson audio are cached on this device.",
                        color = Color(0xFF5E5972),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    var downloading by remember { mutableStateOf(false) }
                    var cacheStatus by remember { mutableStateOf("") }
                    PrimaryPillButton("Download help phrases", {
                        downloading = true
                        scope.launch {
                            val help = com.sarvam.prototype.data.BengaluruPhraseCatalog.askAgainPhrases
                            var ready = 0
                            for (phrase in help) {
                                if (apiClient.textToSpeech(phrase.kannada).isSuccess) ready++
                                cacheStatus = "$ready of ${help.size} available offline"
                            }
                            downloading = false
                        }
                    }, enabled = !downloading)
                    Text(cacheStatus.ifEmpty { "Keep four spoken help phrases ready for weak connections." }, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    SecondaryPillButton("Clear offline cache", {
                        scope.launch {
                            kotlinx.coroutines.withContext(Dispatchers.IO) { apiClient.cache?.clear() }
                            cacheStatus = "Offline cache cleared."
                        }
                    }, enabled = !downloading)
                    Spacer(Modifier.height(8.dp))
                    SecondaryPillButton(
                        text = "Clear saved phrases",
                        icon = Icons.Rounded.DeleteOutline,
                        onClick = { clear = true }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SecondaryPillButton(
                        text = "Replay welcome screen",
                        icon = Icons.Rounded.Replay,
                        onClick = onReplayOnboarding
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            configStore.resetStarterPhrases()
                            onPhrasesChanged()
                            status = "Starter Bengaluru phrases restored."
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Restore starter phrases", color = charcoal, fontWeight = FontWeight.Bold)
                    }
                }

                var developer by rememberSaveable { mutableStateOf(false) }
                TextButton(onClick = { developer = !developer }) {
                    Text(if (developer) "Hide developer settings" else "Developer settings")
                }
                if (developer) {
                    EyebrowLabel("Voice checks · transcripts / recordings")
                    com.sarvam.prototype.ui.screens.speak.SpeechInput.entries.forEach { language ->
                        val label = if (language.name == "Practice") "Mixed" else language.name
                        Text("$label · ${study.count("transcribed:" + language.name)} / ${study.count("mic:" + language.name)}")
                    }
                    Text("Counts only. A transcript may still contain mistakes.", fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    if (!hostedBuild || configStore.hasCustomApiKey()) SecondaryPillButton("Open API Lab", onLab)
                }
                status?.let {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(it, color = Color(0xFF0E7C73), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (clear) AlertDialog(
                onDismissRequest = { clear = false },
                title = { Text("Clear saved phrases?") },
                text = { Text("This removes all bookmarks on this device. Your lesson progress stays the same.") },
                confirmButton = { TextButton(onClick = {
                    configStore.clearSavedPhrases()
                    onPhrasesChanged()
                    status = "Saved phrases cleared."
                    clear = false
                }) { Text("Clear") } },
                dismissButton = { TextButton(onClick = { clear = false }) { Text("Cancel") } }
            )
            return@SwalpaPatternBackground
        }

        val speech = rememberSpeechControls(apiClient, audioPlayer) { _, _ -> }
        var query by rememberSaveable { mutableStateOf("") }
        var selected by rememberSaveable { mutableStateOf("All") }
        var filing by remember { mutableStateOf<SavedPhrase?>(null) }
        var version by remember { mutableIntStateOf(0) }
        val folders = remember(phrases, version) { phrases.map { study.collection(it) }.filter { it.isNotEmpty() }.distinct() }
        val options = listOf("All") + folders.map { "★ $it" } + phrases.map { it.situation }.distinct()
        val active = selected.takeIf { it in options } ?: "All"
        val matches = remember(phrases, query, active, version) {
            phrases.filter { phrase ->
                (active == "All" || phrase.situation == active || active == "★ " + study.collection(phrase)) &&
                    listOf(phrase.situation, phrase.english, phrase.kannada, phrase.roman, study.collection(phrase))
                        .any { it.contains(query.trim(), ignoreCase = true) }
            }
        }
        filing?.let { phrase ->
            var name by remember { mutableStateOf(study.collection(phrase)) }
            AlertDialog(icon = { Sprite(TrailSprite.CHEST, 52.dp) }, containerColor = Color.White,
                onDismissRequest = { filing = null }, title = { Text("Move to collection") },
                text = {
                    Column {
                        OutlinedTextField(name, { name = it.take(36) }, singleLine = true, label = { Text("Collection name") })
                        if (folders.isNotEmpty()) MinimalChipGroup(folders, name, { name = it })
                        TextButton(onClick = { name = "" }) { Text("Remove from collection") }
                    }
                },
                confirmButton = { TextButton(onClick = {
                    study.file(phrase, name)
                    version++
                    filing = null
                }) { Text("Save") } },
                dismissButton = { TextButton(onClick = { filing = null }) { Text("Cancel") } })
        }
        Column(Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 92.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Saved", Modifier.weight(1f), fontSize = 30.sp, fontWeight = FontWeight.Black)
                if (dueCount > 0) TextButton(onClick = onDue) { Text("$dueCount due") }
                IconButton(onClick = onPreferences) {
                    Icon(Icons.Rounded.Tune, "Preferences")
                }
            }
            Spacer(Modifier.height(10.dp))
            if (phrases.isEmpty()) {
                CityBanner("Your collection", "Save your first phrase", TrailSprite.CHEST, Mango)
                Spacer(Modifier.height(16.dp))
                Text("Bookmark a phrase in Learn, Translate or Live talk to review it here.")
                Spacer(Modifier.height(20.dp))
                PrimaryPillButton("Translate a phrase", onTranslate)
            } else {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                    placeholder = { Text("Find a word, phrase or situation") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, "Clear search")
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))
                MinimalChipGroup(options, active, { selected = it })
                speech.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                key(query, active) {
                    LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 12.dp)) {
                        if (matches.isNotEmpty()) item {
                            Row(
                                Modifier.fillMaxWidth().trailCard(Mango)
                                    .clickable { onStartReviewSession(matches) }.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Sprite(TrailSprite.CHEST, 56.dp)
                                Column(Modifier.weight(1f)) {
                                    EyebrowLabel(if (matches.size == 1) "1 phrase" else "${matches.size} phrases", color = TrailInk)
                                    Text("Start review", fontWeight = FontWeight.Black, fontSize = 21.sp, lineHeight = 26.sp)
                                }
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null)
                            }
                        }
                        if (matches.isEmpty()) item {
                            Text("No phrases found. Try another spelling or situation.", Modifier.padding(vertical = 12.dp))
                        }
                        items(matches, key = { it.id }) { phrase ->
                            Row(Modifier.fillMaxWidth().padding(top = 12.dp).trailCard(edge = Outline, depth = 2.dp).clickable {
                                speech.silence()
                                onShowFullscreen(phrase)
                            }.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    EyebrowLabel(listOf(phrase.situation, study.collection(phrase)).filter { it.isNotBlank() }.joinToString(" · "), color = Iris)
                                    Spacer(Modifier.height(4.dp))
                                    Reading(phrase.kannada, phrase.roman, phrase.english, compact = true)
                                }
                                Column {
                                    IconButton(onClick = { filing = phrase }) {
                                        Icon(Icons.Rounded.Folder, "Move to collection")
                                    }
                                    IconButton(onClick = { speech.play(phrase.kannada) },
                                        modifier = Modifier.padding(4.dp).size(40.dp).trailCard(Sky, 12.dp, depth = 2.dp)) {
                                        Icon(Icons.Rounded.PlayArrow, "Play Kannada", tint = TrailInk)
                                    }
                                }
                                IconButton(onClick = {
                                    configStore.removePhrase(phrase.id)
                                    onPhrasesChanged()
                                }) { Icon(Icons.Rounded.Bookmark, "Remove bookmark") }
                            }
                        }
                    }
                }
            }
        }
    }
}
