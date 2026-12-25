package com.sarvam.prototype.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LaunchScreen(
    onSaySomethingClick: () -> Unit,
    onTeachMeClick: () -> Unit,
    onOpenApiLabClick: () -> Unit
) {
    val coralPink = Color(0xFFE95384)
    val softWhite = Color(0xFFFAF8FB)
    val darkCharcoal = Color(0xFF141417)
    val skyBlue = Color(0xFF5D9CE6)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(coralPink)
    ) {
        // Curved dome sweep at the bottom half
        Canvas(modifier = Modifier.fillMaxSize()) {
            val domeStartY = size.height * 0.54f
            val domePeakY = size.height * 0.45f
            val path = Path().apply {
                moveTo(0f, domeStartY)
                quadraticTo(
                    size.width * 0.5f,
                    domePeakY,
                    size.width,
                    domeStartY
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path = path, color = softWhite)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top subtle utility row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = "Swalpa",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenApiLabClick),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Science,
                            contentDescription = "API Lab",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("API Lab", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.25f))

            // Editorial crisp black-line vector illustration (zero AI photos)
            EditorialBengaluruIllustration(
                modifier = Modifier.size(230.dp)
            )

            Spacer(modifier = Modifier.weight(0.25f))

            // Overlapping black squircle emblem sitting on the dome curve
            Box(
                modifier = Modifier
                    .offset(y = (-8).dp)
                    .size(72.dp)
                    .shadow(14.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(darkCharcoal),
                contentAlignment = Alignment.Center
            ) {
                FourPointSparkMark(modifier = Modifier.size(34.dp), color = Color.White)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Step/Edition pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFD9E6F7)
            ) {
                Text(
                    text = "Bengaluru",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                    color = Color(0xFF476996),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Your Kannada\nAdventure Begins\nHere",
                color = darkCharcoal,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Say what you need. Understand replies.",
                color = Color(0xFF6B6A75),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Squircle arrow CTA matching reference
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(8.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(skyBlue)
                    .clickable(onClick = onSaySomethingClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Start",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(onClick = onTeachMeClick) {
                Text(
                    text = "Teach me Kannada first",
                    color = Color(0xFF476996),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.weight(0.35f))

            // Minimal 3-bar pager indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFC8C7CE))
                )
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFC8C7CE))
                )
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(darkCharcoal)
                )
            }
        }
    }
}

@Composable
private fun FourPointSparkMark(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val path = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx, cy, w, cy)
            quadraticTo(cx, cy, cx, h)
            quadraticTo(cx, cy, 0f, cy)
            quadraticTo(cx, cy, cx, 0f)
            close()
        }
        drawPath(path, color = color)
    }
}

@Composable
private fun EditorialBengaluruIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val ink = Color(0xFF141417)

        // Rotated pastel frame behind illustration
        rotate(degrees = -12f, pivot = Offset(w * 0.5f, h * 0.5f)) {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.24f),
                topLeft = Offset(w * 0.16f, h * 0.16f),
                size = Size(w * 0.68f, h * 0.68f),
                cornerRadius = CornerRadius(14.dp.toPx())
            )
            drawRoundRect(
                color = ink,
                topLeft = Offset(w * 0.16f, h * 0.16f),
                size = Size(w * 0.68f, h * 0.68f),
                cornerRadius = CornerRadius(14.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Stylized leaf / petal shapes framing center
        val leftLeaf = Path().apply {
            moveTo(w * 0.34f, h * 0.78f)
            quadraticTo(w * 0.12f, h * 0.56f, w * 0.28f, h * 0.38f)
            quadraticTo(w * 0.44f, h * 0.52f, w * 0.44f, h * 0.78f)
            close()
        }
        drawPath(leftLeaf, color = Color(0xFF83B8FF))
        drawPath(leftLeaf, color = ink, style = Stroke(width = 2.dp.toPx()))

        val rightLeaf = Path().apply {
            moveTo(w * 0.66f, h * 0.78f)
            quadraticTo(w * 0.88f, h * 0.56f, w * 0.72f, h * 0.38f)
            quadraticTo(w * 0.56f, h * 0.52f, w * 0.56f, h * 0.78f)
            close()
        }
        drawPath(rightLeaf, color = Color(0xFF83B8FF))
        drawPath(rightLeaf, color = ink, style = Stroke(width = 2.dp.toPx()))

        // Warm marigold auto / speech badge in center
        drawCircle(color = Color(0xFFFFD178), radius = w * 0.20f, center = Offset(w * 0.5f, h * 0.52f))
        drawCircle(color = ink, radius = w * 0.20f, center = Offset(w * 0.5f, h * 0.52f), style = Stroke(width = 2.2.dp.toPx()))

        // Soundwave / Kannada pulse inside badge
        val bars = listOf(-0.08f, -0.025f, 0.03f, 0.085f)
        val heights = listOf(0.06f, 0.11f, 0.09f, 0.05f)
        bars.forEachIndexed { idx, dx ->
            drawLine(
                color = ink,
                start = Offset(w * (0.5f + dx), h * (0.52f - heights[idx])),
                end = Offset(w * (0.5f + dx), h * (0.52f + heights[idx])),
                strokeWidth = 3.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Sparkle stars top-right
        drawLine(ink, Offset(w * 0.84f, h * 0.15f), Offset(w * 0.84f, h * 0.23f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
        drawLine(ink, Offset(w * 0.80f, h * 0.19f), Offset(w * 0.88f, h * 0.19f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
        drawLine(ink, Offset(w * 0.90f, h * 0.26f), Offset(w * 0.90f, h * 0.31f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
        drawLine(ink, Offset(w * 0.875f, h * 0.285f), Offset(w * 0.925f, h * 0.285f), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)

        // Stipple dots bottom-left
        listOf(
            Offset(0.10f, 0.72f), Offset(0.14f, 0.75f), Offset(0.09f, 0.78f),
            Offset(0.15f, 0.81f), Offset(0.11f, 0.84f)
        ).forEach { p ->
            drawCircle(color = ink, radius = 1.5.dp.toPx(), center = Offset(w * p.x, h * p.y))
        }
    }
}
