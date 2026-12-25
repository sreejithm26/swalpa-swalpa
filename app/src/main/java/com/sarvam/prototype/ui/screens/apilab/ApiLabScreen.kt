package com.sarvam.prototype.ui.screens.apilab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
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
import com.sarvam.prototype.data.SarvamConfigStore
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground

enum class ApiLabPage {
    HUB,
    SARVAM_105B,
    SAARAS,
    BULBUL,
    DICTATE,
    TRANSLATE,
    VOICE_AGENTS
}

private data class ApiCatalogEntry(
    val page: ApiLabPage,
    val title: String,
    val subtitle: String,
    val tag: String,
    val icon: ImageVector,
    val bgColor: Color,
    val iconTint: Color
)

@Composable
fun ApiLabScreen(
    configStore: SarvamConfigStore,
    onSelectPage: (ApiLabPage) -> Unit,
    onOpenKeySettings: () -> Unit
) {
    val charcoal = Color(0xFF141417)
    val entries = listOf(
        ApiCatalogEntry(
            page = ApiLabPage.SARVAM_105B,
            title = "Sarvam 105B",
            subtitle = "Sarvam's own LLM for chat, reasoning and tool calling, built for India.",
            tag = "LLM · Reasoning · Tools",
            icon = Icons.Rounded.AutoAwesome,
            bgColor = Color(0xFFBEAFFF),
            iconTint = charcoal
        ),
        ApiCatalogEntry(
            page = ApiLabPage.SAARAS,
            title = "Saaras",
            subtitle = "Speech-to-text and speech translation in Indian languages.",
            tag = "STT · Translate",
            icon = Icons.Rounded.GraphicEq,
            bgColor = Color(0xFFFFC15A),
            iconTint = charcoal
        ),
        ApiCatalogEntry(
            page = ApiLabPage.BULBUL,
            title = "Bulbul",
            subtitle = "Natural text-to-speech in Indian languages.",
            tag = "TTS · 11 Languages",
            icon = Icons.Rounded.RecordVoiceOver,
            bgColor = Color(0xFFB5F2D6),
            iconTint = charcoal
        ),
        ApiCatalogEntry(
            page = ApiLabPage.DICTATE,
            title = "Dictate",
            subtitle = "Dictation: speech to clean text, live or from long recordings.",
            tag = "Dictate v2 · Clean Text",
            icon = Icons.Rounded.EditNote,
            bgColor = Color(0xFFF669A8),
            iconTint = Color.White
        ),
        ApiCatalogEntry(
            page = ApiLabPage.TRANSLATE,
            title = "Mayura / Sarvam Translate",
            subtitle = "Translate, transliterate and detect Indian languages.",
            tag = "Translate · Transliterate · LID",
            icon = Icons.Rounded.Translate,
            bgColor = Color(0xFF9FB8FF),
            iconTint = charcoal
        ),
        ApiCatalogEntry(
            page = ApiLabPage.VOICE_AGENTS,
            title = "Voice Agents",
            subtitle = "Build, deploy and monitor voice agents.",
            tag = "Build · Deploy · Monitor",
            icon = Icons.Rounded.SupportAgent,
            bgColor = charcoal,
            iconTint = Color.White
        )
    )

    SwalpaPatternBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            EyebrowLabel("Sarvam AI Test Suite")
            Spacer(modifier = Modifier.height(2.dp))
            Text("API Lab", color = charcoal, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "Simple test pages for every Sarvam model and voice endpoint.",
                color = Color(0xFF7B7A85),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            SolidCard(
                onClick = onOpenKeySettings,
                containerColor = Color(0xFFBEAFFF),
                borderColor = Color(0xFFBEAFFF),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(charcoal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("API Key: ${configStore.getMaskedKey()}", color = charcoal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Tap to configure or override", color = charcoal.copy(alpha = 0.72f), fontSize = 12.sp)
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = charcoal)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                entries.forEach { entry ->
                    SolidCard(
                        onClick = { onSelectPage(entry.page) },
                        contentPadding = PaddingValues(15.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(entry.bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(entry.icon, contentDescription = null, tint = entry.iconTint)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFF1F0F6)
                                ) {
                                    Text(
                                        text = entry.tag,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF5D5C66)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(entry.title, color = charcoal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(entry.subtitle, color = Color(0xFF7B7A85), fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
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
    }
}
