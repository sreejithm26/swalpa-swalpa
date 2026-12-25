package com.sarvam.prototype.ui.screens.apilab

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.BengaluruPhraseCatalog
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.ui.components.BoldVioletButton
import com.sarvam.prototype.ui.components.EyebrowLabel
import com.sarvam.prototype.ui.components.MinimalChipGroup
import com.sarvam.prototype.ui.components.MinimalTopBar
import com.sarvam.prototype.ui.components.SecondaryPillButton
import com.sarvam.prototype.ui.components.SmallSolidChipButton
import com.sarvam.prototype.ui.components.SolidCard
import com.sarvam.prototype.ui.components.SwalpaPatternBackground
import com.sarvam.prototype.ui.theme.SwalpaColors
import kotlinx.coroutines.launch

@Composable
fun TranslateTestScreen(
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var subMode by remember { mutableStateOf("Translate") }
    var model by remember { mutableStateOf("mayura:v1") }
    var styleMode by remember { mutableStateOf("modern-colloquial") }
    var sourceLang by remember { mutableStateOf("en-IN") }
    var targetLang by remember { mutableStateOf("kn-IN") }
    var inputText by remember { mutableStateOf("Please drop me near the Indiranagar metro gate.") }
    var outputText by remember { mutableStateOf<String?>(null) }
    var metaText by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun runAction() {
        val trimmed = inputText.trim()
        if (trimmed.isEmpty()) return
        scope.launch {
            busy = true
            metaText = null
            when (subMode) {
                "Translate" -> {
                    apiClient.translate(
                        input = trimmed,
                        sourceLanguageCode = sourceLang,
                        targetLanguageCode = targetLang,
                        model = model,
                        mode = styleMode
                    ).onSuccess { res ->
                        outputText = res.translatedText
                        metaText = "Detected/Source: ${res.sourceLanguageCode ?: sourceLang} · ${res.latencyMs} ms"
                    }.onFailure { err ->
                        metaText = err.message
                    }
                }
                "Transliterate" -> {
                    val src = if (sourceLang == "auto") "kn-IN" else sourceLang
                    apiClient.transliterate(
                        input = trimmed,
                        sourceLanguageCode = src,
                        targetLanguageCode = targetLang
                    ).onSuccess { res ->
                        outputText = res.transliteratedText
                        metaText = "Transliterated in ${res.latencyMs} ms"
                    }.onFailure { err ->
                        metaText = err.message
                    }
                }
                else -> {
                    apiClient.identifyLanguage(trimmed).onSuccess { res ->
                        outputText = "Language: ${res.languageCode}\nScript: ${res.scriptCode}"
                        metaText = "Detected in ${res.latencyMs} ms"
                    }.onFailure { err ->
                        metaText = err.message
                    }
                }
            }
            busy = false
        }
    }

    SwalpaPatternBackground {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        MinimalTopBar(title = "Mayura & Translate", onBack = onBack)
        Spacer(modifier = Modifier.height(6.dp))
        EyebrowLabel("Translate · Transliterate · Detect")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Translate, transliterate and detect Indian languages.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(14.dp))
        MinimalChipGroup(
            options = listOf("Translate", "Transliterate", "Detect"),
            selected = subMode,
            onSelect = {
                subMode = it
                outputText = null
                metaText = null
                if (it == "Transliterate" && inputText.all { c -> c.code < 128 }) {
                    sourceLang = "kn-IN"
                    targetLang = "en-IN"
                    inputText = "ನಾನು ಗೇಟ್ ಎರಡರ ಹತ್ರ ಇದ್ದೀನಿ"
                } else if (it == "Detect") {
                    inputText = "ಎಲ್ಲಿದ್ದೀರಾ? ಸ್ವಲ್ಪ ಬೇಗ ಬನ್ನಿ."
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (subMode != "Detect") {
            SolidCard(contentPadding = PaddingValues(14.dp)) {
                if (subMode == "Translate") {
                    Text("Model", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
                    Spacer(modifier = Modifier.height(6.dp))
                    MinimalChipGroup(
                        options = listOf("mayura:v1", "sarvam-translate:v1"),
                        selected = model,
                        onSelect = { model = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Tone mode", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
                    Spacer(modifier = Modifier.height(6.dp))
                    MinimalChipGroup(
                        options = listOf("modern-colloquial", "formal", "code-mixed"),
                        selected = styleMode,
                        onSelect = { styleMode = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Source: $sourceLang", fontWeight = FontWeight.SemiBold, color = SwalpaColors.Ink)
                    IconButton(
                        onClick = {
                            if (sourceLang != "auto") {
                                val tmp = sourceLang
                                sourceLang = targetLang
                                targetLang = tmp
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap languages", tint = SwalpaColors.Violet)
                    }
                    Text("Target: $targetLang", fontWeight = FontWeight.SemiBold, color = SwalpaColors.Violet)
                }

                Text("Source", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
                Spacer(modifier = Modifier.height(6.dp))
                MinimalChipGroup(
                    options = listOf("auto") + BengaluruPhraseCatalog.supportedLanguages.map { it.code },
                    selected = sourceLang,
                    onSelect = { sourceLang = it }
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("Target", style = MaterialTheme.typography.labelMedium.copy(color = SwalpaColors.SecondaryInk))
                Spacer(modifier = Modifier.height(6.dp))
                MinimalChipGroup(
                    options = BengaluruPhraseCatalog.supportedLanguages.map { it.code },
                    selected = targetLang,
                    onSelect = { targetLang = it }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallSolidChipButton(
                label = "EN -> KN",
                onClick = {
                    subMode = "Translate"
                    sourceLang = "en-IN"
                    targetLang = "kn-IN"
                    inputText = "How much is the auto fare to Koramangala?"
                }
            )
            SmallSolidChipButton(
                label = "HI -> EN",
                onClick = {
                    subMode = "Translate"
                    sourceLang = "hi-IN"
                    targetLang = "en-IN"
                    inputText = "कृपया अगले मोड़ पर रोक दीजिए।"
                }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            label = { Text("Input text") },
            minLines = 3,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SwalpaColors.Surface,
                unfocusedContainerColor = SwalpaColors.Surface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        BoldVioletButton(
            text = if (busy) "Running..." else "Run $subMode",
            icon = Icons.Rounded.AutoAwesome,
            enabled = !busy && inputText.isNotBlank(),
            onClick = ::runAction
        )

        metaText?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium.copy(color = SwalpaColors.Violet))
        }

        outputText?.let { out ->
            Spacer(modifier = Modifier.height(14.dp))
            SolidCard(
                containerColor = SwalpaColors.JadeLight,
                borderColor = SwalpaColors.Jade,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    "RESULT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwalpaColors.Jade
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    out,
                    fontSize = 18.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = SwalpaColors.Ink
                )
                if (subMode == "Translate") {
                    Spacer(modifier = Modifier.height(12.dp))
                    SecondaryPillButton(
                        text = "Speak output (Bulbul)",
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        onClick = {
                            scope.launch {
                                apiClient.textToSpeech(
                                    text = out,
                                    languageCode = targetLang,
                                    model = "bulbul:v3",
                                    speaker = "shubh"
                                ).onSuccess { res ->
                                    audioPlayer.playBase64Wav(res.base64Wav)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
    }
}
