// Short exchanges and lesson samples from the Bengaluru phrase book.
function line(clip,kn,roman,en) { return {clip,kn,roman,en} }

export const market = [
  line("tomato","ಟೊಮೇಟೊ ಕಿಲೋ ಎಷ್ಟು?","Tomato kilo eshtu?","How much for a kilo of tomatoes?"),
  line("half","ಅರ್ಧ ಕಿಲೋ ಕೊಡಿ.","Ardha kilo kodi.","Half a kilo, please."),
  line("6","ಯುಪಿಐ ಮಾಡಬಹುದಾ?","UPI maadabahudaa?","Can I pay by UPI?")
]

const where = line("where","ಎಲ್ಲಿದ್ದೀರಾ?","Elliddeeraa?","Where are you?")
export const situations = [
  {name:"Auto ride", icon:"auto", speaker:"Auto driver",
    hear:line("4","ಎಲ್ಲಿಗೆ ಹೋಗಬೇಕು?","Ellige hogabeku?","Where do you want to go?"),
    say:line("mg","ಎಂ ಜಿ ರಸ್ತೆಗೆ ಹೋಗಬೇಕು.","MG rastege hogabeku.","I need to go to MG Road."),
    more:line("0","ಮೀಟರ್ ಹಾಕಿ.","Meter haaki.","Please turn on the meter.")},
  {name:"Delivery",icon:"parcel",speaker:"Delivery rider",hear:where,
    say:line("gate","ನಾನು ಗೇಟ್ ಎರಡರ ಹತ್ರ ಇದ್ದೀನಿ.","Naanu gate eradara hatra iddeeni.","I’m near Gate 2."),
    more:line("outside","ನಾನು ಹೊರಗೆ ಬರ್ತೀನಿ.","Naanu horage barteeni.","I’ll come outside.")},
  {name:"Shopping",icon:"market",speaker:"Shopkeeper",
    hear:line("needbag","ಬ್ಯಾಗ್ ಬೇಕಾ?","Bag bekaa?","Do you need a bag?"),
    say:line("5","ಒಂದು ಬ್ಯಾಗ್ ಕೊಡಿ.","Ondu bag kodi.","Please give me one bag."),
    more:market[2]},
  {name:"Bus",icon:"bus",speaker:"Conductor",
    hear:line("stop","ಎಲ್ಲಿ ಇಳಿತೀರಾ?","Elli iliteeraa?","Where are you getting off?"),
    say:line("ticket","ಇಂದಿರಾನಗರಕ್ಕೆ ಒಂದು ಟಿಕೆಟ್ ಕೊಡಿ.","Indiranagarakke ondu ticket kodi.","One ticket to Indiranagar, please."),
    more:line("tell","ನನ್ನ ಸ್ಟಾಪ್ ಬಂದಾಗ ಹೇಳಿ.","Nanna stop bandaaga heli.","Tell me when my stop comes.")},
  {name:"Cab pickup",icon:"cab",speaker:"Cab driver",hear:where,
    say:line("pin","ನಾನು ಪಿಕಪ್ ಪಾಯಿಂಟ್ ಹತ್ರ ಇದ್ದೀನಿ.","Naanu pickup point hatra iddeeni.","I’m at the pickup point."),
    more:line("wait","ಸ್ವಲ್ಪ ಕಾಯಿರಿ.","Swalpa kaayiri.","Please wait a little.")},
  {name:"Metro",icon:"metro",speaker:"Station attendant",
    hear:line("station","ಯಾವ ಸ್ಟೇಷನ್‌ಗೆ ಹೋಗಬೇಕು?","Yaava station-ge hogabeku?","Which station do you want to go to?"),
    say:line("cubbon","ಕಬ್ಬನ್ ಪಾರ್ಕ್‌ಗೆ ಹೋಗಬೇಕು.","Cubbon Park-ge hogabeku.","I need to go to Cubbon Park."),
    more:line("fare","ಎಷ್ಟು ಆಗುತ್ತೆ?","Eshtu aagutte?","How much will it be?")}
]

export const lessons = [
  {topic:"Counting",question:"You need two idlis. Which word means two?", hint:"Put the number first. “Eradu idli kodi” means “Two idlis, please.”", correct:1,
    choices:[
      line("one","ಒಂದು","Ondu","One"),
      line("two","ಎರಡು","Eradu","Two"),
      line("three","ಮೂರು","Mooru","Three")
    ]},
  {topic:"Money",question:"The vendor asks for ₹50. Which price did you hear?",hint:"Roopaayi means rupee or rupees. Say the amount first.",correct:2,
    choices:[
      line("ten","ಹತ್ತು ರೂಪಾಯಿ","Hattu roopaayi","₹10"),
      line("hundred","ನೂರು ರೂಪಾಯಿ","Nooru roopaayi","₹100"),
      line("fifty","ಐವತ್ತು ರೂಪಾಯಿ","Aivattu roopaayi","₹50")
    ]},
  {topic:"Local slang",question:"You loved the film. How would you tell a friend it was awesome?",hint:"Save “Sakkath” for casual conversations with friends.",correct:0,
    choices:[
      line("awesome","ಸಕ್ಕತ್ ಆಗಿದೆ!","Sakkath aagide!","It’s awesome!"),
      line("okay","ಪರವಾಗಿಲ್ಲ.","Paravaagilla.","Not bad."),
      line("nothing","ಏನಿಲ್ಲ.","Enilla.","Nothing much.")
    ]}
]
