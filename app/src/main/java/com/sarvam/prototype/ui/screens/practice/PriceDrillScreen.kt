package com.sarvam.prototype.ui.screens.practice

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.components.XpRewardBadge
import kotlinx.coroutines.launch

@Composable
fun PriceDrillScreen(
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onSavePair: (SavedPhrase) -> Unit,
    onAwardXp: (Int) -> Unit,
    onExit: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val scope = rememberCoroutineScope()
    val drills = BengaluruPhraseCatalog.priceDrills
    var drillIdx by remember { mutableIntStateOf(0) }
    var entered by remember { mutableStateOf("") }
    var inReview by remember { mutableStateOf(false) }
    var comboStreak by remember { mutableIntStateOf(0) }
    var pairSaved by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    val current = drills[drillIdx]
    androidx.activity.compose.BackHandler(enabled = inReview) { inReview = false }

    fun speakKannada(text: String) {
        scope.launch {
            status = null
            apiClient.textToSpeech(
                text = text,
                languageCode = "kn-IN",
                model = "bulbul:v3",
                speaker = "shubh"
            ).onSuccess { res ->
                audioPlayer.playBase64Wav(res.base64Wav)
            }.onFailure { err ->
                status = err.message
            }
        }
    }

    SwalpaPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (!inReview) {
                MinimalTopBar(
                    title = "Catch the price",
                    onBack = onExit,
                    trailingAction = {
                        TextButton(onClick = onExit) {
                            Text("Exit", color = charcoal, fontWeight = FontWeight.Bold)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "PRACTICE ONLY / NO PAYMENT",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF7B7A85))
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (comboStreak > 0) {
                            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFFE2EE)) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFD6286B), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("${comboStreak}x", color = Color(0xFFD6286B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        XpRewardBadge("+20 XP")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Periwinkle audio card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF9FB8FF))
                        .clickable { speakKannada(current.kannada) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(charcoal),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        WaveformBars(modifier = Modifier.weight(1f))
                    }
                }

                status?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = Color(0xFFD6286B), fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    "How much did you hear?",
                    color = charcoal,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₹${entered.ifEmpty { "0" }}",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = charcoal,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("Clear", "0", "Delete")
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { key ->
                                val isAction = key == "Clear" || key == "Delete"
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            when (key) {
                                                "Clear" -> entered = ""
                                                "Delete" -> entered = entered.dropLast(1)
                                                else -> if (entered.length < 4) entered += key
                                            }
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isAction) Color(0xFFBEAFFF) else Color.White,
                                    border = if (isAction) null else BorderStroke(1.dp, Color(0xFFE7E6EE))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            fontSize = if (isAction) 14.sp else 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = charcoal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                BoldVioletButton(
                    text = "Check amount",
                    icon = Icons.Rounded.Check,
                    enabled = entered.isNotEmpty(),
                    onClick = {
                        val correct = entered.toIntOrNull() == current.amount
                        if (correct) {
                            comboStreak += 1
                            onAwardXp(20)
                        } else {
                            comboStreak = 0
                            onAwardXp(5)
                        }
                        pairSaved = false
                        inReview = true
                    }
                )
            } else {
                val isCorrect = entered.toIntOrNull() == current.amount
                MinimalTopBar(
                    title = "Price review",
                    onBack = { inReview = false },
                    trailingAction = {
                        TextButton(onClick = onExit) {
                            Text("Done", color = charcoal, fontWeight = FontWeight.Bold)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = buildAnnotatedString {
                        append(if (isCorrect) "Spot on!\n" else "Listen for the\n")
                        withStyle(SpanStyle(color = Color(0xFF6E35D8))) {
                            append(if (isCorrect) "₹${current.amount} (+20 XP)" else "first sound.")
                        }
                    },
                    color = charcoal,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "You entered ₹${entered.ifEmpty { "0" }}. The shopkeeper said ₹${current.amount}. Compare the two amounts.",
                    color = Color(0xFF7B7A85),
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                PriceCompareCard(
                    amountText = "₹${current.amount}",
                    kannada = current.kannada.substringBefore("ರೂಪಾಯಿ").trim(),
                    roman = current.roman.substringBefore("roopayi").trim(),
                    cardColor = Color(0xFFFFC15A),
                    contentColor = charcoal,
                    onClick = { speakKannada(current.kannada) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                val compareItem = drills.firstOrNull { it.amount == entered.toIntOrNull() && it.amount != current.amount }
                    ?: drills.first { it.amount != current.amount }
                PriceCompareCard(
                    amountText = "₹${compareItem.amount}",
                    kannada = compareItem.kannada.substringBefore("ರೂಪಾಯಿ").trim(),
                    roman = compareItem.roman.substringBefore("roopayi").trim(),
                    cardColor = Color(0xFFF669A8),
                    contentColor = Color.White,
                    onClick = { speakKannada(compareItem.kannada) }
                )

                Spacer(modifier = Modifier.height(22.dp))
                BoldVioletButton(
                    text = "Try another price",
                    icon = Icons.Rounded.Replay,
                    onClick = {
                        drillIdx = (drillIdx + 1) % drills.size
                        entered = ""
                        inReview = false
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = {
                        onSavePair(
                            SavedPhrase(
                                id = "price_${current.amount}_${compareItem.amount}",
                                situation = "Buying",
                                english = "₹${current.amount} vs ₹${compareItem.amount}",
                                kannada = "${current.kannada} / ${compareItem.kannada}",
                                roman = "${current.roman} / ${compareItem.roman}"
                            )
                        )
                        pairSaved = true
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = if (pairSaved) "Saved pair to My Kannada!" else "Save this pair",
                        color = if (pairSaved) Color(0xFF0E7C73) else charcoal,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceCompareCard(
    amountText: String,
    kannada: String,
    roman: String,
    cardColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cardColor)
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(amountText, color = contentColor, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(kannada, color = contentColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(roman, color = contentColor.copy(alpha = 0.85f), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play", tint = Color(0xFF141417))
            }
        }
    }
}

@Composable
private fun WaveformBars(modifier: Modifier = Modifier) {
    val heights = listOf(12, 22, 16, 30, 18, 36, 24, 42, 26, 34, 18, 28, 16, 24, 14)
    val charcoal = Color(0xFF141417)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        heights.forEachIndexed { idx, h ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (idx % 2 == 0) charcoal else Color.White)
            )
        }
    }
}
