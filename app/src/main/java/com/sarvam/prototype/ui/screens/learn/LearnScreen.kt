package com.sarvam.prototype.ui.screens.learn

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.theme.SwalpaColors

@Composable
fun LearnScreen(
    preferredSituation: String,
    onOpenLesson: (LessonStep) -> Unit
) {
    val lessons = BengaluruPhraseCatalog.lessons
    val featured = lessons.firstOrNull { it.situation == preferredSituation } ?: lessons.first()
    val others = lessons.filterNot { it.id == featured.id }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        EyebrowLabel("Bengaluru")
        Spacer(modifier = Modifier.height(4.dp))
        Text("Learn", style = MaterialTheme.typography.displaySmall)
        Text("Small lessons for everyday conversations.", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = SwalpaColors.Night,
            onClick = { onOpenLesson(featured) }
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SwalpaColors.NightSurface
                ) {
                    Text(
                        text = "FIRST LESSON",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = SwalpaColors.MarigoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = featured.title,
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = featured.subtitle,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Start lesson",
                            color = SwalpaColors.Ink,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = SwalpaColors.Violet
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("More situations", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            others.forEach { lesson ->
                val icon = when (lesson.situation) {
                    "Shop" -> Icons.Rounded.Storefront
                    "Auto" -> Icons.Rounded.DirectionsCar
                    else -> Icons.Rounded.LocalShipping
                }
                val bg = when (lesson.situation) {
                    "Shop" -> SwalpaColors.MarigoldLight
                    "Auto" -> SwalpaColors.JadeLight
                    else -> SwalpaColors.VioletLight
                }
                val tint = when (lesson.situation) {
                    "Shop" -> SwalpaColors.Marigold
                    "Auto" -> SwalpaColors.Jade
                    else -> SwalpaColors.Violet
                }
                SolidCard(
                    onClick = { onOpenLesson(lesson) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = tint)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                            Text(lesson.subtitle, style = MaterialTheme.typography.bodyMedium)
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = SwalpaColors.SecondaryInk
                        )
                    }
                }
            }
        }
    }
}
