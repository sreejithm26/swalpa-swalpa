package com.sarvam.prototype.data

// An extra lesson shares a stop with the situation where the new words are useful.
private fun words(
    id: String, title: String, topic: String, note: String,
    question: String, answer: String, vararg words: String
): LessonStep {
    val choices = words.map { line ->
        val (kn, roman, english) = line.split('|')
        SwapWordOption(english, kn, roman, english, note)
    }
    return lesson(id, title, topic, question, answer, *choices.toTypedArray())
}

private val essentials = mapOf(
    "trail_greetings" to words("polite", "Be polite", "Basics",
        "Use neevu with someone you’ve just met. Dayavittu makes requests polite.",
        "Which word can you add to a request to mean please?", "Please",
        "ನೀವು|Neevu|You (respectful)", "ದಯವಿಟ್ಟು|Dayavittu|Please",
        "ಕ್ಷಮಿಸಿ|Kshamisi|Excuse me", "ಧನ್ಯವಾದ|Dhanyavaada|Thank you"),
    "lesson_delivery" to words("zero_five", "Count to 5", "Counting",
        "Count aloud from zero to five. With objects, the number comes first, as in eradu ticket.",
        "Your gate number is 4. Which word should you use?", "Four",
        "ಸೊನ್ನೆ|Sonne|Zero", "ಒಂದು|Ondu|One", "ಎರಡು|Eradu|Two",
        "ಮೂರು|Mooru|Three", "ನಾಲ್ಕು|Naalku|Four", "ಐದು|Aidu|Five"),
    "trail_breakfast" to words("six_ten", "Count to 10", "Counting",
        "Count from six to ten. Entu idli means eight idlis.",
        "You need eight idlis. Which number comes before idli?", "Eight",
        "ಆರು|Aaru|Six", "ಏಳು|Elu|Seven", "ಎಂಟು|Entu|Eight", "ಒಂಬತ್ತು|Ombattu|Nine", "ಹತ್ತು|Hattu|Ten"),
    "trail_coffee" to words("amount", "How much?", "Basics",
        "These short words work at a café or market. Swalpa also softens a request.",
        "Ask for less sugar. Which word means less?", "Less",
        "ಸ್ವಲ್ಪ|Swalpa|A little", "ಜಾಸ್ತಿ|Jaasti|More", "ಕಡಿಮೆ|Kadime|Less", "ಸಾಕು|Saaku|Enough"),
    "lesson_buying" to words("rupees", "Rupees", "Money",
        "Roopaayi means rupee or rupees. The price comes first. Aidu roopaayi is five rupees.",
        "A vendor says the total is fifty rupees. Which price did you hear?", "₹50",
        "ಹತ್ತು ರೂಪಾಯಿ|Hattu roopaayi|₹10", "ಇಪ್ಪತ್ತು ರೂಪಾಯಿ|Ippattu roopaayi|₹20",
        "ಐವತ್ತು ರೂಪಾಯಿ|Aivattu roopaayi|₹50", "ನೂರು ರೂಪಾಯಿ|Nooru roopaayi|₹100"),
    "trail_flowers" to words("eleven", "11 to 15", "Counting",
        "Learn the teens as whole words. Listen for the difference between twelve and fourteen.",
        "You want a dozen roses. What number is a dozen?", "Twelve",
        "ಹನ್ನೊಂದು|Hannondu|Eleven", "ಹನ್ನೆರಡು|Hanneradu|Twelve", "ಹದಿಮೂರು|Hadimooru|Thirteen",
        "ಹದಿನಾಲ್ಕು|Hadinaalku|Fourteen", "ಹದಿನೈದು|Hadinaidu|Fifteen"),
    "trail_weight" to words("sixteen", "16 to 20", "Counting",
        "Practise these in order. Ippattu is twenty, the start of the next group.",
        "Which number is one less than twenty?", "Nineteen",
        "ಹದಿನಾರು|Hadinaaru|Sixteen", "ಹದಿನೇಳು|Hadinelu|Seventeen", "ಹದಿನೆಂಟು|Hadinentu|Eighteen",
        "ಹತ್ತೊಂಬತ್ತು|Hattombattu|Nineteen", "ಇಪ್ಪತ್ತು|Ippattu|Twenty"),
    "trail_bag" to words("bargain", "Bargaining", "Money",
        "Ask gently with swalpa. Use beda to decline when the price is too high.",
        "The price is high. Ask the seller to bring it down a little.", "Please reduce it a little.",
        "ತುಂಬಾ ಜಾಸ್ತಿ.|Tumbaa jaasti.|That’s too much.",
        "ಸ್ವಲ್ಪ ಕಡಿಮೆ ಮಾಡಿ.|Swalpa kadime maadi.|Please reduce it a little.",
        "ಬೇಡ, ಧನ್ಯವಾದ.|Beda, dhanyavaada.|No, thank you."),
    "lesson_bus" to words("tens", "Tens", "Counting",
        "Say the tens aloud. Compare mooru (three) with moovattu (thirty).",
        "A conductor asks for forty rupees. Which number means forty?", "Forty",
        "ಮೂವತ್ತು|Moovattu|Thirty", "ನಲವತ್ತು|Nalavattu|Forty", "ಐವತ್ತು|Aivattu|Fifty", "ಅರವತ್ತು|Aravattu|Sixty"),
    "trail_tickets" to words("hundred", "Up to 100", "Counting",
        "Listen for the ending -vattu in the tens. Nooru means a hundred.",
        "Which number means eighty?", "Eighty",
        "ಎಪ್ಪತ್ತು|Eppattu|Seventy", "ಎಂಬತ್ತು|Embattu|Eighty", "ತೊಂಬತ್ತು|Tombattu|Ninety", "ನೂರು|Nooru|One hundred"),
    "trail_stop" to words("change", "Get change", "Money",
        "Chillare is loose change. Baaki is what’s left or owed.",
        "You paid ₹50 for a ₹40 ticket. Ask for the remaining ₹10.", "Please give me ₹10 back.",
        "ಚಿಲ್ಲರೆ ಇದೆಯಾ?|Chillare ideyaa?|Do you have change?",
        "ನನ್ನ ಹತ್ರ ಚಿಲ್ಲರೆ ಇಲ್ಲ.|Nanna hatra chillare illa.|I don’t have change.",
        "ಬಾಕಿ ಹತ್ತು ರೂಪಾಯಿ ಕೊಡಿ.|Baaki hattu roopaayi kodi.|Please give me ₹10 back."),
    "trail_meter" to words("fares", "Read fares", "Money",
        "In ippattaidu, twenty joins five. In noora aivattu, a hundred joins fifty.",
        "The meter reads ₹150. Which fare is correct?", "₹150",
        "ಇಪ್ಪತ್ತೈದು ರೂಪಾಯಿ|Ippattaidu roopaayi|₹25", "ನಲವತ್ತೈದು ರೂಪಾಯಿ|Nalavattaidu roopaayi|₹45",
        "ನೂರ ಐವತ್ತು ರೂಪಾಯಿ|Noora aivattu roopaayi|₹150", "ಇನ್ನೂರು ರೂಪಾಯಿ|Innooru roopaayi|₹200"),
    "trail_turns" to words("directions", "Near and far", "Basics",
        "Hatra is common in conversation. Use dura or doora for distance.",
        "A friend is across the street. Which word means opposite?", "Opposite",
        "ಹತ್ರ|Hatra|Near", "ದೂರ|Doora|Far", "ಎದುರು|Eduru|Opposite", "ಹಿಂದೆ|Hinde|Behind"),
    "lesson_auto" to words("payment", "Ways to pay", "Money",
        "Nagadu means cash. Many Bengaluru speakers also say cash and UPI.",
        "You’ve already paid. What do you say?", "I’ve paid.",
        "ನಾನು ಹಣ ಕೊಟ್ಟಿದ್ದೀನಿ.|Naanu hana kottiddeeni.|I’ve paid.",
        "ನಗದು ಕೊಡಬಹುದಾ?|Nagadu kodabahudaa?|Can I pay in cash?",
        "ಯುಪಿಐ ಮಾಡಬಹುದಾ?|UPI maadabahudaa?|Can I pay by UPI?"),
    "trail_which" to words("ask", "Questions", "Basics",
        "Yaava goes before a noun. Yaava angadi means which shop.",
        "Which question word asks about a time?", "When?",
        "ಯಾರು?|Yaaru?|Who?", "ಏನು?|Enu?|What?", "ಎಲ್ಲಿ?|Elli?|Where?",
        "ಯಾವಾಗ?|Yaavaaga?|When?", "ಯಾಕೆ?|Yaake?|Why?", "ಹೇಗೆ?|Hege?|How?"),
    "trail_wait" to words("time", "Tell time", "Basics",
        "Gante is an hour or o’clock. Add -ge to say at a particular time.",
        "You plan to meet at six. Which phrase fits?", "At six o’clock",
        "ಐದು ಗಂಟೆಗೆ|Aidu gantege|At five o’clock", "ಆರು ಗಂಟೆಗೆ|Aaru gantege|At six o’clock",
        "ಆರು ನಿಮಿಷ|Aaru nimisha|Six minutes"),
    "trail_arrival" to words("slang_hello", "Friend talk", "Slang",
        "These are casual expressions for close friends. With strangers, use namaskaara and hegiddeeraa.",
        "A close friend asks what’s up. What might they say?", "What’s up?",
        "ಏನ್ ಸಮಾಚಾರ?|En samaachaara?|What’s up?", "ಮಗಾ|Magaa|Buddy", "ಏನಿಲ್ಲ|Enilla|Nothing much"),
    "lesson_cab" to words("yes_no", "Yes or no", "Basics",
        "Haudu confirms something. Beku and beda refer to wanting or refusing something.",
        "Someone offers water and you want it. Which word means you’d like some?", "I want it",
        "ಹೌದು|Haudu|Yes", "ಇಲ್ಲ|Illa|No", "ಬೇಕು|Beku|I want it", "ಬೇಡ|Beda|No thanks"),
    "trail_lake" to words("praise", "Local praise", "Slang",
        "Use these with friends. Sakkath and bombaat are enthusiastic, while paravaagilla is more understated.",
        "A friend asks about a film. Give a mild ‘not bad’ response.", "Not bad.",
        "ಸಕ್ಕತ್ ಆಗಿದೆ!|Sakkath aagide!|It’s awesome!", "ಪರವಾಗಿಲ್ಲ.|Paravaagilla.|Not bad.",
        "ಬೊಂಬಾಟ್!|Bombaat!|Fantastic!"),
    "trail_distance" to words("large", "Big amounts", "Money",
        "Say the number before saavira when counting thousands. Eradu saavira is two thousand.",
        "You hear a price of ₹500. Which amount matches?", "₹500",
        "ಐನೂರು ರೂಪಾಯಿ|Ainooru roopaayi|₹500", "ಸಾವಿರ ರೂಪಾಯಿ|Saavira roopaayi|₹1,000",
        "ಎರಡು ಸಾವಿರ ರೂಪಾಯಿ|Eradu saavira roopaayi|₹2,000"),
    "trail_help" to words("needs", "Get help", "Basics",
        "Nanage means for me. Pair it with beku to say what you need.",
        "Ask someone to call for help.", "Please call for help.",
        "ನನಗೆ ನೀರು ಬೇಕು.|Nanage neeru beku.|I need water.",
        "ನನಗೆ ದಾರಿ ಗೊತ್ತಿಲ್ಲ.|Nanage daari gottilla.|I don’t know the way.",
        "ಸಹಾಯಕ್ಕೆ ಯಾರನ್ನಾದರೂ ಕರೆಯಿರಿ.|Sahaayakke yaarannaadaru kareyiri.|Please call for help."),
    "trail_tomorrow" to words("slang_plans", "Casual plans", "Slang",
        "Baa and hogona are casual. Use banni to invite someone respectfully.",
        "Invite a close friend to go with you.", "Come, let’s go.",
        "ಆಯ್ತು.|Aaytu.|Okay, done.", "ಬಾ, ಹೋಗೋಣ.|Baa, hogona.|Come, let’s go.",
        "ಸೀನ್ ಇಲ್ಲ.|Scene illa.|No problem.")
)

