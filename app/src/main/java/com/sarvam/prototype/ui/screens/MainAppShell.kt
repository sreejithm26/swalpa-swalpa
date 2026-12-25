package com.sarvam.prototype.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.LessonStep
import com.sarvam.prototype.data.SarvamApiClient
import com.sarvam.prototype.data.SarvamConfigStore
import com.sarvam.prototype.data.SavedPhrase
import com.sarvam.prototype.ui.components.MainTab
import com.sarvam.prototype.ui.components.SwalpaBottomNavBar
import com.sarvam.prototype.ui.screens.apilab.ApiLabPage
import com.sarvam.prototype.ui.screens.apilab.ApiLabScreen
import com.sarvam.prototype.ui.screens.apilab.BulbulTestScreen
import com.sarvam.prototype.ui.screens.apilab.DictateTestScreen
import com.sarvam.prototype.ui.screens.apilab.SaarasTestScreen
import com.sarvam.prototype.ui.screens.apilab.Sarvam105bTestScreen
import com.sarvam.prototype.ui.screens.apilab.TranslateTestScreen
import com.sarvam.prototype.ui.screens.apilab.VoiceAgentsTestScreen
import com.sarvam.prototype.ui.screens.learn.LearnScreen
import com.sarvam.prototype.ui.screens.learn.LessonPlayerScreen
import com.sarvam.prototype.ui.screens.practice.DeliveryRoleplayScreen
import com.sarvam.prototype.ui.screens.practice.PracticeScreen
import com.sarvam.prototype.ui.screens.practice.PriceDrillScreen
import com.sarvam.prototype.ui.screens.saved.SavedScreen
import com.sarvam.prototype.ui.screens.speak.SayItFlowScreen
import com.sarvam.prototype.ui.screens.speak.ShowFullscreenOverlay
import com.sarvam.prototype.ui.screens.speak.SpeakScreen
import com.sarvam.prototype.ui.screens.speak.UnderstandFlowScreen
import com.sarvam.prototype.ui.theme.SwalpaColors

private sealed interface SubRoute {
    data object None : SubRoute
    data class SayIt(val situation: String) : SubRoute
    data class Understand(val askAgain: Boolean) : SubRoute
    data class Lesson(val lesson: LessonStep) : SubRoute
    data object DeliveryRoleplay : SubRoute
    data object PriceDrill : SubRoute
    data class ApiPage(val page: ApiLabPage) : SubRoute
}

@Composable
fun MainAppShell(
    initialTab: MainTab,
    preferredSituation: String,
    configStore: SarvamConfigStore,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer
) {
    var selectedTab by remember { mutableStateOf(initialTab) }
    var subRoute by remember { mutableStateOf<SubRoute>(SubRoute.None) }
    var fullscreenPhrase by remember { mutableStateOf<SavedPhrase?>(null) }
    var savedPhrases by remember { mutableStateOf(configStore.getSavedPhrases()) }
    var openPreferences by remember { mutableStateOf(false) }

    fun refreshSaved() {
        savedPhrases = configStore.getSavedPhrases()
    }

    fullscreenPhrase?.let { phrase ->
        ShowFullscreenOverlay(
            phrase = phrase,
            apiClient = apiClient,
            audioPlayer = audioPlayer,
            onClose = { fullscreenPhrase = null }
        )
        return
    }

    val showBottomBar = subRoute == SubRoute.None

    Scaffold(
        containerColor = SwalpaColors.Background,
        bottomBar = {
            if (showBottomBar) {
                SwalpaBottomNavBar(
                    selectedTab = selectedTab,
                    onSelectTab = { tab ->
                        openPreferences = false
                        selectedTab = tab
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SwalpaColors.Background)
                .statusBarsPadding()
                .padding(innerPadding)
        ) {
            when (val route = subRoute) {
                is SubRoute.SayIt -> SayItFlowScreen(
                    initialSituation = route.situation,
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    savedPhrases = savedPhrases,
                    onToggleSave = { phrase ->
                        val exists = savedPhrases.firstOrNull { it.kannada == phrase.kannada }
                        if (exists != null) configStore.removePhrase(exists.id)
                        else configStore.savePhrase(phrase)
                        refreshSaved()
                    },
                    onShowFullscreen = { fullscreenPhrase = it },
                    onBack = { subRoute = SubRoute.None }
                )

                is SubRoute.Understand -> UnderstandFlowScreen(
                    startOnAskAgain = route.askAgain,
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    onBack = { subRoute = SubRoute.None }
                )

                is SubRoute.Lesson -> LessonPlayerScreen(
                    lesson = route.lesson,
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    onExit = { subRoute = SubRoute.None }
                )

                SubRoute.DeliveryRoleplay -> DeliveryRoleplayScreen(
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    onExit = { subRoute = SubRoute.None }
                )

                SubRoute.PriceDrill -> PriceDrillScreen(
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    onExit = { subRoute = SubRoute.None }
                )

                is SubRoute.ApiPage -> when (route.page) {
                    ApiLabPage.HUB -> subRoute = SubRoute.None
                    ApiLabPage.SARVAM_105B -> Sarvam105bTestScreen(apiClient) { subRoute = SubRoute.None }
                    ApiLabPage.SAARAS -> SaarasTestScreen(apiClient) { subRoute = SubRoute.None }
                    ApiLabPage.BULBUL -> BulbulTestScreen(apiClient, audioPlayer) { subRoute = SubRoute.None }
                    ApiLabPage.DICTATE -> DictateTestScreen(apiClient) { subRoute = SubRoute.None }
                    ApiLabPage.TRANSLATE -> TranslateTestScreen(apiClient, audioPlayer) { subRoute = SubRoute.None }
                    ApiLabPage.VOICE_AGENTS -> VoiceAgentsTestScreen(apiClient, audioPlayer) { subRoute = SubRoute.None }
                }

                SubRoute.None -> when (selectedTab) {
                    MainTab.SPEAK -> SpeakScreen(
                        onOpenSayIt = { sit -> subRoute = SubRoute.SayIt(sit) },
                        onOpenUnderstand = { subRoute = SubRoute.Understand(askAgain = false) },
                        onOpenAskAgain = { subRoute = SubRoute.Understand(askAgain = true) },
                        onOpenPreferences = {
                            openPreferences = true
                            selectedTab = MainTab.SAVED
                        }
                    )

                    MainTab.LEARN -> LearnScreen(
                        preferredSituation = preferredSituation,
                        onOpenLesson = { lesson -> subRoute = SubRoute.Lesson(lesson) }
                    )

                    MainTab.PRACTICE -> PracticeScreen(
                        onStartDeliveryRoleplay = { subRoute = SubRoute.DeliveryRoleplay },
                        onStartPriceDrill = { subRoute = SubRoute.PriceDrill },
                        onOpenSavedTab = { selectedTab = MainTab.SAVED }
                    )

                    MainTab.SAVED -> SavedScreen(
                        phrases = savedPhrases,
                        configStore = configStore,
                        apiClient = apiClient,
                        audioPlayer = audioPlayer,
                        showPreferencesInitially = openPreferences,
                        onPhrasesChanged = ::refreshSaved,
                        onShowFullscreen = { fullscreenPhrase = it }
                    )

                    MainTab.API_LAB -> ApiLabScreen(
                        configStore = configStore,
                        onSelectPage = { page -> subRoute = SubRoute.ApiPage(page) },
                        onOpenKeySettings = {
                            openPreferences = true
                            selectedTab = MainTab.SAVED
                        }
                    )
                }
            }
        }
    }
}
