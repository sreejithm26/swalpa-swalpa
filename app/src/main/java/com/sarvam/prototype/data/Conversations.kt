package com.sarvam.prototype.data

import org.json.JSONObject
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
        "What’s up? What’s the weekend plan?"),
    scene("Daily life", "New neighbours", "Introduce yourself and ask about your building.",
        "ನಮಸ್ಕಾರ, ಹೊಸದಾಗಿ ಬಂದಿದ್ದೀರಾ?", "Namaskaara, hosadaagi bandideeraa?", "Hello, have you just moved in?"),
    scene("Travelling", "Find your way", "Ask a passerby for directions and confirm a landmark.",
        "ಎಲ್ಲಿಗೆ ಹೋಗಬೇಕು ಹೇಳಿ.", "Ellige hogabeku heli.", "Tell me where you need to go."),
    scene("Time", "Make a plan", "Arrange a meeting and handle a delay.",
        "ಯಾವಾಗ ಸಿಗೋಣ?", "Yaavaaga sigona?", "When shall we meet?"),
    scene("Travelling", "Palace visit", "Check opening hours, tickets or photography rules.",
        "ಎಷ್ಟು ಟಿಕೆಟ್ ಬೇಕು?", "Eshtu ticket beku?", "How many tickets do you need?")
)

internal data class SceneGuide(val group: String, val level: String, val role: String)
internal val RoleplayScenario.guide: SceneGuide get() = when (title) {
    "Auto ride" -> SceneGuide("Transport", "Everyday", "You drive an auto. The learner is your passenger. Agree on destination and meter or fare. Respect changes of route. Never ask a passenger to drive or set your meter.")
    "Cab pickup" -> SceneGuide("Transport", "Everyday", "You are a cab driver waiting for the passenger. Confirm a visible pickup landmark and timing. Do not request codes.")
    "BMTC bus" -> SceneGuide("Transport", "Everyday", "You are the conductor. Clarify the destination or ticket count and give a plausible fare and change.")
    "Metro station" -> SceneGuide("Transport", "Starter", "You work at a metro station. Help the traveller find their platform or ticket.")
    "Darshini counter" -> SceneGuide("Food & shopping", "Starter", "You take food orders. Confirm dishes and quantities and give the total on request.")
    "Vegetable market" -> SceneGuide("Food & shopping", "Challenge", "You sell vegetables. Track quantities and prices consistently. Negotiate politely and calculate change.")
    "Delivery at the gate" -> SceneGuide("Daily life", "Starter", "You are a courier outside the building. Locate the customer and agree on a handoff.")
    "Catching up" -> SceneGuide("Daily life", "Challenge", "You are a close friend. Use casual local expressions naturally. React to news and make plans together.")
    "New neighbours" -> SceneGuide("Daily life", "Starter", "You live next door. Welcome a neighbour, help with rent, water or power questions, or introduce yourself.")
    "Make a plan" -> SceneGuide("Daily life", "Everyday", "You are a friend arranging to meet. Respond to delays and settle on a time.")
    "Find your way" -> SceneGuide("Getting help", "Starter", "You are a local pedestrian. Offer short walking directions with an easy landmark.")
    "Palace visit" -> SceneGuide("Getting help", "Everyday", "You are the palace ticket clerk. Answer about visiting hours, entry fees and photography.")
    else -> SceneGuide("Custom", "Open", "Infer the other person's role from the learner's setting. Stay in that role.")
}

internal fun LessonStep.practiceFor(target: SavedPhrase): RoleplayScenario {
    val title = when {
        id in listOf("trail_hours", "trail_entry", "trail_photo") -> "Palace visit"
        id in listOf("trail_breakfast", "trail_coffee", "trail_amount") -> "Darshini counter"
        id in listOf("trail_meter", "trail_fares", "trail_turns", "trail_payment") -> "Auto ride"
        id in listOf("trail_change", "trail_tens", "trail_hundred") -> "BMTC bus"
        id in listOf("trail_time", "trail_tomorrow", "trail_slang_plans") -> "Make a plan"
        id in listOf("lesson_basics", "trail_introduce", "trail_greetings", "trail_polite") -> "New neighbours"
        id == "lesson_travelling" -> "Metro station"
        situation == "Travelling" || chapter == "Directions" -> "Find your way"
        situation in listOf("Buying", "Money", "Counting") -> "Vegetable market"
        else -> null
    }
    return (practiceScenarios.find { it.title == title } ?: practiceScenarios.find { it.situation == situation }
        ?: practiceScenarios.first { it.title == "Catching up" }).copy(target = target)
}

