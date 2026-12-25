package com.sarvam.prototype.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.ui.theme.SwalpaColors

@Composable
fun AutoRickshawIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(SwalpaColors.SageCard)
            .padding(16.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val groundY = h * 0.84f

            // Sun
            drawCircle(
                color = SwalpaColors.SunOrange,
                radius = h * 0.21f,
                center = Offset(w * 0.72f, h * 0.30f)
            )

            // Background buildings
            val buildings = listOf(
                Triple(0.05f, 0.48f, 0.08f),
                Triple(0.14f, 0.36f, 0.10f),
                Triple(0.25f, 0.54f, 0.07f),
                Triple(0.76f, 0.45f, 0.08f),
                Triple(0.86f, 0.30f, 0.09f)
            )
            buildings.forEach { (xFrac, topFrac, widthFrac) ->
                val bx = w * xFrac
                val by = h * topFrac
                val bw = w * widthFrac
                drawRoundRect(
                    color = SwalpaColors.BuildingGreen,
                    topLeft = Offset(bx, by),
                    size = Size(bw, groundY - by),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }

            // Trees
            drawCircle(
                color = SwalpaColors.AccentGreen,
                radius = h * 0.09f,
                center = Offset(w * 0.12f, h * 0.63f)
            )
            drawLine(
                color = SwalpaColors.DarkGreen,
                start = Offset(w * 0.12f, h * 0.63f),
                end = Offset(w * 0.12f, groundY),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            drawCircle(
                color = SwalpaColors.AccentGreen,
                radius = h * 0.09f,
                center = Offset(w * 0.89f, h * 0.66f)
            )
            drawLine(
                color = SwalpaColors.DarkGreen,
                start = Offset(w * 0.89f, h * 0.66f),
                end = Offset(w * 0.89f, groundY),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            // Ground line
            drawLine(
                color = SwalpaColors.DarkGreen,
                start = Offset(0f, groundY),
                end = Offset(w, groundY),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )

            // Auto-rickshaw body (green + dark outline)
            val autoLeft = w * 0.22f
            val autoRight = w * 0.74f
            val autoTop = h * 0.28f
            val autoBottom = h * 0.78f

            drawRoundRect(
                color = SwalpaColors.DarkGreen,
                topLeft = Offset(autoLeft, autoTop),
                size = Size(autoRight - autoLeft, autoBottom - autoTop),
                cornerRadius = CornerRadius(24f, 24f)
            )
            drawRoundRect(
                color = SwalpaColors.PrimaryGreen,
                topLeft = Offset(autoLeft + 6f, autoTop + 6f),
                size = Size(autoRight - autoLeft - 12f, autoBottom - autoTop - 12f),
                cornerRadius = CornerRadius(20f, 20f)
            )

            // Front windshield
            val windshield = Path().apply {
                moveTo(w * 0.62f, h * 0.32f)
                lineTo(w * 0.70f, h * 0.32f)
                lineTo(w * 0.75f, h * 0.50f)
                lineTo(w * 0.62f, h * 0.50f)
                close()
            }
            drawPath(windshield, color = SwalpaColors.Windshield)

            // Side window
            drawRoundRect(
                color = SwalpaColors.Windshield,
                topLeft = Offset(w * 0.26f, h * 0.34f),
                size = Size(w * 0.14f, h * 0.20f),
                cornerRadius = CornerRadius(10f, 10f)
            )

            // Yellow roof stripe
            drawRoundRect(
                color = SwalpaColors.AutoYellow,
                topLeft = Offset(autoLeft, h * 0.22f),
                size = Size(w * 0.52f, h * 0.09f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = SwalpaColors.DarkGreen,
                topLeft = Offset(autoLeft, h * 0.22f),
                size = Size(w * 0.52f, h * 0.09f),
                cornerRadius = CornerRadius(14f, 14f),
                style = Stroke(width = 4f)
            )

            // Wheels
            val wheelY = h * 0.76f
            listOf(w * 0.33f, w * 0.71f).forEach { wx ->
                drawCircle(color = SwalpaColors.DarkGreen, radius = h * 0.10f, center = Offset(wx, wheelY))
                drawCircle(color = SwalpaColors.Background, radius = h * 0.045f, center = Offset(wx, wheelY))
                drawCircle(color = SwalpaColors.PrimaryGreen, radius = h * 0.02f, center = Offset(wx, wheelY))
            }
        }

        // "AUTO" roof badge
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp, start = 48.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(SwalpaColors.DarkGreen)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = "AUTO",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