// Build a complete set of compound numbers with a consistent spoken stem for each decade.
private val stems = listOf("ಇಪ್ಪತ್ತ" to "Ippatt", "ಮೂವತ್ತ" to "Moovatt", "ನಲವತ್ತ" to "Nalavatt",
    "ಐವತ್ತ" to "Aivatt", "ಅರವತ್ತ" to "Aravatt", "ಎಪ್ಪತ್ತ" to "Eppatt",
    "ಎಂಬತ್ತ" to "Embatt", "ತೊಂಬತ್ತ" to "Tombatt")
private val endings = listOf("ೊಂದು" to "ondu", "ೆರಡು" to "eradu", "ಮೂರು" to "amooru",
    "ನಾಲ್ಕು" to "anaalku", "ೈದು" to "aidu", "ಾರು" to "aaru", "ೇಳು" to "elu", "ೆಂಟು" to "entu", "ೊಂಬತ್ತು" to "ombattu")

internal fun numberWord(value: Int): Pair<String, String> {
    val (kn, roman) = stems[value / 10 - 2]
    if (value % 10 == 0) return kn + "ು" to roman + "u"
    val (tail, sound) = endings[value % 10 - 1]
    return kn + tail to roman + sound
}

private val compounds = stems.indices.map { index ->
    val start = (index + 2) * 10
    val target = start + listOf(5, 2, 8, 1, 6, 9, 4, 7)[index]
    val options = (1..9).map { unit ->
        val n = start + unit
        val (kn, roman) = numberWord(n)
        SwapWordOption(n.toString(), kn, roman, n.toString(),
            "${numberWord(start).second} means $start. Listen to how the ending changes when you add $unit. For ₹$n, say $roman roopaayi.")
    }
    lesson("numbers_$start", "${start + 1} to ${start + 9}", "Counting",
        "Your ticket number is $target. Which number should you listen for?", target.toString(), *options.toTypedArray())
}

