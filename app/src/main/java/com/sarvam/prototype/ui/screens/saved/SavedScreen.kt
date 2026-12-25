package com.sarvam.prototype.ui.screens.saved

import androidx.compose.foundation.background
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
import com.sarvam.prototype.ui.components.PrimaryPillButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SarvamConfigStore
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground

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
    onStartReviewSession: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit
) {
    val charcoal = Color(0xFF141417)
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
                EyebrowLabel("Sarvam API Key")
                Spacer(modifier = Modifier.height(8.dp))

                SolidCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        "Active key: ${configStore.getMaskedKey()}",
                        color = charcoal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        if (configStore.hasCustomApiKey()) "Using custom key saved on device."
                        else "Loaded from .env BuildConfig.",
                        color = Color(0xFF7B7A85),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        label = { Text("Override API subscription key") },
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
                            status = "Custom API key saved locally."
                        }
                    )
                    if (configStore.hasCustomApiKey()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        SecondaryPillButton(
                            text = "Revert to .env key",
                            onClick = {
                                configStore.clearCustomApiKey()
                                status = "Reverted to .env key."
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                EyebrowLabel("Privacy & Storage")
                Spacer(modifier = Modifier.height(8.dp))

                SolidCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        "Saved phrases stay on this device. Speech and text requests are sent directly to api.sarvam.ai using your key.",
                        color = Color(0xFF7B7A85),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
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
        val matches = remember(phrases, query) {
            phrases.filter { phrase ->
                listOf(phrase.situation, phrase.english, phrase.kannada, phrase.roman)
                    .any { it.contains(query.trim(), ignoreCase = true) }
            }
        }
        Column(Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 92.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Saved", Modifier.weight(1f), fontSize = 30.sp, fontWeight = FontWeight.Black)
                IconButton(onClick = onPreferences) {
                    Icon(Icons.Rounded.Tune, "Preferences")
                }
            }
            Spacer(Modifier.height(10.dp))
            if (phrases.isEmpty()) {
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
                speech.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                key(query) {
                    LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 12.dp)) {
                        if (query.isBlank()) item {
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF9FB8FF))
                                    .clickable(onClick = onStartReviewSession).padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("Review my phrases", fontWeight = FontWeight.Black, fontSize = 18.sp)
                                    Text(phrases.size.toString() + " saved on this device", color = charcoal, fontSize = 14.sp)
                                }
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null)
                            }
                        }
                        if (matches.isEmpty()) item {
                            Text("No phrases found. Try another spelling or situation.", Modifier.padding(vertical = 12.dp))
                        }
                        items(matches, key = { it.id }) { phrase ->
                            Row(Modifier.fillMaxWidth().clickable {
                                speech.silence()
                                onShowFullscreen(phrase)
                            }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    EyebrowLabel(phrase.situation)
                                    Text(phrase.english, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text(phrase.kannada, fontSize = 16.sp, color = Color(0xFF06534D))
                                    if (phrase.roman.isNotBlank()) Text(phrase.roman, fontSize = 14.sp, color = Color.DarkGray)
                                }
                                IconButton(onClick = { speech.play(phrase.kannada) }) {
                                    Icon(Icons.Rounded.PlayArrow, "Play Kannada")
                                }
                                IconButton(onClick = {
                                    configStore.removePhrase(phrase.id)
                                    onPhrasesChanged()
                                }) { Icon(Icons.Rounded.Bookmark, "Remove bookmark") }
                            }
                            HorizontalDivider(color = Color(0xFFE2E2E8))
                        }
                    }
                }
            }
        }
    }
}
