package com.sarvam.prototype

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.data.PhraseCache
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SarvamConfigStore
import com.sarvam.prototype.ui.screens.EntryPoint
import com.sarvam.prototype.ui.screens.LaunchScreen
import com.sarvam.prototype.ui.screens.MainAppShell
import com.sarvam.prototype.ui.screens.OnboardingScreen
import com.sarvam.prototype.ui.theme.SarvamTheme

class MainActivity : ComponentActivity() {

    private lateinit var audioPlayer: AudioPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val configStore = SarvamConfigStore(applicationContext)
        val apiClient = SarvamApiClient(PhraseCache(java.io.File(cacheDir, "swalpa_phrases"))) { configStore.getApiKey() }
        audioPlayer = AudioPlayer(applicationContext)

        setContent {
            SarvamTheme {
                var welcome by rememberSaveable { mutableStateOf(!configStore.hasCompletedOnboarding()) }
                var pending by rememberSaveable { mutableStateOf<EntryPoint?>(null) }
                var entry by remember { mutableStateOf(EntryPoint.HOME) }
                var starter by remember { mutableStateOf<SavedPhrase?>(null) }
                val destination = pending
                if (welcome && destination == null) {
                    LaunchScreen { pending = it }
                } else if (welcome && destination != null) {
                    OnboardingScreen(destination, apiClient, audioPlayer, onBack = { pending = null }) { phrase ->
                        configStore.setOnboardingCompleted(true)
                        entry = destination
                        starter = phrase
                        pending = null
                        welcome = false
                    }
                } else {
                    MainAppShell(
                        initial = entry,
                        firstPhrase = starter,
                        configStore = configStore,
                        apiClient = apiClient,
                        audioPlayer = audioPlayer,
                        onReplayOnboarding = { welcome = true }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::audioPlayer.isInitialized) {
            audioPlayer.stop()
        }
    }
}
