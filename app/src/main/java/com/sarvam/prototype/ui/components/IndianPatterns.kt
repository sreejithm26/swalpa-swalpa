package com.sarvam.prototype.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Crisp off-white editorial canvas (#FAFAFC) matching the Move / Sync aesthetic.
 */
@Composable
fun SwalpaPatternBackground(
    modifier: Modifier = Modifier,
    showCornerRangoli: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFC))
    ) {
        if (showCornerRangoli) {
            RangoliCornerMotif(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(190.dp),
                color = Color(0xFF141417).copy(alpha = 0.04f)
            )
        }
        content()
    }
}

/**
 * Clean geometric lotus/rangoli outline motif.
 */
@Composable
fun RangoliCornerMotif(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF141417).copy(alpha = 0.06f)
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.78f
        val cy = size.height * 0.22f
        val maxR = size.minDimension * 0.78f

        listOf(0.28f, 0.52f, 0.76f, 0.96f).forEach { factor ->
            drawCircle(
                color = color,
                radius = maxR * factor,
                center = Offset(cx, cy),
                style = Stroke(width = 1.5f)
            )
        }

        val petals = 12
        for (i in 0 until petals) {
            val angle = (i * (360.0 / petals)) * PI / 180.0
            val nextAngle = ((i + 0.5) * (360.0 / petals)) * PI / 180.0
            val prevAngle = ((i - 0.5) * (360.0 / petals)) * PI / 180.0

            val tipX = cx + (maxR * 0.92f * cos(angle)).toFloat()
            val tipY = cy + (maxR * 0.92f * sin(angle)).toFloat()
            val mid1X = cx + (maxR * 0.52f * cos(prevAngle)).toFloat()
            val mid1Y = cy + (maxR * 0.52f * sin(prevAngle)).toFloat()
            val mid2X = cx + (maxR * 0.52f * cos(nextAngle)).toFloat()
            val mid2Y = cy + (maxR * 0.52f * sin(nextAngle)).toFloat()

            val petal = Path().apply {
                moveTo(cx, cy)
                lineTo(mid1X, mid1Y)
                lineTo(tipX, tipY)
                lineTo(mid2X, mid2Y)
                close()
            }
            drawPath(petal, color = color, style = Stroke(width = 1.4f))
        }
    }
}

/**
 * Minimal geometric diamond divider.
 */
@Composable
fun DiamondKolamBorder(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF141417).copy(alpha = 0.14f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val step = 18.dp.toPx()
        val half = 4.dp.toPx()
        val cy = size.height / 2f
        var x = half
        while (x < size.width - half) {
            val diamond = Path().apply {
                moveTo(x, cy - half)
                lineTo(x + half, cy)
                lineTo(x, cy + half)
                lineTo(x - half, cy)
                close()
            }
            drawPath(diamond, color = color, style = Stroke(width = 1.3f))
            x += step
        }
    }
}

/**
 * Sleek solid charcoal/violet primary pill button matching the modern editorial style.
 */
@Composable
fun BoldVioletButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val bgColor = if (enabled) Color(0xFF141417) else Color(0xFFB5B4BE)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(elevation = if (enabled) 4.dp else 0.dp, shape = RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
