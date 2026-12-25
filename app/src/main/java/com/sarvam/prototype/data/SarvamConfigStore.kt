package com.sarvam.prototype.data

import android.content.Context
import com.sarvam.prototype.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Persists Sarvam API key, onboarding flag, saved Kannada phrases, and gamified XP/streak progress.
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

    fun hasCompletedOnboarding(): Boolean =
        prefs.getBoolean(KEY_ONBOARDED, false)

    fun setOnboardingCompleted(done: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDED, done).apply()
    }

    fun getSelectedSituation(): String =
        prefs.getString(KEY_SITUATION, "Delivery") ?: "Delivery"

    fun setSelectedSituation(situation: String) {
        prefs.edit().putString(KEY_SITUATION, situation).apply()
    }

    fun getProgress(): PlayerProgress {
        val today = todayStamp()
        val lastDay = prefs.getString(KEY_LAST_DAY, "") ?: ""
        val dailyActions = if (lastDay == today) prefs.getInt(KEY_DAILY_ACTIONS, 0) else 0
        val streak = prefs.getInt(KEY_STREAK, 1).coerceAtLeast(1)
        val xp = prefs.getInt(KEY_XP, 20)
        val lessons = prefs.getStringSet(KEY_COMPLETED_LESSONS, emptySet())?.toSet() ?: emptySet()
        val situations = prefs.getStringSet(KEY_PRACTICED_SITUATIONS, emptySet())?.toSet() ?: emptySet()
        return PlayerProgress(
            xp = xp,
            streakDays = streak,
            dailyActions = dailyActions,
            completedLessonIds = lessons,
            practicedSituations = situations
        )
    }

    fun awardXp(
        points: Int,
        completedLessonId: String? = null,
        practicedSituation: String? = null
    ): PlayerProgress {
        val today = todayStamp()
        val current = getProgress()
        val lastDay = prefs.getString(KEY_LAST_DAY, "") ?: ""
        val newStreak = when {
            lastDay == today -> current.streakDays
            lastDay.isNotBlank() -> current.streakDays + 1
            else -> 1
        }
        val newLessons = if (completedLessonId != null) {
            current.completedLessonIds + completedLessonId
        } else current.completedLessonIds
        val newSituations = if (practicedSituation != null) {
            current.practicedSituations + practicedSituation
        } else current.practicedSituations

        prefs.edit()
            .putInt(KEY_XP, current.xp + points)
            .putInt(KEY_STREAK, newStreak)
            .putString(KEY_LAST_DAY, today)
            .putInt(KEY_DAILY_ACTIONS, current.dailyActions + 1)
            .putStringSet(KEY_COMPLETED_LESSONS, newLessons)
            .putStringSet(KEY_PRACTICED_SITUATIONS, newSituations)
            .apply()

        return getProgress()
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
        persistPhrases((getSavedPhrases() + BengaluruPhraseCatalog.defaultSavedPhrases).distinctBy { it.kannada })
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

    private fun todayStamp(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    companion object {
        private const val KEY_CUSTOM_API_KEY = "custom_api_key"
        private const val KEY_ONBOARDED = "onboarded_v1"
        private const val KEY_SITUATION = "selected_situation"
        private const val KEY_SAVED_PHRASES = "saved_phrases"
        private const val KEY_XP = "player_xp"
        private const val KEY_STREAK = "player_streak"
        private const val KEY_LAST_DAY = "player_last_day"
        private const val KEY_DAILY_ACTIONS = "player_daily_actions"
        private const val KEY_COMPLETED_LESSONS = "completed_lessons"
        private const val KEY_PRACTICED_SITUATIONS = "practiced_situations"
    }
}
