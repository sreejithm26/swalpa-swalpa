package com.sarvam.prototype.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.R
import com.sarvam.prototype.ui.components.*
import kotlin.math.sin

enum class EntryPoint { HOME, LEARN, TRANSLATE, LIVE }

@Composable
internal fun SaMark(modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(24))) {
        Image(painterResource(R.drawable.sa_logo), null, Modifier.matchParentSize().scale(1.46f))
    }
}

@Composable
fun LaunchScreen(onStart: (EntryPoint) -> Unit) {
    val view = LocalView.current
    val window = (view.context as? android.app.Activity)?.window
    DisposableEffect(view, window) {
        val bars = window?.let { WindowCompat.getInsetsController(it, view) }
        val wasLight = bars?.isAppearanceLightStatusBars
        bars?.isAppearanceLightStatusBars = false
        onDispose {
            if (wasLight != null) bars.isAppearanceLightStatusBars = wasLight
        }
    }
    val cream = Color(0xFFFFFAF3)
    BoxWithConstraints(Modifier.fillMaxSize().background(cream)) {
        val artHeight = minOf(maxWidth * 1.08f, maxHeight * .53f).coerceAtLeast(210.dp)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
            .navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(artHeight)) {
                Image(painterResource(R.drawable.bengaluru_welcome), null,
                    Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                Petals(Modifier.matchParentSize())
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                    0f to TrailInk.copy(.66f), .09f to TrailInk.copy(.38f), .19f to Color.Transparent,
                    .87f to Color.Transparent, 1f to cream
                )))
            }
            Column(Modifier.widthIn(max = 460.dp).fillMaxWidth().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    SaMark(Modifier.size(38.dp))
                    Text("Swalpa", fontSize = 25.sp, letterSpacing = (-1).sp,
                        fontWeight = FontWeight.Black, color = TrailInk)
                }
                Spacer(Modifier.height(18.dp))
                Text("Kannada for\neveryday Bengaluru", textAlign = TextAlign.Center,
                    fontSize = 32.sp, lineHeight = 35.sp, letterSpacing = (-1).sp,
                    fontWeight = FontWeight.Black, color = TrailInk)
                Spacer(Modifier.height(10.dp))
                Text("Learn a little each day or get help with a conversation right now.",
                    textAlign = TextAlign.Center, color = Color(0xFF574C68), lineHeight = 21.sp)
            }
            Spacer(Modifier.weight(1f))
            Column(Modifier.widthIn(max = 460.dp).fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 22.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                TrailButton("Start learning", { onStart(EntryPoint.LEARN) }, Modifier.fillMaxWidth(),
                    Icons.AutoMirrored.Rounded.ArrowForward, fill = TrailInk)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TrailButton("Translate", { onStart(EntryPoint.TRANSLATE) }, Modifier.weight(1f),
                        Icons.Rounded.Translate, fill = Mango, compact = true)
                    TrailButton("Live talk", { onStart(EntryPoint.LIVE) }, Modifier.weight(1f),
                        Icons.Rounded.Mic, fill = Sky, compact = true)
                }
                TextButton(onClick = { onStart(EntryPoint.HOME) }) {
                    Text("Go to Home", color = Iris, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Petals(modifier: Modifier) {
    val phase by rememberInfiniteTransition(label = "Blossoms").animateFloat(
        0f, 1f, infiniteRepeatable(tween(8500, easing = LinearEasing)), label = "Drift")
    Canvas(modifier) {
        val px = 2.dp.toPx()
        repeat(14) { i ->
            val t = (phase + i * .37f) % 1f
            val x = size.width * ((i * .618f) % 1f + .052f * sin(9*t+i))
            val y = size.height * t
            drawRect(Color(0xFFFF61A4), Offset(x,y), Size(px*3,px*2))
            drawRect(Color(0xFFFFBEDB), Offset(x+px,y-px), Size(px*2,px*2))
        }
    }
}
