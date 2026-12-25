package com.sarvam.prototype.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.LessonStep
import com.sarvam.prototype.data.RoleplayScenario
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
import com.sarvam.prototype.ui.screens.saved.SavedVariationScreen
import com.sarvam.prototype.ui.screens.speak.BrowseQuickPhrasesScreen
import com.sarvam.prototype.ui.screens.speak.SayItFlowScreen
import com.sarvam.prototype.ui.screens.speak.ShowFullscreenOverlay
import com.sarvam.prototype.ui.screens.speak.SpeakScreen
import com.sarvam.prototype.ui.screens.speak.UnderstandFlowScreen
import com.sarvam.prototype.ui.theme.SwalpaColors

private sealed interface SubRoute {
    data object None : SubRoute
    data class QuickPhrases(val situation: String) : SubRoute
    data class SayIt(val situation: String) : SubRoute
    data class Understand(val askAgain: Boolean) : SubRoute
    data class Lesson(val lesson: LessonStep) : SubRoute
    data class Roleplay(val scenario: RoleplayScenario) : SubRoute
    data object PriceDrill : SubRoute
    data object SavedVariation : SubRoute
    data class ApiPage(val page: ApiLabPage) : SubRoute
    data object ApiLabHub : SubRoute
}

@Composable
fun MainAppShell(
    initialTab: MainTab,
    configStore: SarvamConfigStore,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onReplayOnboarding: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(initialTab) }
    var subRoute by remember { mutableStateOf<SubRoute>(SubRoute.None) }
    var fullscreenPhrase by remember { mutableStateOf<SavedPhrase?>(null) }
    var savedPhrases by remember { mutableStateOf(configStore.getSavedPhrases()) }
    var progress by remember { mutableStateOf(configStore.getProgress()) }
    var openPreferences by remember { mutableStateOf(false) }

    fun refreshSaved() {
        savedPhrases = configStore.getSavedPhrases()
    }

    fun awardXp(points: Int, lessonId: String? = null, situation: String? = null) {
        progress = configStore.awardXp(points, lessonId, situation)
    }

    fun toggleSavePhrase(phrase: SavedPhrase) {
        val exists = savedPhrases.firstOrNull { it.kannada == phrase.kannada }
        if (exists != null) configStore.removePhrase(exists.id)
        else configStore.savePhrase(phrase)
        refreshSaved()
    }

    fullscreenPhrase?.let { phrase ->
        ShowFullscreenOverlay(
            phrase = phrase,
            apiClient = apiClient,
            audioPlayer = audioPlayer,
            onUnderstandReply = {
                fullscreenPhrase = null
                subRoute = SubRoute.Understand(askAgain = false)
            },
            onClose = { fullscreenPhrase = null }
        )
        return
    }

    val showBottomBar = subRoute == SubRoute.None
    val showTrail = showBottomBar && selectedTab == MainTab.LEARN
    val trailState = rememberSaveableStateHolder()
    val rootBg = Color(0xFFFAFAFC)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(rootBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (showTrail) Modifier else Modifier.statusBarsPadding())
                .then(if (!showBottomBar) Modifier.navigationBarsPadding() else Modifier)
        ) {
            when (val route = subRoute) {
                is SubRoute.QuickPhrases -> BrowseQuickPhrasesScreen(
                    initialSituation = route.situation,
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    savedPhrases = savedPhrases,
                    onToggleSave = ::toggleSavePhrase,
                    onShowFullscreen = { fullscreenPhrase = it },
                    onAwardXp = { pts, sit -> awardXp(pts, situation = sit) },
                    onSaySomethingElse = { sit -> subRoute = SubRoute.SayIt(sit) },
                    onOpenHelp = { subRoute = SubRoute.Understand(askAgain = true) },
                    onBack = { subRoute = SubRoute.None }
                )

                is SubRoute.SayIt -> SayItFlowScreen(
                    initialSituation = route.situation,
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    savedPhrases = savedPhrases,
                    onToggleSave = ::toggleSavePhrase,
                    onShowFullscreen = { fullscreenPhrase = it },
                    onListenReply = { subRoute = SubRoute.Understand(askAgain = false) },
                    onAwardXp = { pts, sit -> awardXp(pts, situation = sit) },
                    onBack = { subRoute = SubRoute.None }
                )

                is SubRoute.Understand -> UnderstandFlowScreen(
                    startOnAskAgain = route.askAgain,
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    onSaveAndPractiseLater = { phrase ->
                        configStore.savePhrase(phrase)
                        refreshSaved()
                        awardXp(15, situation = phrase.situation)
                        subRoute = SubRoute.None
                        selectedTab = MainTab.SAVED
                    },
                    onOpenSayIt = { subRoute = SubRoute.SayIt("Delivery") },
                    onAwardXp = { pts, sit -> awardXp(pts, situation = sit) },
                    onBack = { subRoute = SubRoute.None }
                )

                is SubRoute.Lesson -> LessonPlayerScreen(
                    lesson = route.lesson,
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    onCompleteLesson = { lesson ->
                        awardXp(30, lessonId = lesson.id, situation = lesson.situation)
                        subRoute = SubRoute.None
                    },
                    onExit = { subRoute = SubRoute.None }
                )

                is SubRoute.Roleplay -> DeliveryRoleplayScreen(
                    scenario = route.scenario,
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    onSavePhrase = { phrase ->
                        configStore.savePhrase(phrase)
                        refreshSaved()
                    },
                    onAwardXp = { pts, sit -> awardXp(pts, situation = sit) },
                    onExit = { subRoute = SubRoute.None }
                )

                SubRoute.PriceDrill -> PriceDrillScreen(
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    onSavePair = { phrase ->
                        configStore.savePhrase(phrase)
                        refreshSaved()
                    },
                    onAwardXp = { pts -> awardXp(pts, situation = "Buying") },
                    onExit = { subRoute = SubRoute.None }
                )

                SubRoute.SavedVariation -> SavedVariationScreen(
                    apiClient = apiClient,
                    audioPlayer = audioPlayer,
                    onAwardXp = { pts, sit -> awardXp(pts, situation = sit) },
                    onExit = { subRoute = SubRoute.None }
                )

                SubRoute.ApiLabHub -> ApiLabScreen(
                    configStore = configStore,
                    onSelectPage = { page -> subRoute = SubRoute.ApiPage(page) },
                    onOpenKeySettings = {
                        subRoute = SubRoute.None
                        openPreferences = true
                        selectedTab = MainTab.SAVED
                    }
                )

                is SubRoute.ApiPage -> when (route.page) {
                    ApiLabPage.HUB -> subRoute = SubRoute.ApiLabHub
                    ApiLabPage.SARVAM_105B -> Sarvam105bTestScreen(apiClient) { subRoute = SubRoute.ApiLabHub }
                    ApiLabPage.SAARAS -> SaarasTestScreen(apiClient) { subRoute = SubRoute.ApiLabHub }
                    ApiLabPage.BULBUL -> BulbulTestScreen(apiClient, audioPlayer) { subRoute = SubRoute.ApiLabHub }
                    ApiLabPage.DICTATE -> DictateTestScreen(apiClient) { subRoute = SubRoute.ApiLabHub }
                    ApiLabPage.TRANSLATE -> TranslateTestScreen(apiClient, audioPlayer) { subRoute = SubRoute.ApiLabHub }
                    ApiLabPage.VOICE_AGENTS -> VoiceAgentsTestScreen(apiClient, audioPlayer) { subRoute = SubRoute.ApiLabHub }
                }

                SubRoute.None -> when (selectedTab) {
                    MainTab.SPEAK -> SpeakScreen(
                        progress = progress,
                        onOpenSayIt = { sit -> subRoute = SubRoute.QuickPhrases(sit) },
                        onOpenSayItComposer = { sit -> subRoute = SubRoute.SayIt(sit) },
                        onOpenUnderstand = { subRoute = SubRoute.Understand(askAgain = false) },
                        onOpenAskAgain = { subRoute = SubRoute.Understand(askAgain = true) },
                        onOpenPreferences = {
                            openPreferences = true
                            selectedTab = MainTab.SAVED
                        },
                        onOpenApiLab = { subRoute = SubRoute.ApiLabHub }
                    )

                    MainTab.LEARN -> trailState.SaveableStateProvider("trail") {
                        LearnScreen(
                            progress = progress,
                            onOpenLesson = { lesson -> subRoute = SubRoute.Lesson(lesson) }
                        )
                    }

                    MainTab.PRACTICE -> PracticeScreen(
                        progress = progress,
                        onStartRoleplay = { scenario -> subRoute = SubRoute.Roleplay(scenario) },
                        onStartPriceDrill = { subRoute = SubRoute.PriceDrill },
                        onOpenSavedTab = { selectedTab = MainTab.SAVED }
                    )

                    MainTab.SAVED -> SavedScreen(
                        phrases = savedPhrases,
                        progress = progress,
                        configStore = configStore,
                        apiClient = apiClient,
                        audioPlayer = audioPlayer,
                        showPreferencesInitially = openPreferences,
                        onPhrasesChanged = ::refreshSaved,
                        onStartReviewSession = { subRoute = SubRoute.SavedVariation },
                        onReplayOnboarding = onReplayOnboarding,
                        onShowFullscreen = { fullscreenPhrase = it }
                    )
                }
            }
        }

        if (showBottomBar) {
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                SwalpaBottomNavBar(
                    selectedTab = selectedTab,
                    onSelectTab = { tab ->
                        openPreferences = false
                        selectedTab = tab
                    }
                )
            }
        }
    }
}
