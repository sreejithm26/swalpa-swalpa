package com.sarvam.prototype.data

import org.json.JSONArray
import org.json.JSONObject

data class LessonStep(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val situation: String,
    val baseKannada: String,
    val baseRoman: String,
    val baseEnglish: String,
    val swapOptions: List<SwapWordOption>,
    val quizPrompt: String,
    val quizChoices: List<QuizChoice>
)

data class SwapWordOption(
    val label: String,
    val kannada: String,
    val roman: String,
    val english: String,
    val note: String
)

data class QuizChoice(
    val kannada: String,
    val roman: String,
    val english: String,
    val isCorrect: Boolean
)

data class PriceDrillItem(
    val amount: Int,
    val kannada: String,
    val roman: String,
    val promptLine: String
)

object BengaluruPhraseCatalog {

    val situations = listOf("Delivery", "Shop", "Auto")

    val defaultSavedPhrases = listOf(
        SavedPhrase(
            id = "p_gate2",
            situation = "Delivery",
            english = "I'm near Gate 2.",
            kannada = "ನಾನು ಗೇಟ್ ಎರಡರ ಹತ್ರ ಇದ್ದೀನಿ.",
            roman = "Naanu gate eradara hatra iddeeni."
        ),
        SavedPhrase(
            id = "p_come_out",
            situation = "Delivery",
            english = "I'll come outside.",
            kannada = "ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.",
            roman = "Naanu horage barteeni."
        ),
        SavedPhrase(
            id = "p_two_min",
            situation = "Delivery",
            english = "Please wait two minutes.",
            kannada = "ಎರಡು ನಿಮಿಷ ವೇಟ್ ಮಾಡಿ.",
            roman = "Eradu nimisha wait maadi."
        ),
        SavedPhrase(
            id = "p_which_gate",
            situation = "Delivery",
            english = "Which gate?",
            kannada = "ಯಾವ ಗೇಟ್?",
            roman = "Yaava gate?"
        ),
        SavedPhrase(
            id = "p_how_much",
            situation = "Shop",
            english = "How much is this?",
            kannada = "ಇದು ಎಷ್ಟು?",
            roman = "Idu eshtu?"
        ),
        SavedPhrase(
            id = "p_one_bag",
            situation = "Shop",
            english = "Give me one bag please.",
            kannada = "ಒಂದು ಬ್ಯಾಗ್ ಕೊಡಿ.",
            roman = "Ondu bag kodi."
        ),
        SavedPhrase(
            id = "p_stop_here",
            situation = "Auto",
            english = "Please stop right here.",
            kannada = "ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.",
            roman = "Ille nillisi."
        ),
        SavedPhrase(
            id = "p_take_left",
            situation = "Auto",
            english = "Take a left ahead.",
            kannada = "ಮುಂದೆ ಲೆಫ್ಟ್ ತಗೊಳ್ಳಿ.",
            roman = "Munde left thagolli."
        )
    )

    val askAgainPhrases = listOf(
        SavedPhrase(
            id = "ask_slow",
            situation = "Help",
            english = "Please speak slowly.",
            kannada = "ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಮಾತಾಡಿ.",
            roman = "Swalpa nidhaanavaagi maataadi."
        ),
        SavedPhrase(
            id = "ask_again",
            situation = "Help",
            english = "Please say it again.",
            kannada = "ಇನ್ನೊಂದು ಸಲ ಹೇಳಿ.",
            roman = "Innondu sala heli."
        ),
        SavedPhrase(
            id = "ask_not_understood",
            situation = "Help",
            english = "I didn't understand.",
            kannada = "ನನಗೆ ಅರ್ಥ ಆಗ್ಲಿಲ್ಲ.",
            roman = "Nanage artha aaglilla."
        ),
        SavedPhrase(
            id = "ask_learning",
            situation = "Help",
            english = "I'm learning Kannada.",
            kannada = "ನಾನು ಕನ್ನಡ ಕಲೀತಾ ಇದ್ದೀನಿ.",
            roman = "Naanu Kannada kaleetaa iddeeni."
        )
    )

