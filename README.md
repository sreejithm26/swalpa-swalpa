# Swalpa — Bengaluru Kannada Companion

> **Hackathon Submission** — Built with Kotlin, Jetpack Compose, and the **Sarvam AI** model suite.

**Swalpa** helps newcomers in Bengaluru **speak**, **understand**, and **learn** everyday Kannada across real-life situations — **Delivery**, **Auto**, **Cab**, **Bus**, **Buying**, and **Travelling** — without needing an account.

---

## Key Features

- **Home (Daily Quests & Bento Hub)**: Track XP, levels, daily streaks, and jump straight into **Say it** (`English → Kannada`), **Understand** (`Kannada → English`), or any of the 6 everyday Bengaluru situations.
- **Say It & Quick Phrases**:
  - Browse curated Kannada phrases by situation with instant **Bulbul** TTS playback, full-screen **Show this** cards, and local bookmarking.
  - Speak (inline dictation via **Sarvam Dictate** / **Saaras**) or type any English request to get natural Bengaluru Kannada (**Mayura**) + Romanized transliteration + *"You might hear"* reply previews.
- **Understand**: Record Kannada speech (**Saaras** STT) or type what you heard, verify the words, see the English meaning, pick a quick reply, or save it to practise later.
- **Learn (Gamified Lessons)**: Short 2-step interactive lessons for all 6 situations with pattern word-swapping, audio playback, quick quizzes, and `+30 XP` rewards.
- **Practice (Voice Roleplays & Price Drills)**:
  - Two-turn dark-mode voice call simulations (**Delivery rider**, **Auto & Cab Ride**, **BMTC Bus Ticket**, **Darshini Counter**) powered by **Saaras STT**, **Sarvam 105B**, and **Bulbul TTS**.
  - **Catch the price** listening drill with combo streaks and Kannada number comparisons.
- **Saved & Variation Review**: Manage saved phrases locally and launch **Today's practice** variation drills with live AI feedback.
- **Built-in Sarvam API Lab**: Dedicated test pages accessible from the Home header for:
  - **Sarvam 105B** — Chat, reasoning effort, and tool calling
  - **Saaras** — Speech-to-text & speech translation (`transcribe`, `translate`, `codemix`, `translit`, `verbatim`)
  - **Bulbul** — Text-to-speech across 11 Indian languages and speakers
  - **Dictate** — `/v2/dictate` speech-to-clean-text with context & vocabulary
  - **Mayura / Sarvam Translate** — Translate, transliterate, and detect languages
  - **Voice Agents** — Build, live-test, and monitor Samvaad voice agents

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
