package com.sarvam.prototype.ui.screens.saved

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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.PlayerProgress
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SarvamConfigStore
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.GamifiedXpHud
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import kotlinx.coroutines.launch

@Composable
fun SavedScreen(
    phrases: List<SavedPhrase>,
    progress: PlayerProgress,
    configStore: SarvamConfigStore,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    showPreferencesInitially: Boolean,
    onPhrasesChanged: () -> Unit,
    onStartReviewSession: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit
) {
    val charcoal = Color(0xFF141417)
    val scope = rememberCoroutineScope()
    var showPreferences by remember(showPreferencesInitially) { mutableStateOf(showPreferencesInitially) }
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
                    onBack = { showPreferences = false },
                    trailingAction = {
                        TextButton(onClick = { showPreferences = false }) {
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
                        onClick = {
                            configStore.clearSavedPhrases()
                            onPhrasesChanged()
                            status = "Saved phrases cleared."
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SecondaryPillButton(
                        text = "Replay welcome & situation picker",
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
            return@SwalpaPatternBackground
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    EyebrowLabel("Bengaluru")
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("My Kannada", color = charcoal, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Your phrases, saved on this device.", color = Color(0xFF7B7A85), fontSize = 13.sp)
                }
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE7E6EE))
                ) {
                    IconButton(onClick = { showPreferences = true }) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Preferences", tint = charcoal)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            GamifiedXpHud(progress = progress)
            Spacer(modifier = Modifier.height(14.dp))

            // Flat bold pink/charcoal hero review card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFFF669A8))
                    .clickable(onClick = onStartReviewSession)
                    .padding(20.dp)
            ) {
                Column {
                    Surface(shape = RoundedCornerShape(12.dp), color = charcoal) {
                        Text(
                            text = "${phrases.size} SAVED PHRASES · +20 XP",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Today's practice", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Try a new variation of what you saved.", color = Color.White.copy(alpha = 0.88f), fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = Color.White) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Review my phrases", color = charcoal, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(charcoal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text("Your phrases", color = charcoal, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(12.dp))

            if (phrases.isEmpty()) {
                SolidCard(containerColor = Color.White) {
                    Text("No saved phrases yet.", color = charcoal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Save any phrase from Say it or restore starter phrases in Preferences.", color = Color(0xFF7B7A85), fontSize = 13.sp)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    phrases.forEachIndexed { idx, phrase ->
                        val pillBg = when (idx % 3) {
                            0 -> Color(0xFFBEAFFF)
                            1 -> Color(0xFFFFC15A)
                            else -> Color(0xFF9FB8FF)
                        }
                        SolidCard(
                            onClick = { onShowFullscreen(phrase) },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = pillBg
                                ) {
                                    Text(
                                        text = phrase.situation,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = charcoal
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(phrase.english, color = charcoal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(phrase.kannada, fontSize = 14.sp, color = Color(0xFF0E7C73), fontWeight = FontWeight.SemiBold)
                                    Text(phrase.roman, color = Color(0xFF7B7A85), fontSize = 12.sp)
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            apiClient.textToSpeech(phrase.kannada, "kn-IN", "bulbul:v3", "shubh")
                                                .onSuccess { audioPlayer.playBase64Wav(it.base64Wav) }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = charcoal)
                                }
                                IconButton(
                                    onClick = {
                                        configStore.removePhrase(phrase.id)
                                        onPhrasesChanged()
                                    }
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = Color(0xFF7B7A85))
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
