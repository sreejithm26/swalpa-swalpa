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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.screens.speak.rememberSpeechControls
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
import com.sarvam.prototype.data.trailStops
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.EyebrowLabel
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.FilterChip
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SmallSolidChipButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonPlayerScreen(
    lesson: LessonStep,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    savedPhrases: List<SavedPhrase>,
    onToggleSave: (SavedPhrase) -> Unit,
    onCompleteLesson: (LessonStep) -> Unit,
    onExit: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val speech = rememberSpeechControls(apiClient, audioPlayer) { _, _ -> }
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedSwapIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedQuizIndex by rememberSaveable { mutableIntStateOf(-1) }


    val currentSwap = lesson.swapOptions[selectedSwapIndex]
    val group = remember(lesson.id) { trailStops.first { lesson in it } }
    val part = group.indexOf(lesson) + 1
    val order = rememberSaveable(lesson.id) { lesson.quizChoices.indices.shuffled().toIntArray() }
    val choices = order.map { lesson.quizChoices[it] }
    val understood = choices.getOrNull(selectedQuizIndex)?.isCorrect == true
    val back = { speech.silence(); if (stepIndex == 1) stepIndex = 0 else onExit() }
    BackHandler(onBack = back)

    SwalpaPatternBackground {
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.runtime.key(stepIndex) { rememberScrollState() })
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                MinimalTopBar(
                    title = lesson.title,
                    onBack = back,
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
                    EyebrowLabel("${lesson.situation} · Lesson $part of ${group.size} at this stop")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Listen and learn", color = charcoal, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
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
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.Center) {
                                SmallSolidChipButton(
                                    label = "Play aloud",
                                    icon = Icons.Rounded.PlayArrow,
                                    backgroundColor = charcoal,
                                    contentColor = Color.White,
                                    onClick = { speech.play(currentSwap.kannada) }
                                )
                                SmallSolidChipButton(
                                    label = "Slow",
                                    icon = Icons.Rounded.Schedule,
                                    backgroundColor = Color.White,
                                    contentColor = charcoal,
                                    onClick = { speech.play(currentSwap.kannada, pace = 0.78f) }
                                )
                                val saved = savedPhrases.any { it.kannada == currentSwap.kannada }
                                IconButton(onClick = {
                                    onToggleSave(SavedPhrase(lesson.id + "_" + selectedSwapIndex, lesson.situation,
                                        currentSwap.english, currentSwap.kannada, currentSwap.roman))
                                }) {
                                    Icon(if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        if (saved) "Remove bookmark" else "Save phrase", tint = charcoal)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Text("EXPLORE THE WORDS", style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF7B7A85)))
                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        lesson.swapOptions.forEachIndexed { index, word ->
                            FilterChip(
                                selected = selectedSwapIndex == index,
                                onClick = { selectedSwapIndex = index },
                                label = { Text(word.label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    SolidCard(containerColor = Color(0xFFFFECC2), borderColor = Color(0xFFFFD58D)) {
                        Text(currentSwap.note, style = MaterialTheme.typography.bodyMedium.copy(color = charcoal, fontWeight = FontWeight.Medium))
                    }

                    speech.error?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = Color(0xFFD6286B), fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                    BoldVioletButton(
                        text = "Try it yourself",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = { speech.silence(); stepIndex = 1 }
                    )
                } else {
                    EyebrowLabel("Your turn")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Check understanding", color = charcoal, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(lesson.quizPrompt, color = charcoal, fontSize = 15.sp, lineHeight = 22.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        choices.forEachIndexed { idx, choice ->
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
                                        speech.play(choice.kannada)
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
                }
            }
            if (stepIndex == 1 && understood) {
                BoldVioletButton(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    text = "Finish lesson · +30 XP",
                    onClick = { onCompleteLesson(lesson) }
                )
            }
        }
    }
}
