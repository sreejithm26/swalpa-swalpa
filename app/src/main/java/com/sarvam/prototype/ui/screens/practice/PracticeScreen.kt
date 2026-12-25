package com.sarvam.prototype.ui.screens.practice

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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CurrencyRupee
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
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.theme.SwalpaColors

@Composable
fun PracticeScreen(
    onStartDeliveryRoleplay: () -> Unit,
    onStartPriceDrill: () -> Unit,
    onOpenSavedTab: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        EyebrowLabel("Bengaluru")
        Spacer(modifier = Modifier.height(4.dp))
        Text("Practice", style = MaterialTheme.typography.displaySmall)
        Text("Try a realistic turn with Sarvam voice & chat.", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = SwalpaColors.Night,
            onClick = onStartDeliveryRoleplay
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SwalpaColors.NightSurface
                ) {
                    Text(
                        text = "SIMULATION",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = SwalpaColors.MarigoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Delivery call",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Two turns · Arrange a pickup at your gate",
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
                            text = "Try the call",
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
        Text("Short drills", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SolidCard(onClick = onStartPriceDrill, contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SwalpaColors.MarigoldLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CurrencyRupee, contentDescription = null, tint = SwalpaColors.Marigold)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Catch the price", style = MaterialTheme.typography.titleMedium)
                        Text("Listen in Kannada and enter the amount", style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SwalpaColors.SecondaryInk)
                }
            }

            SolidCard(onClick = onOpenSavedTab, contentPadding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SwalpaColors.VioletLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, tint = SwalpaColors.Violet)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("My saved phrases", style = MaterialTheme.typography.titleMedium)
                        Text("Practise today's exchanges", style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SwalpaColors.SecondaryInk)
                }
            }
        }
    }
}