    val lessons = listOf(
        LessonStep(
            id = "lesson_delivery",
            title = "Where are you?",
            subtitle = "Delivery · 3 steps · 2 min",
            durationLabel = "2 min",
            situation = "Delivery",
            baseKannada = "ನಾನು ಗೇಟ್ ಹತ್ರ ಇದ್ದೀನಿ.",
            baseRoman = "Naanu gate hatra iddeeni.",
            baseEnglish = "I'm near the gate.",
            swapOptions = listOf(
                SwapWordOption(
                    label = "Gate",
                    kannada = "ನಾನು ಗೇಟ್ ಹತ್ರ ಇದ್ದೀನಿ.",
                    roman = "Naanu gate hatra iddeeni.",
                    english = "I'm near the gate.",
                    note = "Hatra means \"near\". Swap the landmark and keep the frame."
                ),
                SwapWordOption(
                    label = "Shop",
                    kannada = "ನಾನು ಅಂಗಡಿ ಹತ್ರ ಇದ್ದೀನಿ.",
                    roman = "Naanu angadi hatra iddeeni.",
                    english = "I'm near the shop.",
                    note = "Angadi means \"shop\" — handy for corner landmarks."
                ),
                SwapWordOption(
                    label = "Bus stop",
                    kannada = "ನಾನು ಬಸ್ ಸ್ಟಾಪ್ ಹತ್ರ ಇದ್ದೀನಿ.",
                    roman = "Naanu bus stop hatra iddeeni.",
                    english = "I'm near the bus stop.",
                    note = "English loanwords like \"bus stop\" fit naturally in Bengaluru Kannada."
                )
            ),
            quizPrompt = "A rider asks \"Yellidira?\" (Where are you?). Pick the reply that gives your location.",
            quizChoices = listOf(
                QuizChoice("ನಾನು ಗೇಟ್ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu gate hatra iddeeni.", "I'm near the gate.", true),
                QuizChoice("ಎರಡು ನಿಮಿಷ ವೇಟ್ ಮಾಡಿ.", "Eradu nimisha wait maadi.", "Please wait two minutes.", false),
                QuizChoice("ಎಷ್ಟು ಆಗುತ್ತೆ?", "Eshtu aagutte?", "How much will it be?", false)
            )
        ),
        LessonStep(
            id = "lesson_shop",
            title = "Ask the price",
            subtitle = "At the shop · 3 steps · 2 min",
            durationLabel = "2 min",
            situation = "Shop",
            baseKannada = "ಇದು ಎಷ್ಟು ಆಗುತ್ತೆ?",
            baseRoman = "Idu eshtu aagutte?",
            baseEnglish = "How much does this cost?",
            swapOptions = listOf(
                SwapWordOption(
                    label = "This",
                    kannada = "ಇದು ಎಷ್ಟು ಆಗುತ್ತೆ?",
                    roman = "Idu eshtu aagutte?",
                    english = "How much is this?",
                    note = "Idu = \"this\" when pointing to an item on the counter."
                ),
                SwapWordOption(
                    label = "Coffee",
                    kannada = "ಒಂದು ಕಾಫಿ ಎಷ್ಟು?",
                    roman = "Ondu coffee eshtu?",
                    english = "How much is one coffee?",
                    note = "Drop aagutte for quick counter ordering."
                ),
                SwapWordOption(
                    label = "Total",
                    kannada = "ಎಲ್ಲಾ ಸೇರಿ ಎಷ್ಟು?",
                    roman = "Ellaa seri eshtu?",
                    english = "How much altogether?",
                    note = "Ellaa seri means \"all together\" at checkout."
                )
            ),
            quizPrompt = "You are ready to pay at a darshini counter. How do you ask for the total?",
            quizChoices = listOf(
                QuizChoice("ಎಲ್ಲಾ ಸೇರಿ ಎಷ್ಟು?", "Ellaa seri eshtu?", "How much altogether?", true),
                QuizChoice("ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.", "Ille nillisi.", "Stop right here.", false),
                QuizChoice("ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.", "Naanu horage barteeni.", "I'll come outside.", false)
            )
        ),
        LessonStep(
            id = "lesson_auto",
            title = "Ask to stop here",
            subtitle = "In an auto · 3 steps · 2 min",
            durationLabel = "2 min",
            situation = "Auto",
            baseKannada = "ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.",
            baseRoman = "Ille nillisi.",
            baseEnglish = "Please stop right here.",
            swapOptions = listOf(
                SwapWordOption(
                    label = "Right here",
                    kannada = "ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.",
                    roman = "Ille nillisi.",
                    english = "Please stop right here.",
                    note = "Ille adds emphasis: \"right here\"."
                ),
                SwapWordOption(
                    label = "Left side",
                    kannada = "ಲೆಫ್ಟ್ ಸೈಡ್ ನಿಲ್ಲಿಸಿ.",
                    roman = "Left side nillisi.",
                    english = "Please stop on the left side.",
                    note = "Polite imperative ends in -i (nillisi)."
                ),
                SwapWordOption(
                    label = "Next signal",
                    kannada = "ಮುಂದೆ ಸಿಗ್ನಲ್ ಹತ್ರ ನಿಲ್ಲಿಸಿ.",
                    roman = "Munde signal hatra nillisi.",
                    english = "Stop near the next signal.",
                    note = "Combine munde (ahead) + hatra (near) for clear directions."
                )
            ),
            quizPrompt = "You reached your building gate in an auto. What do you say?",
            quizChoices = listOf(
                QuizChoice("ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.", "Ille nillisi.", "Please stop right here.", true),
                QuizChoice("ಯಾವ ಗೇಟ್?", "Yaava gate?", "Which gate?", false),
                QuizChoice("ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಮಾತಾಡಿ.", "Swalpa nidhaanavaagi maataadi.", "Please speak slowly.", false)
            )
        )
    )

