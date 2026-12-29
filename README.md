# Swalpa · Kannada for everyday Bengaluru

Take a photo, find the Kannada words you need and hear what someone might say back.

## 1. Try Swalpa

**[Open the web app](https://swalpa-swalpa-web.vercel.app/)** · [Download the Android APK](https://swalpa-swalpa-web.vercel.app/downloads/Swalpa.apk) · [Watch the 40-second demo](https://swalpa-swalpa-web.vercel.app/assets/tour.mp4)

No account or API key needed. On desktop, **the phone on the page is interactive**. Click inside it to use the app. On mobile, the app fills the screen.

### Start with Snap & Speak

1. Open **Snap & Speak → At the vegetable market** in the web app. The example works without camera or microphone access.
2. Pick a phrase, listen to it in Kannada and check what the seller might say back.
3. Tap **“How do I ask for a bag?”** to try a follow-up. Then try a photo of your own.

### What else can I do?

| I want to… | Open |
| --- | --- |
| Translate a phrase into Kannada | **Translate** · Speak or type, then play the translation aloud. |
| Talk to someone in person | **Live Talk** · Take turns speaking and hear each side translated. |
| Find a line for a delivery, bus trip or auto ride | **Situations** · Browse ready-to-use phrases and save favourites. |
| Learn a little every day | **Learn** · Follow 67 lessons across 30 stops on a pixel-art map of Bengaluru. Tap **i** to discover [17 local landmarks](docs/trail.md). |
| Rehearse a conversation | **Practice** · Try asking an auto driver to take you to MG Road by meter, or choose your own scenario. |

Progress and saved phrases stay on your device or browser. Online features send relevant text, speech or photos to Sarvam. Photo follow-ups can resend the image and recent chat. Avoid sensitive details and use **Start over** to clear the scene.

---

## 2. For developers

[Android source](app/src/main/java/com/sarvam/prototype) · [Web source](web/) · [Sarvam integration](web/api/_lib/provider.js)

Android uses Kotlin and Jetpack Compose. The web app uses JavaScript and CSS. Both public versions call a [Vercel function](web/api/sarvam.js) that keeps the Sarvam API key on the server.

### How Swalpa uses Sarvam

| Product | What it does in Swalpa |
| --- | --- |
| **Token Factory · Gemma 4** | Identifies the scene in a photo, suggests Kannada phrases and answers follow-up questions in Snap & Speak. |
| **Sarvam 105B** | Plays the conversation partner in Practice and suggests natural ways to phrase a reply. |
| **Saaras v4** | Transcribes speech and converts multilingual speech into English for translation into Kannada. |
| **Mayura / Sarvam Translate** | Translates text between English and Kannada. |
| **Bulbul v3** | Reads phrases, translations and replies aloud. |
| **Dictate** | Turns spoken input into an editable text draft. |
| **Sarvam Prism** | Checks whether a learner’s answer on the web conveys the intended meaning, including Kannada typed in Roman letters. |

The Android API Lab also includes a **Voice Agents** demo. It combines Saaras, Sarvam 105B and Bulbul for a spoken conversation.

### Get the code

```sh
git clone https://github.com/sreejithm26/swalpa-swalpa.git
cd swalpa-swalpa
```

### Run the web app

Use Node.js 22 or newer. Set `SARVAM_API_KEY` in the server environment for live requests, then run the following and open the local URL printed by Vercel.

```sh
cd web
npx vercel dev
```

Run the tests from the repository root with `node --test tools/web.test.mjs`. They use mock responses.

**Deploy to Vercel** with `web` as the root directory, **Other** as the framework and no build command. Add `SARVAM_API_KEY` under **Settings → Environment Variables**, then deploy. Translate a new sentence to verify the key. Public requests use your credits, so monitor usage and rate-limit `/api/sarvam`.

### Run Android

Open the repository in Android Studio with Android SDK 35 installed. Create a local `.env` file in the repository root with `SARVAM_API_KEY=your_key_here`. Select the **debug** build and press **Run**, or use PowerShell with a connected device.

```powershell
.\gradlew.bat :app:assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.sarvam.prototype/.MainActivity
```

**Keep debug builds private.** They embed the local key. For distribution, set `SWALPA_ENDPOINT` in [app/build.gradle.kts](app/build.gradle.kts) to your deployed function, run `.\gradlew.bat :app:assemblePublicDemo`, sign the APK and verify it with `apksigner verify` before replacing [the public download](web/downloads/Swalpa.apk).

<details>
<summary>Refresh the web course after editing Android lessons</summary>

The [web course](web/assets/course.json) is already included. To update it, run these commands from the repository root on Windows.

```powershell
.\gradlew.bat :app:compileDebugKotlin
.\tools\export-web.ps1
```

</details>
