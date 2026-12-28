package com.sarvam.prototype.data

import android.util.Base64
import com.sarvam.prototype.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/** Public demo transport. Only send feature inputs to the same service as the web app. */
internal class HostedSwalpa(client: OkHttpClient) {
    private val http = client.newBuilder().followRedirects(false).followSslRedirects(false).build()

    private suspend fun call(action: String, data: JSONObject = JSONObject(), wav: File? = null, mode: String = "") =
        withContext(Dispatchers.IO) {
            val body = wav?.asRequestBody("audio/wav".toMediaType())
                ?: data.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("${BuildConfig.SWALPA_ENDPOINT}?action=$action")
                .header("X-Swalpa", "1")
                .apply { if (wav != null) header("X-Speech-Mode", mode) }
                .post(body).build()
            http.newCall(request).execute().use { response ->
                check(response.isSuccessful) { "HTTP ${response.code}" }
                JSONObject(requireNotNull(response.body).string())
            }
        }

    suspend fun speech(file: File, mode: String): String =
        call("speech", wav = file, mode = mode).getString("result")

    suspend fun audio(text: String, language: String, pace: Float, speaker: String): String {
        val input = JSONObject().put("text", text).put("english", language == "en-IN")
            .put("pace", pace.toDouble()).put("speaker", speaker)
        return call("audio", input).getString("result").substringAfter("base64,").also { require(it.isNotBlank()) }
    }

    suspend fun translate(input: String, fromEnglish: Boolean, situation: String): SavedPhrase {
        val data = JSONObject().put("text", input).put("reverse", !fromEnglish)
        val p = call("translate", data).getJSONObject("result")
        return SavedPhrase(UUID.randomUUID().toString(), situation, p.getString("en"), p.getString("kn"), p.getString("roman"))
    }

    suspend fun practice(scene: RoleplayScenario, turns: List<ChatTurn>, input: String): String {
        val history = JSONArray()
        turns.takeLast(12).forEach { turn ->
            val line = if (turn.mine) turn.said else turn.phrase?.kannada
            if (!line.isNullOrBlank()) history.put(JSONObject().put("mine", turn.mine).put("line", line.take(500)))
        }
        val data = JSONObject().put("role", scene.title).put("setting", scene.context.take(300))
            .put("target", scene.target?.english).put("input", input).put("history", history)
        val p = call("practice", data).getJSONObject("result")
        return p.put("kannada", p.getString("kn")).put("english", p.getString("en")).toString()
    }

    suspend fun check(kn: String, roman: String, en: String, reply: String): Boolean {
        val goal = JSONObject().put("kn", kn).put("roman", roman).put("en", en)
        return call("check", JSONObject().put("goal", goal).put("reply", reply)).getString("result") == "match"
    }

    private fun photo(jpeg: ByteArray) = "data:image/jpeg;base64," + Base64.encodeToString(jpeg, Base64.NO_WRAP)

    suspend fun identify(jpeg: ByteArray): String =
        sceneLabel(call("identify", JSONObject().put("image", photo(jpeg))).getString("result"))

    suspend fun dialogue(description: String): SnapScene {
        val input = JSONObject().put("scene", description)
        return try {
            parseSnapScene(call("dialogue", input).getString("result"), description)
        } catch (_: InvalidPhrases) {
            parseSnapScene(call("dialogue", input.put("simple", true)).getString("result"), description)
        }
    }

    suspend fun ask(
        jpeg: ByteArray?, scene: String?, selected: SnapExchange?, history: List<SnapTurn>, question: String
    ): SnapTurn {
        val context = JSONArray()
        history.takeLast(6).forEach { turn ->
            context.put(JSONObject().put("question", turn.question).put("answer", turn.answer)
                .put("line", turn.line?.english))
        }
        val input = JSONObject().put("scene", scene).put("selected", selected?.say?.english)
            .put("possibleReply", selected?.hear?.english).put("history", context).put("question", question)
        if (jpeg != null) input.put("image", photo(jpeg))
        return parseSnapTurn(call("question", input).getString("result"), question, scene ?: "Snap & Speak")
    }
}
