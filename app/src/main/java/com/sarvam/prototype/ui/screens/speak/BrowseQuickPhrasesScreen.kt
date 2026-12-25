package com.sarvam.prototype.ui.screens.speak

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge
import kotlinx.coroutines.launch

@Composable
fun BrowseQuickPhrasesScreen(
    initialSituation: String,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    savedPhrases: List<SavedPhrase>,
    onToggleSave: (SavedPhrase) -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit,
    onAwardXp: (Int, String) -> Unit,
    onSaySomethingElse: (String) -> Unit,
    onOpenHelp: () -> Unit,
    onPractice: (String) -> Unit,
    onBack: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val scope = rememberCoroutineScope()
    var situation by rememberSaveable { mutableStateOf(initialSituation) }
    var selectedPhraseId by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }

    val phrases = BengaluruPhraseCatalog.defaultSavedPhrases.filter { it.situation == situation }
    val heading = BengaluruPhraseCatalog.headingForSituation(situation)

    fun playPhrase(phrase: SavedPhrase) {
        selectedPhraseId = phrase.id
        scope.launch {
            status = null
            apiClient.textToSpeech(
                text = phrase.kannada,
                languageCode = "kn-IN",
                model = "bulbul:v3",
                speaker = "shubh"
            ).onSuccess { res ->
                onAwardXp(5, situation)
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
                title = "Quick phrases",
                onBack = onBack,
                trailingAction = {
                    TextButton(onClick = onOpenHelp) {
                        Text("Help", color = charcoal, fontWeight = FontWeight.Bold)
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
            MinimalChipGroup(
                options = BengaluruPhraseCatalog.situations,
                selected = situation,
                onSelect = {
                    situation = it
                    selectedPhraseId = null
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(heading, color = charcoal, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Tap a card to hear it, or show & save.", color = Color(0xFF7B7A85), fontSize = 13.sp)
                }
                XpRewardBadge("+5 XP / play")
            }

            TextButton(onClick = { onPractice(situation) }) {
                Text("Practise this conversation →", fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                phrases.forEachIndexed { index, phrase ->
                    val isSelected = selectedPhraseId == phrase.id
                    val isSaved = savedPhrases.any { it.kannada == phrase.kannada }
                    val accent = when (index % 4) {
                        0 -> Color(0xFFBEAFFF)
                        1 -> Color(0xFFFFC15A)
                        2 -> Color(0xFF9FB8FF)
                        else -> Color(0xFFF669A8)
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { playPhrase(phrase) },
                        shape = RoundedCornerShape(22.dp),
                        color = if (isSelected) accent else Color.White,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) charcoal else Color(0xFFE7E6EE)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Play",
                                    tint = charcoal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(phrase.english, color = charcoal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    phrase.kannada,
                                    fontSize = 14.sp,
                                    color = if (isSelected) charcoal.copy(alpha = 0.85f) else Color(0xFF0E7C73),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    phrase.roman,
                                    color = if (isSelected) charcoal.copy(alpha = 0.72f) else Color(0xFF7B7A85),
                                    fontSize = 12.sp
                                )
                            }
                            IconButton(
                                onClick = { onShowFullscreen(phrase) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Fullscreen, contentDescription = "Show full screen", tint = charcoal, modifier = Modifier.size(20.dp))
                            }
                            IconButton(
                                onClick = { onToggleSave(phrase) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Save",
                                    tint = charcoal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            status?.let {
                Spacer(modifier = Modifier.height(10.dp))
                Text(it, color = Color(0xFFD6286B), fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(18.dp))

            BoldVioletButton(
                text = "Say something else",
                icon = Icons.Rounded.Edit,
                onClick = { onSaySomethingElse(situation) }
            )
        }
    }
}
