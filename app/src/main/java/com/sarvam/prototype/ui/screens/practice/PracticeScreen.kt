package com.sarvam.prototype.ui.screens.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.R
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.*
import com.sarvam.prototype.ui.screens.speak.PixelIcon

@Composable
fun PracticeScreen(
    progress: PlayerProgress,
    onListen: () -> Unit,
    onStartRoleplay: (RoleplayScenario) -> Unit,
    onStartPriceDrill: () -> Unit,
    onStartVariations: () -> Unit,
    onOpenSavedTab: () -> Unit
) {
    var create by rememberSaveable { mutableStateOf(false) }
    var custom by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    val related = remember(progress.completedLessonIds) {
        trailStops.flatten().filter { it.id in progress.completedLessonIds }.groupBy { it.practiceFor(it.phrases().first()).title }
    }
    LazyColumn(
        Modifier.fillMaxSize().background(Color.White).navigationBarsPadding().imePadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 112.dp)
    ) {
        item {
            Text("Practice", fontSize = 30.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(6.dp))
            Text("Talk with an AI partner in Kannada. Choose a scene or make your own.", color = Color.DarkGray)
            Spacer(Modifier.height(20.dp))
            Column(
                Modifier.fillMaxWidth().trailCard(Sky).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth().clickable { create = !create }, verticalAlignment = Alignment.CenterVertically) {
                    Sprite(TrailSprite.BIRD, 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Create a scenario", Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Icon(if (create) Icons.Rounded.Close else Icons.Rounded.Add, if (create) "Close" else "Create")
                }
                if (create) {
                    OutlinedTextField(
                        value = custom, onValueChange = { custom = it.take(360) },
                        placeholder = { Text("I’m asking my landlord about the rent", color = Color.DarkGray) },
                        maxLines = 4, modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                            unfocusedBorderColor = Color.Transparent),
                        shape = RoundedCornerShape(14.dp)
                    )
                    PrimaryPillButton("Start talking", enabled = custom.isNotBlank(), onClick = {
                        onStartRoleplay(RoleplayScenario("Custom", "Your scenario", custom.trim()))
                    })
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DrillTile("Hear a reply", Lilac, onListen) { PixelIcon(R.drawable.home_headphones, 36.dp) }
                DrillTile("Catch the price", Mango, onStartPriceDrill) { Sprite(TrailSprite.RUPEE, 36.dp) }
            }
            Spacer(Modifier.height(22.dp))
            Text("Bengaluru scenarios", fontSize = 21.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(10.dp))
            MinimalChipGroup(listOf("All") + practiceScenarios.map { it.guide.group }.distinct(), category, { category = it })
        }
        items(practiceScenarios.filter { category == "All" || it.guide.group == category }, key = { it.title }) { scenario ->
            val icon = when (scenario.situation) {
                "Delivery" -> R.drawable.home_parcel
                "Auto" -> R.drawable.home_auto
                "Cab" -> R.drawable.home_cab
                "Bus" -> R.drawable.home_bus
                "Travelling" -> R.drawable.home_metro
                "Buying" -> R.drawable.home_market
                else -> R.drawable.home_headphones
            }
            Row(
                Modifier.fillMaxWidth().clickable { onStartRoleplay(scenario) }.padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                PixelIcon(icon, 40.dp)
                Column(Modifier.weight(1f)) {
                    Text(scenario.title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    val lessons = related[scenario.title].orEmpty()
                    val sessions = com.sarvam.prototype.ui.components.LocalStudy.current.count("scenario:" + scenario.title)
                    val detail = when {
                        sessions == 1 -> " · 1 session completed"
                        sessions > 1 -> " · $sessions sessions completed"
                        lessons.size == 1 -> " · 1 lesson completed"
                        lessons.isNotEmpty() -> " · ${lessons.size} lessons completed"
                        else -> ""
                    }
                    Text(scenario.guide.level + detail,
                        color = Color(0xFF06534D), fontSize = 12.sp)
                    Text(scenario.context, fontSize = 13.sp, lineHeight = 18.sp, color = Color.DarkGray)
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
            }
            HorizontalDivider(color = Color(0xFFE2E2E8))
        }
        item {
            Spacer(Modifier.height(22.dp))
            Text("Quick drills", fontSize = 21.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(12.dp))
            TrailButton("Listen and reply", onStartVariations, Modifier.fillMaxWidth(), fill = Mint)
            Spacer(Modifier.height(10.dp))
            SecondaryPillButton("Review saved phrases", onOpenSavedTab)
        }
    }
}

@Composable
private fun RowScope.DrillTile(title: String, tint: Color, start: () -> Unit, icon: @Composable () -> Unit) {
    Column(Modifier.weight(1f).fillMaxHeight().trailCard(tint).clickable(onClick = start).padding(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            icon()
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = TrailInk)
        }
        Spacer(Modifier.height(10.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Black, color = TrailInk)
    }
}
