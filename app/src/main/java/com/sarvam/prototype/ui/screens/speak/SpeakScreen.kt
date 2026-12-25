package com.sarvam.prototype.ui.screens.speak

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.data.PlayerProgress
import com.sarvam.prototype.ui.theme.SwalpaColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class SituationTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun SpeakScreen(
    progress: PlayerProgress,
    onOpenSayIt: (String) -> Unit,
    onOpenSayItComposer: (String) -> Unit,
    onOpenUnderstand: () -> Unit,
    onOpenAskAgain: () -> Unit,
    onOpenPreferences: () -> Unit,
    onOpenApiLab: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val canvasWhite = Color(0xFFFAFAFC)
    val lavenderCard = Color(0xFFBEAFFF)
    val amberCard = Color(0xFFFFC15A)
    val periwinkleCard = Color(0xFF9FB8FF)
    val pinkCard = Color(0xFFF669A8)

    val tiles = listOf(
        SituationTile("Delivery", "Delivery", "Gates & arrival", Icons.Rounded.LocalShipping, Color(0xFF8C52F5)),
        SituationTile("Auto", "Auto", "Stops & meter", Icons.Rounded.ElectricRickshaw, Color(0xFF0E7C73)),
        SituationTile("Cab", "Cab", "Pickup & AC", Icons.Rounded.DirectionsCar, Color(0xFF3B5BDB)),
        SituationTile("Bus", "Bus", "Tickets & stops", Icons.Rounded.DirectionsBus, Color(0xFFD6286B)),
        SituationTile("Buying", "Buying", "Prices & UPI", Icons.Rounded.ShoppingBag, Color(0xFFE67E22)),
        SituationTile("Travelling", "Travelling", "Metro & help", Icons.Rounded.Explore, Color(0xFF17A579))
    )

    val todayText = SimpleDateFormat("EEE, d MMM", Locale.US).format(Calendar.getInstance().time)
    val todayDayIdx = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7 // Mon=0..Sun=6
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasWhite)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Editorial top header matching reference
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(lavenderCard)
                    .clickable(onClick = onOpenPreferences),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ಕ",
                    color = charcoal,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Hello, Learner",
                    color = charcoal,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Today $todayText",
                    color = Color(0xFF7B7A85),
                    fontSize = 12.sp
                )
            }

            IconButton(onClick = onOpenApiLab) {
                Icon(
                    imageVector = Icons.Rounded.Science,
                    contentDescription = "API Lab",
                    tint = charcoal
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lavender Daily Challenge Banner with 3D-shaded marigold asterisk
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(lavenderCard)
                .clickable { onOpenSayItComposer("Delivery") }
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daily\nChallenge",
                        color = charcoal,
                        fontSize = 26.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Goal ${progress.dailyActions}/${progress.dailyGoal} · ${progress.xp} XP",
                        color = charcoal.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Overlapping circular badge stack
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StackedBadgeCircle(text = "Lv${progress.level}", bg = Color(0xFFFFC15A), fg = charcoal)
                        StackedBadgeCircle(text = "${progress.streakDays}d", bg = pinkCard, fg = Color.White, offsetX = (-8).dp)
                        StackedBadgeCircle(text = "+${progress.xp}", bg = charcoal, fg = Color.White, offsetX = (-16).dp)
                    }
                }

                // Chunky 3D marigold flower/asterisk
                Chunky3DAsterisk(modifier = Modifier.size(104.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Oval Streak Pill Strip (Mon - Sat)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            dayNames.forEachIndexed { idx, day ->
                val isToday = idx == (todayDayIdx.coerceAtMost(5))
                val isDone = idx < (todayDayIdx.coerceAtMost(5)) && progress.dailyActions > 0
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp),
                    shape = RoundedCornerShape(30.dp),
                    color = if (isToday) charcoal else Color.White,
                    border = if (isToday) null else BorderStroke(1.dp, Color(0xFFE1E0E8))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = when {
                                isToday -> Color.White
                                isDone -> amberCard
                                else -> charcoal
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = day,
                            color = if (isToday) Color.White.copy(alpha = 0.78f) else Color(0xFF7B7A85),
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${22 + idx}",
                            color = if (isToday) Color.White else charcoal,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Your Plan",
            color = charcoal,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Asymmetric Bento Grid matching Move & Sync reference
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left tall Mango/Amber card: Say it
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(24.dp))
                    .background(amberCard)
                    .clickable { onOpenSayItComposer("Delivery") }
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Speak", color = charcoal.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Say it", color = charcoal, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "English -> Kannada\nDictate or type\n+10 XP per phrase",
                            color = charcoal.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("Sarvam", color = charcoal.copy(alpha = 0.65f), fontSize = 11.sp)
                            Text("Mayura + Bulbul", color = charcoal, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(lavenderCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, tint = charcoal, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }

            // Right stacked cards: Understand (Periwinkle) + Quick Situations (Hot Pink)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(periwinkleCard)
                        .clickable(onClick = onOpenUnderstand)
                        .padding(16.dp)
                ) {
                    Column {
                        Text("Listen", color = charcoal.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Understand", color = charcoal, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Kannada -> English\nSaaras STT · +15 XP",
                            color = charcoal.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .align(Alignment.End)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.75f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Hearing, contentDescription = null, tint = charcoal, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(pinkCard)
                        .clickable { onOpenSayIt("Delivery") }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+6", color = charcoal, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ElectricRickshaw, contentDescription = null, tint = charcoal, modifier = Modifier.size(16.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable(onClick = onOpenPreferences),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = "Settings", tint = charcoal, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Bengaluru Situations",
            color = charcoal,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            tiles.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { tile ->
                        val practiced = tile.id in progress.practicedSituations
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onOpenSayIt(tile.id) },
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFE7E6EE))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(tile.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(tile.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(tile.title, color = charcoal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        if (practiced) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Done", tint = SwalpaColors.Jade, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                    Text(tile.subtitle, fontSize = 11.sp, color = Color(0xFF7B7A85))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onOpenAskAgain),
            shape = RoundedCornerShape(20.dp),
            color = charcoal
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, tint = amberCard, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ask them to slow down", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Quick Kannada rescue phrases", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
private fun StackedBadgeCircle(
    text: String,
    bg: Color,
    fg: Color,
    offsetX: androidx.compose.ui.unit.Dp = 0.dp
) {
    Box(
        modifier = Modifier
            .offset(x = offsetX)
            .size(34.dp)
            .clip(CircleShape)
            .background(bg)
            .border(2.dp, Color(0xFFBEAFFF), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = fg, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun Chunky3DAsterisk(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val armLength = size.minDimension * 0.42f
        val strokeW = size.minDimension * 0.19f

        // Drop shadow layer
        for (i in 0 until 3) {
            rotate(degrees = i * 60f + 15f, pivot = Offset(cx + 3f, cy + 5f)) {
                drawLine(
                    brush = Brush.verticalGradient(listOf(Color(0xFFD98718), Color(0xFFB3630C))),
                    start = Offset(cx + 3f, cy + 5f - armLength),
                    end = Offset(cx + 3f, cy + 5f + armLength),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
        }

        // Front bright marigold 3D face
        for (i in 0 until 3) {
            rotate(degrees = i * 60f + 15f, pivot = Offset(cx, cy)) {
                drawLine(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFE07D), Color(0xFFFFB238))),
                    start = Offset(cx, cy - armLength),
                    end = Offset(cx, cy + armLength),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
