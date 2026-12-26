package com.sarvam.prototype

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.PhraseCache
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SarvamConfigStore
import com.sarvam.prototype.ui.screens.EntryPoint
import com.sarvam.prototype.ui.screens.LaunchScreen
import com.sarvam.prototype.ui.screens.MainAppShell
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
                var entry by remember {
                    mutableStateOf(if (configStore.hasCompletedOnboarding()) EntryPoint.HOME else null)
                }
                val start = entry
                if (start == null) {
                    LaunchScreen { destination ->
                        configStore.setOnboardingCompleted(true)
                        entry = destination
                    }
                } else {
                    MainAppShell(
                        initial = start,
                        configStore = configStore,
                        apiClient = apiClient,
                        audioPlayer = audioPlayer,
                        onReplayOnboarding = { entry = null }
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
