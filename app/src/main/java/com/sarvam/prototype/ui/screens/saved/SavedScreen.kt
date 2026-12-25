package com.sarvam.prototype.ui.screens.saved

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SarvamConfigStore
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.PrimaryPillButton
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch

@Composable
fun SavedScreen(
    phrases: List<SavedPhrase>,
    configStore: SarvamConfigStore,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    showPreferencesInitially: Boolean,
    onPhrasesChanged: () -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit
) {
    val scope = rememberCoroutineScope()
    var showPreferences by remember(showPreferencesInitially) { mutableStateOf(showPreferencesInitially) }
    var apiKeyInput by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }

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
                        Text("Done", color = SwalpaColors.Violet, fontWeight = FontWeight.Bold)
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))
            EyebrowLabel("Sarvam API Key")
            Spacer(modifier = Modifier.height(8.dp))

            SolidCard(contentPadding = PaddingValues(16.dp)) {
                Text("Active key: ${configStore.getMaskedKey()}", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    if (configStore.hasCustomApiKey()) "Using custom key saved on device."
                    else "Loaded from .env BuildConfig.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    label = { Text("Override API subscription key") },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SwalpaColors.Background,
                        unfocusedContainerColor = SwalpaColors.Background
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrimaryPillButton(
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
                    style = MaterialTheme.typography.bodyMedium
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
                TextButton(
                    onClick = {
                        configStore.resetStarterPhrases()
                        onPhrasesChanged()
                        status = "Starter Bengaluru phrases restored."
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Restore starter phrases", color = SwalpaColors.Violet)
                }
            }

            status?.let {
                Spacer(modifier = Modifier.height(10.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Jade))
            }
        }
        return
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
                Spacer(modifier = Modifier.height(4.dp))
                Text("My Kannada", style = MaterialTheme.typography.displaySmall)
                Text("${phrases.size} saved phrases on this device.", style = MaterialTheme.typography.bodyMedium)
            }
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = SwalpaColors.Surface,
                border = BorderStroke(1.dp, SwalpaColors.Border)
            ) {
                IconButton(onClick = { showPreferences = true }) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Preferences", tint = SwalpaColors.Ink)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (phrases.isEmpty()) {
            SolidCard(containerColor = SwalpaColors.SurfaceMuted) {
                Text("No saved phrases yet.", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Save any phrase from Speak or restore starter phrases in Preferences.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                phrases.forEach { phrase ->
                    SolidCard(
                        onClick = { onShowFullscreen(phrase) },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(phrase.english, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(phrase.kannada, fontSize = 16.sp, color = SwalpaColors.Jade, fontWeight = FontWeight.SemiBold)
                                Text(phrase.roman, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        apiClient.textToSpeech(phrase.kannada, "kn-IN", "bulbul:v3", "shubh")
                                            .onSuccess { audioPlayer.playBase64Wav(it.base64Wav) }
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = SwalpaColors.Violet)
                            }
                            IconButton(
                                onClick = {
                                    configStore.removePhrase(phrase.id)
                                    onPhrasesChanged()
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = SwalpaColors.SecondaryInk)
                            }
                        }
                    }
                }
            }
        }
    }
}
