package com.sarvam.prototype.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.Info
import com.sarvam.prototype.ui.screens.learn.LandmarkArt
import com.sarvam.prototype.ui.screens.learn.PlaceDialog
import com.sarvam.prototype.ui.screens.learn.rememberTrailPlaces
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import com.sarvam.prototype.R
import com.sarvam.prototype.ui.components.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.data.*

@Composable
fun LessonIndex(progress: PlayerProgress, onOpen: (LessonStep) -> Unit, onBack: () -> Unit, due: Int, onReview: () -> Unit) {
    val all = remember { trailStops.flatten() }
    val places = rememberTrailPlaces()
    var detail by rememberSaveable { mutableStateOf<String?>(null) }
    var filter by rememberSaveable { mutableStateOf("All") }
    val completed = progress.completedLessonIds
    val study = com.sarvam.prototype.ui.components.LocalStudy.current
    val cards = remember(progress, due) { study.cards() }
    val topics = (listOf("All") + chapterNames + all.map { it.situation }).distinct()
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp)) {
        MinimalTopBar("Lessons", onBack) {
            if (due > 0) TextButton(onClick = onReview) { Text("Review $due") }
        }
        Spacer(Modifier.height(10.dp))
        MinimalChipGroup(topics, filter, { filter = it })
        val terrain = ImageBitmap.imageResource(R.drawable.bengaluru_trail)
        places.find { it.name == detail }?.let { place ->
            PlaceDialog(terrain, places, place, onDismiss = { detail = null })
        }
        key(filter) {
            LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (filter == "All") item {
                    CityBanner("${trailStops.size} stops in Bengaluru",
                        "${all.count { it.id in completed }} of ${all.size} lessons", TrailSprite.HIKER, Mint)
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Stat(cards.count { it.level > 0 }, "phrase recalled", "phrases recalled")
                            Stat(study.count("listened"), "reply understood", "replies understood")
                        }
                        Column(Modifier.weight(1f)) {
                            Stat(study.count("speaking"), "speaking attempt", "speaking attempts")
                            Stat(study.count("prices"), "price correct", "prices correct")
                        }
                    }
                }
                val chapter = all.filter { it.chapter == filter || it.situation == filter }
                if (chapter.isNotEmpty()) item {
                    EyebrowLabel("$filter · Lessons complete", color = Iris)
                    TrailProgress(chapter.count { it.id in completed }, chapter.size)
                }
                places.forEach { area ->
                    val visible = area.stops.flatMap { i -> trailStops[i].filter {
                        filter == "All" || it.situation == filter || it.chapter == filter
                    }.map { i to it } }
                    if (visible.isNotEmpty()) item(key = area.name) {
                        Row(Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            LandmarkArt(terrain, area, Modifier.size(58.dp).trailCard(radius = 12.dp, depth = 1.dp))
                            Column(Modifier.weight(1f)) {
                                Text(area.name, fontSize = 19.sp, fontWeight = FontWeight.Black)
                                Text("${visible.count { it.second.id in completed }} of ${visible.size} complete", fontSize = 13.sp)
                            }
                            IconButton(onClick = { detail = area.name }) {
                                Icon(Icons.Rounded.Info, "About ${area.title}", tint = Iris)
                            }
                        }
                    }
                    items(visible, key = { it.second.id }) { (i, lesson) ->
                        val done = lesson.id in completed
                        Row(Modifier.fillMaxWidth().trailCard(if (done) Color(0xFFE3FAEF) else Color.White,
                            16.dp, if (done) Color(0xFF81CEB6) else Outline, 2.dp)
                            .clickable { onOpen(lesson) }.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(lesson.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text("Stop ${i + 1}  ·  ${lesson.chapter}", fontSize = 13.sp, color = Color.DarkGray)
                            }
                            if (done) Icon(Icons.Rounded.CheckCircle, "Completed", tint = Color(0xFF047854))
                            else Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Stat(count: Int, singular: String, plural: String) {
    Text("$count " + (if (count == 1) singular else plural), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
}
