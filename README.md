# Swalpa — Bengaluru Kannada Companion

> **Hackathon Submission** — Built with Kotlin, Jetpack Compose, and the **Sarvam AI** model suite.

**Swalpa** helps newcomers in Bengaluru **speak**, **understand**, and **learn** everyday Kannada across real-life situations — **Delivery**, **Auto**, **Cab**, **Bus**, **Buying**, and **Travelling** — without needing an account.

---

## Using Swalpa

- **Home** opens a one-phrase translator, a two-way conversation or one of six Bengaluru phrase libraries. Pick **More phrases** for variations, or jump into practice.
- **Snap & Speak** opens the camera or Android photo picker. Preview the picture, then choose **Send photo & get phrases**. Pick an intent to see a Kannada starter, pronunciation, meaning and a possible reply. Listen, bookmark, open Live Talk with the starter, practise the scene or review the starters. **Edit scene** sends only your description. **Explore a café example** loads bundled phrases without an upload.
- **Ask about this photo** opens from the preview or phrase results. Type a question, tap a suggestion or dictate with the mic. Review the draft and press Send. Follow up in the same chat, play a Kannada line, save it, show it full screen or use it in Live Talk. A text-only scene also supports questions.
- **Live talk** translates one turn at a time. Tap a microphone to select the language, then pause or tap Stop. Type instead at any time. Play either language or slow down Kannada.
- **Learn** follows 30 illustrated stops. Open Lessons to browse 67 lessons across ten chapters. Listen, identify a phrase, arrange words in longer expressions, then try it from memory. Speak or type in Kannada or Roman letters. Matching checks words against the lesson example and does not grade pronunciation. Start the related conversation from the completion screen.
- **Practice** includes twelve roles and a custom setting. Try Mixed, English or Kannada speech, turn off inline coaching under Hints and review the conversation at the end. Hear a reply trains listening. Catch the price progresses from tens through similar prices to larger fares.
- **Saved** lets you search, organise bookmarks into collections, and review a filtered selection. Use Preferences for reading order, hidden English meanings, cache controls and developer settings including the API Lab.

## Progress and offline use

A first lesson completion earns 10 XP. A successful scheduled recall earns 5 XP. The review intervals are 1, 3, 7, 14 and 30 days. Misses and revealed answers return to the due queue. A correct listening or price answer earns 5 XP. Completing a roleplay with at least three replies and reported communication feedback earns 10 XP. Translation and playback do not earn XP. The daily goal counts credited learning actions.

The path, phrase library, typed recall and saved items work locally. The app caches recent single translations and previously played library audio in a bounded private cache. Android may evict it. First playback, new translations, speech recognition and roleplay require Sarvam access. Live talk does not add new translations to the cache. Opening a bookmark plays synthesised audio, not a recording of the speaker.

---

## Snap & Speak privacy and setup

Swalpa first asks for a short scene label, then generates Kannada phrases from that text. If the model cannot identify the scene, choose a suggested situation or describe it. Incomplete phrase sets can trigger one additional text-only request.

Photo analysis uses [Gemma 4 via Sarvam Token Factory](https://docs.sarvam.ai/api/token-factory/models/gemma-4-31b) at `POST /v2/chat/completions` with the configured Sarvam key. Text-only descriptions use the same model without attaching the photo. Both require connectivity and API credits. Review suggestions before using them.

Each photo question sends the resized photo again along with the question, selected scene context and up to six recent exchanges. Questions about a scene with no photo use text only. Dictation sends audio to Sarvam for transcription before you review the draft. Chats remain in memory for the current session. Start over to clear the photo and chat. Bookmarked lines are retained separately.

Swalpa resizes images to at most 1024 pixels on the long side and re-encodes them as JPEG without the original metadata. Avoid pictures containing faces, IDs or sensitive information. The camera writes a temporary file in private cache that Swalpa deletes after reading or cancellation. Gallery originals stay in place. Photo previews are held in memory for this screen. Saved or reviewed phrases can persist on the device.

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
