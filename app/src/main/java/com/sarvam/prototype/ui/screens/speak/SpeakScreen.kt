package com.sarvam.prototype.ui.screens.speak

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.theme.SwalpaColors

@Composable
fun SpeakScreen(
    onOpenSayIt: (String) -> Unit,
    onOpenUnderstand: () -> Unit,
    onOpenAskAgain: () -> Unit,
    onOpenPreferences: () -> Unit
) {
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
                EyebrowLabel("Bengaluru")
                Spacer(modifier = Modifier.height(4.dp))
                Text("Speak", style = MaterialTheme.typography.displaySmall)
                Text("What do you need right now?", style = MaterialTheme.typography.bodyMedium)
            }
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = SwalpaColors.Surface,
                border = BorderStroke(1.dp, SwalpaColors.Border)
            ) {
                IconButton(onClick = onOpenPreferences) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Preferences", tint = SwalpaColors.Ink)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(166.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenSayIt("Delivery") },
                shape = RoundedCornerShape(22.dp),
                color = SwalpaColors.Violet
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = SwalpaColors.Violet)
                    }
                    Column {
                        Text(
                            text = "Say it",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "English to Kannada",
                            color = Color.White.copy(alpha = 0.84f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(166.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenUnderstand),
                shape = RoundedCornerShape(22.dp),
                color = SwalpaColors.MarigoldLight,
                border = BorderStroke(1.dp, SwalpaColors.Marigold.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Hearing, contentDescription = null, tint = SwalpaColors.Marigold)
                    }
                    Column {
                        Text(
                            text = "Understand",
                            color = SwalpaColors.Ink,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Kannada to English",
                            color = SwalpaColors.SecondaryInk,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Quick phrases", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickCategoryRow(
                title = "Delivery & pickup",
                subtitle = "Gates, landmarks, arrival",
                icon = Icons.Rounded.LocalShipping,
                badgeColor = SwalpaColors.VioletLight,
                iconTint = SwalpaColors.Violet,
                onClick = { onOpenSayIt("Delivery") }
            )
            QuickCategoryRow(
                title = "At the shop",
                subtitle = "Prices, bags, quantities",
                icon = Icons.Rounded.Storefront,
                badgeColor = SwalpaColors.MarigoldLight,
                iconTint = SwalpaColors.Marigold,
                onClick = { onOpenSayIt("Shop") }
            )
            QuickCategoryRow(
                title = "Auto & cab",
                subtitle = "Directions and stops",
                icon = Icons.Rounded.DirectionsCar,
                badgeColor = SwalpaColors.JadeLight,
                iconTint = SwalpaColors.Jade,
                onClick = { onOpenSayIt("Auto") }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        SolidCard(
            onClick = onOpenAskAgain,
            containerColor = SwalpaColors.SurfaceMuted,
            borderColor = SwalpaColors.Border,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Replay, contentDescription = null, tint = SwalpaColors.Violet)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Help me ask again", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Polite phrases when someone speaks too fast",
                        style = MaterialTheme.typography.bodyMedium
                    )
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

@Composable
private fun QuickCategoryRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeColor: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    SolidCard(
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = SwalpaColors.SecondaryInk
            )
        }
    }
}
