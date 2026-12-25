package com.sarvam.prototype.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.ui.theme.SwalpaColors

@Composable
fun SwalpaLogo(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(34.dp)) {
            val w = size.width
            val h = size.height

            // Speech bubble body
            drawRoundRect(
                color = SwalpaColors.PrimaryGreen,
                topLeft = Offset(0f, h * 0.08f),
                size = Size(w * 0.92f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
            )

            // Speech bubble tail
            val tail = Path().apply {
                moveTo(w * 0.16f, h * 0.72f)
                lineTo(w * 0.16f, h * 0.96f)
                lineTo(w * 0.44f, h * 0.76f)
                close()
            }
            drawPath(tail, color = SwalpaColors.PrimaryGreen)

            // Lime waveform bars
            val stroke = w * 0.09f
            val bars = listOf(
                Triple(0.27f, 0.34f, 0.54f),
                Triple(0.42f, 0.22f, 0.66f),
                Triple(0.57f, 0.28f, 0.60f),
                Triple(0.72f, 0.34f, 0.54f)
            )
            bars.forEach { (x, top, bottom) ->
                drawLine(
                    color = SwalpaColors.Lime,
                    start = Offset(w * x, h * top),
                    end = Offset(w * x, h * bottom),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = "Swalpa",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = SwalpaColors.DarkGreen
            )
        )
    }
}
