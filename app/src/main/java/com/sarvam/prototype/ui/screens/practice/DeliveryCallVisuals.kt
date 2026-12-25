package com.sarvam.prototype.ui.screens.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Sleek matte charcoal canvas (#0D0D10) matching the dark Sync phone aesthetic.
 */
@Composable
fun NightPracticeBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D10))
    ) {
        content()
    }
}

/**
 * Minimal concentric halo rings replacing dense filigree behind the rider emblem.
 */
@Composable
fun CenteredRangoliMandala(
    modifier: Modifier = Modifier,
    size: Dp = 260.dp,
    color: Color = Color.White.copy(alpha = 0.08f)
) {
    Box(
        modifier = modifier
            .size(size)
            .border(1.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.78f)
                .border(1.dp, color, CircleShape)
        )
    }
}

/**
 * Flat bold lavender & amber delivery rider emblem.
 */
@Composable
fun DeliveryRiderVectorEmblem(
    size: Dp = 152.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFBEAFFF)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.62f)
                .clip(CircleShape)
                .background(Color(0xFFFFC15A)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.DeliveryDining,
                contentDescription = "Delivery rider",
                tint = Color(0xFF141417),
                modifier = Modifier.size(size * 0.36f)
            )
        }
    }
}

/**
 * Crisp pastel-block waveform matching the Move / Sync palette.
 */
@Composable
fun MultiColorVoiceWaveform(
    isActive: Boolean = false,
    amplitude: Float = 0.5f,
    modifier: Modifier = Modifier
) {
    val baseHeights = listOf(
        10, 14, 18, 14, 24, 34, 20, 28, 38, 22, 32, 46, 26,
        54, 34, 48, 30, 40, 22, 30, 18, 26, 20, 14, 18, 12
    )
    val palette = listOf(
        Color(0xFFFFC15A),
        Color(0xFFF669A8),
        Color(0xFFBEAFFF),
        Color(0xFF9FB8FF),
        Color(0xFFB5F2D6)
    )
    val scale = if (isActive) (0.65f + amplitude.coerceIn(0f, 1f) * 0.85f) else 1f

    Row(
        modifier = modifier.height(58.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        baseHeights.forEachIndexed { idx, h ->
            val barH = (h * scale).coerceIn(8f, 56f).dp
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(barH)
                    .clip(RoundedCornerShape(2.dp))
                    .background(palette[idx % palette.size])
            )
        }
    }
}

/**
 * Flat bold amber button for voice answers on dark charcoal surfaces.
 */
@Composable
fun TangerineActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (enabled) Color(0xFFFFC15A) else Color(0xFFE6C58D))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color(0xFF141417), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text, color = Color(0xFF141417), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/**
 * Crisp mint pill button for answering the incoming practice call.
 */
@Composable
fun MintAnswerCallButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFB5F2D6))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color(0xFF141417), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text, color = Color(0xFF141417), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun NightFrostedPillButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color.White)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF141417), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text, color = Color(0xFF141417), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
