package com.sarvam.prototype.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Lightweight OkHttp REST client for Sarvam AI endpoints.
 */
class SarvamApiClient(
    val cache: PhraseCache? = null,
    private val apiKeyProvider: () -> String
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val audioMediaType = "audio/wav".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val service by lazy { HostedSwalpa(client) }
    internal val hosted: HostedSwalpa?
        get() = if (com.sarvam.prototype.BuildConfig.SWALPA_ENDPOINT.isNotEmpty() && apiKeyProvider().isBlank()) service else null

    internal fun hasKey() = hosted != null || apiKeyProvider().isNotBlank()

    private fun requireKey(): String {
        val key = apiKeyProvider().trim()
        require(key.isNotEmpty()) {
            "Sarvam API key is missing. Add SARVAM_API_KEY in .env or set it in Saved -> Preferences."
        }
        return key
    }

    private fun snapParts(prompt: String, jpeg: ByteArray?): JSONArray {
        val parts = JSONArray().put(JSONObject().put("type", "text").put("text", prompt))
        if (jpeg != null) {
            val image = android.util.Base64.encodeToString(jpeg, android.util.Base64.NO_WRAP)
            parts.put(JSONObject().put("type", "image_url").put("image_url",
                JSONObject().put("url", "data:image/jpeg;base64,$image")))
        }
        return parts
    }

    internal suspend fun identifyScene(jpeg: ByteArray): String = withContext(Dispatchers.IO) {
        hosted?.let { return@withContext it.identify(jpeg) }
        sceneLabel(snapCompletion(snapParts(identifyInstructions, jpeg), 80))
    }

    internal suspend fun askAboutScene(
        jpeg: ByteArray?, scene: String?, selected: SnapExchange?, history: List<SnapTurn>, question: String
    ): SnapTurn = withContext(Dispatchers.IO) {
        hosted?.let { return@withContext it.ask(jpeg, scene, selected, history, question) }
        val prompt = snapQuestionPrompt(scene, selected, history, question, jpeg != null)
        val raw = snapCompletion(snapParts(prompt, jpeg), 700)
        parseSnapTurn(raw, question, scene ?: "Snap & Speak")
    }

    internal suspend fun snapConversation(description: String): SnapScene = withContext(Dispatchers.IO) {
        hosted?.let { return@withContext it.dialogue(description) }
        val parts = JSONArray().put(JSONObject().put("type", "text").put("text",
            "$snapInstructions\nScene description: $description"))
        // Retry only a malformed phrase set, never the image upload or an HTTP error.
        try {
            parseSnapScene(snapCompletion(parts, 1600), description)
        } catch (_: InvalidPhrases) {
            parts.put(JSONObject().put("type", "text").put("text",
                "Give one simple option only. Use kn for Kannada, roman for Latin pronunciation and en for English."))
            parseSnapScene(snapCompletion(parts, 800), description)
        }
    }

    private fun snapCompletion(parts: JSONArray, maxTokens: Int): String {
        val key = requireKey()
        val payload = JSONObject().put("model", "gemma4").put("max_tokens", maxTokens)
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", parts)))
        val request = Request.Builder().url("$BASE_URL/v2/chat/completions")
            .header("api-subscription-key", key)
            .post(payload.toString().toRequestBody(jsonMediaType)).build()
        val result = JSONObject(executeOrThrow(request)).getJSONArray("choices").getJSONObject(0)
        return result.getJSONObject("message").getString("content")
    }

    suspend fun chatCompletions(
        messages: List<JSONObject>,
        model: String = "sarvam-105b",
        reasoningEffort: String = "medium",
        tools: JSONArray? = null,
        temperature: Double? = null,
        responseFormat: JSONObject? = null
    ): Result<ChatCompletionResult> = withContext(Dispatchers.IO) {
        runCatching {
            val key = requireKey()
            val payload = JSONObject().apply {
                put("model", model)
                put("messages", JSONArray(messages))
                if (responseFormat != null) put("response_format", responseFormat)
                if (reasoningEffort.isNotBlank()) {
                    put("reasoning_effort", reasoningEffort)
                }
                if (temperature != null) {
                    put("temperature", temperature)
                }
                if (tools != null && tools.length() > 0) {
                    put("tools", tools)
                    put("tool_choice", "auto")
                }
            }

            val request = Request.Builder()
                .url("$BASE_URL/v1/chat/completions")
                .addHeader("api-subscription-key", key)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val start = System.currentTimeMillis()
            val bodyStr = executeOrThrow(request)
            val latency = System.currentTimeMillis() - start

            val json = JSONObject(bodyStr)
            val choice = json.getJSONArray("choices").getJSONObject(0)
            val message = choice.getJSONObject("message")
            val content = message.optString("content", "").takeUnless { it == "null" }.orEmpty()
            val reasoning = message.optString("reasoning_content", "")
                .takeIf { it.isNotBlank() && it != "null" }

            val parsedTools = buildList {
                val calls = message.optJSONArray("tool_calls")
                if (calls != null) {
                    for (i in 0 until calls.length()) {
                        val call = calls.getJSONObject(i)
                        val fn = call.getJSONObject("function")
                        add(
                            ToolCallItem(
                                id = call.optString("id", "call_$i"),
                                name = fn.optString("name", ""),
                                argumentsJson = fn.optString("arguments", "{}")
                            )
                        )
                    }
                }
            }

            val usage = json.optJSONObject("usage")
            val totalTokens = if (usage != null && usage.has("total_tokens")) {
                usage.optInt("total_tokens")
            } else null

            ChatCompletionResult(
                content = content,
                reasoningContent = reasoning,
                toolCalls = parsedTools,
                latencyMs = latency,
                totalTokens = totalTokens
            )
        }
    }

    suspend fun speechToText(
        audioFile: File,
        model: String = "saaras:v4",
        mode: String = "transcribe",
        languageCode: String? = null
    ): Result<SttResult> = withContext(Dispatchers.IO) {
        runCatching {
            hosted?.let {
                val speechMode = when {
                    mode == "translate" -> "translate"
                    mode == "codemix" -> "codemix"
                    languageCode == "kn-IN" -> "kn"
                    languageCode == "en-IN" -> "en"
                    else -> "mixed"
                }
                return@runCatching SttResult(it.speech(audioFile, speechMode), languageCode, null, 0)
            }
            val key = requireKey()
            val form = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", audioFile.name, audioFile.asRequestBody(audioMediaType))
                .addFormDataPart("model", model)
                .addFormDataPart("mode", mode)
                .apply {
                    if (!languageCode.isNullOrBlank() && languageCode != "auto") {
                        addFormDataPart("language_code", languageCode)
                    }
                }
                .build()

            val request = Request.Builder()
                .url("$BASE_URL/speech-to-text")
                .addHeader("api-subscription-key", key)
                .post(form)
                .build()

            val start = System.currentTimeMillis()
            val bodyStr = executeOrThrow(request)
            val latency = System.currentTimeMillis() - start

            val json = JSONObject(bodyStr)
            SttResult(
                transcript = json.optString("transcript", ""),
                languageCode = json.optString("language_code", "").ifBlank { null },
                requestId = json.optString("request_id", "").ifBlank { null },
                latencyMs = latency
            )
        }
    }

    suspend fun textToSpeech(
        text: String,
        languageCode: String = "kn-IN",
        model: String = "bulbul:v3",
        speaker: String = "shubh",
        pace: Float = 1.0f,
        sampleRate: Int = 22050
    ): Result<TtsResult> = withContext(Dispatchers.IO) {
        val cacheKey = "$languageCode|$model|$speaker|$pace|$sampleRate|$text"
        val reusable = languageCode == "kn-IN" && phraseBook.any { it.kannada == text }
        if (reusable) cache?.read("audio", cacheKey)?.let {
            return@withContext Result.success(TtsResult(it, null, 0))
        }
        runCatching {
            hosted?.let {
                val clip = it.audio(text, languageCode, pace, speaker)
                if (reusable) cache?.write("audio", cacheKey, clip)
                return@runCatching TtsResult(clip, null, 0)
            }
            val key = requireKey()
            val payload = JSONObject().apply {
                put("text", text)
                put("language_code", languageCode)
                put("model", model)
                put("speaker", speaker)
                put("pace", pace.toDouble())
                put("speech_sample_rate", sampleRate)
                put("enable_preprocessing", true)
            }

            val request = Request.Builder()
                .url("$BASE_URL/text-to-speech")
                .addHeader("api-subscription-key", key)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val start = System.currentTimeMillis()
            val bodyStr = executeOrThrow(request)
            val latency = System.currentTimeMillis() - start

            val json = JSONObject(bodyStr)
            val audios = json.getJSONArray("audios")
            val clip = audios.optString(0, "")
            require(clip.isNotBlank()) { "TTS response returned empty audio array." }

            if (reusable) cache?.write("audio", cacheKey, clip)
            TtsResult(
                base64Wav = clip,
                requestId = json.optString("request_id", "").ifBlank { null },
                latencyMs = latency
            )
        }
    }

    suspend fun dictate(
        audioFile: File,
        model: String = "dictate-v1",
        languageCode: String? = null,
        mode: String = "transcribe",
        context: String? = null,
        vocabularyTerms: List<String> = emptyList(),
        style: String? = null
    ): Result<DictateResult> = withContext(Dispatchers.IO) {
        runCatching {
            hosted?.let {
                val text = it.speech(audioFile, "dictate")
                return@runCatching DictateResult(text, text, languageCode, model, null, null, null, 0)
            }
            val key = requireKey()
            val form = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", audioFile.name, audioFile.asRequestBody(audioMediaType))
                .addFormDataPart("model", model)
                .addFormDataPart("mode", mode)
                .apply {
                    if (!languageCode.isNullOrBlank() && languageCode != "auto") {
                        addFormDataPart("language_code", languageCode)
                    }
                    if (!context.isNullOrBlank()) {
                        addFormDataPart("context", context)
                    }
                    if (vocabularyTerms.isNotEmpty()) {
                        addFormDataPart("vocabulary", JSONArray(vocabularyTerms).toString())
                    }
                    if (!style.isNullOrBlank()) {
                        addFormDataPart("style", style)
                    }
                }
                .build()

            val request = Request.Builder()
                .url("$BASE_URL/v2/dictate")
                .addHeader("api-subscription-key", key)
                .post(form)
                .build()

            val start = System.currentTimeMillis()
            val bodyStr = executeOrThrow(request)
            val latency = System.currentTimeMillis() - start

            val json = JSONObject(bodyStr)
            val usage = json.optJSONObject("usage")
            val degraded = json.opt("degraded")?.takeIf { it != JSONObject.NULL }?.toString()

            DictateResult(
                rawTranscript = json.optString("transcript", ""),
                cleanText = json.optString("text", ""),
                languageCode = json.optString("language_code", "").ifBlank { null },
                model = json.optString("model", "").ifBlank { null },
                degradedReason = degraded,
                audioDurationSec = usage?.optDouble("audio_duration_s")?.takeIf { !it.isNaN() },
                words = usage?.optInt("words")?.takeIf { it > 0 },
                latencyMs = latency
            )
        }
    }

    suspend fun translate(
        input: String,
        sourceLanguageCode: String = "auto",
        targetLanguageCode: String = "kn-IN",
        model: String = "mayura:v1",
        mode: String = "modern-colloquial",
        outputScript: String? = null
    ): Result<TranslateResult> = withContext(Dispatchers.IO) {
        runCatching {
            val key = requireKey()
            val payload = JSONObject().apply {
                put("input", input)
                put("source_language_code", sourceLanguageCode)
                put("target_language_code", targetLanguageCode)
                put("model", model)
                put("mode", mode)
                outputScript?.let { put("output_script", it) }
            }

            val request = Request.Builder()
                .url("$BASE_URL/translate")
                .addHeader("api-subscription-key", key)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val start = System.currentTimeMillis()
            val bodyStr = executeOrThrow(request)
            val latency = System.currentTimeMillis() - start

            val json = JSONObject(bodyStr)
            TranslateResult(
                translatedText = json.optString("translated_text", ""),
                sourceLanguageCode = json.optString("source_language_code", "").ifBlank { null },
                latencyMs = latency
            )
        }
    }

    suspend fun transliterate(
        input: String,
        sourceLanguageCode: String = "kn-IN",
        targetLanguageCode: String = "en-IN",
        numeralsFormat: String = "international"
    ): Result<TransliterateResult> = withContext(Dispatchers.IO) {
        runCatching {
            val key = requireKey()
            val payload = JSONObject().apply {
                put("input", input)
                put("source_language_code", sourceLanguageCode)
                put("target_language_code", targetLanguageCode)
                put("numerals_format", numeralsFormat)
            }

            val request = Request.Builder()
                .url("$BASE_URL/transliterate")
                .addHeader("api-subscription-key", key)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val start = System.currentTimeMillis()
            val bodyStr = executeOrThrow(request)
            val latency = System.currentTimeMillis() - start

            val json = JSONObject(bodyStr)
            TransliterateResult(
                transliteratedText = json.optString("transliterated_text", ""),
                sourceLanguageCode = json.optString("source_language_code", "").ifBlank { null },
                latencyMs = latency
            )
        }
    }

    suspend fun identifyLanguage(input: String): Result<LanguageDetectResult> = withContext(Dispatchers.IO) {
        runCatching {
            val key = requireKey()
            val payload = JSONObject().apply {
                put("input", input)
            }

            val request = Request.Builder()
                .url("$BASE_URL/text-lid")
                .addHeader("api-subscription-key", key)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val start = System.currentTimeMillis()
            val bodyStr = executeOrThrow(request)
            val latency = System.currentTimeMillis() - start

            val json = JSONObject(bodyStr)
            LanguageDetectResult(
                languageCode = json.optString("language_code", "unknown"),
                scriptCode = json.optString("script_code", "unknown"),
                latencyMs = latency
            )
        }
    }

    suspend fun fetchSamvaadEndpoint(path: String): Result<SamvaadMonitorResult> = withContext(Dispatchers.IO) {
        runCatching {
            val key = requireKey()
            val normalizedPath = if (path.startsWith("/")) path else "/$path"
            val request = Request.Builder()
                .url("$BASE_URL$normalizedPath")
                .addHeader("api-subscription-key", key)
                .addHeader("X-API-Key", key)
                .get()
                .build()

            val start = System.currentTimeMillis()
            client.newCall(request).execute().use { response ->
                val latency = System.currentTimeMillis() - start
                val raw = response.body?.string().orEmpty()
                SamvaadMonitorResult(
                    statusCode = response.code,
                    rawJson = raw.ifBlank { "{}" },
                    latencyMs = latency
                )
            }
        }
    }

    private fun executeOrThrow(request: Request): String {
        client.newCall(request).execute().use { response ->
            val rawBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val message = runCatching {
                    val err = JSONObject(rawBody)
                    err.optJSONObject("error")?.optString("message")
                        ?: err.optString("detail")
                        ?: err.optString("message")
                }.getOrNull().orEmpty().ifBlank { rawBody.take(240) }
                throw IllegalStateException("HTTP ${response.code}: $message")
            }
            return rawBody
        }
    }

    companion object {
        private const val BASE_URL = "https://api.sarvam.ai"
    }
}
