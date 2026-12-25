package com.sarvam.prototype.ui.screens.practice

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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.ElectricRickshaw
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
import com.sarvam.prototype.data.PlayerProgress
import com.sarvam.prototype.data.RoleplayScenario
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.GamifiedXpHud
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge

@Composable
fun PracticeScreen(
    progress: PlayerProgress,
    onStartRoleplay: (RoleplayScenario) -> Unit,
    onStartPriceDrill: () -> Unit,
    onOpenSavedTab: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val scenarios = BengaluruPhraseCatalog.roleplayScenarios
    val hero = scenarios.first()
    val otherScenarios = scenarios.drop(1)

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
                    EyebrowLabel("Live Voice Arena")
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Practice", color = charcoal, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                }
                XpRewardBadge("+25 XP / call")
            }

            Spacer(modifier = Modifier.height(12.dp))
            GamifiedXpHud(progress = progress)
            Spacer(modifier = Modifier.height(16.dp))

            // Charcoal Hero Simulation Card with Mint CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(charcoal)
                    .clickable { onStartRoleplay(hero) }
                    .padding(20.dp)
            ) {
                Column {
                    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFF669A8)) {
                        Text(
                            text = "FEATURED CALL · +25 XP",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = hero.title,
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = hero.subtitle,
                        color = Color.White.copy(alpha = 0.74f),
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFB5F2D6)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Try the call",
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
            Text("More Roleplays & Drills", color = charcoal, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                otherScenarios.forEach { sim ->
                    val icon = when (sim.situation) {
                        "Auto" -> Icons.Rounded.ElectricRickshaw
                        "Bus" -> Icons.Rounded.DirectionsBus
                        "Buying" -> Icons.Rounded.ShoppingBag
                        else -> Icons.Rounded.LocalShipping
                    }
                    val accent = when (sim.situation) {
                        "Auto" -> Color(0xFF0E7C73)
                        "Bus" -> Color(0xFFF669A8)
                        "Buying" -> Color(0xFFFFC15A)
                        else -> Color(0xFF8C52F5)
                    }
                    SolidCard(onClick = { onStartRoleplay(sim) }, contentPadding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = if (sim.situation == "Buying") charcoal else Color.White)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sim.title, color = charcoal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(sim.subtitle, color = Color(0xFF7B7A85), fontSize = 13.sp)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF7B7A85))
                        }
                    }
                }

                SolidCard(onClick = onStartPriceDrill, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFFC15A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CurrencyRupee, contentDescription = null, tint = charcoal)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Catch the price", color = charcoal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Listen and earn combo XP", color = Color(0xFF7B7A85), fontSize = 13.sp)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF7B7A85))
                    }
                }

                SolidCard(onClick = onOpenSavedTab, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF9FB8FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, tint = charcoal)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("My saved phrases", color = charcoal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Practise today's variations", color = Color(0xFF7B7A85), fontSize = 13.sp)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF7B7A85))
                    }
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
