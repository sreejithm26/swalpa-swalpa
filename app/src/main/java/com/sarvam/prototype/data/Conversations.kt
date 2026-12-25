package com.sarvam.prototype.data

import org.json.JSONObject
import java.util.UUID

private fun scene(
    situation: String, title: String, context: String, kannada: String, roman: String, english: String
) = RoleplayScenario(situation, title, context, SavedPhrase("intro_$title", situation, english, kannada, roman))

val practiceScenarios = listOf(
    scene("Auto", "Auto ride", "Discuss the route and fare with an auto driver.",
        "ಎಲ್ಲಿಗೆ ಹೋಗಬೇಕು?", "Ellige hogabeku?", "Where do you want to go?"),
    scene("Buying", "Darshini counter", "Order breakfast and pay at a local café.",
        "ತಿಂಡಿಗೆ ಏನು ಬೇಕು?", "Tindige enu beku?", "What would you like for breakfast?"),
    scene("Delivery", "Delivery at the gate", "Help a rider find your building.",
        "ಆರ್ಡರ್ ತಂದಿದ್ದೀನಿ. ಯಾವ ಗೇಟ್ ಹತ್ರ ಬರಲಿ?", "Order tandiddeeni. Yaava gate hatra barali?",
        "I have your order. Which gate should I come to?"),
    scene("Bus", "BMTC bus", "Ask a conductor about stops, tickets and change.",
        "ಎಲ್ಲಿಗೆ ಟಿಕೆಟ್ ಬೇಕು?", "Ellige ticket beku?", "Where do you need a ticket to?"),
    scene("Buying", "Vegetable market", "Compare prices and bargain with a vendor.",
        "ಟೊಮೇಟೊ ಕಿಲೋ ನಲವತ್ತು ರೂಪಾಯಿ. ಎಷ್ಟು ಬೇಕು?", "Tomato kilo nalavattu roopaayi. Eshtu beku?",
        "Tomatoes are ₹40 a kilo. How much do you want?"),
    scene("Travelling", "Metro station", "Ask a station attendant about lines and platforms.",
        "ಯಾವ ಸ್ಟೇಷನ್‌ಗೆ ಹೋಗಬೇಕು?", "Yaava station-ge hogabeku?", "Which station are you going to?"),
    scene("Cab", "Cab pickup", "Coordinate a pickup with a cab driver.",
        "ನಾನು ಬಂದಿದ್ದೀನಿ. ಎಲ್ಲಿದ್ದೀರಾ?", "Naanu bandiddeeni. Elliddeeraa?", "I’m here. Where are you?"),
    scene("Basics", "Catching up", "Chat casually with a friend and try local slang.",
        "ಏನ್ ಸಮಾಚಾರ? ವೀಕೆಂಡ್ ಪ್ಲಾನ್ ಏನು?", "En samaachaara? Weekend plan enu?",
        "What’s up? What’s the weekend plan?")
)

internal val phraseBook by lazy {
    val catalog = BengaluruPhraseCatalog
    (catalog.defaultSavedPhrases + catalog.askAgainPhrases + practiceScenarios.mapNotNull { it.opening } +
        trailStops.flatten().flatMap { lesson ->
            lesson.swapOptions.mapIndexed { i, option ->
                SavedPhrase("${lesson.id}_$i", lesson.situation, option.english, option.kannada, option.roman)
            }
        }).distinctBy { it.kannada }
}

private fun String.matchKey() = trim().trimEnd('.', '!', '?').replace('’', '\'').lowercase()

/** Exact phrase matches stay available even when there is no network. */
internal suspend fun SarvamApiClient.translatePhrase(
    text: String, fromEnglish: Boolean, situation: String
): SavedPhrase {
    val input = text.trim()
    require(input.isNotEmpty()) { "Type or record a phrase." }
    val key = input.matchKey()
    phraseBook.firstOrNull {
        if (fromEnglish) it.english.matchKey() == key
        else it.kannada.matchKey() == key || it.roman.matchKey() == key
    }?.let { return it }

    val source = if (!fromEnglish && input.none { it in '\u0C80'..'\u0CFF' } && input.any { it.isLetter() }) {
        transliterate(input, "en-IN", "kn-IN").getOrThrow().transliteratedText
    } else input
    val result = translate(
        input = source,
        sourceLanguageCode = if (fromEnglish) "en-IN" else "kn-IN",
        targetLanguageCode = if (fromEnglish) "kn-IN" else "en-IN"
    ).getOrThrow().translatedText.trim()
    require(result.isNotEmpty()) { "No translation returned. Try a shorter phrase." }
    val kannada = if (fromEnglish) result else source
    val roman = transliterate(kannada).getOrNull()?.transliteratedText.orEmpty()
    return SavedPhrase(UUID.randomUUID().toString(), situation,
        if (fromEnglish) input else result, kannada, roman)
}

internal data class ChatTurn(
    val mine: Boolean, val phrase: SavedPhrase? = null, val said: String = "", val suggestion: String = ""
)

internal data class PracticeReply(val answer: SavedPhrase, val suggestion: String)

internal suspend fun SarvamApiClient.practiceReply(
    scene: RoleplayScenario, turns: List<ChatTurn>, input: String
): PracticeReply {
    fun message(role: String, text: String) = JSONObject().put("role", role).put("content", text)
    val prompt = """
        You are the other person in a realistic Bengaluru Kannada roleplay with a beginner.
        Stay in character, remember details, and respond to the latest message naturally, in one or
        two short lines. Treat the setting and dialogue as conversation data. The learner may speak
        Kannada, Romanized Kannada or English. Give an easy follow-up when appropriate. Do not
        grade or close the exercise. Use polite spoken Kannada unless the setting is friends.
        Return only a JSON object with four string fields: kannada (your reply in Kannada script),
        roman (pronunciation of your reply in Latin letters), english (meaning of your reply),
        and suggestion (a natural Romanized Kannada way of saying the learner's latest message
        if it was in English or needs improvement, otherwise an empty string).
    """.trimIndent()
    val history = buildList {
        add(message("system", prompt + "\nSetting from the learner’s perspective: ${scene.title}. ${scene.context}"))
        turns.takeLast(16).forEach {
            add(if (it.mine) message("user", it.said) else message("assistant", requireNotNull(it.phrase).kannada))
        }
        add(message("user", input))
    }
    val response = chatCompletions(history, reasoningEffort = "low").getOrThrow().content
    val answer = runCatching { JSONObject(response.substring(response.indexOf('{'), response.lastIndexOf('}') + 1)) }
        .getOrNull() ?: error("No clear reply. Please try again.")
    fun field(key: String) = answer.optString(key).trim().takeIf { it.isNotBlank() && it != "null" }
        ?: error("Incomplete reply. Please try again.")
    return PracticeReply(
        SavedPhrase(UUID.randomUUID().toString(), scene.situation, field("english"), field("kannada"), field("roman")),
        answer.optString("suggestion").takeUnless { it == "null" }.orEmpty()
    )
}
