# Swalpa — Bengaluru Kannada Companion

[Try Swalpa in your browser](https://swalpa-swalpa-web.vercel.app/) · [Watch the 40-second Android demo](https://swalpa-swalpa-web.vercel.app/assets/tour.mp4) · [Download Android](https://swalpa-swalpa-web.vercel.app/downloads/Swalpa.apk)

**A daily goal for newcomers to Bengaluru is to have one small conversation in Kannada.** The hardest part of speaking a new language in Bengaluru is often the second sentence. What happens when the driver answers?

Swalpa helps you find a line for the scene in front of you, hear a likely response and practise your next turn. The Android app turns daily encounters into a learning path with 67 lessons, 30 stops and spaced review.

### Try it in a minute

1. Open [Swalpa](https://swalpa-swalpa-web.vercel.app/) and choose **Snap & Speak → At the vegetable market**. Listen to a phrase and ask how to get a bag. Try a photo of your own or describe a scene.
2. Choose **Practice → Auto ride**. Ask to go to MG Road by meter, then answer the driver. Type or speak. Try **Live talk** for two-way translation with another person.
3. Open **Learn**, tap Lalbagh for its story, then start the first lesson. Save a useful phrase and revisit it under **Saved**.

## Web app

The [web app](web/) opens directly on Home. On desktop, use the interactive phone or one of the shortcuts beside it. On mobile the app fills the screen. No download, account or visitor API key is required. [Watch the Android tour](web/overview.html) for the original recording and guided examples.

- **Translate and Live talk** support typing, speech and two-way playback. [Saaras](https://docs.sarvam.ai/api/api-guides-tutorials/models/saaras) handles speech. Roman pronunciation is approximate.
- **Snap & Speak** accepts photos, a text description or a bundled market example. It suggests Kannada lines and handles follow-up questions. You can listen, save a phrase, take it into Live talk or practise the scene.
- **Learn and Practice** include the Android course with 67 lessons, 30 stops, [17 illustrated landmarks](docs/trail.md), six situation libraries, 12 roleplays, custom conversations, listening and price drills. [Sarvam Prism](https://docs.sarvam.ai/api/token-factory/models/sarvam-prism) checks the meaning of custom recall answers and can make mistakes.
- **Saved** keeps collections and review progress in this browser. XP, daily goals, streaks and preferences are local too. They do not sync with Android. Preferences lets you reset progress or replay the introduction.

The [Vercel function](web/api/sarvam.js) forwards online requests to Sarvam. This can include typed text, recorded speech, resized JPEG photos and recent conversation context. Use **Start over** to clear a photo and its chat. Avoid sending sensitive details. Camera and microphone access require HTTPS or localhost and browser permission. Typing and the sample market work without those permissions.

### Deploy on Vercel

1. In your existing project, use **Root Directory** `web` if deploying the repository. Use the default root if deploying only the contents of that folder. Select **Other**, leave Build Command empty and keep the default Output Directory. Include `api/` and `assets/` in the deployment.
2. In **Settings → Environment Variables**, add `SARVAM_API_KEY` as a sensitive variable for **Production**. The server reads it at runtime. Keep it out of browser scripts, version control and the APK. Only enable it for trusted preview deployments if needed.
3. Deploy the updated code **after** saving the variable. [Vercel applies environment changes to new deployments](https://vercel.com/docs/environment-variables/managing-environment-variables). Open the production URL in a signed-out window and translate a new sentence to verify access and credits. A bundled example alone won't test the function.

Public requests spend the owner's credits. The function limits payloads, operations and bursts per running instance. For a shared limit, set a [Vercel Firewall rate limit](https://vercel.com/docs/vercel-firewall/vercel-waf/rate-limiting) by IP on `/api/sarvam` and monitor Sarvam usage. The built-in guard is not a spending cap.

### Preview and test locally

With `SARVAM_API_KEY` set in the server environment, run `npx vercel dev` from `web/` and use the localhost URL it prints. For a static preview without live requests, run `py -m http.server 4173 --bind 127.0.0.1 --directory web` from the repository root.

Run `node --test tools/web.test.mjs` from the repository root with Node 22 or newer. The tests use mock API responses. The exported [course](web/assets/course.json) is included, so Vercel does not need an Android build. After editing the Android course, refresh the export from the repository root on Windows with a JDK and the Android SDK installed.

```powershell
.\gradlew.bat :app:compileDebugKotlin
.\tools\export-web.ps1
```

### Android download

The signed [Swalpa.apk](web/downloads/Swalpa.apk) uses the same Vercel function on first launch. The public build sends feature inputs to `https://swalpa-swalpa-web.vercel.app/api/sarvam` and contains no developer key. Deploy the function and APK together. Rotating the Vercel key only requires redeploying the server. If you change the production domain, update `SWALPA_ENDPOINT` in [app/build.gradle.kts](app/build.gradle.kts) and rebuild the download.

**Home → Preferences** optionally accepts a personal key. With a personal key, the app calls Sarvam directly and enables the developer API Lab. Remove the personal key to resume hosted service. Keep development builds private because they can contain the developer key from `.env`.

To update the download, run `.\gradlew.bat :app:assemblePublicDemo`. Sign the unsigned APK with the same private signing key, verify the signature with `apksigner verify` and replace only `web/downloads/Swalpa.apk`. Keep signing credentials outside the deployment and source control.

## Using Swalpa on Android

- **First launch** lets you try a phrase or listen to a metro example before continuing. You can skip the microphone and replay the introduction from Preferences.
- **Translate** detects speech automatically. Tap the mic, speak and pause. [Saaras v4](https://docs.sarvam.ai/api/api-guides-tutorials/speech-to-text/how-to/select-output-mode) returns the English meaning, which Swalpa uses to look up or translate the Kannada phrase. The input field shows this meaning for editing. Swap directions for a Kannada reply in English.
- **Home** opens a one-phrase translator, a two-way conversation or one of six Bengaluru phrase libraries. Pick **More phrases** for variations, or jump into practice.
- **Snap & Speak** opens the camera or Android photo picker. Preview the picture, then choose **Send photo & get phrases**. Pick an intent to see a Kannada starter, pronunciation, meaning and a possible reply. Listen, bookmark, open Live Talk with the starter, practise the scene or review the starters. **Edit scene** sends only your description. **Explore a café example** loads bundled phrases without an upload.
- **Ask about this photo** opens from the preview or phrase results. Type a question, tap a suggestion or dictate with the mic. Review the draft and press Send. Follow up in the same chat, play a Kannada line, save it, show it full screen or use it in Live Talk. A text-only scene also supports questions.
- **Live talk** translates one turn at a time. Tap **To Kannada** to speak or **To English** for a Kannada reply, then pause or tap Stop. Swap the keyboard direction to type in English or Kannada. Play either language or slow down Kannada.
- **Learn** follows 30 stops through [17 illustrated Bengaluru locations](docs/trail.md). Tap a landmark or the **i** beside the place name for its story and a Kannada phrase. Browse with the arrows, then choose **Show on map** to visit a place without changing lesson progress. Open Lessons to browse 67 lessons across ten chapters. Listen, identify a phrase, arrange words in longer expressions, then try it from memory. Speak or type in Kannada or Roman letters. Matching checks words against the lesson example and does not grade pronunciation. Start the related conversation from the completion screen.
- **Practice** includes twelve roles and a custom setting. Try Mixed, English or Kannada speech, turn off inline coaching under Hints and review the conversation at the end. Hear a reply trains listening. Catch the price progresses from tens through similar prices to larger fares.
- **Saved** lets you search, organise bookmarks into collections, and review a filtered selection. Preferences controls reading order, hidden English meanings, offline storage and optional developer settings.

## Progress and offline use

A first lesson completion earns 10 XP. A successful scheduled recall earns 5 XP. The review intervals are 1, 3, 7, 14 and 30 days. Misses and revealed answers return to the due queue. A correct listening or price answer earns 5 XP. Completing a roleplay with at least three replies and reported communication feedback earns 10 XP. Translation and playback do not earn XP. The daily goal counts credited learning actions.

The path, phrase library, typed recall and saved items work locally. The app caches recent single translations and previously played library audio in a bounded private cache. Android may evict it. First playback, new translations, speech recognition and roleplay require Sarvam access. Live talk does not add new translations to the cache. Opening a bookmark plays synthesised audio, not a recording of the speaker.

---

## Android Snap & Speak privacy and setup

Swalpa first asks for a short scene label, then generates Kannada phrases from that text. If the model cannot identify the scene, choose a suggested situation or describe it. Incomplete phrase sets can trigger one additional text-only request.

Photo analysis uses [Gemma 4 via Sarvam Token Factory](https://docs.sarvam.ai/api/token-factory/models/gemma-4-31b) at `POST /v2/chat/completions` with the configured Sarvam key. Text-only descriptions use the same model without attaching the photo. Both require connectivity and API credits. Review suggestions before using them.

Each photo question sends the resized photo again along with the question, selected scene context and up to six recent exchanges. Questions about a scene with no photo use text only. Dictation sends audio to Sarvam for transcription before you review the draft. Chats remain in memory for the current session. Start over to clear the photo and chat. Bookmarked lines are retained separately.

Swalpa resizes images to at most 1024 pixels on the long side and re-encodes them as JPEG without the original metadata. Avoid pictures containing faces, IDs or sensitive information. The camera writes a temporary file in private cache that Swalpa deletes after reading or cancellation. Gallery originals stay in place. Photo previews are held in memory for this screen. Saved or reviewed phrases can persist on the device.

## Tech Stack

- **Android** uses Kotlin, Jetpack Compose and Material 3.
- **Web** uses JavaScript modules, CSS, Web Audio and a Node.js Vercel function.
- **Networking & Audio**: OkHttp, Android `AudioRecord` (16 kHz WAV), `MediaPlayer`
- **AI Backend**: [Sarvam AI APIs](https://docs.sarvam.ai) (`api.sarvam.ai`)

---

## Android setup and build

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
