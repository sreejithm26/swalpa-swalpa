package com.sarvam.prototype.ui.screens

import androidx.compose.foundation.clickable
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
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar

@Composable
fun LessonIndex(progress: PlayerProgress, onOpen: (LessonStep) -> Unit, onBack: () -> Unit) {
    val all = remember { trailStops.flatten() }
    val locations = remember { bengaluruTrail.flatMap { area -> area.lessons.map { area.name } } }
    var filter by rememberSaveable { mutableStateOf("All") }
    val completed = progress.completedLessonIds
    val topics = listOf("All", "Counting", "Money", "Slang", "Basics") + BengaluruPhraseCatalog.situations
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp)) {
        MinimalTopBar("Lessons", onBack)
        Text("${all.count { it.id in completed }} of ${all.size} lessons · ${trailStops.size} stops",
            color = Color.DarkGray, modifier = Modifier.padding(vertical = 12.dp))
        MinimalChipGroup(topics, filter, { filter = it })
        key(filter) {
            LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 12.dp)) {
                trailStops.forEachIndexed { i, group ->
                    items(group.filter { filter == "All" || it.situation == filter }, key = { it.id }) { lesson ->
                        Row(Modifier.fillMaxWidth().clickable { onOpen(lesson) }.padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(lesson.title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text("${lesson.situation} · ${i + 1}. ${locations[i]}", fontSize = 13.sp, color = Color.DarkGray)
                            }
                            if (lesson.id in completed) Icon(Icons.Rounded.CheckCircle, "Completed", tint = Color(0xFF047854))
                            else Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
                        }
                        HorizontalDivider(color = Color(0xFFE8E8EE))
                    }
                }
            }
        }
    }
}