private val extra = mapOf(
    "trail_which" to words("building", "At the gate", "Delivery",
        "Use -i to make a polite request. You’ll often hear English words like call and security.",
        "You won’t be home. Ask the rider to leave the parcel with security.", "Leave it with security.",
        "ಬಂದಾಗ ಕಾಲ್ ಮಾಡಿ.|Bandaaga call maadi.|Call when you arrive.",
        "ಸೆಕ್ಯೂರಿಟಿ ಹತ್ರ ಕೊಡಿ.|Security hatra kodi.|Leave it with security.",
        "ಕೆಳಗೆ ಬರ್ತೀನಿ.|Kelage barteeni.|I’m coming downstairs.",
        "ಲೊಕೇಷನ್ ಕಳಿಸಿ.|Location kalisi.|Please share your location.",
        "ಮೇನ್ ಗೇಟ್ ಹತ್ರ ಕಾಯಿರಿ.|Main gate hatra kaayiri.|Wait near the main gate."),
    "trail_wait" to words("house", "At home", "Daily life",
        "Bandilla means hasn’t come. Use yaavaaga to ask when.",
        "The water hasn’t come. Tell your neighbour.", "There’s no water supply.",
        "ನೀರು ಬಂದಿಲ್ಲ.|Neeru bandilla.|There’s no water supply.",
        "ಕರೆಂಟ್ ಯಾವಾಗ ಬರುತ್ತೆ?|Current yaavaaga barutte?|When will the power come back?",
        "ಬಾಡಿಗೆ ಯಾವಾಗ ಕೊಡಬೇಕು?|Baadige yaavaaga kodabeku?|When is rent due?"),
    "trail_arrival" to words("delay", "Running late", "Time",
        "Use a time plus -ge for an appointment. Late aagutte is a common mix of English and Kannada.",
        "Warn a friend you’re delayed by ten minutes.", "I’ll be ten minutes late.",
        "ಹತ್ತು ನಿಮಿಷ ಲೇಟ್ ಆಗುತ್ತೆ.|Hattu nimisha late aagutte.|I’ll be ten minutes late.",
        "ಆರು ಗಂಟೆಗೆ ಬರ್ತೀನಿ.|Aaru gantege barteeni.|I’ll come at six.",
        "ಸ್ವಲ್ಪ ಹೊತ್ತು ಕಾಯ್ತೀರಾ?|Swalpa hottu kaayteeraa?|Could you wait a little?"),
    "trail_hours" to words("days", "Plan a day", "Time",
        "Combine a day with a time of day. Naale beligge means tomorrow morning.",
        "Ask whether the office is open on Sunday.", "Is it open on Sunday?",
        "ಭಾನುವಾರ ತೆರೆದಿರುತ್ತಾ?|Bhaanuvaara terediruttaa?|Is it open on Sunday?",
        "ನಾಳೆ ಬೆಳಗ್ಗೆ ಬರ್ತೀನಿ.|Naale beligge barteeni.|I’ll come tomorrow morning.",
        "ಇವತ್ತು ಸಂಜೆ ಸಿಗೋಣ.|Ivattu sanje sigona.|Let’s meet this evening."),
    "trail_tomorrow" to words("friends", "With friends", "Slang",
        "These are for close friends. Say banni or hogona to someone you don’t know well.",
        "A friend suggests a café you like. Agree enthusiastically.", "Great idea!",
        "ಸೂಪರ್ ಐಡಿಯಾ!|Super idea!|Great idea!",
        "ಆರಾಮಾ?|Aaraamaa?|Doing okay?",
        "ಏನ್ ಮಾಡ್ತಿದ್ದೀಯಾ?|En maadtiddeeyaa?|What are you up to?"),
    "trail_speak" to words("introduce", "Meet someone", "Basics",
        "Use nimma with strangers. Replace Asha with your name.",
        "Ask a new neighbour their name respectfully.", "What’s your name?",
        "ನಿಮ್ಮ ಹೆಸರೇನು?|Nimma hesarenu?|What’s your name?",
        "ನನ್ನ ಹೆಸರು ಆಶಾ.|Nanna hesaru Asha.|My name is Asha.",
        "ನಾನು ಇಲ್ಲೇ ಇರ್ತೀನಿ.|Naanu ille irteeni.|I live nearby."),
    "trail_thanks" to words("repair", "Keep talking", "Basics",
        "These requests help you stay in the conversation when you miss a word or a number.",
        "You missed the fare. Ask them to write it down.", "Could you write it down?",
        "ಬರೆದು ಕೊಡ್ತೀರಾ?|Baredu kodteeraa?|Could you write it down?",
        "ಇದರ ಅರ್ಥ ಏನು?|Idara artha enu?|What does this mean?",
        "ನಾನು ಸರಿಯಾಗಿ ಹೇಳಿದ್ನಾ?|Naanu sariyaagi helidnaa?|Did I say it correctly?")
)

