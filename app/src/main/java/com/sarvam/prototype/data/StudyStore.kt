package com.sarvam.prototype.data

import android.content.Context
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal fun dayStamp(offset: Int = 0): String {
    val day = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(day.time)
}

enum class ReadingMode(val label: String) {
    SCRIPT("Kannada first"), ROMAN("Roman first"), RECALL("Hide meaning")
}

data class ReviewItem(val phrase: SavedPhrase, val due: String, val level: Int)

class StudyStore(context: Context) {
    private val prefs = context.getSharedPreferences("study_v1", Context.MODE_PRIVATE)
    var readingMode: ReadingMode
        get() = ReadingMode.entries.firstOrNull { it.name == prefs.getString("reading", "") } ?: ReadingMode.SCRIPT
        set(value) { prefs.edit().putString("reading", value.name).apply() }

    fun count(key: String) = prefs.getInt("count:$key", 0)
    fun log(key: String) { prefs.edit().putInt("count:$key", count(key) + 1).apply() }
    fun collection(p: SavedPhrase) = prefs.getString("folder:${p.id}", "").orEmpty()
    fun file(p: SavedPhrase, name: String) {
        prefs.edit().putString("folder:${p.id}", name.trim()).apply()
    }
    fun forget(p: SavedPhrase) {
        prefs.edit().remove("folder:${p.id}").remove("card:${p.kannada}").apply()
    }

    private fun card(p: SavedPhrase) = prefs.getString("card:${p.kannada}", null)?.let { JSONObject(it) }
    private fun schedule(p: SavedPhrase, level: Int, days: Int) {
        val row = JSONObject().put("id", p.id).put("topic", p.situation)
            .put("english", p.english).put("roman", p.roman).put("level", level).put("due", dayStamp(days))
        prefs.edit().putString("card:${p.kannada}", row.toString()).apply()
    }

    fun introduce(p: SavedPhrase) {
        if (card(p) == null) schedule(p, 0, 0)
    }

    // Repeats on the same day may be useful, but cannot advance the interval twice.
    fun assess(p: SavedPhrase, recalled: Boolean): Boolean {
        val previous = card(p)
        log(if (recalled) "matches" else "misses")
        if (!recalled) {
            schedule(p, 0, 0)
            return false
        }
        if (previous != null && previous.getString("due") > dayStamp()) return false
        val intervals = listOf(1, 3, 7, 14, 30)
        val index = (previous?.optInt("level") ?: 0).coerceIn(intervals.indices)
        schedule(p, index + 1, intervals[index])
        return true
    }

    fun cards(): List<ReviewItem> = prefs.all.mapNotNull { (key, value) ->
        if (!key.startsWith("card:") || value !is String) return@mapNotNull null
        val row = JSONObject(value)
        ReviewItem(SavedPhrase(row.getString("id"), row.getString("topic"), row.getString("english"),
            key.removePrefix("card:"), row.getString("roman")), row.getString("due"), row.getInt("level"))
    }.sortedWith(compareBy({ it.due }, { it.level }, { it.phrase.english }))
    fun due() = cards().filter { it.due <= dayStamp() }.map { it.phrase }
}