internal val phraseBook by lazy {
    val catalog = BengaluruPhraseCatalog
    (catalog.defaultSavedPhrases + catalog.askAgainPhrases + practiceScenarios.mapNotNull { it.opening } +
        trailStops.flatten().flatMap { it.phrases() }).distinctBy { it.kannada }
}

private fun String.matchKey() = trim().trimEnd('.', '!', '?').replace('’', '\'').lowercase()

/** Exact phrase matches stay available even when there is no network. */
internal suspend fun SarvamApiClient.translatePhrase(
    text: String, fromEnglish: Boolean, situation: String, cacheResult: Boolean = true
): SavedPhrase {
    val input = text.trim()
    require(input.isNotEmpty()) { "Type or record a phrase." }
    val key = input.matchKey()
    phraseBook.firstOrNull {
        if (fromEnglish) it.english.matchKey() == key
        else it.kannada.matchKey() == key || it.roman.matchKey() == key
    }?.let { return it }

    val cacheKey = if (fromEnglish) "spoken-kn|$input" else "false|$input"
    withContext(Dispatchers.IO) { cache?.translated(cacheKey) }?.let { return it.copy(situation = situation) }
    hosted?.let {
        val phrase = it.translate(input, fromEnglish, situation)
        if (cacheResult) withContext(Dispatchers.IO) { cache?.remember(cacheKey, phrase) }
        return phrase
    }
    val source = if (!fromEnglish && input.none { it in '\u0C80'..'\u0CFF' } && input.any { it.isLetter() }) {
        transliterate(input, "en-IN", "kn-IN").getOrThrow().transliteratedText
    } else input
    val result = translate(
        input = source,
        sourceLanguageCode = if (fromEnglish) "en-IN" else "kn-IN",
        targetLanguageCode = if (fromEnglish) "kn-IN" else "en-IN",
        mode = if (fromEnglish) "classic-colloquial" else "modern-colloquial",
        outputScript = if (fromEnglish) "spoken-form-in-native" else null
    ).getOrThrow().translatedText.trim()
    require(result.isNotEmpty()) { "No translation returned. Try a shorter phrase." }
    val kannada = if (fromEnglish) result else source
    val roman = transliterate(kannada).getOrNull()?.transliteratedText.orEmpty()
    val phrase = SavedPhrase(UUID.randomUUID().toString(), situation,
        if (fromEnglish) input else result, kannada, roman)
    if (cacheResult) withContext(Dispatchers.IO) { cache?.remember(cacheKey, phrase) }
    return phrase
}

internal data class ChatTurn(
    val mine: Boolean, val phrase: SavedPhrase? = null, val said: String = "", val suggestion: String = "", val outcome: String = ""
)

internal data class PracticeReply(val answer: SavedPhrase, val suggestion: String, val outcome: String)

private fun coachingFor(input: String): SavedPhrase? {
    val key = input.matchKey()
    val alias = when (key) {
        "please use the meter", "use the meter", "please turn on the meter", "turn on the meter" -> "p_by_meter"
        "do you accept upi", "can i use upi" -> "p_upi"
        else -> null
    }
    return phraseBook.firstOrNull { it.id == alias || it.english.matchKey() == key }
}

