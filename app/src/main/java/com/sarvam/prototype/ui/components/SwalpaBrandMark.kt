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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SwalpaFlowerIcon(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    petalColor: Color = SwalpaColors.Rose,
    centerColor: Color = SwalpaColors.Marigold
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = this.size.minDimension * 0.28f
        val petalRadius = this.size.minDimension * 0.16f

        for (i in 0 until 8) {
            val angle = (i * 45.0) * PI / 180.0
            val px = cx + (radius * cos(angle)).toFloat()
            val py = cy + (radius * sin(angle)).toFloat()
            drawCircle(
                color = petalColor,
                radius = petalRadius,
                center = Offset(px, py)
            )
        }
        drawCircle(
            color = centerColor,
            radius = this.size.minDimension * 0.15f,
            center = Offset(cx, cy)
        )
    }
}

@Composable
fun SwalpaBrandMark(
    modifier: Modifier = Modifier,
    showWordmark: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SwalpaFlowerIcon(size = 26.dp)
        if (showWordmark) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Swalpa",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = SwalpaColors.Ink
                )
            )
        }
    }
}
