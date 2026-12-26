package com.sarvam.prototype.ui.screens.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.size
import com.sarvam.prototype.ui.components.*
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
import com.sarvam.prototype.data.*
import androidx.compose.foundation.layout.imePadding
import com.sarvam.prototype.ui.screens.speak.rememberSpeechControls
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonPlayerScreen(
    lesson: LessonStep,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    savedPhrases: List<SavedPhrase>,
    onToggleSave: (SavedPhrase) -> Unit,
    completed: Boolean,
    onRecall: (SavedPhrase, Boolean) -> Unit,
    onCompleteLesson: (LessonStep) -> Unit,
    onPractice: (RoleplayScenario) -> Unit,
    onExit: () -> Unit
) {
    val charcoal = TrailInk
    val speech = rememberSpeechControls(apiClient, audioPlayer) { _, _ -> }
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedSwapIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedQuizIndex by rememberSaveable { mutableIntStateOf(-1) }


    val currentSwap = lesson.swapOptions[selectedSwapIndex]
    val group = remember(lesson.id) { trailStops.first { lesson in it } }
    val part = group.indexOf(lesson) + 1
    val stop = trailStops.indexOf(group) + 1
    val order = rememberSaveable(lesson.id) { lesson.quizChoices.indices.shuffled().toIntArray() }
    val choices = order.map { lesson.quizChoices[it] }
    val understood = choices.getOrNull(selectedQuizIndex)?.isCorrect == true
    val target = remember(lesson.id) {
        val answer = lesson.quizChoices.single { it.isCorrect }
        lesson.phrases().first { it.kannada == answer.kannada }
    }
    val scene = remember(lesson.id) { lesson.practiceFor(target) }
    val construct = target.kannada.contains(' ')
    val back: () -> Unit = {
        speech.silence()
        when (stepIndex) {
            0, 4 -> onExit()
            3 -> stepIndex = if (construct) 2 else 1
            else -> stepIndex -= 1
        }
    }
    BackHandler(onBack = back)

    androidx.compose.runtime.key(lesson.id, stepIndex) {
        SwalpaPatternBackground {
            Column(Modifier.fillMaxSize().imePadding()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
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
                        val steps = if (construct) listOf(0, 1, 2, 3) else listOf(0, 1, 3)
                        Box(Modifier.weight(1f)) { TrailProgress(steps.count { it <= stepIndex }, steps.size) }
                        XpRewardBadge(if (completed) "Completed" else "+10 XP")
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (stepIndex == 0) {
                        val progressLabel = if (group.size > 1) "Stop $stop  ·  $part of ${group.size}" else "Stop $stop  ·  ${lesson.situation}"
                        CityBanner(progressLabel, "Listen and learn")
                        Spacer(Modifier.height(14.dp))
                        Box(Modifier.fillMaxWidth().trailCard(Color(0xFFF2F0FF), edge = Outline).padding(16.dp)) {
                            Column {
                                Reading(currentSwap.kannada, currentSwap.roman, currentSwap.english)
                                Spacer(modifier = Modifier.height(16.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.Center) {
                                    SmallSolidChipButton(
                                        label = if (speech.playing) "Playing…" else "Play aloud",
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
                        EyebrowLabel("Explore the words", color = Iris)
                        Spacer(Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            lesson.swapOptions.forEachIndexed { index, word ->
                                TrailButton(word.label, {
                                    speech.silence()
                                    selectedSwapIndex = index
                                }, fill = if (selectedSwapIndex == index) Mango else Color.White, compact = true)
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth().background(Color(0xFFFFF1D4), RoundedCornerShape(14.dp)).padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Sprite(TrailSprite.STAR, 20.dp)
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
                    } else if (stepIndex == 2) {
                        BuildPhrase(target) { stepIndex = 3 }
                    } else if (stepIndex == 3) {
                        Recall(target, apiClient, audioPlayer, { onRecall(target, it) }, "Finish lesson") {
                            onCompleteLesson(lesson)
                            stepIndex = 4
                        }
                    } else if (stepIndex == 4) {
                        CityBanner(lesson.chapter, "Lesson complete!", TrailSprite.CUP, win = true)
                        Spacer(Modifier.height(22.dp))
                        EyebrowLabel("Use it in Bengaluru", color = Iris)
                        Spacer(Modifier.height(10.dp))
                        Column(Modifier.fillMaxWidth().trailCard(Color(0xFFDDE8FF)).padding(16.dp)) {
                            Text(scene.title, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                            Text(scene.context)
                            Spacer(Modifier.height(10.dp))
                            Reading(target.kannada, target.roman, target.english)
                        }
                        Spacer(Modifier.height(16.dp))
                        BoldVioletButton("Practise this conversation", { onPractice(scene) })
                        TextButton(onClick = onExit) { Text("Back to lessons") }
                    } else {
                        speech.error?.let { Text(it, color = Color(0xFFD6286B)) }
                        PromptCard("Choose the right answer", lesson.quizPrompt, Mango)
                        Spacer(Modifier.height(16.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            choices.forEachIndexed { idx, choice ->
                                val isPicked = selectedQuizIndex == idx
                                val borderColor = when {
                                    isPicked && choice.isCorrect -> Color(0xFF0E7C73)
                                    isPicked && !choice.isCorrect -> Color(0xFFD6286B)
                                    else -> Outline
                                }
                                val bgColor = when {
                                    isPicked && choice.isCorrect -> Color(0xFFC4F7E6)
                                    isPicked && !choice.isCorrect -> Color(0xFFFFEAF1)
                                    else -> Color.White
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .trailCard(bgColor, 16.dp, borderColor)
                                        .clickable {
                                            selectedQuizIndex = idx
                                            speech.play(choice.kannada)
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Transparent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(Modifier.size(34.dp).background(if (isPicked) TrailInk else Lilac, RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center) {
                                            Text(('A' + idx).toString(), color = if (isPicked) Color.White else TrailInk, fontWeight = FontWeight.Black)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(if (LocalReading.current == ReadingMode.ROMAN) choice.roman else choice.kannada, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = charcoal)
                                            Text(if (LocalReading.current == ReadingMode.ROMAN) choice.kannada else choice.roman, color = Color(0xFF514660), fontSize = 13.sp)
                                            if (isPicked) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = if (choice.isCorrect) "Correct · ${choice.english}" else "Means: ${choice.english}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (choice.isCorrect) Color(0xFF0E7C73) else Color(0xFFD6286B)
                                                )
                                            }
                                        }
                                        if (isPicked && choice.isCorrect) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Sprite(TrailSprite.STAR, 26.dp, bounce = true)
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
                        text = if (construct) "Build the phrase" else "Try from memory",
                        onClick = { speech.silence(); stepIndex = if (construct) 2 else 3 }
                    )
                }
            }
        }
    }
}
