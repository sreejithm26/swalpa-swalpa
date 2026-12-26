package com.sarvam.prototype.ui.screens.speak

import androidx.compose.foundation.BorderStroke
import com.sarvam.prototype.ui.components.*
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

@Composable
fun BrowseQuickPhrasesScreen(
    initialSituation: String,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    savedPhrases: List<SavedPhrase>,
    onToggleSave: (SavedPhrase) -> Unit,
    onShowFullscreen: (SavedPhrase) -> Unit,
    onSaySomethingElse: (String) -> Unit,
    onOpenHelp: () -> Unit,
    onPractice: (String) -> Unit,
    onBack: () -> Unit
) {
    val charcoal = TrailInk
    val speech = rememberSpeechControls(apiClient, audioPlayer) { _, _ -> }
    var situation by rememberSaveable { mutableStateOf(initialSituation) }
    var selectedPhraseId by remember { mutableStateOf<String?>(null) }

    var more by rememberSaveable(situation) { mutableStateOf(false) }
    val starter = BengaluruPhraseCatalog.defaultSavedPhrases.filter { it.situation == situation }
    val phrases = if (!more) starter else (starter + com.sarvam.prototype.data.phraseBook.filter {
        it.situation == situation && !it.id.startsWith("intro_")
    }).distinctBy { it.kannada }
    val heading = BengaluruPhraseCatalog.headingForSituation(situation)

    fun playPhrase(phrase: SavedPhrase) {
        selectedPhraseId = phrase.id
        speech.play(phrase.kannada)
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
                Modifier.fillMaxWidth().trailCard(Mango).padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    EyebrowLabel("${phrases.size} phrases  ·  Tap to hear", color = TrailInk)
                    Text(heading, color = TrailInk, fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.Black)
                }
                PixelIcon(situationIcon(situation), 68.dp)
            }
            Spacer(Modifier.height(12.dp))
            TrailButton("Practise this conversation", { onPractice(situation) }, Modifier.fillMaxWidth(), compact = true)
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                phrases.forEachIndexed { index, phrase ->
                    val isSelected = selectedPhraseId == phrase.id
                    val isSaved = savedPhrases.any { it.kannada == phrase.kannada }
                    val accent = when (index % 4) {
                        0 -> Color(0xFFBEAFFF)
                        1 -> Color(0xFFFFC15A)
                        2 -> Color(0xFF9FB8FF)
                        else -> Mint
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { playPhrase(phrase) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) accent else Color.White,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) charcoal else Outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .trailCard(if (isSelected) Color.White else accent, 12.dp, depth = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected && speech.playing) SoundBars(true, Modifier.width(24.dp)) else Icon(
                                    Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Play",
                                    tint = charcoal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                com.sarvam.prototype.ui.components.Reading(phrase.kannada, phrase.roman, phrase.english, compact = true)
                            }
                            IconButton(
                                onClick = { speech.silence(); onShowFullscreen(phrase) },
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

            TextButton(onClick = { more = !more }) { Text(if (more) "Show fewer phrases" else "More phrases") }
            speech.error?.let {
                Spacer(modifier = Modifier.height(10.dp))
                Text(it, color = Color(0xFFD6286B), fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(18.dp))

            BoldVioletButton(
                text = "Translate another phrase",
                icon = Icons.Rounded.Edit,
                onClick = { onSaySomethingElse(situation) }
            )
        }
    }
}
