package com.sarvam.prototype.ui.screens.practice

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.PrimaryPillButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch

@Composable
fun PriceDrillScreen(
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onExit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val drills = BengaluruPhraseCatalog.priceDrills
    var drillIdx by remember { mutableIntStateOf(0) }
    var entered by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    val current = drills[drillIdx]

    fun playPrice() {
        scope.launch {
            status = null
            apiClient.textToSpeech(
                text = current.kannada,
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        MinimalTopBar(
            title = "Catch the price",
            onBack = onExit,
            trailingAction = {
                TextButton(onClick = onExit) {
                    Text("Exit", color = SwalpaColors.Violet, fontWeight = FontWeight.SemiBold)
                }
            }
        )

        Spacer(modifier = Modifier.height(6.dp))
        EyebrowLabel("Practice only / No payment")
        Spacer(modifier = Modifier.height(12.dp))

        PrimaryPillButton(
            text = "Play Kannada price",
            icon = Icons.Rounded.VolumeUp,
            containerColor = SwalpaColors.Jade,
            onClick = ::playPrice
        )

        status?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Rose))
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            "How much did you hear?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "₹${entered.ifEmpty { "0" }}",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = SwalpaColors.Ink,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(14.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("Clear", "0", "Del")
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    checked = false
                                    when (key) {
                                        "Clear" -> entered = ""
                                        "Del" -> entered = entered.dropLast(1)
                                        else -> if (entered.length < 4) entered += key
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = SwalpaColors.Surface,
                            border = BorderStroke(1.dp, SwalpaColors.Border)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    key,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SwalpaColors.Ink
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (!checked) {
            PrimaryPillButton(
                text = "Check amount",
                enabled = entered.isNotEmpty(),
                onClick = { checked = true }
            )
        } else {
            val isCorrect = entered.toIntOrNull() == current.amount
            SolidCard(
                containerColor = if (isCorrect) SwalpaColors.JadeLight else SwalpaColors.RoseLight,
                borderColor = if (isCorrect) SwalpaColors.Jade else SwalpaColors.Rose,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = if (isCorrect) "Spot on! ₹${current.amount}" else "You entered ₹$entered · Spoken: ₹${current.amount}",
                    fontWeight = FontWeight.Bold,
                    color = SwalpaColors.Ink
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("${current.kannada} (${current.roman})", color = SwalpaColors.Ink, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryPillButton(
                text = "Try another price",
                onClick = {
                    drillIdx = (drillIdx + 1) % drills.size
                    entered = ""
                    checked = false
                }
            )
        }
    }
}
