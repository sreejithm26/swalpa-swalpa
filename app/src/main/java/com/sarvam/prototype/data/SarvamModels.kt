package com.sarvam.prototype.data

data class LanguageOption(
    val code: String,
    val label: String,
    val nativeLabel: String
)

data class SavedPhrase(
    val id: String,
    val situation: String,
    val english: String,
    val kannada: String,
    val roman: String
)

data class ChatMessageItem(
    val role: String,
    val content: String,
    val reasoning: String? = null,
    val toolTrace: String? = null
)

data class ChatCompletionResult(
    val content: String,
    val reasoningContent: String?,
    val toolCalls: List<ToolCallItem>,
    val latencyMs: Long,
    val totalTokens: Int?
)

data class ToolCallItem(
    val id: String,
    val name: String,
    val argumentsJson: String
)

data class SttResult(
    val transcript: String,
    val languageCode: String?,
    val requestId: String?,
    val latencyMs: Long
)

data class TtsResult(
    val base64Wav: String,
    val requestId: String?,
    val latencyMs: Long
)

data class DictateResult(
    val rawTranscript: String,
    val cleanText: String,
    val languageCode: String?,
    val model: String?,
    val degradedReason: String?,
    val audioDurationSec: Double?,
    val words: Int?,
    val latencyMs: Long
)

data class TranslateResult(
    val translatedText: String,
    val sourceLanguageCode: String?,
    val latencyMs: Long
)

data class TransliterateResult(
    val transliteratedText: String,
    val sourceLanguageCode: String?,
    val latencyMs: Long
)

data class LanguageDetectResult(
    val languageCode: String,
    val scriptCode: String,
    val latencyMs: Long
)

data class SamvaadMonitorResult(
    val statusCode: Int,
    val rawJson: String,
    val latencyMs: Long
)
