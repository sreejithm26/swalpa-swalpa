package com.sarvam.prototype.ui.screens.learn

import android.content.res.AssetManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.sarvam.prototype.data.trailStops
import com.sarvam.prototype.ui.components.*
import org.json.JSONArray

/** Stop indices are zero-based here. Artwork centres use the same south origin as the walker. */
internal data class TrailPlace(
    val name: String, val title: String, val stops: IntRange,
    val x: Int, val fromBottom: Int, val story: String,
    val kannada: String, val roman: String, val english: String
)

private fun loadPlaces(assets: AssetManager): List<TrailPlace> {
    val places = JSONArray(assets.open("places.json").bufferedReader().use { it.readText() })
    fun start(i: Int) = places.optJSONObject(i)?.getInt("firstStop")?.minus(1) ?: trailStops.size
    require(start(0) == 0)
    return List(places.length()) { i ->
        val stops = start(i) until start(i + 1)
        require(!stops.isEmpty())
        with(places.getJSONObject(i)) {
            TrailPlace(
                getString("name"), getString("title"), stops, getInt("x"), getInt("fromBottom"),
                getString("story"), getString("kn"), getString("roman"), getString("en")
            )
        }
    }
}

@Composable
internal fun rememberTrailPlaces(): List<TrailPlace> {
    val assets = LocalContext.current.assets
    return remember(assets) { loadPlaces(assets) }
}

@Composable
internal fun LandmarkArt(terrain: ImageBitmap, place: TrailPlace, modifier: Modifier) {
    Canvas(modifier) {
        // Widen the last postcard to show both wings of Vidhana Soudha.
        val height = if (place.stops.last == trailStops.lastIndex) 148 else 106
        val width = (height * size.width / size.height).toInt().coerceIn(1, terrain.width)
        val left = (place.x - width / 2).coerceIn(0, terrain.width - width)
        val top = (terrain.height - place.fromBottom - height / 2).coerceIn(0, terrain.height - height)
        drawImage(terrain, IntOffset(left, top), IntSize(width, height), IntOffset.Zero,
            IntSize(size.width.toInt(), size.height.toInt()), filterQuality = FilterQuality.None)
    }
}

@Composable
internal fun PlaceDialog(
    terrain: ImageBitmap, places: List<TrailPlace>, initial: TrailPlace,
    onDismiss: () -> Unit, onLocate: ((TrailPlace) -> Unit)? = null
) {
    var index by rememberSaveable(initial.name) { mutableIntStateOf(places.indexOf(initial)) }
    val place = places[index]
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().trailCard(Color(0xFFFFFAEA), 24.dp, depth = 5.dp)) {
            Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("BENGALURU   ·   ${index + 1} / ${places.size}", Modifier.weight(1f),
                    color = Iris, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Close place details") }
            }
            key(index) {
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                    LandmarkArt(terrain, place, Modifier.fillMaxWidth().aspectRatio(1.65f))
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        Text(place.title, fontSize = 23.sp, lineHeight = 27.sp, color = TrailInk,
                            fontWeight = FontWeight.Black)
                        Spacer(Modifier.height(6.dp))
                        Text(place.story, color = TrailInk, fontSize = 15.sp, lineHeight = 21.sp)
                        Spacer(Modifier.height(14.dp))
                        Column(Modifier.fillMaxWidth().trailCard(Lilac, 15.dp, depth = 2.dp)
                            .padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Text(place.kannada, color = TrailInk, fontSize = 19.sp, lineHeight = 27.sp,
                                fontWeight = FontWeight.Bold)
                            Text(place.roman, color = Color(0xFF5133A5), fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold)
                            Text(place.english, color = TrailInk, fontSize = 14.sp)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = { index = (index + places.size - 1) % places.size }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Previous place")
                }
                TrailButton(if (onLocate == null) "Back to lessons" else "Show on map", {
                    onDismiss()
                    onLocate?.invoke(place)
                }, Modifier.weight(1f), compact = true)
                IconButton(onClick = { index = (index + 1) % places.size }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Next place")
                }
            }
        }
    }
}

