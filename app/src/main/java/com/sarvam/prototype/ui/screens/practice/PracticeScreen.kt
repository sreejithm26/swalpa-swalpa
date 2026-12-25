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
import com.sarvam.prototype.data.RoleplayScenario
import com.sarvam.prototype.data.practiceScenarios
import com.sarvam.prototype.ui.components.PrimaryPillButton
import com.sarvam.prototype.ui.screens.speak.PixelIcon

@Composable
fun PracticeScreen(
    onStartRoleplay: (RoleplayScenario) -> Unit,
    onStartPriceDrill: () -> Unit,
    onStartVariations: () -> Unit,
    onOpenSavedTab: () -> Unit
) {
    var create by rememberSaveable { mutableStateOf(false) }
    var custom by rememberSaveable { mutableStateOf("") }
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
                Modifier.fillMaxWidth().background(Color(0xFF9FB8FF), RoundedCornerShape(22.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth().clickable { create = !create }, verticalAlignment = Alignment.CenterVertically) {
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
            Spacer(Modifier.height(22.dp))
            Text("Bengaluru scenarios", fontSize = 21.sp, fontWeight = FontWeight.Black)
        }
        items(practiceScenarios, key = { it.title }) { scenario ->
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
            PrimaryPillButton("Catch the price", onClick = onStartPriceDrill)
            TextButton(onClick = onStartVariations, modifier = Modifier.fillMaxWidth()) { Text("Listen and reply") }
            TextButton(onClick = onOpenSavedTab, modifier = Modifier.fillMaxWidth()) { Text("Review saved phrases") }
        }
    }
}
