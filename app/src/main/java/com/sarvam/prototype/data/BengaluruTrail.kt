package com.sarvam.prototype.data

/** Each place is a short set of playable lessons. Existing IDs carry over saved progress. */
internal data class TrailArea(val name: String, val lessons: List<LessonStep>)

private fun original(id: String, title: String) =
    BengaluruPhraseCatalog.lessons.single { it.id == "lesson_$id" }.copy(title = title)

private fun phrase(label: String, kannada: String, roman: String, english: String, note: String) =
    SwapWordOption(label, kannada, roman, english, note)

internal fun lesson(
    id: String,
    title: String,
    situation: String,
    question: String,
    answer: String,
    vararg phrases: SwapWordOption
): LessonStep {
    val base = phrases.first()
    val correct = phrases.single { it.label == answer }
    return LessonStep(
        id = "trail_$id",
        title = title,
        subtitle = "$situation · 2 min",
        durationLabel = "2 min",
        situation = situation,
        baseKannada = base.kannada,
        baseRoman = base.roman,
        baseEnglish = base.english,
        swapOptions = phrases.toList(),
        quizPrompt = question,
        quizChoices = phrases.map { QuizChoice(it.kannada, it.roman, it.english, it == correct) }
    )
}

internal val bengaluruTrail = listOf(
    TrailArea("Lalbagh", listOf(
        original("basics", "First words"),
        lesson("greetings", "Greetings", "Basics", "You’ve said hello to a neighbour. Ask how they are.", "How are you?",
            phrase("Hello", "ನಮಸ್ಕಾರ.", "Namaskaara.", "Hello.", "Namaskaara is a respectful greeting at any time of day."),
            phrase("How are you?", "ಹೇಗಿದ್ದೀರಾ?", "Hegiddeeraa?", "How are you?", "Hege means ‘how’. Use this form with someone you’ve just met."),
            phrase("I’m fine", "ಚೆನ್ನಾಗಿದ್ದೀನಿ.", "Chennaagiddeeni.", "I’m fine.", "Chennaagi means ‘well’. This is a reply to Hegiddeeraa?")),
        original("delivery", "Meet at the gate")
    )),
    TrailArea("VV Puram", listOf(
        lesson("breakfast", "Order a snack", "Buying", "The cook is taking your order. Ask for two idlis.", "Idlis",
            phrase("Dosa", "ಒಂದು ದೋಸೆ ಕೊಡಿ.", "Ondu dose kodi.", "One dosa, please.", "Kodi means ‘please give’. Start with the number and the dish."),
            phrase("Vada", "ಒಂದು ವಡೆ ಕೊಡಿ.", "Ondu vade kodi.", "One vada, please.", "Keep ondu for one, and change the name of the snack."),
            phrase("Idlis", "ಎರಡು ಇಡ್ಲಿ ಕೊಡಿ.", "Eradu idli kodi.", "Two idlis, please.", "Eradu means ‘two’. Put it before idli.")),
        lesson("coffee", "Filter coffee", "Buying", "You’d like a little sugar in your coffee, but less than usual. What do you say?", "Less",
            phrase("Less", "ಕಾಫಿಗೆ ಸಕ್ಕರೆ ಕಡಿಮೆ ಹಾಕಿ.", "Kaaphige sakkare kadime haaki.", "Put less sugar in the coffee.", "Kadime means ‘less’. Haaki is a polite way to say ‘put in’."),
            phrase("None", "ಕಾಫಿಗೆ ಸಕ್ಕರೆ ಹಾಕಬೇಡಿ.", "Kaaphige sakkare haakabedi.", "Don’t put sugar in the coffee.", "Haakabedi means ‘please don’t add’."),
            phrase("More", "ಕಾಫಿಗೆ ಸಕ್ಕರೆ ಜಾಸ್ತಿ ಹಾಕಿ.", "Kaaphige sakkare jaasti haaki.", "Put more sugar in the coffee.", "Jaasti means ‘more’.")),
        original("buying", "Price and pay")
    )),
    TrailArea("KR Market", listOf(
        lesson("flowers", "Flower stall", "Buying", "You’re looking for jasmine. Ask the flower seller if they have any.", "Jasmine",
            phrase("Rose", "ಗುಲಾಬಿ ಹೂ ಇದೆಯಾ?", "Gulaabi hoo ideyaa?", "Do you have roses?", "Hoo means ‘flower’. End with ideyaa to ask if something is available."),
            phrase("Jasmine", "ಮಲ್ಲಿಗೆ ಹೂ ಇದೆಯಾ?", "Mallige hoo ideyaa?", "Do you have jasmine?", "Mallige is jasmine. Keep hoo ideyaa after the name."),
            phrase("Lotus", "ಕಮಲದ ಹೂ ಇದೆಯಾ?", "Kamalada hoo ideyaa?", "Do you have lotus flowers?", "Kamala means ‘lotus’. Here the linking sound is -da.")),
        lesson("weight", "By the kilo", "Buying", "You need half a kilo of tomatoes. How much do you ask for?", "Half",
            phrase("One", "ಒಂದು ಕಿಲೋ ಟೊಮೇಟೊ ಕೊಡಿ.", "Ondu kilo tomato kodi.", "One kilo of tomatoes, please.", "Say the weight before the produce."),
            phrase("Two", "ಎರಡು ಕಿಲೋ ಟೊಮೇಟೊ ಕೊಡಿ.", "Eradu kilo tomato kodi.", "Two kilos of tomatoes, please.", "The word kilo stays the same after eradu."),
            phrase("Half", "ಅರ್ಧ ಕಿಲೋ ಟೊಮೇಟೊ ಕೊಡಿ.", "Ardha kilo tomato kodi.", "Half a kilo of tomatoes, please.", "Ardha means ‘half’.")),
        lesson("bag", "Need a bag?", "Buying", "The seller asks ‘Bag bekaa?’ You already have one. Decline politely.", "No",
            phrase("Yes", "ಒಂದು ಬ್ಯಾಗ್ ಬೇಕು.", "Ondu bag beku.", "I need one bag.", "Beku means ‘want’ or ‘need’."),
            phrase("No", "ಬ್ಯಾಗ್ ಬೇಡ, ಧನ್ಯವಾದ.", "Bag beda, dhanyavaada.", "No bag, thank you.", "Beda turns down an offer. Add dhanyavaada to say thanks."),
            phrase("Price", "ಬ್ಯಾಗ್ ಎಷ್ಟು?", "Bag eshtu?", "How much is the bag?", "Eshtu asks ‘how much?’")),
    )),
    TrailArea("Majestic", listOf(
        original("bus", "Bus routes"),
        lesson("tickets", "Bus tickets", "Bus", "You and a friend are both going to MG Road. Ask for both tickets.", "Two",
            phrase("Two", "ಎಂ ಜಿ ರಸ್ತೆಗೆ ಎರಡು ಟಿಕೆಟ್ ಕೊಡಿ.", "MG rastege eradu ticket kodi.", "Two tickets to MG Road, please.", "Raste means ‘road’. Add -ge for ‘to’."),
            phrase("One", "ಎಂ ಜಿ ರಸ್ತೆಗೆ ಒಂದು ಟಿಕೆಟ್ ಕೊಡಿ.", "MG rastege ondu ticket kodi.", "One ticket to MG Road, please.", "Ondu ticket is one ticket."),
            phrase("Three", "ಎಂ ಜಿ ರಸ್ತೆಗೆ ಮೂರು ಟಿಕೆಟ್ ಕೊಡಿ.", "MG rastege mooru ticket kodi.", "Three tickets to MG Road, please.", "Mooru is three. The number comes right before ticket.")),
        lesson("stop", "Next stop", "Bus", "You don’t recognise the area. Ask the conductor to tell you when your stop arrives.", "Tell me",
            phrase("Which?", "ಮುಂದಿನ ಸ್ಟಾಪ್ ಯಾವುದು?", "Mundina stop yaavudu?", "Which is the next stop?", "Mundina means ‘next’. Yaavudu asks ‘which one?’"),
            phrase("Here", "ನಾನು ಇಲ್ಲೇ ಇಳೀತೀನಿ.", "Naanu ille iliteeni.", "I’ll get off right here.", "Iliteeni means ‘I’ll get off’."),
            phrase("Tell me", "ನನ್ನ ಸ್ಟಾಪ್ ಬಂದಾಗ ಹೇಳಿ.", "Nanna stop bandaaga heli.", "Tell me when my stop comes.", "Nanna means ‘my’. Bandaaga means ‘when it comes’.")),
    )),
    TrailArea("MG Road", listOf(
        lesson("meter", "Take an auto", "Auto", "You’ve agreed on a destination. Ask the driver to switch on the meter.", "Meter",
            phrase("Fare", "ಎಷ್ಟು ಆಗುತ್ತೆ?", "Eshtu aagutte?", "How much will it be?", "Aagutte is often used to ask about the final fare."),
            phrase("Meter", "ಮೀಟರ್ ಹಾಕಿ.", "Meter haaki.", "Please turn on the meter.", "Haaki can mean ‘switch on’ when talking about a device."),
            phrase("Wait", "ಸ್ವಲ್ಪ ಕಾಯಿರಿ.", "Swalpa kaayiri.", "Please wait a little.", "Kaayiri is a polite request to wait.")),
        lesson("turns", "Take a turn", "Auto", "The café is on the left after the junction. Ask for a left turn ahead.", "Left",
            phrase("Left", "ಮುಂದೆ ಎಡಕ್ಕೆ ತಿರುಗಿ.", "Munde edakke tirugi.", "Turn left ahead.", "Eda is left. Edakke means ‘to the left’."),
            phrase("Straight", "ನೇರವಾಗಿ ಹೋಗಿ.", "Neravaagi hogi.", "Go straight.", "Neravaagi means ‘straight’."),
            phrase("Right", "ಮುಂದೆ ಬಲಕ್ಕೆ ತಿರುಗಿ.", "Munde balakke tirugi.", "Turn right ahead.", "Bala is right. Tirugi politely asks someone to turn.")),
        original("auto", "Stop here")
    )),
    TrailArea("Church Street", listOf(
        lesson("which", "Which shop?", "Delivery", "There are two bookshops on this street. Ask which shop to meet at.", "Shop",
            phrase("Gate", "ಯಾವ ಗೇಟ್ ಹತ್ರ?", "Yaava gate hatra?", "Near which gate?", "Yaava goes before the thing you’re asking about."),
            phrase("Road", "ಯಾವ ರಸ್ತೆ ಹತ್ರ?", "Yaava raste hatra?", "Near which road?", "Raste means ‘road’."),
            phrase("Shop", "ಯಾವ ಅಂಗಡಿ ಹತ್ರ?", "Yaava angadi hatra?", "Near which shop?", "Angadi means ‘shop’. Hatra means ‘near’.")),
        lesson("wait", "Wait a minute", "Delivery", "Your delivery is outside. Ask the rider to wait five minutes.", "Five",
            phrase("One", "ಒಂದು ನಿಮಿಷ ಕಾಯಿರಿ.", "Ondu nimisha kaayiri.", "Wait one minute, please.", "Nimisha means ‘minute’."),
            phrase("Five", "ಐದು ನಿಮಿಷ ಕಾಯಿರಿ.", "Aidu nimisha kaayiri.", "Wait five minutes, please.", "Aidu is five. Keep nimisha after the number."),
            phrase("Two", "ಎರಡು ನಿಮಿಷ ಕಾಯಿರಿ.", "Eradu nimisha kaayiri.", "Wait two minutes, please.", "Eradu nimisha is two minutes.")),
        lesson("arrival", "On my way", "Delivery", "The rider is at the kerb. Tell them you’ll come outside.", "Outside",
            phrase("Outside", "ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.", "Naanu horage barteeni.", "I’ll come outside.", "Horage means ‘outside’. Barteeni means ‘I’ll come’."),
            phrase("Upstairs", "ನಾನು ಮೇಲೆ ಬರ್ತೀನಿ.", "Naanu mele barteeni.", "I’ll come upstairs.", "Mele means ‘up’ or ‘above’."),
            phrase("Inside", "ನಾನು ಒಳಗೆ ಬರ್ತೀನಿ.", "Naanu olage barteeni.", "I’ll come inside.", "Olage means ‘inside’.")),
    )),
    TrailArea("Ulsoor Lake", listOf(
        original("cab", "Cab pickup"),
        lesson("lake", "By the lake", "Cab", "Your driver wants a landmark. Tell them you’re by the lake.", "Lake",
            phrase("Bridge", "ನಾನು ಸೇತುವೆ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu setuve hatra iddeeni.", "I’m by the bridge.", "Setuve means ‘bridge’."),
            phrase("Park", "ನಾನು ಪಾರ್ಕ್ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu park hatra iddeeni.", "I’m by the park.", "Use the same hatra iddeeni pattern with park."),
            phrase("Lake", "ನಾನು ಕೆರೆ ಹತ್ರ ಇದ್ದೀನಿ.", "Naanu kere hatra iddeeni.", "I’m by the lake.", "Kere means ‘lake’. You’ll also hear it in place names.")),
        lesson("distance", "How far?", "Travelling", "You’re deciding whether to walk. Ask how far it is from here.", "Distance",
            phrase("Time", "ಎಷ್ಟು ಸಮಯ ಬೇಕು?", "Eshtu samaya beku?", "How much time is needed?", "Samaya is time."),
            phrase("Distance", "ಇಲ್ಲಿಂದ ಎಷ್ಟು ದೂರ?", "Illinda eshtu doora?", "How far is it from here?", "Illinda means ‘from here’. Doora is distance."),
            phrase("Cost", "ಇಲ್ಲಿಂದ ಎಷ್ಟು ದುಡ್ಡು?", "Illinda eshtu duddu?", "How much money from here?", "Duddu is an everyday word for money.")),
    )),
    TrailArea("Cubbon Park", listOf(
        lesson("help", "Ask for help", "Travelling", "You’re lost in the park. Ask someone to show you the way.", "Directions",
            phrase("Directions", "ಸ್ವಲ್ಪ ದಾರಿ ತೋರಿಸ್ತೀರಾ?", "Swalpa daari toristeeraa?", "Could you show me the way?", "Daari means ‘way’ or ‘path’. Toristeeraa asks ‘will you show?’"),
            phrase("Time", "ಸಮಯ ಹೇಳ್ತೀರಾ?", "Samaya helteeraa?", "Could you tell me the time?", "Helteeraa asks ‘will you tell?’"),
            phrase("Repeat", "ಇನ್ನೊಂದು ಸಲ ಹೇಳ್ತೀರಾ?", "Innondu sala helteeraa?", "Could you say that again?", "Innondu sala means ‘one more time’.")),
        lesson("library", "The library", "Travelling", "Ask where the library is.", "Library",
            phrase("Exit", "ಹೊರಗೆ ಹೋಗುವ ದಾರಿ ಎಲ್ಲಿದೆ?", "Horage hoguva daari ellide?", "Where is the way out?", "Horage hoguva means ‘leading outside’."),
            phrase("Library", "ಗ್ರಂಥಾಲಯ ಎಲ್ಲಿದೆ?", "Granthalaya ellide?", "Where is the library?", "Granthalaya means ‘library’. Add ellide to ask where it is."),
            phrase("Water", "ಕುಡಿಯುವ ನೀರು ಎಲ್ಲಿದೆ?", "Kudiyuva neeru ellide?", "Where is the drinking water?", "Neeru is water. Kudiyuva neeru is drinking water.")),
        original("travelling", "Find the metro")
    )),
    TrailArea("Bengaluru Palace", listOf(
        lesson("hours", "Opening hours", "Travelling", "You’re planning an early visit. Ask when the palace opens.", "Opens",
            phrase("Closes", "ಎಷ್ಟು ಗಂಟೆಗೆ ಮುಚ್ಚುತ್ತೆ?", "Eshtu gantege muchchutte?", "What time does it close?", "Muchchutte means ‘it closes’."),
            phrase("Now", "ಈಗ ಎಷ್ಟು ಗಂಟೆ?", "Eega eshtu gante?", "What time is it now?", "Eega means ‘now’."),
            phrase("Opens", "ಎಷ್ಟು ಗಂಟೆಗೆ ತೆರೆಯುತ್ತೆ?", "Eshtu gantege tereyutte?", "What time does it open?", "Tereyutte means ‘it opens’. Gantege asks about the hour.")),
        lesson("entry", "Entry tickets", "Buying", "Ask the ticket clerk how much a child’s ticket costs.", "Child",
            phrase("Child", "ಮಕ್ಕಳಿಗೆ ಟಿಕೆಟ್ ಎಷ್ಟು?", "Makkalige ticket eshtu?", "How much is a ticket for children?", "Makkalu means ‘children’. Makkalige means ‘for children’."),
            phrase("Adult", "ದೊಡ್ಡವರಿಗೆ ಟಿಕೆಟ್ ಎಷ್ಟು?", "Doddavarige ticket eshtu?", "How much is an adult ticket?", "Doddavarige means ‘for adults’."),
            phrase("Camera", "ಕ್ಯಾಮೆರಾಗೆ ಎಷ್ಟು?", "Cameraage eshtu?", "What is the camera fee?", "Add -ge to ask about the fee for a camera.")),
        lesson("photo", "Take a photo", "Travelling", "Before taking a photo, ask if photography is allowed here.", "Photo",
            phrase("Enter", "ಒಳಗೆ ಹೋಗಬಹುದಾ?", "Olage hogabahudaa?", "May I go inside?", "Add -bahudaa to ask if something is allowed."),
            phrase("Photo", "ಇಲ್ಲಿ ಫೋಟೋ ತೆಗೆಯಬಹುದಾ?", "Illi photo tegeyabahudaa?", "May I take a photo here?", "Illi means ‘here’. Photo tege means ‘take a photo’."),
            phrase("Sit", "ಇಲ್ಲಿ ಕೂತ್ಕೊಳ್ಳಬಹುದಾ?", "Illi kootkollabahudaa?", "May I sit here?", "Kootkollu is a conversational way of saying ‘sit down’.")),
    )),
    TrailArea("Vidhana Soudha", listOf(
        lesson("tomorrow", "Make plans", "Basics", "You’ve agreed to meet again tomorrow. Confirm the plan.", "Tomorrow",
            phrase("Today", "ಇವತ್ತು ಸಿಗೋಣ.", "Ivattu sigona.", "Let’s meet today.", "Ivattu means ‘today’."),
            phrase("Later", "ಆಮೇಲೆ ಸಿಗೋಣ.", "Aamele sigona.", "Let’s meet later.", "Aamele means ‘later’ or ‘afterwards’."),
            phrase("Tomorrow", "ನಾಳೆ ಸಿಗೋಣ.", "Naale sigona.", "Let’s meet tomorrow.", "Naale means ‘tomorrow’. Sigona means ‘let’s meet’.")),
        lesson("speak", "My Kannada", "Basics", "Someone asks if you know Kannada. Say you can speak a little.", "A little",
            phrase("Learning", "ನಾನು ಕನ್ನಡ ಕಲೀತಾ ಇದ್ದೀನಿ.", "Naanu Kannada kaleetaa iddeeni.", "I’m learning Kannada.", "Kaleetaa iddeeni describes learning in progress."),
            phrase("A little", "ನಾನು ಸ್ವಲ್ಪ ಕನ್ನಡ ಮಾತಾಡ್ತೀನಿ.", "Naanu swalpa Kannada maataadteeni.", "I speak a little Kannada.", "Swalpa means ‘a little’. Maataadteeni means ‘I speak’."),
            phrase("Slowly", "ಸ್ವಲ್ಪ ನಿಧಾನವಾಗಿ ಮಾತಾಡಿ.", "Swalpa nidhaanavaagi maataadi.", "Please speak slowly.", "Nidhaanavaagi means ‘slowly’. Here swalpa softens the request.")),
        lesson("thanks", "Say thanks", "Basics", "Someone helped you find your way. Thank them warmly.", "Thanks",
            phrase("Thanks", "ತುಂಬಾ ಧನ್ಯವಾದಗಳು.", "Tumbaa dhanyavaadagalu.", "Thank you very much.", "Tumbaa means ‘very much’. Say it before dhanyavaadagalu to add warmth."),
            phrase("Sorry", "ಕ್ಷಮಿಸಿ.", "Kshamisi.", "Excuse me.", "Kshamisi can also mean ‘sorry’."),
            phrase("Goodbye", "ಮತ್ತೆ ಸಿಗೋಣ.", "Matte sigona.", "See you again.", "Matte means ‘again’. Pair it with sigona to say goodbye.")),
    ))
)
