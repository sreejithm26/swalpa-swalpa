package com.sarvam.prototype.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.data.PlayerProgress
import com.sarvam.prototype.ui.theme.SwalpaColors

/**
 * Compact gamified HUD showing Bengaluru level, XP bar, daily streak, and daily quest goal.
 */
@Composable
fun GamifiedXpHud(
    progress: PlayerProgress,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFBEAFFF)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF141417)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${progress.level}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = progress.levelTitle,
                            color = Color(0xFF141417),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${progress.xp} XP · Goal ${progress.dailyActions}/${progress.dailyGoal}",
                            color = Color(0xFF141417).copy(alpha = 0.72f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudStatPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "${progress.streakDays}d",
                        bgColor = Color(0xFFFFC15A),
                        tint = Color(0xFF141417)
                    )
                    HudStatPill(
                        icon = Icons.Rounded.Bolt,
                        value = "${progress.xp}",
                        bgColor = Color.White,
                        tint = Color(0xFF141417)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val fraction = (progress.xpIntoLevel / 100f).coerceIn(0.06f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.55f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF141417))
                )
            }
        }
    }
}

@Composable
private fun HudStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    bgColor: Color,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(value, color = Color(0xFF141417), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/**
 * Reward chip showing XP earned on completing a step, lesson, or drill.
 */
@Composable
fun XpRewardBadge(
    xpLabel: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SwalpaColors.MarigoldLight,
        border = BorderStroke(1.dp, SwalpaColors.Marigold.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = SwalpaColors.MarigoldDark, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(xpLabel, color = SwalpaColors.Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Chunky 3D tactile color pill for gamified primary choices.
 */
@Composable
fun TactileGameButton(
    text: String,
    faceColor: Color,
    lipColor: Color,
    textColor: Color = Color.White,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(lipColor)
            .padding(bottom = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(faceColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