// Stops and existing lesson IDs are stable even as the curriculum grows.
internal val trailStops = bengaluruTrail.flatMap { it.lessons }.mapIndexed { i, main ->
    listOfNotNull(essentials[main.id], compounds.getOrNull(i - 11), extra[main.id], main)
}

internal val chapterNames = listOf("First words", "Counting", "Money", "Food & shopping", "Transport",
    "Directions", "Daily life", "Time", "Social Kannada", "Independent conversations")

internal val LessonStep.chapter: String get() = chapterNames[when {
    id in listOf("trail_speak", "trail_thanks", "trail_repair", "trail_photo") -> 9
    id in listOf("trail_time", "trail_hours", "trail_tomorrow") || situation == "Time" -> 7
    id in listOf("trail_turns", "trail_directions", "trail_distance", "trail_help", "trail_library", "trail_needs") -> 5
    id in listOf("trail_amount", "trail_entry") || situation == "Buying" -> 3
    situation == "Counting" -> 1
    situation == "Money" -> 2
    situation in listOf("Auto", "Cab", "Bus", "Travelling") -> 4
    situation in listOf("Delivery", "Daily life") -> 6
    situation == "Slang" || id == "trail_introduce" -> 8
    else -> 0
}]

internal fun LessonStep.phrases() = swapOptions.mapIndexed { i, option ->
    SavedPhrase("${id}_$i", situation, option.english, option.kannada, option.roman)
}
