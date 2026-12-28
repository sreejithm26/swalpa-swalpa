# Swalpa — Bengaluru Kannada Companion

> **Hackathon Submission** — Built with Kotlin, Jetpack Compose, and the **Sarvam AI** model suite.

**Swalpa** helps newcomers in Bengaluru **speak**, **understand**, and **learn** everyday Kannada across real-life situations — **Delivery**, **Auto**, **Cab**, **Bus**, **Buying**, and **Travelling** — without needing an account.

---

## Web demo

The [web folder](web/) contains the entire static site. The Android phone plays a silent recording of the app. The browser opens on Snap & Speak with a market example, with Translate and Live Talk available in the same panel.

- **Situations** lets visitors pick an auto ride, delivery, shopping, bus, cab or metro conversation. Tap either speaker to hear Kannada, choose another line or carry a reply into Live Talk.
- **Lessons** previews the Android learning path with three playable stops for counting, money and local slang. Select an answer to hear the words and get feedback. Completing all three unlocks replay. Web progress resets on reload. Android has the full 67 lessons across 30 stops.
- The market example uses an AI-generated illustration of a vegetable stall and prepared phrases. Visitors can ask a follow-up about it or upload their own photo.

- The sample phrases, situations and lessons include bundled Kannada audio and work without a key.
- For your own requests, choose **API key** and enter a [Sarvam key](https://indus.sarvam.ai/key-management). Each visitor uses their own credits. The page keeps the key in memory until removal or reload. Requests go directly to Sarvam. No server or environment variables are needed.
- **Translate** accepts typed phrases and spoken input. **Live Talk** translates one turn at a time. Tap a mic and pause, or type and select a destination. Speech going to Kannada uses the English meaning from Saaras. The browser generates an approximate pronunciation guide from Kannada spelling.
- **Snap & Speak** accepts photos and text descriptions. The browser resizes selected photos before upload. Each photo question sends the resized image and recent context to Sarvam. Use **Start over** to remove the current photo.

### Preview locally

Run this from the repository root and open [localhost](http://127.0.0.1:4173/). The microphone requires localhost or HTTPS and browser permission.

```powershell
py -m http.server 4173 --bind 127.0.0.1 --directory web
```

### Deploy on Vercel

1. Push the repository including the whole `web/` directory. Import the repository into Vercel.
2. Set **Root Directory** to `web` and **Framework Preset** to **Other**. Leave the build command empty and serve the project root. The [Vercel build settings guide](https://vercel.com/docs/builds/configure-a-build) explains static sites.
3. Deploy with no environment variables. Test the production link in a private window to check public access, the sample audio and APK download.

### Android download

The website serves [Swalpa.apk](web/downloads/Swalpa.apk), a signed `publicDemo` build with a separate app ID and an empty developer key. Android users can add or remove their own key in **Home → Preferences**. Android stores custom keys locally. Keep the development APK private because it can contain the developer key from `.env`.

To update the download, run `.\gradlew.bat :app:assemblePublicDemo`. Sign the unsigned APK with the same private signing key, verify the signature with `apksigner verify` and replace only `web/downloads/Swalpa.apk`. Keep signing credentials outside the deployment and source control.

## Using Swalpa

- **First launch** lets you try a phrase or listen to a metro example before continuing. You can skip the microphone and replay the introduction from Preferences.
- **Translate** detects speech automatically. Tap the mic, speak and pause. [Saaras v4](https://docs.sarvam.ai/api/api-guides-tutorials/speech-to-text/how-to/select-output-mode) returns the English meaning, which Swalpa uses to look up or translate the Kannada phrase. The input field shows this meaning for editing. Swap directions for a Kannada reply in English.
- **Home** opens a one-phrase translator, a two-way conversation or one of six Bengaluru phrase libraries. Pick **More phrases** for variations, or jump into practice.
- **Snap & Speak** opens the camera or Android photo picker. Preview the picture, then choose **Send photo & get phrases**. Pick an intent to see a Kannada starter, pronunciation, meaning and a possible reply. Listen, bookmark, open Live Talk with the starter, practise the scene or review the starters. **Edit scene** sends only your description. **Explore a café example** loads bundled phrases without an upload.
- **Ask about this photo** opens from the preview or phrase results. Type a question, tap a suggestion or dictate with the mic. Review the draft and press Send. Follow up in the same chat, play a Kannada line, save it, show it full screen or use it in Live Talk. A text-only scene also supports questions.
- **Live talk** translates one turn at a time. Tap **To Kannada** to speak or **To English** for a Kannada reply, then pause or tap Stop. Swap the keyboard direction to type in English or Kannada. Play either language or slow down Kannada.
- **Learn** follows 30 illustrated stops. Open Lessons to browse 67 lessons across ten chapters. Listen, identify a phrase, arrange words in longer expressions, then try it from memory. Speak or type in Kannada or Roman letters. Matching checks words against the lesson example and does not grade pronunciation. Start the related conversation from the completion screen.
- **Practice** includes twelve roles and a custom setting. Try Mixed, English or Kannada speech, turn off inline coaching under Hints and review the conversation at the end. Hear a reply trains listening. Catch the price progresses from tens through similar prices to larger fares.
- **Saved** lets you search, organise bookmarks into collections, and review a filtered selection. Use Preferences for reading order, hidden English meanings, cache controls and your Sarvam key and developer settings including the API Lab.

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
