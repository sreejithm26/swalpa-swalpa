package com.sarvam.prototype.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.LessonStep
import com.sarvam.prototype.data.PlayerProgress
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.GamifiedXpHud
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge

@Composable
fun LearnScreen(
    preferredSituation: String,
    progress: PlayerProgress,
    onOpenLesson: (LessonStep) -> Unit
) {
    val charcoal = Color(0xFF141417)
    val lessons = BengaluruPhraseCatalog.lessons
    val featured = lessons.firstOrNull { it.situation == preferredSituation } ?: lessons.first()
    val others = lessons.filterNot { it.id == featured.id }

    SwalpaPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    EyebrowLabel("Bengaluru Path")
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Learn", color = charcoal, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                }
                XpRewardBadge("${progress.completedLessonIds.size}/${lessons.size} done")
            }

            Spacer(modifier = Modifier.height(12.dp))
            GamifiedXpHud(progress = progress)
            Spacer(modifier = Modifier.height(16.dp))

            // Bold Amber featured lesson hero card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFFFFC15A))
                    .clickable { onOpenLesson(featured) }
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), color = charcoal) {
                            Text(
                                text = "NEXT QUEST · +30 XP",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (featured.id in progress.completedLessonIds) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Completed", tint = charcoal)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = featured.title,
                        color = charcoal,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = featured.subtitle,
                        color = charcoal.copy(alpha = 0.76f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Start lesson",
                                color = charcoal,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(charcoal),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text("All 6 Bengaluru Situations", color = charcoal, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                others.forEach { lesson ->
                    val completed = lesson.id in progress.completedLessonIds
                    val icon = when (lesson.situation) {
                        "Auto" -> Icons.Rounded.ElectricRickshaw
                        "Cab" -> Icons.Rounded.DirectionsCar
                        "Bus" -> Icons.Rounded.DirectionsBus
                        "Buying" -> Icons.Rounded.ShoppingBag
                        "Travelling" -> Icons.Rounded.Explore
                        else -> Icons.Rounded.LocalShipping
                    }
                    val accent = when (lesson.situation) {
                        "Auto" -> Color(0xFF0E7C73)
                        "Cab" -> Color(0xFF3B5BDB)
                        "Bus" -> Color(0xFFF669A8)
                        "Buying" -> Color(0xFFFFC15A)
                        "Travelling" -> Color(0xFF17A579)
                        else -> Color(0xFF8C52F5)
                    }
                    SolidCard(
                        onClick = { onOpenLesson(lesson) },
                        containerColor = if (completed) Color(0xFFE7FAF4) else Color.White,
                        borderColor = if (completed) Color(0xFF8BE2CB) else Color(0xFFE7E6EE),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = null,
                                    tint = if (lesson.situation == "Buying") charcoal else Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lesson.title, color = charcoal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(lesson.subtitle, color = Color(0xFF7B7A85), fontSize = 13.sp)
                            }
                            if (completed) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Done", tint = Color(0xFF0E7C73))
                            } else {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFF7B7A85)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
