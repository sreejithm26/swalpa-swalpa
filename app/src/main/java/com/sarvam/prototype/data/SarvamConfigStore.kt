package com.sarvam.prototype.data

import android.content.Context
import com.sarvam.prototype.BuildConfig
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists user-overridden Sarvam API key, default situation, and saved Kannada phrases.
 */
class SarvamConfigStore(context: Context) {

    private val prefs = context.getSharedPreferences("swalpa_prefs", Context.MODE_PRIVATE)

    fun getApiKey(): String {
        val custom = prefs.getString(KEY_CUSTOM_API_KEY, "")?.trim().orEmpty()
        return custom.ifEmpty { BuildConfig.SARVAM_API_KEY }
    }

    fun hasCustomApiKey(): Boolean =
        !prefs.getString(KEY_CUSTOM_API_KEY, "").isNullOrBlank()

    fun setCustomApiKey(key: String) {
        prefs.edit().putString(KEY_CUSTOM_API_KEY, key.trim()).apply()
    }

    fun clearCustomApiKey() {
        prefs.edit().remove(KEY_CUSTOM_API_KEY).apply()
    }

    fun getMaskedKey(): String {
        val key = getApiKey()
        if (key.isBlank()) return "Not configured"
        if (key.length <= 10) return "••••••"
        return "${key.take(6)}••••${key.takeLast(4)}"
    }

    fun getSelectedSituation(): String =
        prefs.getString(KEY_SITUATION, "Delivery") ?: "Delivery"

    fun setSelectedSituation(situation: String) {
        prefs.edit().putString(KEY_SITUATION, situation).apply()
    }

    fun getSavedPhrases(): List<SavedPhrase> {
        val raw = prefs.getString(KEY_SAVED_PHRASES, null)
        if (raw.isNullOrBlank()) {
            return BengaluruPhraseCatalog.defaultSavedPhrases
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        SavedPhrase(
                            id = obj.getString("id"),
                            situation = obj.getString("situation"),
                            english = obj.getString("english"),
                            kannada = obj.getString("kannada"),
                            roman = obj.getString("roman")
                        )
                    )
                }
            }
        }.getOrElse { BengaluruPhraseCatalog.defaultSavedPhrases }
    }

    fun savePhrase(phrase: SavedPhrase) {
        val current = getSavedPhrases().toMutableList()
        if (current.none { it.kannada == phrase.kannada }) {
            current.add(0, phrase)
            persistPhrases(current)
        }
    }

    fun removePhrase(id: String) {
        val filtered = getSavedPhrases().filterNot { it.id == id }
        persistPhrases(filtered)
    }

    fun clearSavedPhrases() {
        prefs.edit().putString(KEY_SAVED_PHRASES, "[]").apply()
    }

    fun resetStarterPhrases() {
        prefs.edit().remove(KEY_SAVED_PHRASES).apply()
    }

    private fun persistPhrases(list: List<SavedPhrase>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("situation", item.situation)
                    put("english", item.english)
                    put("kannada", item.kannada)
                    put("roman", item.roman)
                }
            )
        }
        prefs.edit().putString(KEY_SAVED_PHRASES, arr.toString()).apply()
    }

    companion object {
        private const val KEY_CUSTOM_API_KEY = "custom_api_key"
        private const val KEY_SITUATION = "selected_situation"
        private const val KEY_SAVED_PHRASES = "saved_phrases"
    }
}
