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
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SarvamConfigStore
import com.sarvam.prototype.ui.components.MainTab
import com.sarvam.prototype.ui.screens.LaunchScreen
import com.sarvam.prototype.ui.screens.MainAppShell
import com.sarvam.prototype.ui.screens.SituationPickerScreen
import com.sarvam.prototype.ui.theme.SarvamTheme

private enum class RootDestination {
    LAUNCH,
    SITUATION_PICKER,
    MAIN_APP
}

class MainActivity : ComponentActivity() {

    private lateinit var audioPlayer: AudioPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val configStore = SarvamConfigStore(applicationContext)
        val apiClient = SarvamApiClient { configStore.getApiKey() }
        audioPlayer = AudioPlayer(applicationContext)

        setContent {
            SarvamTheme {
                var root by remember {
                    mutableStateOf(
                        if (configStore.hasCompletedOnboarding()) RootDestination.MAIN_APP
                        else RootDestination.LAUNCH
                    )
                }
                var startTab by remember { mutableStateOf(MainTab.SPEAK) }
                var situation by remember { mutableStateOf(configStore.getSelectedSituation()) }

                when (root) {
                    RootDestination.LAUNCH -> LaunchScreen(
                        onSaySomethingClick = {
                            configStore.setOnboardingCompleted(true)
                            startTab = MainTab.SPEAK
                            root = RootDestination.MAIN_APP
                        },
                        onTeachMeClick = {
                            root = RootDestination.SITUATION_PICKER
                        },
                        onOpenApiLabClick = {
                            configStore.setOnboardingCompleted(true)
                            startTab = MainTab.SPEAK
                            root = RootDestination.MAIN_APP
                        }
                    )

                    RootDestination.SITUATION_PICKER -> SituationPickerScreen(
                        initialSituation = situation,
                        onBack = { root = RootDestination.LAUNCH },
                        onStart = { picked ->
                            situation = picked
                            configStore.setSelectedSituation(picked)
                            configStore.setOnboardingCompleted(true)
                            startTab = MainTab.LEARN
                            root = RootDestination.MAIN_APP
                        },
                        onSkip = {
                            configStore.setOnboardingCompleted(true)
                            startTab = MainTab.LEARN
                            root = RootDestination.MAIN_APP
                        }
                    )

                    RootDestination.MAIN_APP -> MainAppShell(
                        initialTab = startTab,
                        preferredSituation = situation,
                        configStore = configStore,
                        apiClient = apiClient,
                        audioPlayer = audioPlayer,
                        onReplayOnboarding = {
                            root = RootDestination.LAUNCH
                        }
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
