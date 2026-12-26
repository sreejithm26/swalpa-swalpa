package com.sarvam.prototype.ui.screens.speak

import com.sarvam.prototype.ui.components.*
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase

@Composable
fun ShowFullscreenOverlay(
    phrase: SavedPhrase,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    inConversation: Boolean,
    onUnderstandReply: () -> Unit,
    onClose: () -> Unit
) {
    val charcoal = TrailInk
    val speech = rememberSpeechControls(apiClient, audioPlayer) { _, _ -> }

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
                    .trailCard(Mango, 22.dp)
            ) {
                CityStrip(Modifier.fillMaxWidth().height(62.dp).align(Alignment.BottomCenter))
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 20.dp)
                        .padding(bottom = 50.dp).verticalScroll(rememberScrollState()),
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
                        color = charcoal.copy(alpha = 0.76f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            BoldVioletButton(
                text = if (speech.playing) "Playing…" else "Play aloud",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                onClick = { speech.play(phrase.kannada) }
            )
            speech.error?.let { Text(it, color = Color(0xFFD6286B)) }

            Spacer(modifier = Modifier.height(10.dp))

            SecondaryPillButton(
                text = if (inConversation) "Return to conversation" else "Continue in live talk",
                icon = Icons.Rounded.Mic,
                onClick = if (inConversation) onClose else onUnderstandReply
            )

        }
    }
}
