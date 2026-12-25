package com.sarvam.prototype.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.PrimaryPillButton
import com.sarvam.prototype.ui.theme.SwalpaColors

private data class SituationOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color
)

@Composable
fun SituationPickerScreen(
    initialSituation: String,
    onBack: () -> Unit,
    onStart: (String) -> Unit,
    onSkip: () -> Unit
) {
    var selected by remember { mutableStateOf(initialSituation) }

    val options = listOf(
        SituationOption(
            id = "Delivery",
            title = "Delivery & pickup",
            subtitle = "Explain where you are",
            icon = Icons.Rounded.LocalShipping,
            iconBg = SwalpaColors.VioletLight,
            iconTint = SwalpaColors.Violet
        ),
        SituationOption(
            id = "Shop",
            title = "At the counter",
            subtitle = "Understand the price",
            icon = Icons.Rounded.Storefront,
            iconBg = SwalpaColors.MarigoldLight,
            iconTint = SwalpaColors.Marigold
        ),
        SituationOption(
            id = "Auto",
            title = "In an auto",
            subtitle = "Ask the driver to stop",
            icon = Icons.Rounded.DirectionsCar,
            iconBg = SwalpaColors.JadeLight,
            iconTint = SwalpaColors.Jade
        )
    )

    Scaffold(containerColor = SwalpaColors.Background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SwalpaColors.Background)
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = 22.dp, vertical = 14.dp)
        ) {
            MinimalTopBar(
                title = "Your first lesson",
                onBack = onBack,
                trailingAction = {
                    TextButton(onClick = onSkip) {
                        Text("Skip", color = SwalpaColors.Violet, fontWeight = FontWeight.SemiBold)
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))
            EyebrowLabel("Start small")
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildAnnotatedString {
                    append("Where do you\n")
                    withStyle(
                        SpanStyle(
                            color = SwalpaColors.Violet,
                            fontStyle = FontStyle.Italic
                        )
                    ) {
                        append("get stuck?")
                    }
                },
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp, lineHeight = 36.sp)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Pick a situation. You can change it later.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(22.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                options.forEach { item ->
                    val isSelected = selected == item.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selected = item.id },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) SwalpaColors.VioletLight else SwalpaColors.Surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) SwalpaColors.Violet else SwalpaColors.Border
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(item.iconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(item.icon, contentDescription = null, tint = item.iconTint)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Text(item.subtitle, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(SwalpaColors.Violet),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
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

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SwalpaColors.MarigoldLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = SwalpaColors.Marigold,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "English explanations, Kannada audio and pronunciation in Roman letters.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            val buttonText = when (selected) {
                "Shop" -> "Start with shop phrases"
                "Auto" -> "Start with auto phrases"
                else -> "Start with deliveries"
            }

            PrimaryPillButton(
                text = buttonText,
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = { onStart(selected) }
            )
        }
    }
}
