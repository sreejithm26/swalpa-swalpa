package com.sarvam.prototype.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.R
import com.sarvam.prototype.ui.screens.speak.PixelIcon

enum class EntryPoint { HOME, LEARN, TRANSLATE, LIVE, LAB }

@Composable
fun LaunchScreen(onStart: (EntryPoint) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Color.White).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Swalpa", Modifier.weight(1f), fontSize = 25.sp, fontWeight = FontWeight.Black)
            IconButton(onClick = { onStart(EntryPoint.LAB) }) {
                Icon(Icons.Outlined.Science, "API Lab")
            }
        }
        Spacer(Modifier.height(20.dp))
        Image(
            bitmap = ImageBitmap.imageResource(R.drawable.bengaluru_trail),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            filterQuality = FilterQuality.None,
            modifier = Modifier.fillMaxWidth().height(165.dp).clip(RoundedCornerShape(24.dp))
        )
        Spacer(Modifier.height(24.dp))
        Text("Kannada for\neveryday Bengaluru", fontSize = 32.sp, lineHeight = 36.sp,
            letterSpacing = (-1).sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(22.dp))
        WelcomeAction("Learn Kannada", "Follow the city learning path", R.drawable.home_auto,
            Color(0xFF141417), Color.White) { onStart(EntryPoint.LEARN) }
        WelcomeAction("Translate a phrase", "Type or speak in either language", R.drawable.home_mic,
            Color(0xFFFFC15A)) { onStart(EntryPoint.TRANSLATE) }
        WelcomeAction("Live conversation", "Take turns in English and Kannada", R.drawable.home_headphones,
            Color(0xFF9FB8FF)) { onStart(EntryPoint.LIVE) }
        TextButton(onClick = { onStart(EntryPoint.HOME) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Go to Home", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WelcomeAction(
    title: String, detail: String, icon: Int, background: Color,
    ink: Color = Color(0xFF141417), onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(20.dp))
            .background(background).clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PixelIcon(icon, 34.dp)
        Column(Modifier.weight(1f)) {
            Text(title, color = ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(detail, color = ink, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = ink)
    }
}
