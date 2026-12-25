package com.sarvam.prototype.ui.screens.speak

import android.Manifest
import android.content.Context
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.audio.WavAudioRecorder
import com.sarvam.prototype.data.SarvamApiClient
import kotlinx.coroutines.*
import java.io.File

internal enum class SpeechInput(val language: String?) {
    English("en-IN"), Kannada("kn-IN"), Practice(null)
}

internal class SpeechControls(
    private val context: Context,
    private val scope: CoroutineScope,
    private val client: SarvamApiClient,
    private val player: AudioPlayer
) {
    var recording by mutableStateOf<SpeechInput?>(null)
        private set
    var transcribing by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
    var playing by mutableStateOf(false)
        private set
    private var capture: Job? = null
    private var playback: Job? = null
    private val recorder = WavAudioRecorder()
    lateinit var request: (SpeechInput) -> Unit

    fun toggle(language: SpeechInput) {
        if (recording != null) recorder.stop()
        else if (!transcribing) request(language)
    }

    fun record(language: SpeechInput, onSpeech: (SpeechInput, String) -> Unit) {
        if (capture?.isActive == true) return
        silence()
        error = null
        capture = scope.launch {
            var file: File? = null
            try {
                recording = language
                val output = File.createTempFile("speech", ".wav", context.cacheDir)
                file = output
                val start = SystemClock.elapsedRealtime()
                var lastVoice = 0L
                recorder.recordToFile(output) { level ->
                    val now = SystemClock.elapsedRealtime()
                    if (level > .055f) lastVoice = now
                    if (now - start >= 30_000 || (lastVoice != 0L && now - lastVoice > 1600)) recorder.stop()
                }.getOrThrow()
                recording = null
                transcribing = true
                val dictated = if (language == SpeechInput.English) {
                    client.dictate(output, languageCode = "en-IN").getOrNull()?.cleanText?.takeIf { it.isNotBlank() }
                } else null
                val text = dictated ?: client.speechToText(output, languageCode = language.language).getOrThrow().transcript
                if (text.isBlank()) error = "No speech detected. Try again or type."
                else onSpeech(language, text.trim())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Couldn’t hear that. Try typing instead."
            } finally {
                recording = null
                transcribing = false
                file?.delete()
            }
        }
    }

    fun play(text: String, language: String = "kn-IN", pace: Float = 1f) {
        if (recording != null) return
        silence()
        error = null
        playing = true
        playback = scope.launch {
            client.textToSpeech(text, languageCode = language, pace = pace).onSuccess {
                player.playBase64Wav(it.base64Wav, onComplete = { playing = false },
                    onError = { reason -> playing = false; error = reason })
            }.onFailure {
                playing = false
                error = "Audio unavailable. You can still read or save the text."
            }
        }
    }

    fun silence() {
        playback?.cancel()
        player.stop()
        playing = false
    }

    fun stop() {
        recorder.stop()
        capture?.cancel()
        silence()
    }
}

@Composable
internal fun rememberSpeechControls(
    client: SarvamApiClient, player: AudioPlayer, onSpeech: (SpeechInput, String) -> Unit
): SpeechControls {
    val context = LocalContext.current.applicationContext
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val scope = rememberCoroutineScope()
    val controls = remember { SpeechControls(context, scope, client, player) }
    val latest by rememberUpdatedState(onSpeech)
    var pending by remember { mutableStateOf<SpeechInput?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        val requested = pending
        pending = null
        if (allowed && requested != null) controls.record(requested, latest)
        else if (!allowed) controls.error = "Microphone access is off. You can still type."
    }
    SideEffect {
        controls.request = {
            pending = it
            permission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                pending = null
                controls.stop()
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            controls.stop()
        }
    }
    return controls
}
