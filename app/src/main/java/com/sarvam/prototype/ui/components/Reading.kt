package com.sarvam.prototype.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.data.*

val LocalStudy = staticCompositionLocalOf<StudyStore> { error("Missing study store") }
val LocalReading = compositionLocalOf { ReadingMode.SCRIPT }

@Composable
fun Reading(kn: String, roman: String, english: String, compact: Boolean = false, englishFirst: Boolean = false) {
    val mode = LocalReading.current
    val latin = mode == ReadingMode.ROMAN && roman.isNotBlank()
    var show by remember(kn, english) { mutableStateOf(false) }
    val primary = if (englishFirst) english else if (latin) roman else kn
    val secondary = if (englishFirst) kn else if (latin) kn else roman
    Text(primary, color = Color(0xFF141417), fontWeight = FontWeight.Bold,
        fontSize = if (compact) 16.sp else 22.sp, lineHeight = if (compact) 23.sp else 31.sp)
    if (secondary.isNotBlank()) Text(secondary, color = Color(0xFF343440),
        fontSize = if (compact) 14.sp else 16.sp, lineHeight = 23.sp)
    if (englishFirst) {
        if (roman.isNotBlank()) Text(roman, color = Color.DarkGray)
    } else if (mode == ReadingMode.RECALL && !show) {
        TextButton(onClick = { show = true }) { Text("Show meaning") }
    } else Text(english, color = Color.DarkGray, fontSize = 14.sp, lineHeight = 20.sp)
}