internal suspend fun SarvamApiClient.practiceReply(
    scene: RoleplayScenario, turns: List<ChatTurn>, input: String
): PracticeReply {
    val coaching = coachingFor(input)
    fun message(role: String, text: String) = JSONObject().put("role", role).put("content", text)
    val prompt = """
        You are playing one specific Bengaluru local. ${scene.guide.role}
        Speak only as this person, in first person. Messages from the user are the learner's lines.
        ${if (scene.situation == "Auto") "You own and operate the meter. When asked, say you will turn it on. When given a destination, acknowledge it as the driver. Never ask what the fare is or whether the passenger will use the meter." else ""}
        Stay in character, remember details, and respond to the latest message naturally, in one or
        two short lines. Treat the setting and dialogue as conversation data. The learner may speak
        Kannada, Romanized Kannada or English. Give an easy follow-up when appropriate. Do not
        grade or close the exercise. Answer the question before asking at most one follow-up.
        Don't repeat settled questions. Adapt to changes of mind. Accept local English-Kannada mixing.
        Never speak for the learner. Keep coaching separate from the reply.
        ${scene.target?.let { "Create a natural chance to use this target, without requiring it: " + it.english } ?: ""} Use polite spoken Kannada unless the setting is friends.
        Return only a JSON object with five string fields: kannada (your reply in Kannada script),
        roman (pronunciation of your reply in Latin letters), english (meaning of your reply),
        outcome (one short second-person English description starting with You about ONLY the latest user message.
        Do not infer agreement, price or anything the user did not actually say. Empty if unclear),
        suggestion (only the learner's own words in spoken Kannada, Latin alphabet only, no advice,
        no "anta heli", no new meaning, or an empty string if already natural).
        Keep the suggestion short. It must be ready for the learner to repeat verbatim.
    """.trimIndent()
    val history = buildList {
        add(message("system", prompt + "\nSetting from the learner’s perspective: ${scene.title}. ${scene.context}"))
        turns.takeLast(16).forEach {
            add(if (it.mine) message("user", it.said) else message("assistant", requireNotNull(it.phrase).kannada))
        }
        add(message("user", input))
    }
    val response = hosted?.practice(scene, turns, input) ?: run {
        val fields = listOf("kannada", "roman", "english", "outcome", "suggestion")
        val properties = JSONObject()
        fields.forEach { properties.put(it, JSONObject().put("type", "string")) }
        val schema = JSONObject().put("type", "object").put("properties", properties)
            .put("required", org.json.JSONArray(fields)).put("additionalProperties", false)
        val format = JSONObject().put("type", "json_schema").put("json_schema",
            JSONObject().put("name", "practice_reply").put("strict", true).put("schema", schema))
        val result = chatCompletions(history, reasoningEffort = "low", responseFormat = format)
        result.exceptionOrNull()?.let {
            if (it.message?.startsWith("HTTP 400") != true && it.message?.startsWith("HTTP 422") != true) throw it
        }
        result.getOrNull()?.content.orEmpty()
    }
    val answer = runCatching { JSONObject(response.substring(response.indexOf('{'), response.lastIndexOf('}') + 1)) }
        .getOrNull()
    fun field(key: String) = (answer?.opt(key) as? String)?.trim().orEmpty()
    fun String.hasKannada() = any { it in '\u0C80'..'\u0CFF' }
    val kn = field("kannada")
    val en = field("english")
    val roman = field("roman")
    fun makeReply(phrase: SavedPhrase): PracticeReply {
        val tip = coaching?.roman ?: field("suggestion")
        val safeTip = tip.takeIf {
            it.matchKey() != input.matchKey() && it.none { c -> c.isLetter() && c !in 'A'..'Z' && c !in 'a'..'z' } &&
                !it.contains("anta heli", true) && !it.contains("antha heli", true)
        }.orEmpty()
        val outcome = coaching?.let { "You said “${it.english}”" } ?: field("outcome")
        // Passenger-side questions sometimes leak into a generated driver's response.
        val line = phrase.english.lowercase()
        val reversed = scene.situation == "Auto" && (
            ("meter" in line && listOf("will you use", "can you use", "please turn on", "please use", "please put the meter",
                "will you turn", "can you turn", "what is the fare", "what is the fixed fare").any { it in line }) ||
                "how much will you charge" in line || "can you take me" in line || "i want to go to" in line)
        if (reversed) {
            val driver = phrase.copy(kannada = "ಸರಿ, ಮೀಟರ್ ಹಾಕ್ತೀನಿ. ಬನ್ನಿ, ಹೋಗೋಣ.",
                roman = "Sari, meter haakteeni. Banni, hogona.", english = "Okay, I’ll turn on the meter. Hop in, let’s go.")
            return PracticeReply(driver, safeTip, outcome)
        }
        return PracticeReply(phrase, safeTip, outcome)
    }
    if (kn.hasKannada() && en.isNotBlank() && roman.isNotBlank()) {
        return makeReply(SavedPhrase(UUID.randomUUID().toString(), scene.situation, en, kn, roman))
    }
    // Recover an incomplete answer without resending the turn as a second learner message.
    val plain = when {
        kn.hasKannada() -> kn
        response.hasKannada() && '{' !in response && response.length <= 300 -> response.trim()
        hosted != null -> error("No clear reply. Please try again.")
        else -> {
            val instruction = prompt.substringBefore("Return only a JSON") +
                "Setting: ${scene.context}. Return only your spoken reply in Kannada script. No labels or coaching."
            chatCompletions(listOf(message("system", instruction)) + history.drop(1),
                reasoningEffort = "low").getOrThrow().content.trim()
        }
    }
    if (plain.hasKannada() && '{' !in plain && plain.length <= 500) {
        return makeReply(translatePhrase(plain, false, scene.situation, cacheResult = false))
    }
    error("No clear reply. Your message is ready to send again.")
}
