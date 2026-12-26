package com.sarvam.prototype.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.IntOffset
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
    val locations = remember { bengaluruTrail.flatMap { area -> area.lessons.map { area.name } } }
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
                bengaluruTrail.forEach { area ->
                    val stops = locations.indices.filter { locations[it] == area.name }
                    val visible = stops.flatMap { i -> trailStops[i].filter {
                        filter == "All" || it.situation == filter || it.chapter == filter
                    }.map { i to it } }
                    if (visible.isNotEmpty()) item(key = area.name) {
                        Row(Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Landmark(terrain, area.name)
                            Column(Modifier.weight(1f)) {
                                Text(area.name, fontSize = 19.sp, fontWeight = FontWeight.Black)
                                Text("${visible.count { it.second.id in completed }} of ${visible.size} complete", fontSize = 13.sp)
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

// 96-pixel landmark thumbnails from the same terrain as the scrollable map.
@Composable
private fun Landmark(terrain: ImageBitmap, location: String) {
    val origin = when (location) {
        "Lalbagh" -> IntOffset(8, 2935)
        "VV Puram" -> IntOffset(114, 2610)
        "KR Market" -> IntOffset(5, 2334)
        "Majestic" -> IntOffset(4, 1932)
        "MG Road" -> IntOffset(114, 1807)
        "Church Street" -> IntOffset(111, 1434)
        "Ulsoor Lake" -> IntOffset(4, 1143)
        "Cubbon Park" -> IntOffset(4, 919)
        "Bengaluru Palace" -> IntOffset(107, 620)
        else -> IntOffset(60, 78)
    }
    Canvas(Modifier.size(58.dp).trailCard(radius = 12.dp, depth = 1.dp)) {
        drawImage(terrain, origin, IntSize(96, 96), IntOffset.Zero,
            IntSize(size.width.toInt(), size.height.toInt()), filterQuality = FilterQuality.None)
    }
}
