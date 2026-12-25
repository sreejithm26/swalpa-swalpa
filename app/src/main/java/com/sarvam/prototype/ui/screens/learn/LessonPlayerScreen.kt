package com.sarvam.prototype.ui.screens.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SlowMotionVideo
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
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.PrimaryPillButton
import com.sarvam.prototype.ui.components.SmallSolidChipButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch

@Composable
fun LessonPlayerScreen(
    lesson: LessonStep,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onExit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var stepIndex by remember { mutableIntStateOf(0) }
    var selectedSwapIndex by remember { mutableIntStateOf(0) }
    var selectedQuizIndex by remember { mutableIntStateOf(-1) }
    var status by remember { mutableStateOf<String?>(null) }

    val currentSwap = lesson.swapOptions[selectedSwapIndex]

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
                    Text("Exit", color = SwalpaColors.Violet, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (stepIndex == 0) {
            EyebrowLabel("01 / Learn a pattern")
            Spacer(modifier = Modifier.height(8.dp))
            Text("Swap one word", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = SwalpaColors.Jade
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        currentSwap.kannada,
                        color = Color.White,
                        fontSize = 24.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(currentSwap.roman, color = Color.White.copy(alpha = 0.9f), fontSize = 15.sp)
                    Text(currentSwap.english, color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallSolidChipButton(
                            label = "Play aloud",
                            icon = Icons.Rounded.PlayArrow,
                            backgroundColor = Color.White,
                            contentColor = SwalpaColors.Jade,
                            onClick = { speak(currentSwap.kannada, 1.0f) }
                        )
                        SmallSolidChipButton(
                            label = "Slow",
                            icon = Icons.Rounded.SlowMotionVideo,
                            backgroundColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White,
                            onClick = { speak(currentSwap.kannada, 0.78f) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text("CHANGE JUST THE WORD", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
            Spacer(modifier = Modifier.height(10.dp))

            MinimalChipGroup(
                options = lesson.swapOptions.map { it.label },
                selected = currentSwap.label,
                onSelect = { label ->
                    selectedSwapIndex = lesson.swapOptions.indexOfFirst { it.label == label }.coerceAtLeast(0)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))
            SolidCard(containerColor = SwalpaColors.SurfaceMuted) {
                Text(currentSwap.note, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Ink))
            }

            status?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Rose))
            }

            Spacer(modifier = Modifier.height(22.dp))
            PrimaryPillButton(
                text = "Try quick check",
                onClick = { stepIndex = 1 }
            )
        } else {
            EyebrowLabel("02 / Listen and respond")
            Spacer(modifier = Modifier.height(8.dp))
            Text("Check understanding", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(10.dp))

            Text(lesson.quizPrompt, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                lesson.quizChoices.forEachIndexed { idx, choice ->
                    val isPicked = selectedQuizIndex == idx
                    val borderColor = when {
                        isPicked && choice.isCorrect -> SwalpaColors.Jade
                        isPicked && !choice.isCorrect -> SwalpaColors.Rose
                        else -> SwalpaColors.Border
                    }
                    val bgColor = when {
                        isPicked && choice.isCorrect -> SwalpaColors.JadeLight
                        isPicked && !choice.isCorrect -> SwalpaColors.RoseLight
                        else -> SwalpaColors.Surface
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                selectedQuizIndex = idx
                                speak(choice.kannada, 1.0f)
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = bgColor,
                        border = BorderStroke(1.5.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(choice.kannada, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SwalpaColors.Ink)
                                Text(choice.roman, style = MaterialTheme.typography.bodyMedium)
                                if (isPicked) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (choice.isCorrect) "Correct: ${choice.english}" else "Means: ${choice.english}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (choice.isCorrect) SwalpaColors.Jade else SwalpaColors.Rose
                                    )
                                }
                            }
                            if (isPicked && choice.isCorrect) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SwalpaColors.Jade)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            PrimaryPillButton(
                text = "Finish lesson",
                onClick = onExit
            )
        }
    }
}
