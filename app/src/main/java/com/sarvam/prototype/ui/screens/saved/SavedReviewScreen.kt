package com.sarvam.prototype.ui.screens.saved

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.*
import com.sarvam.prototype.ui.screens.learn.Recall

@Composable
fun SavedReviewScreen(
    phrases: List<SavedPhrase>, apiClient: SarvamApiClient, audioPlayer: AudioPlayer,
    onRecall: (SavedPhrase, Boolean) -> Unit, onExit: () -> Unit
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
        MinimalTopBar("Phrase review", onExit)
        if (index in phrases.indices) TrailProgress(index + 1, phrases.size)
        val current = phrases.getOrNull(index)
        if (current == null) {
            Text("No phrases left to review.")
            return@Column
        }
        key(index) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 12.dp)) {
                Recall(current, apiClient, audioPlayer, { onRecall(current, it) },
                    if (index == phrases.lastIndex) "Finish review" else "Next phrase") {
                    if (index == phrases.lastIndex) onExit() else index++
                }
            }
        }
    }
}
