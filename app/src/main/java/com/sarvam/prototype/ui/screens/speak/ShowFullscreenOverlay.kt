package com.sarvam.prototype.ui.screens.speak

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import kotlinx.coroutines.launch

@Composable
fun ShowFullscreenOverlay(
    phrase: SavedPhrase,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    inConversation: Boolean,
    onUnderstandReply: () -> Unit,
    onClose: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val scope = rememberCoroutineScope()

    SwalpaPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp)
        ) {
            MinimalTopBar(
                title = "Show this",
                onBack = onClose,
                trailingAction = {
                    TextButton(onClick = onClose) {
                        Text("Done", color = charcoal, fontWeight = FontWeight.Bold)
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Bold flat Amber display card for maximum legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFFFFC15A))
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = charcoal) {
                        Text(
                            text = phrase.situation.uppercase(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = phrase.kannada,
                            color = charcoal,
                            fontSize = 34.sp,
                            lineHeight = 46.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = phrase.roman,
                            color = charcoal.copy(alpha = 0.8f),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = phrase.english,
                            color = charcoal.copy(alpha = 0.65f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }

                    Text(
                        text = "SWALPA · BENGALURU",
                        color = charcoal.copy(alpha = 0.45f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            BoldVioletButton(
                text = "Play aloud",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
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

            Spacer(modifier = Modifier.height(10.dp))

            SecondaryPillButton(
                text = if (inConversation) "Return to conversation" else "Continue in live talk",
                icon = Icons.Rounded.Mic,
                onClick = if (inConversation) onClose else onUnderstandReply
            )

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    "Back to my phrase",
                    color = Color(0xFF7B7A85),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
