package com.sarvam.prototype.ui.screens.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.LessonStep
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SmallSolidChipButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge
import kotlinx.coroutines.launch

@Composable
fun LessonPlayerScreen(
    lesson: LessonStep,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onCompleteLesson: (LessonStep) -> Unit,
    onExit: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val scope = rememberCoroutineScope()
    var stepIndex by remember { mutableIntStateOf(0) }
    var selectedSwapIndex by remember { mutableIntStateOf(0) }
    var selectedQuizIndex by remember { mutableIntStateOf(-1) }
    var status by remember { mutableStateOf<String?>(null) }

    val currentSwap = lesson.swapOptions[selectedSwapIndex]
    BackHandler(onBack = onExit)

    fun speak(kannadaText: String, pace: Float) {
        scope.launch {
            status = null
            apiClient.textToSpeech(
                text = kannadaText,
                languageCode = "kn-IN",
                model = "bulbul:v3",
                speaker = "shubh",
                pace = pace
            ).onSuccess { res ->
                audioPlayer.playBase64Wav(res.base64Wav)
            }.onFailure { err ->
                status = err.message
            }
        }
    }

    SwalpaPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            MinimalTopBar(
                title = lesson.title,
                onBack = onExit,
                trailingAction = {
                    TextButton(onClick = onExit) {
                        Text("Exit", color = charcoal, fontWeight = FontWeight.Bold)
                    }
                }
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(0, 1).forEach { s ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (stepIndex >= s) charcoal else Color(0xFFE7E6EE))
                    )
                }
                XpRewardBadge("+30 XP")
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (stepIndex == 0) {
                EyebrowLabel("01 / Learn a pattern")
                Spacer(modifier = Modifier.height(6.dp))
                Text("Swap one word", color = charcoal, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(14.dp))

                // Periwinkle pattern block matching Move/Sync bento palette
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFF9FB8FF))
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            currentSwap.kannada,
                            color = charcoal,
                            fontSize = 24.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(currentSwap.roman, color = charcoal.copy(alpha = 0.88f), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(currentSwap.english, color = charcoal.copy(alpha = 0.7f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SmallSolidChipButton(
                                label = "Play aloud",
                                icon = Icons.Rounded.PlayArrow,
                                backgroundColor = charcoal,
                                contentColor = Color.White,
                                onClick = { speak(currentSwap.kannada, 1.0f) }
                            )
                            SmallSolidChipButton(
                                label = "Slow",
                                icon = Icons.Rounded.Schedule,
                                backgroundColor = Color.White,
                                contentColor = charcoal,
                                onClick = { speak(currentSwap.kannada, 0.78f) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text("CHANGE JUST ONE WORD", style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF7B7A85)))
                Spacer(modifier = Modifier.height(10.dp))

                MinimalChipGroup(
                    options = lesson.swapOptions.map { it.label },
                    selected = currentSwap.label,
                    onSelect = { label ->
                        selectedSwapIndex = lesson.swapOptions.indexOfFirst { it.label == label }.coerceAtLeast(0)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))
                SolidCard(containerColor = Color(0xFFFFECC2), borderColor = Color(0xFFFFD58D)) {
                    Text(currentSwap.note, style = MaterialTheme.typography.bodyMedium.copy(color = charcoal, fontWeight = FontWeight.Medium))
                }

                status?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = Color(0xFFD6286B), fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(22.dp))
                BoldVioletButton(
                    text = "Try it yourself",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = { stepIndex = 1 }
                )
            } else {
                EyebrowLabel("02 / Listen and respond")
                Spacer(modifier = Modifier.height(6.dp))
                Text("Check understanding", color = charcoal, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(10.dp))

                Text(lesson.quizPrompt, color = charcoal, fontSize = 15.sp, lineHeight = 22.sp)
                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    lesson.quizChoices.forEachIndexed { idx, choice ->
                        val isPicked = selectedQuizIndex == idx
                        val borderColor = when {
                            isPicked && choice.isCorrect -> Color(0xFF0E7C73)
                            isPicked && !choice.isCorrect -> Color(0xFFD6286B)
                            else -> Color(0xFFE7E6EE)
                        }
                        val bgColor = when {
                            isPicked && choice.isCorrect -> Color(0xFFE7FAF4)
                            isPicked && !choice.isCorrect -> Color(0xFFFFEAF1)
                            else -> Color.White
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    selectedQuizIndex = idx
                                    speak(choice.kannada, 1.0f)
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = bgColor,
                            border = BorderStroke(1.5.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(choice.kannada, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = charcoal)
                                    Text(choice.roman, color = Color(0xFF7B7A85), fontSize = 13.sp)
                                    if (isPicked) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (choice.isCorrect) "Correct! +30 XP · ${choice.english}" else "Means: ${choice.english}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (choice.isCorrect) Color(0xFF0E7C73) else Color(0xFFD6286B)
                                        )
                                    }
                                }
                                if (isPicked && choice.isCorrect) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF0E7C73))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                BoldVioletButton(
                    text = "Claim +30 XP & finish",
                    onClick = { onCompleteLesson(lesson) }
                )
            }
        }
    }
}
