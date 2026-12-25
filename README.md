# Swalpa — Bengaluru Kannada Companion

> **Hackathon Submission** — Built with Kotlin, Jetpack Compose, and the **Sarvam AI** model suite.

**Swalpa** helps newcomers in Bengaluru **speak**, **understand**, and **learn** everyday Kannada across real-life situations — **Delivery**, **Auto**, **Cab**, **Bus**, **Buying**, and **Travelling** — without needing an account.

---

## Key Features

- **Home**: Track XP, level and daily goal. Start a lesson, translate a new phrase or open live two-way talk. Six Bengaluru situations link quick phrases to practice.
- **Translate**: Start blank, type or speak in English or Kannada, then play, save, show or continue the translation in Live talk. Common lesson and phrase-book lines work locally.
- **Live talk**: Take turns with separate English and Kannada microphone buttons or type each line. Read or play the translation and keep the conversation going.
- **Quick phrases**: Browse six Bengaluru situations, hear curated phrases, save them and start the matching open practice.
- **Learn**: Follow a 30-stop illustrated Bengaluru route with 52 short lessons across counting, money, everyday basics, slang and local situations. Filter the lesson index, hear Kannada at normal or slow speed, save words and earn XP for correct quizzes.
- **Practice**: Choose a Bengaluru scenario or describe your own. Speak or type each turn in an ongoing Kannada conversation. Use hints and phrase suggestions as needed. Price listening and phrase variation drills are also available.
- **Saved**: Search, play and remove saved phrases. Review translations one by one or open the separate listening drills.
- **Built-in Sarvam API Lab**: Dedicated test pages for Sarvam 105B, Saaras speech-to-text, Bulbul text-to-speech, Dictate, translation and voice agents.

---

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material 3
- **Networking & Audio**: OkHttp, Android `AudioRecord` (16 kHz WAV), `MediaPlayer`
- **AI Backend**: [Sarvam AI APIs](https://docs.sarvam.ai) (`api.sarvam.ai`)

---

## Setup & Build

1. Create a `.env` file in the project root with your Sarvam API key (already listed in `.gitignore`):
   ```env
   SARVAM_API_KEY=your_sarvam_api_key_here
   ```
   *(You can also override the API key at runtime inside the app via **Preferences**.)*

2. Build the debug APK (Windows / PowerShell):
   ```powershell
   .\gradlew.bat assembleDebug --console=plain
   ```

3. Install and launch on a connected Android device:
   ```powershell
   adb install -r app\build\outputs\apk\debug\app-debug.apk && adb shell am start -n com.sarvam.prototype/.MainActivity
   ```
