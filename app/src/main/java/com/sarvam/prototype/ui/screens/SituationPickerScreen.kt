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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SwalpaPatternBackground

private data class SituationOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val bgColor: Color,
    val iconTint: Color
)

@Composable
fun SituationPickerScreen(
    initialSituation: String,
    onBack: () -> Unit,
    onStart: (String) -> Unit,
    onSkip: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    var selected by remember { mutableStateOf(initialSituation) }

    val options = listOf(
        SituationOption(
            id = "Delivery",
            title = "Delivery & pickup",
            subtitle = "Explain where you are",
            icon = Icons.Rounded.LocalShipping,
            bgColor = Color(0xFFBEAFFF),
            iconTint = charcoal
        ),
        SituationOption(
            id = "Buying",
            title = "At the counter",
            subtitle = "Understand the price",
            icon = Icons.Rounded.Storefront,
            bgColor = Color(0xFFFFC15A),
            iconTint = charcoal
        ),
        SituationOption(
            id = "Auto",
            title = "In an auto",
            subtitle = "Ask the driver to stop",
            icon = Icons.Rounded.DirectionsCar,
            bgColor = Color(0xFF9FB8FF),
            iconTint = charcoal
        )
    )

    Scaffold(containerColor = Color(0xFFFAFAFC)) { innerPadding ->
        SwalpaPatternBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding)
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                MinimalTopBar(
                    title = "Your first lesson",
                    onBack = onBack,
                    trailingAction = {
                        TextButton(onClick = onSkip) {
                            Text("Skip", color = charcoal, fontWeight = FontWeight.Bold)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))
                EyebrowLabel("Start small")
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = buildAnnotatedString {
                        append("Where do you\n")
                        withStyle(SpanStyle(color = Color(0xFFF669A8))) {
                            append("get stuck?")
                        }
                    },
                    color = charcoal,
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Pick a situation. You can change it later.",
                    color = Color(0xFF7B7A85),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(22.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    options.forEach { item ->
                        val isSelected = selected == item.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { selected = item.id },
                            shape = RoundedCornerShape(24.dp),
                            color = if (isSelected) item.bgColor else Color.White,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) charcoal else Color(0xFFE7E6EE)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) Color.White else item.bgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(item.icon, contentDescription = null, tint = item.iconTint, modifier = Modifier.size(26.dp))
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = charcoal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(item.subtitle, color = charcoal.copy(alpha = 0.72f), fontSize = 13.sp)
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(charcoal),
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
                                        tint = Color(0xFF7B7A85)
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
                            .background(Color(0xFFFFECC2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = charcoal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "English explanations, Kannada audio and pronunciation in Roman letters.",
                        color = Color(0xFF7B7A85),
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                val buttonText = when (selected) {
                    "Buying", "Shop" -> "Start with shop phrases"
                    "Auto" -> "Start with auto phrases"
                    else -> "Start with deliveries"
                }

                BoldVioletButton(
                    text = buttonText,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = { onStart(selected) }
                )
            }
        }
    }
}
