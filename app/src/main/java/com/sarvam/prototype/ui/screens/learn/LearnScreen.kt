package com.sarvam.prototype.ui.screens.learn

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sarvam.prototype.R
import com.sarvam.prototype.data.LessonStep
import com.sarvam.prototype.data.PlayerProgress
import com.sarvam.prototype.data.trailStops
import kotlinx.coroutines.launch
import kotlin.math.roundToInt


internal data class TrailViewport(
    val left: Float,
    val scale: Float,
    val height: Int,
    val hudTop: Float,
    val focus: Float
)

internal class TrailProgress(completedIds: Set<String>) {
    val lessons = trailStops.map { group -> group.firstOrNull { it.id !in completedIds } ?: group.last() }
    val done = trailStops.map { group -> group.all { it.id in completedIds } }
    val completed = done.count { it }
    val current = done.indexOf(false).let { if (it < 0) lessons.lastIndex else it }
    val title = lessons[current].title
}

@Composable
fun LearnScreen(progress: PlayerProgress, onBrowse: () -> Unit, onOpenLesson: (LessonStep) -> Unit) {
    val terrain = ImageBitmap.imageResource(R.drawable.bengaluru_trail)
    val sprites = ImageBitmap.imageResource(R.drawable.trail_sprites)
    val places = rememberTrailPlaces()
    var detail by rememberSaveable { mutableStateOf<String?>(null) }
    val map = remember(terrain, sprites, places) {
        BangalorePathMap(terrain.asAndroidBitmap(), sprites.asAndroidBitmap(), places)
    }
    val trail = remember(progress.completedLessonIds) { TrailProgress(progress.completedLessonIds) }
    val current = trail.current
    val lessons = trail.lessons
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val insets = WindowInsets.safeDrawing

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val top = insets.getTop(density)
        val bottomBar = insets.getBottom(density) + with(density) { 90.dp.toPx() }
        val scale = minOf(width / map.mapWidth.toFloat(), maxOf(density.density * 1.5f, height / 240f))
        val left = (width - map.mapWidth * scale) / 2f
        val worldHeight = (terrain.height * scale).roundToInt()
        // Keep the final sign reachable even on tall displays.
        val focus = maxOf(height * .36f, bottomBar + 60 * scale,
            height - (terrain.height - map.fromBottom(lessons.lastIndex)) * scale)
            .coerceAtMost(height - top - 75 * scale)
        fun destinationFor(index: Int) = (map.fromBottom(index) * scale - focus).roundToInt().coerceAtLeast(0)
        val destination = destinationFor(current)
        val scroll = rememberScrollState(initial = destination)
        val hudTop = top + 6 * scale

        val viewport = TrailViewport(left, scale, height, hudTop, focus)
        val viewed by remember(map, scroll, viewport) { derivedStateOf { map.viewed(scroll.value, viewport) } }
        val statusShade = remember(hudTop) {
            Brush.verticalGradient(listOf(Color(0xCCFFFAE5), Color.Transparent), endY = hudTop)
        }

        // This state survives a round trip through the player. Only a new completion
        // on the main route should move the camera away from a hand-scrolled position.
        var previous by rememberSaveable { mutableFloatStateOf(if (current == 0) -.46f else current.toFloat()) }
        val walker = remember { Animatable(previous) }
        LaunchedEffect(current) {
            if (previous != current.toFloat()) {
                val duration = (1250 * (current - previous)).roundToInt().coerceIn(750, 2800)
                if (previous >= 0f) launch { scroll.animateScrollTo(destination, tween(duration)) }
                walker.animateTo(current.toFloat(), tween(duration, easing = LinearEasing))
                previous = current.toFloat()
            }
        }
        val clock by rememberInfiniteTransition(label = "Trail").animateFloat(
            0f, 24f,
            infiniteRepeatable(tween(3000, easing = LinearEasing)),
            label = "Walking, butterflies and glints"
        )

        val frame by remember { derivedStateOf { clock.toInt() } }

        // Draw just the viewport. The transparent, reverse-scrolling layer below gives
        // every painted stop a real Compose button, hit area and accessibility label.
        Canvas(Modifier.fillMaxSize()) {
            drawIntoCanvas { canvas ->
                map.draw(canvas.nativeCanvas, viewport, scroll.value, walker.value, frame, trail)
            }
            drawRect(statusShade, size = Size(size.width, hudTop))
        }
        Box(
            Modifier.fillMaxWidth()
                .verticalScroll(scroll, reverseScrolling = true)
                .height(with(density) { worldHeight.toDp() })
        ) {
            // Artwork is also tappable when a different place is in the fixed header.
            // Lay the lesson controls above the artwork so they always win hit testing.
            places.forEach { place ->
                val finale = place.stops.last == lessons.lastIndex
                val halfWidth = if (finale) 88 else 44
                val halfHeight = if (finale) 53 else 36
                Box(
                    Modifier.offset {
                        IntOffset(
                            (left + (place.x - halfWidth) * scale).roundToInt(),
                            worldHeight - ((place.fromBottom + halfHeight) * scale).roundToInt()
                        )
                    }.size(
                        with(density) { (2 * halfWidth * scale).toDp() },
                        with(density) { (2 * halfHeight * scale).toDp() }
                    ).semantics { contentDescription = "About ${place.title}" }
                        .clickable(role = Role.Button, onClickLabel = "Show place details") { detail = place.name }
                )
            }
            lessons.forEachIndexed { index, lesson ->
                val active = index == current
                val state = when {
                    trail.done[index] -> "Completed"
                    active -> "Current lesson"
                    else -> "Lesson"
                }
                map.hitBoxes(index, active, lesson.title).forEach { hitBox ->
                    Box(
                        Modifier.offset {
                            IntOffset(
                                (left + hitBox.left * scale).roundToInt(),
                                worldHeight + (hitBox.top * scale).roundToInt()
                            )
                        }.size(
                            with(density) { (hitBox.width() * scale).toDp() },
                            with(density) { (hitBox.height() * scale).toDp() }
                        ).semantics {
                            contentDescription = "$state at stop ${index + 1} of ${lessons.size}, " +
                                "${map.area(index)}, ${lesson.title}"
                        }.clickable(role = Role.Button, onClickLabel = "Open lesson") { onOpenLesson(lesson) }
                    )
                }
            }
        }
        Box(
            Modifier.offset { IntOffset((left + 6 * scale).roundToInt(), hudTop.roundToInt()) }
                .size(with(density) { (map.locationWidth(viewed.name) * scale).toDp() },
                    with(density) { (28 * scale).toDp() })
                .semantics { contentDescription = "About ${viewed.title}" }
                .clickable(role = Role.Button, onClickLabel = "Show place details") { detail = viewed.name }
        )
        places.find { it.name == detail }?.let { place ->
            PlaceDialog(terrain, places, place, onDismiss = { detail = null }) { target ->
                val stop = target.stops.minBy { kotlin.math.abs(map.fromBottom(it) - target.fromBottom) }
                scope.launch { scroll.animateScrollTo(destinationFor(stop)) }
            }
        }
        Box(
            Modifier.offset { IntOffset((left + 6 * scale).roundToInt(), (hudTop + 29 * scale).roundToInt()) }
                .size(with(density) { (76 * scale).toDp() }, with(density) { (23 * scale).toDp() })
                .semantics { contentDescription = "Browse all Kannada lessons" }
                .clickable(role = Role.Button, onClick = onBrowse)
        )
        Box(
            Modifier.offset {
                IntOffset((left + map.counterX(trail.completed) * scale).roundToInt(), hudTop.roundToInt())
            }.size(
                with(density) { (map.counterWidth(trail.completed) * scale).toDp() },
                with(density) { (28 * scale).toDp().coerceAtLeast(48.dp) }
            ).semantics {
                contentDescription = "${trail.completed} of ${lessons.size} stops completed"
            }.clickable(role = Role.Button, onClickLabel = "Return to ${lessons[current].title}") {
                scope.launch { scroll.animateScrollTo(destination) }
            }
        )
    }
}
