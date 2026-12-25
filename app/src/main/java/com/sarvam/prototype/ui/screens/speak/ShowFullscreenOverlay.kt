package com.sarvam.prototype.ui.screens.speak

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.PrimaryPillButton
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch

@Composable
fun ShowFullscreenOverlay(
    phrase: SavedPhrase,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SwalpaColors.Background)
            .statusBarsPadding()
            .padding(horizontal = 22.dp, vertical = 16.dp)
    ) {
        MinimalTopBar(
            title = "Show this",
            onBack = onClose,
            trailingAction = {
                TextButton(onClick = onClose) {
                    Text("Done", color = SwalpaColors.Violet, fontWeight = FontWeight.Bold)
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(28.dp),
            color = SwalpaColors.MarigoldLight
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = phrase.kannada,
                    color = SwalpaColors.Ink,
                    fontSize = 34.sp,
                    lineHeight = 46.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = phrase.english,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = SwalpaColors.SecondaryInk,
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        PrimaryPillButton(
            text = "Play aloud",
            icon = Icons.Rounded.VolumeUp,
            onClick = {
                scope.launch {
                    apiClient.textToSpeech(
                        text = phrase.kannada,
                        languageCode = "kn-IN",
                        model = "bulbul:v3",
                        speaker = "shubh"
                    ).onSuccess { res ->
                        audioPlayer.playBase64Wav(res.base64Wav)
                    }
                }
            }
        )
    }
}
