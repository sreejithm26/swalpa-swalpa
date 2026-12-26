package com.sarvam.prototype.data

import java.io.File
import java.security.MessageDigest
import org.json.JSONObject

/** Bounded, app-private and disposable. Recordings and roleplay transcripts are never cached here. */
class PhraseCache(private val dir: File) {
    private fun entry(kind: String, key: String): File {
        val name = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return File(dir, "$kind-$name")
    }

    @Synchronized fun read(kind: String, key: String): String? = runCatching {
        val file = entry(kind, key)
        if (!file.exists()) return null
        file.setLastModified(System.currentTimeMillis())
        file.readText().takeIf { it.isNotBlank() }
    }.getOrNull()

    @Synchronized fun write(kind: String, key: String, value: String) {
        runCatching {
            dir.mkdirs()
            val file = entry(kind, key)
            val tmp = File.createTempFile("new", ".part", dir)
            try {
                tmp.writeText(value)
                tmp.renameTo(file)
            } finally { tmp.delete() }
            val items = dir.listFiles().orEmpty().sortedByDescending { it.lastModified() }
            var total = 0L
            items.forEachIndexed { i, f ->
                total += f.length()
                if (i >= 180 || total > 32L * 1024 * 1024) f.delete()
            }
        }
    }
    @Synchronized fun clear() { dir.listFiles()?.forEach { it.delete() } }

    fun translated(key: String): SavedPhrase? = runCatching {
        val row = JSONObject(read("translation", key) ?: return null)
        SavedPhrase(row.getString("id"), row.getString("topic"), row.getString("en"),
            row.getString("kn"), row.getString("roman"))
    }.getOrNull()

    fun remember(key: String, phrase: SavedPhrase) {
        write("translation", key, JSONObject().put("id", phrase.id).put("topic", phrase.situation)
            .put("en", phrase.english).put("kn", phrase.kannada).put("roman", phrase.roman).toString())
    }
}

internal fun Throwable.userMessage(): String = when {
    message?.startsWith("HTTP 401") == true || message?.startsWith("HTTP 403") == true ||
        message?.contains("key is missing") == true -> "Check your Sarvam key in Preferences."
    message?.startsWith("HTTP 429") == true -> "Too many requests. Wait a moment and retry."
    this is java.net.SocketTimeoutException -> "The request timed out. Try again."
    this is java.io.IOException -> "Check your connection and try again."
    message?.startsWith("HTTP") == true -> "The service couldn’t process this. Try again or type a shorter line."
    else -> "Couldn’t process that. Try again or type a shorter line."
}
