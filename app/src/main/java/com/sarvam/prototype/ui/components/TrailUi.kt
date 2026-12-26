package com.sarvam.prototype.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlin.math.abs
import kotlin.math.sin

val TrailInk = SwalpaColors.Ink
val Iris = SwalpaColors.Violet
val Mango = Color(0xFFFFC15A)
val Sky = Color(0xFF9FB8FF)
val Mint = Color(0xFF8CEAC7)
val Lilac = Color(0xFFDFD3FF)
val Outline = Color(0xFFDAD6E6)

fun Modifier.trailCard(
    fill: Color = Color.White,
    radius: Dp = 18.dp,
    edge: Color = TrailInk,
    depth: Dp = 3.dp
): Modifier {
    val shape = RoundedCornerShape(radius)
    return padding(bottom = depth).drawBehind {
        drawRoundRect(edge, Offset(0f, depth.toPx()), size, CornerRadius(radius.toPx()))
    }.clip(shape).background(fill).border(1.4.dp, edge, shape)
}

@Composable
fun TrailButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    icon: ImageVector? = null, enabled: Boolean = true, fill: Color = Iris,
    compact: Boolean = false
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val offset by animateDpAsState(if (pressed) 3.dp else 0.dp, tween(70), label = "Button travel")
    val color = when {
        !enabled -> Color(0xFF676375)
        fill.luminance() > .38f -> TrailInk
        else -> Color.White
    }
    Row(
        modifier.padding(top = offset)
            .trailCard(if (enabled) fill else Color(0xFFF2F0F7), if (compact) 12.dp else 16.dp,
                if (enabled) TrailInk else Outline, 3.dp - offset)
            .clickable(source, LocalIndication.current, enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = if (compact) 43.dp else 51.dp)
            .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp), tint = color)
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = color, fontSize = if (compact) 14.sp else 16.sp, lineHeight = 21.sp,
            fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    }
}

@Composable
fun CityBanner(
    label: String, title: String, sprite: TrailSprite = TrailSprite.BIRD,
    fill: Color = Sky, win: Boolean = false
) {
    val color = if (win) Color.White else TrailInk
    Box(Modifier.fillMaxWidth().trailCard(if (win) Color(0xFF5538B7) else fill, 20.dp)) {
        CityStrip(Modifier.matchParentSize(), night = win)
        Column(Modifier.padding(start = 18.dp, end = 105.dp, top = 14.dp, bottom = 49.dp)) {
            EyebrowLabel(label, color = if (win) Mango else color.copy(.82f))
            Spacer(Modifier.height(4.dp))
            Text(title, fontWeight = FontWeight.Black, color = color, fontSize = 22.sp, lineHeight = 26.sp)
        }
        Sprite(sprite, 79.dp, Modifier.align(Alignment.BottomEnd).padding(end = 13.dp, bottom = 12.dp), true)
        if (win) Confetti(Modifier.matchParentSize())
    }
}

@Composable
fun TrailProgress(current: Int, total: Int) {
    val goal = total.coerceAtLeast(1)
    val value = (current.toFloat() / goal).coerceIn(0f, 1f)
    val progress by animateFloatAsState(value, tween(330), label = "Checkpoint")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f).height(15.dp).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
        }.clip(RoundedCornerShape(6.dp)).background(Color(0xFFEDEAF4))
            .border(1.4.dp, TrailInk, RoundedCornerShape(6.dp))) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(progress).background(Mint)) {
                Box(Modifier.fillMaxWidth().padding(top = 2.dp).height(3.dp).background(Color.White.copy(.54f)))
            }
            if (goal <= 12) Canvas(Modifier.fillMaxSize()) {
                for (i in 1 until goal) drawRect(TrailInk, Offset(size.width * i / goal, 0f), Size(1.dp.toPx(), size.height))
            }
        }
        Text("$current / $total", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = TrailInk)
    }
}

@Composable
fun TrailFeedback(correct: Boolean, text: String) {
    Box(Modifier.fillMaxWidth().trailCard(if (correct) Mint else Color(0xFFFFDEAE), 14.dp)) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Sprite(if (correct) TrailSprite.STAR else TrailSprite.BIRD, 30.dp)
            Text(text, color = TrailInk, fontWeight = FontWeight.ExtraBold)
        }
        if (correct) Confetti(Modifier.matchParentSize())
    }
}

@Composable
private fun Confetti(modifier: Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(1100, easing = LinearEasing)) }
    val colors = listOf(Color.White, Mango, Sky, Color(0xFFFF72A6))
    Canvas(modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        repeat(25) { i ->
            val x = size.width * ((i * 37) % 101) / 100 + 14.dp.toPx() * sin(7*p+i)
            val y = size.height * (1.7f * p * p - i % 6 / 8f)
            drawRect(colors[i%4], Offset(x,y), Size(4.dp.toPx(), (3+i%5).dp.toPx()), alpha = 1-p*p)
        }
    }
}

@Composable
fun SoundBars(playing: Boolean, modifier: Modifier = Modifier) {
    val wave = if (playing) rememberInfiniteTransition(label = "Playback").animateFloat(
        0f, 6.2832f, infiniteRepeatable(tween(960, easing = LinearEasing)), label = "Equalizer"
    ) else null
    Canvas(modifier.height(36.dp)) {
        val gap = 6.dp.toPx()
        repeat((size.width / gap).toInt()) { i ->
            val v = if (wave == null) .22f + .24f * abs(sin(i * 1.73f)) else
                .3f + .7f * abs(sin(wave.value * 2 + i * .75f) * sin(i * .3f + wave.value))
            drawRoundRect(TrailInk, Offset(i*gap, size.height*(1-v)/2), Size(gap*.6f, size.height*v), CornerRadius(2f))
        }
    }
}


@Composable
fun PromptCard(label: String, prompt: String, fill: Color = Lilac, sprite: TrailSprite = TrailSprite.BIRD) {
    Row(Modifier.fillMaxWidth().trailCard(fill).padding(16.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f)) {
            EyebrowLabel(label, color = TrailInk.copy(.78f))
            Spacer(Modifier.height(6.dp))
            Text(prompt, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 28.sp, color = TrailInk)
        }
        Sprite(sprite, 60.dp, bounce = true)
    }
}
