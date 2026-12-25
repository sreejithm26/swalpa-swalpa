package com.sarvam.prototype.data

import org.json.JSONArray
import org.json.JSONObject

data class LessonStep(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val situation: String,
    val stageTitle: String = "Everyday Essentials",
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

    val situations = listOf("Delivery", "Auto", "Cab", "Bus", "Buying", "Travelling")

    fun headingForSituation(situation: String): String = when (situation) {
        "Delivery" -> "Where to meet"
        "Auto" -> "Auto rides"
        "Cab" -> "Cab pickup"
        "Bus" -> "Bus travel"
        "Buying" -> "At the counter"
        "Travelling" -> "Getting around"
        else -> "Quick phrases"
    }

    fun youMightHearFor(situation: String): SavedPhrase = when (situation) {
        "Auto" -> SavedPhrase("ymh_auto", "Auto", "Where do you want to go?", "ಎಲ್ಲಿಗೆ ಹೋಗಬೇಕು?", "Ellige hogabeku?")
        "Cab" -> SavedPhrase("ymh_cab", "Cab", "Share the OTP please.", "ಓಟಿಪಿ ಹೇಳಿ.", "OTP heli.")
        "Bus" -> SavedPhrase("ymh_bus", "Bus", "Where are you getting down?", "ಎಲ್ಲಿ ಇಳಿತೀರಾ?", "Elli iliteeraa?")
        "Buying" -> SavedPhrase("ymh_buy", "Buying", "Do you need a bag?", "ಬ್ಯಾಗ್ ಬೇಕಾ?", "Bag bekaa?")
        "Travelling" -> SavedPhrase("ymh_travel", "Travelling", "Go straight and turn left.", "ನೇರ ಹೋಗಿ ಲೆಫ್ಟ್ ತಗೊಳ್ಳಿ.", "Nera hogi left thagolli.")
        else -> SavedPhrase("ymh_delivery", "Delivery", "Where are you?", "ಎಲ್ಲಿದ್ದೀರಾ?", "Yellidira?")
    }

    val defaultSavedPhrases = listOf(
        // Delivery
        SavedPhrase("p_gate2", "Delivery", "I'm near Gate 2.", "ನಾನು ಗೇಟ್ ಎರಡರ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu gate eradara hatra iddeeni."),
        SavedPhrase("p_come_out", "Delivery", "I'll come outside.", "ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.", "Naanu horage barteeni."),
        SavedPhrase("p_two_min", "Delivery", "Please wait two minutes.", "ಎರಡು ನಿಮಿಷ ವೇಟ್ ಮಾಡಿ.", "Eradu nimisha wait maadi."),
        SavedPhrase("p_which_gate", "Delivery", "Which gate?", "ಯಾವ ಗೇಟ್?", "Yaava gate?"),
        // Auto
        SavedPhrase("p_stop_here", "Auto", "Please stop right here.", "ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.", "Ille nillisi."),
        SavedPhrase("p_take_left", "Auto", "Take a left ahead.", "ಮುಂದೆ ಲೆಫ್ಟ್ ತಗೊಳ್ಳಿ.", "Munde left thagolli."),
        SavedPhrase("p_take_right", "Auto", "Take a right ahead.", "ಮುಂದೆ ರೈಟ್ ತಗೊಳ್ಳಿ.", "Munde right thagolli."),
        SavedPhrase("p_by_meter", "Auto", "Please put the meter.", "ಮೀಟರ್ ಹಾಕಿ.", "Meter haaki."),
        // Cab
        SavedPhrase("p_cab_pin", "Cab", "I'm at the pickup pin.", "ನಾನು ಪಿಕಪ್ ಪಾಯಿಂಟ್ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu pickup point hatra iddeeni."),
        SavedPhrase("p_cab_ac", "Cab", "Please turn on the AC.", "ಸ್ವಲ್ಪ ಎಸಿ ಹಾಕಿ.", "Swalpa AC haaki."),
        SavedPhrase("p_cab_wait", "Cab", "I'm coming in one minute.", "ಒಂದು ನಿಮಿಷದಲ್ಲಿ ಬರ್ತೀನಿ.", "Ondu nimishadalli barteeni."),
        // Bus
        SavedPhrase("p_bus_go", "Bus", "Does this bus go to Majestic?", "ಈ ಬಸ್ ಮೆಜೆಸ್ಟಿಕ್‌ಗೆ ಹೋಗುತ್ತಾ?", "Ee bus Majestic-ge hoguttaa?"),
        SavedPhrase("p_bus_ticket", "Bus", "One ticket to Indiranagar.", "ಇಂದಿರಾನಗರಕ್ಕೆ ಒಂದು ಟಿಕೆಟ್ ಕೊಡಿ.", "Indiranagarakke ondu ticket kodi."),
        SavedPhrase("p_bus_stop", "Bus", "Tell me when the stop comes.", "ಸ್ಟಾಪ್ ಬಂದಾಗ ಹೇಳಿ.", "Stop bandaaga heli."),
        // Buying
        SavedPhrase("p_how_much", "Buying", "How much is this?", "ಇದು ಎಷ್ಟು?", "Idu eshtu?"),
        SavedPhrase("p_one_bag", "Buying", "Give me one bag please.", "ಒಂದು ಬ್ಯಾಗ್ ಕೊಡಿ.", "Ondu bag kodi."),
        SavedPhrase("p_upi", "Buying", "Can I pay by UPI?", "ಯುಪಿಐ ಮಾಡಬಹುದಾ?", "UPI maadabahudaa?"),
        SavedPhrase("p_less_sugar", "Buying", "One coffee, less sugar.", "ಒಂದು ಕಾಫಿ, ಸಕ್ಕರೆ ಕಡಿಮೆ.", "Ondu coffee, sakkare kadime."),
        // Travelling
        SavedPhrase("p_where_metro", "Travelling", "Where is the metro station?", "ಮೆಟ್ರೋ ಸ್ಟೇಷನ್ ಎಲ್ಲಿದೆ?", "Metro station ellide?"),
        SavedPhrase("p_how_far", "Travelling", "How far is it from here?", "ಇಲ್ಲಿಂದ ಎಷ್ಟು ದೂರ?", "Illinda eshtu doora?"),
        SavedPhrase("p_help_lost", "Travelling", "Could you help me with directions?", "ಸ್ವಲ್ಪ ದಾರಿ ತೋರಿಸ್ತೀರಾ?", "Swalpa daari toristeeraa?")
    )

    val askAgainPhrases = listOf(
        SavedPhrase("ask_slow", "Help", "Please speak slowly.", "ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಮಾತಾಡಿ.", "Swalpa nidhaanavaagi maataadi."),
        SavedPhrase("ask_again", "Help", "Please say it again.", "ಇನ್ನೊಂದು ಸಲ ಹೇಳಿ.", "Innondu sala heli."),
        SavedPhrase("ask_not_understood", "Help", "I didn't understand.", "ನನಗೆ ಅರ್ಥ ಆಗ್ಲಿಲ್ಲ.", "Nanage artha aaglilla."),
        SavedPhrase("ask_learning", "Help", "I'm learning Kannada.", "ನಾನು ಕನ್ನಡ ಕಲೀತಾ ಇದ್ದೀನಿ.", "Naanu Kannada kaleetaa iddeeni.")
    )

    val lessons = listOf(
        LessonStep(
            id = "lesson_basics",
            title = "First words & slow down",
            subtitle = "Basics · Start here · 2 min",
            durationLabel = "2 min",
            situation = "Basics",
            stageTitle = "Stage 1 · Day 1 Survival",
            baseKannada = "ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಮಾತಾಡಿ.",
            baseRoman = "Swalpa nidhaanavaagi maataadi.",
            baseEnglish = "Please speak slowly.",
            swapOptions = listOf(
                SwapWordOption("Slow down", "ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಮಾತಾಡಿ.", "Swalpa nidhaanavaagi maataadi.", "Please speak slowly.", "Your best rescue phrase in any conversation!"),
                SwapWordOption("Say again", "ಇನ್ನೊಂದು ಸಲ ಹೇಳಿ.", "Innondu sala heli.", "Please say it again.", "Innondu sala = \"one more time\", heli = \"say\"."),
                SwapWordOption("I'm learning", "ನಾನು ಕನ್ನಡ ಕಲೀತಾ ಇದ್ದೀನಿ.", "Naanu Kannada kaleetaa iddeeni.", "I'm learning Kannada.", "People smile and slow down right away when you say this.")
            ),
            quizPrompt = "Someone speaks Kannada too fast for you. What do you say politely?",
            quizChoices = listOf(
                QuizChoice("ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಮಾತಾಡಿ.", "Swalpa nidhaanavaagi maataadi.", "Please speak slowly.", true),
                QuizChoice("ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.", "Ille nillisi.", "Please stop right here.", false),
                QuizChoice("ಎಷ್ಟು ಆಗುತ್ತೆ?", "Eshtu aagutte?", "How much will it be?", false)
            )
        ),
        LessonStep(
            id = "lesson_delivery",
            title = "Where are you?",
            subtitle = "Delivery · 3 steps · 2 min",
            durationLabel = "2 min",
            situation = "Delivery",
            stageTitle = "Stage 1 · Day 1 Survival",
            baseKannada = "ನಾನು ಗೇಟ್ ಹತ್ರ ಇದ್ದೀನಿ.",
            baseRoman = "Naanu gate hatra iddeeni.",
            baseEnglish = "I'm near the gate.",
            swapOptions = listOf(
                SwapWordOption("Gate", "ನಾನು ಗೇಟ್ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu gate hatra iddeeni.", "I'm near the gate.", "Hatra means \"near\". Swap the landmark and keep the frame."),
                SwapWordOption("Shop", "ನಾನು ಅಂಗಡಿ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu angadi hatra iddeeni.", "I'm near the shop.", "Angadi means \"shop\" — handy for corner landmarks."),
                SwapWordOption("Bus stop", "ನಾನು ಬಸ್ ಸ್ಟಾಪ್ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu bus stop hatra iddeeni.", "I'm near the bus stop.", "English loanwords like \"bus stop\" fit naturally in Bengaluru Kannada.")
            ),
            quizPrompt = "A rider asks \"Yellidira?\" (Where are you?). Pick the reply that gives your location.",
            quizChoices = listOf(
                QuizChoice("ನಾನು ಗೇಟ್ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu gate hatra iddeeni.", "I'm near the gate.", true),
                QuizChoice("ಎರಡು ನಿಮಿಷ ವೇಟ್ ಮಾಡಿ.", "Eradu nimisha wait maadi.", "Please wait two minutes.", false),
                QuizChoice("ಎಷ್ಟು ಆಗುತ್ತೆ?", "Eshtu aagutte?", "How much will it be?", false)
            )
        ),
        LessonStep(
            id = "lesson_auto",
            title = "Ask to stop here",
            subtitle = "Auto · 3 steps · 2 min",
            durationLabel = "2 min",
            situation = "Auto",
            stageTitle = "Stage 2 · Getting Around",
            baseKannada = "ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.",
            baseRoman = "Ille nillisi.",
            baseEnglish = "Please stop right here.",
            swapOptions = listOf(
                SwapWordOption("Right here", "ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.", "Ille nillisi.", "Please stop right here.", "Ille adds emphasis: \"right here\"."),
                SwapWordOption("Left side", "ಲೆಫ್ಟ್ ಸೈಡ್ ನಿಲ್ಲಿಸಿ.", "Left side nillisi.", "Please stop on the left side.", "Polite imperative ends in -i (nillisi)."),
                SwapWordOption("Next signal", "ಮುಂದೆ ಸಿಗ್ನಲ್ ಹತ್ರ ನಿಲ್ಲಿಸಿ.", "Munde signal hatra nillisi.", "Stop near the next signal.", "Combine munde (ahead) + hatra (near) for clear directions.")
            ),
            quizPrompt = "You reached your building gate in an auto. What do you say?",
            quizChoices = listOf(
                QuizChoice("ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.", "Ille nillisi.", "Please stop right here.", true),
                QuizChoice("ಯಾವ ಗೇಟ್?", "Yaava gate?", "Which gate?", false),
                QuizChoice("ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಮಾತಾಡಿ.", "Swalpa nidhaanavaagi maataadi.", "Please speak slowly.", false)
            )
        ),
        LessonStep(
            id = "lesson_cab",
            title = "Cab pickup & AC",
            subtitle = "Cab · 3 steps · 2 min",
            durationLabel = "2 min",
            situation = "Cab",
            stageTitle = "Stage 2 · Getting Around",
            baseKannada = "ಸ್ವಲ್ಪ ಎಸಿ ಹಾಕಿ.",
            baseRoman = "Swalpa AC haaki.",
            baseEnglish = "Please turn on the AC.",
            swapOptions = listOf(
                SwapWordOption("Turn on AC", "ಸ್ವಲ್ಪ ಎಸಿ ಹಾಕಿ.", "Swalpa AC haaki.", "Please turn on the AC.", "Swalpa softens any request like \"a bit / please\"."),
                SwapWordOption("At pickup pin", "ನಾನು ಪಿಕಪ್ ಪಾಯಿಂಟ್ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu pickup point hatra iddeeni.", "I'm at the pickup point.", "Same hatra iddeeni frame from Delivery!"),
                SwapWordOption("Go slowly", "ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಹೋಗಿ.", "Swalpa nidhaanavaagi hogi.", "Please drive slowly.", "Hogi means \"go\" politely.")
            ),
            quizPrompt = "Your cab driver calls asking where you are standing. Pick the best reply.",
            quizChoices = listOf(
                QuizChoice("ನಾನು ಪಿಕಪ್ ಪಾಯಿಂಟ್ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu pickup point hatra iddeeni.", "I'm at the pickup point.", true),
                QuizChoice("ಒಂದು ಟಿಕೆಟ್ ಕೊಡಿ.", "Ondu ticket kodi.", "Give me one ticket.", false),
                QuizChoice("ಇದು ಎಷ್ಟು?", "Idu eshtu?", "How much is this?", false)
            )
        ),
        LessonStep(
            id = "lesson_bus",
            title = "Ask the bus route",
            subtitle = "Bus · 3 steps · 2 min",
            durationLabel = "2 min",
            situation = "Bus",
            stageTitle = "Stage 2 · Getting Around",
            baseKannada = "ಈ ಬಸ್ ಮೆಜೆಸ್ಟಿಕ್‌ಗೆ ಹೋಗುತ್ತಾ?",
            baseRoman = "Ee bus Majestic-ge hoguttaa?",
            baseEnglish = "Does this bus go to Majestic?",
            swapOptions = listOf(
                SwapWordOption("Majestic", "ಈ ಬಸ್ ಮೆಜೆಸ್ಟಿಕ್‌ಗೆ ಹೋಗುತ್ತಾ?", "Ee bus Majestic-ge hoguttaa?", "Does this bus go to Majestic?", "Add -ge / -kke after any place name + hoguttaa?"),
                SwapWordOption("Indiranagar", "ಈ ಬಸ್ ಇಂದಿರಾನಗರಕ್ಕೆ ಹೋಗುತ್ತಾ?", "Ee bus Indiranagarakke hoguttaa?", "Does this bus go to Indiranagar?", "Just swap the destination name!"),
                SwapWordOption("Tell me stop", "ಸ್ಟಾಪ್ ಬಂದಾಗ ಹೇಳಿ.", "Stop bandaaga heli.", "Tell me when the stop comes.", "Bandaaga = \"when it arrives\", heli = \"tell me\".")
            ),
            quizPrompt = "You want one BMTC ticket to Indiranagar. What do you tell the conductor?",
            quizChoices = listOf(
                QuizChoice("ಇಂದಿರಾನಗರಕ್ಕೆ ಒಂದು ಟಿಕೆಟ್ ಕೊಡಿ.", "Indiranagarakke ondu ticket kodi.", "One ticket to Indiranagar please.", true),
                QuizChoice("ಮೀಟರ್ ಹಾಕಿ.", "Meter haaki.", "Please put the meter.", false),
                QuizChoice("ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.", "Naanu horage barteeni.", "I'll come outside.", false)
            )
        ),
        LessonStep(
            id = "lesson_buying",
            title = "Ask the price & pay",
            subtitle = "Buying · 3 steps · 2 min",
            durationLabel = "2 min",
            situation = "Buying",
            stageTitle = "Stage 3 · Shops & City Life",
            baseKannada = "ಇದು ಎಷ್ಟು ಆಗುತ್ತೆ?",
            baseRoman = "Idu eshtu aagutte?",
            baseEnglish = "How much does this cost?",
            swapOptions = listOf(
                SwapWordOption("This", "ಇದು ಎಷ್ಟು ಆಗುತ್ತೆ?", "Idu eshtu aagutte?", "How much is this?", "Idu = \"this\" when pointing to an item on the counter."),
                SwapWordOption("Coffee", "ಒಂದು ಕಾಫಿ ಎಷ್ಟು?", "Ondu coffee eshtu?", "How much is one coffee?", "Drop aagutte for quick counter ordering."),
                SwapWordOption("UPI", "ಯುಪಿಐ ಮಾಡಬಹುದಾ?", "UPI maadabahudaa?", "Can I pay by UPI?", "Maadabahudaa means \"can I do?\".")
            ),
            quizPrompt = "You are ready to pay at a darshini counter. How do you ask if UPI works?",
            quizChoices = listOf(
                QuizChoice("ಯುಪಿಐ ಮಾಡಬಹುದಾ?", "UPI maadabahudaa?", "Can I pay by UPI?", true),
                QuizChoice("ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.", "Ille nillisi.", "Stop right here.", false),
                QuizChoice("ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.", "Naanu horage barteeni.", "I'll come outside.", false)
            )
        ),
        LessonStep(
            id = "lesson_travelling",
            title = "Find the metro",
            subtitle = "Travelling · 3 steps · 2 min",
            durationLabel = "2 min",
            situation = "Travelling",
            stageTitle = "Stage 3 · Shops & City Life",
            baseKannada = "ಮೆಟ್ರೋ ಸ್ಟೇಷನ್ ಎಲ್ಲಿದೆ?",
            baseRoman = "Metro station ellide?",
            baseEnglish = "Where is the metro station?",
            swapOptions = listOf(
                SwapWordOption("Metro", "ಮೆಟ್ರೋ ಸ್ಟೇಷನ್ ಎಲ್ಲಿದೆ?", "Metro station ellide?", "Where is the metro station?", "Ellide means \"where is it?\" for any place."),
                SwapWordOption("Bus stand", "ಬಸ್ ಸ್ಟ್ಯಾಂಡ್ ಎಲ್ಲಿದೆ?", "Bus stand ellide?", "Where is the bus stand?", "Swap the landmark before ellide!"),
                SwapWordOption("How far", "ಇಲ್ಲಿಂದ ಎಷ್ಟು ದೂರ?", "Illinda eshtu doora?", "How far is it from here?", "Illinda = from here, doora = far.")
            ),
            quizPrompt = "You walked out of a shop and need the nearest metro. What do you ask?",
            quizChoices = listOf(
                QuizChoice("ಮೆಟ್ರೋ ಸ್ಟೇಷನ್ ಎಲ್ಲಿದೆ?", "Metro station ellide?", "Where is the metro station?", true),
                QuizChoice("ಒಂದು ಬ್ಯಾಗ್ ಕೊಡಿ.", "Ondu bag kodi.", "Give me one bag.", false),
                QuizChoice("ಸ್ವಲ್ಪ ಎಸಿ ಹಾಕಿ.", "Swalpa AC haaki.", "Turn on the AC.", false)
            )
        )
    )

    val roleplayScenarios = listOf(
        RoleplayScenario(
            id = "sim_delivery",
            situation = "Delivery",
            title = "Delivery rider",
            subtitle = "Two turns · Arrange a pickup at your gate",
            briefDescription = "You're near Gate 2. Tell the rider where you are and agree to come outside.",
            turn1PromptKannada = "ನಮಸ್ಕಾರ ಸರ್, ಆರ್ಡರ್ ತಗೊಂಡು ಬಂದಿದ್ದೀನಿ. ನೀವು ಎಲ್ಲಿದ್ದೀರಾ?",
            turn1PromptEnglish = "Namaskara sir, I brought your order. Where are you?",
            turn1Goal = "Tell the rider you're near Gate 2.",
            turn1HintKannada = "ನಾನು ಗೇಟ್ ಎರಡರ ಹತ್ರ ಇದ್ದೀನಿ.",
            turn1HintRoman = "Naanu gate eradara hatra iddeeni.",
            turn1HintEnglish = "I'm near Gate 2.",
            turn1DefaultSummary = "You said Gate 2.",
            turn2UnderstoodLabel = "Gate 2 understood",
            turn2PromptKannada = "ಸರ್ ಒಳಗೆ ಬರೋಕೆ ಆಗ್ತಿಲ್ಲ, ಗೇಟ್ ಹತ್ರ ಬರ್ತೀರಾ?",
            turn2Goal = "The rider can't come inside.\nWhat would you say next?",
            turn2HintKannada = "ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.",
            turn2HintRoman = "Naanu horage barteeni.",
            turn2HintEnglish = "I'll come outside.",
            reviewHeadline = "Pickup arranged!",
            reviewTrySayingRoman = "Naanu horage bartini.",
            reviewTrySayingKannada = "ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.",
            reviewTrySayingEnglish = "I'll come outside."
        ),
        RoleplayScenario(
            id = "sim_auto",
            situation = "Auto",
            title = "Auto & Cab Ride",
            subtitle = "Two turns · Confirm drop & ask to stop",
            briefDescription = "Tell the driver where to drop you and ask them to stop near the next left.",
            turn1PromptKannada = "ನಮಸ್ಕಾರ, ಎಲ್ಲಿಗೆ ಹೋಗಬೇಕು?",
            turn1PromptEnglish = "Namaskara, where do you want to go?",
            turn1Goal = "Tell the driver you're going near Indiranagar metro.",
            turn1HintKannada = "ಇಂದಿರಾನಗರ ಮೆಟ್ರೋ ಹತ್ರ ಹೋಗಬೇಕು.",
            turn1HintRoman = "Indiranagar metro hatra hogabeku.",
            turn1HintEnglish = "Need to go near Indiranagar metro.",
            turn1DefaultSummary = "You gave the drop point.",
            turn2UnderstoodLabel = "Destination understood",
            turn2PromptKannada = "ಸರಿ, ಮುಂದೆ ಎಲ್ಲಿ ನಿಲ್ಲಿಸಬೇಕು?",
            turn2Goal = "You reached your turn.\nAsk the driver to stop right here.",
            turn2HintKannada = "ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.",
            turn2HintRoman = "Ille nillisi.",
            turn2HintEnglish = "Please stop right here.",
            reviewHeadline = "Smooth ride!",
            reviewTrySayingRoman = "Ille nillisi.",
            reviewTrySayingKannada = "ಇಲ್ಲೇ ನಿಲ್ಲಿಸಿ.",
            reviewTrySayingEnglish = "Please stop right here."
        ),
        RoleplayScenario(
            id = "sim_bus",
            situation = "Bus",
            title = "BMTC Bus Ticket",
            subtitle = "Two turns · Confirm route & buy ticket",
            briefDescription = "Check if the bus goes to Indiranagar and ask the conductor for one ticket.",
            turn1PromptKannada = "ಹತ್ತಿ ಬೇಗ, ಎಲ್ಲಿಗೆ ಹೋಗಬೇಕು?",
            turn1PromptEnglish = "Board quickly, where are you going?",
            turn1Goal = "Ask for one ticket to Indiranagar.",
            turn1HintKannada = "ಇಂದಿರಾನಗರಕ್ಕೆ ಒಂದು ಟಿಕೆಟ್ ಕೊಡಿ.",
            turn1HintRoman = "Indiranagarakke ondu ticket kodi.",
            turn1HintEnglish = "One ticket to Indiranagar please.",
            turn1DefaultSummary = "You asked for 1 ticket.",
            turn2UnderstoodLabel = "Ticket issued",
            turn2PromptKannada = "ಸರಿ, ಸ್ಟಾಪ್ ಹತ್ರ ಬಂದಾಗ ಹೇಳ್ಬೇಕಾ?",
            turn2Goal = "Ask the conductor to tell you when your stop arrives.",
            turn2HintKannada = "ಸ್ಟಾಪ್ ಬಂದಾಗ ಹೇಳಿ.",
            turn2HintRoman = "Stop bandaaga heli.",
            turn2HintEnglish = "Tell me when the stop comes.",
            reviewHeadline = "Ticket sorted!",
            reviewTrySayingRoman = "Stop bandaaga heli.",
            reviewTrySayingKannada = "ಸ್ಟಾಪ್ ಬಂದಾಗ ಹೇಳಿ.",
            reviewTrySayingEnglish = "Tell me when the stop comes."
        ),
        RoleplayScenario(
            id = "sim_buying",
            situation = "Buying",
            title = "Darshini Counter",
            subtitle = "Two turns · Order coffee & pay by UPI",
            briefDescription = "Order a filter coffee with less sugar and ask to pay using UPI.",
            turn1PromptKannada = "ಏನು ಬೇಕು ಸರ್?",
            turn1PromptEnglish = "What would you like sir?",
            turn1Goal = "Order one coffee with less sugar.",
            turn1HintKannada = "ಒಂದು ಕಾಫಿ, ಸಕ್ಕರೆ ಕಡಿಮೆ.",
            turn1HintRoman = "Ondu coffee, sakkare kadime.",
            turn1HintEnglish = "One coffee, less sugar.",
            turn1DefaultSummary = "You ordered coffee.",
            turn2UnderstoodLabel = "Order noted",
            turn2PromptKannada = "ಆಯ್ತು, ಇಪ್ಪತ್ತು ರೂಪಾಯಿ ಆಗುತ್ತೆ.",
            turn2Goal = "Ask if you can pay using UPI.",
            turn2HintKannada = "ಯುಪಿಐ ಮಾಡಬಹುದಾ?",
            turn2HintRoman = "UPI maadabahudaa?",
            turn2HintEnglish = "Can I pay by UPI?",
            reviewHeadline = "Order paid!",
            reviewTrySayingRoman = "UPI maadabahudaa?",
            reviewTrySayingKannada = "ಯುಪಿಐ ಮಾಡಬಹುದಾ?",
            reviewTrySayingEnglish = "Can I pay by UPI?"
        )
    )

    val variationDrills = listOf(
        VariationDrill(
            id = "var_bus_stop",
            situation = "Delivery",
            title = "A different pickup",
            promptInstruction = "You're near the bus stop this time.\nListen to the rider, then answer.",
            audioKannada = "ನಮಸ್ಕಾರ, ನಾನು ಗೇಟ್ ಹತ್ರ ಇದ್ದೀನಿ. ನೀವು ಎಲ್ಲಿದ್ದೀರಾ?",
            audioRoman = "Namaskara, naanu gate hatra iddeeni. Neevu ellidira?",
            audioEnglish = "Hello, I'm near the gate. Where are you?",
            patternHint = "Pattern: Naanu <landmark> hatra iddeeni. Swap 'gate' with 'bus stop'!",
            suggestedReplyKannada = "ನಾನು ಬಸ್ ಸ್ಟಾಪ್ ಹತ್ರ ಇದ್ದೀನಿ.",
            suggestedReplyRoman = "Naanu bus stop hatra iddeeni.",
            suggestedReplyEnglish = "I'm near the bus stop."
        ),
        VariationDrill(
            id = "var_auto_signal",
            situation = "Auto",
            title = "Stop near the signal",
            promptInstruction = "The auto is crossing a busy junction.\nListen, then tell the driver to stop near the signal.",
            audioKannada = "ಎಲ್ಲಿ ನಿಲ್ಲಿಸಬೇಕು ಸರ್?",
            audioRoman = "Elli nillisabeku sir?",
            audioEnglish = "Where should I stop sir?",
            patternHint = "Pattern: Munde <landmark> hatra nillisi. (Stop near the landmark ahead.)",
            suggestedReplyKannada = "ಮುಂದೆ ಸಿಗ್ನಲ್ ಹತ್ರ ನಿಲ್ಲಿಸಿ.",
            suggestedReplyRoman = "Munde signal hatra nillisi.",
            suggestedReplyEnglish = "Stop near the next signal."
        ),
        VariationDrill(
            id = "var_shop_total",
            situation = "Buying",
            title = "Ask the total bill",
            promptInstruction = "You picked up snacks and a bottle of water.\nListen to the shopkeeper, then ask for the total.",
            audioKannada = "ಇನ್ನೇನು ಬೇಕಾ?",
            audioRoman = "Innenu bekaa?",
            audioEnglish = "Do you need anything else?",
            patternHint = "Pattern: Ellaa seri eshtu? (How much altogether?)",
            suggestedReplyKannada = "ಎಲ್ಲಾ ಸೇರಿ ಎಷ್ಟು?",
            suggestedReplyRoman = "Ellaa seri eshtu?",
            suggestedReplyEnglish = "How much altogether?"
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