    val priceDrills = listOf(
        PriceDrillItem(70, "ಎಪ್ಪತ್ತು ರೂಪಾಯಿ", "eppattu roopayi", "The shopkeeper said ₹70."),
        PriceDrillItem(50, "ಐವತ್ತು ರೂಪಾಯಿ", "aivattu roopayi", "The shopkeeper said ₹50."),
        PriceDrillItem(40, "ನಲವತ್ತು ರೂಪಾಯಿ", "nalavattu roopayi", "The shopkeeper said ₹40."),
        PriceDrillItem(80, "ಎಂಬತ್ತು ರೂಪಾಯಿ", "embattu roopayi", "The shopkeeper said ₹80."),
        PriceDrillItem(120, "ನೂರಾ ಇಪ್ಪತ್ತು ರೂಪಾಯಿ", "nooraa ippattu roopayi", "The auto meter is ₹120.")
    )

    val supportedLanguages = listOf(
        LanguageOption("kn-IN", "Kannada", "ಕನ್ನಡ"),
        LanguageOption("hi-IN", "Hindi", "हिन्दी"),
        LanguageOption("en-IN", "English (India)", "English"),
        LanguageOption("ta-IN", "Tamil", "தமிழ்"),
        LanguageOption("te-IN", "Telugu", "తెలుగు"),
        LanguageOption("ml-IN", "Malayalam", "മലയാളം"),
        LanguageOption("mr-IN", "Marathi", "मराठी"),
        LanguageOption("bn-IN", "Bengali", "বাংলা"),
        LanguageOption("gu-IN", "Gujarati", "ગુજરાતી"),
        LanguageOption("pa-IN", "Punjabi", "ਪੰਜਾਬੀ"),
        LanguageOption("od-IN", "Odia", "ଓଡ଼ିଆ")
    )

    val bulbulSpeakers = listOf(
        "shubh", "ritu", "kavya", "aditya", "priya", "rohan", "simran", "kavitha", "gokul", "anand"
    )

    fun sampleToolsSchema(): JSONArray = JSONArray().apply {
        put(
            JSONObject().apply {
                put("type", "function")
                put(
                    "function",
                    JSONObject().apply {
                        put("name", "lookup_auto_fare")
                        put("description", "Estimate Bengaluru auto-rickshaw fare between two localities.")
                        put(
                            "parameters",
                            JSONObject().apply {
                                put("type", "object")
                                put(
                                    "properties",
                                    JSONObject().apply {
                                        put("pickup", JSONObject().put("type", "string"))
                                        put("drop", JSONObject().put("type", "string"))
                                    }
                                )
                                put("required", JSONArray().put("pickup").put("drop"))
                            }
                        )
                    }
                )
            }
        )
        put(
            JSONObject().apply {
                put("type", "function")
                put(
                    "function",
                    JSONObject().apply {
                        put("name", "get_bengaluru_weather")
                        put("description", "Return current weather summary for a Bengaluru area.")
                        put(
                            "parameters",
                            JSONObject().apply {
                                put("type", "object")
                                put(
                                    "properties",
                                    JSONObject().apply {
                                        put("area", JSONObject().put("type", "string"))
                                    }
                                )
                                put("required", JSONArray().put("area"))
                            }
                        )
                    }
                )
            }
        )
    }

    fun executeSampleTool(name: String, argumentsJson: String): String {
        val args = runCatching { JSONObject(argumentsJson) }.getOrElse { JSONObject() }
        return when (name) {
            "lookup_auto_fare" -> {
                val pickup = args.optString("pickup", "Indiranagar")
                val drop = args.optString("drop", "Koramangala")
                JSONObject().apply {
                    put("pickup", pickup)
                    put("drop", drop)
                    put("estimated_fare_inr", 115)
                    put("distance_km", 5.8)
                    put("note", "Meter minimum is Rs 30 for first 2 km.")
                }.toString()
            }
            "get_bengaluru_weather" -> {
                val area = args.optString("area", "Bengaluru")
                JSONObject().apply {
                    put("area", area)
                    put("temperature_c", 24)
                    put("condition", "Partly cloudy with a pleasant evening breeze")
                }.toString()
            }
            else -> JSONObject().put("status", "ok").toString()
        }
    }
}
