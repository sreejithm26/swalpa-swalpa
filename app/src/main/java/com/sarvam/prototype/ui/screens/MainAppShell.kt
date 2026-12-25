package com.sarvam.prototype.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.MainTab
import com.sarvam.prototype.ui.components.SwalpaBottomNavBar
import com.sarvam.prototype.ui.screens.apilab.*
import com.sarvam.prototype.ui.screens.learn.LearnScreen
import com.sarvam.prototype.ui.screens.learn.LessonPlayerScreen
import com.sarvam.prototype.ui.screens.practice.PracticeScreen
import com.sarvam.prototype.ui.screens.practice.PriceDrillScreen
import com.sarvam.prototype.ui.screens.saved.SavedScreen
import com.sarvam.prototype.ui.screens.saved.SavedVariationScreen
import com.sarvam.prototype.ui.screens.saved.SavedReviewScreen
import com.sarvam.prototype.ui.screens.speak.*

private sealed interface Destination {
    data class Phrases(val situation: String) : Destination
    data class Translate(val situation: String = "General") : Destination
    data class Live(val first: SavedPhrase? = null, val fromEnglish: Boolean = true, val help: Boolean = false) : Destination
    data class Lesson(val lesson: LessonStep) : Destination
    data object Lessons : Destination
    data class Practice(val scenario: RoleplayScenario) : Destination
    data object Prices : Destination
    data object Review : Destination
    data object Variations : Destination
    data object Settings : Destination
    data class Lab(val page: ApiLabPage = ApiLabPage.HUB) : Destination
}

@Composable
fun MainAppShell(
    initial: EntryPoint,
    configStore: SarvamConfigStore,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onReplayOnboarding: () -> Unit
) {
    var tab by rememberSaveable { mutableStateOf(if (initial == EntryPoint.LEARN) MainTab.LEARN else MainTab.SPEAK) }
    val stack = remember {
        mutableStateListOf<Destination>().apply {
            when (initial) {
                EntryPoint.TRANSLATE -> add(Destination.Translate())
                EntryPoint.LIVE -> add(Destination.Live())
                EntryPoint.LAB -> add(Destination.Lab())
                else -> Unit
            }
        }
    }
    val state = rememberSaveableStateHolder()
    val page = stack.lastOrNull()
    val screenKey = if (page == null) tab.name else "page-${stack.size}"
    var fullscreen by remember { mutableStateOf<SavedPhrase?>(null) }
    var saved by remember { mutableStateOf(configStore.getSavedPhrases()) }
    var progress by remember { mutableStateOf(configStore.getProgress()) }

    fun open(destination: Destination) {
        if (stack.lastOrNull() != destination) stack.add(destination)
    }
    fun back() {
        if (stack.isNotEmpty()) {
            state.removeState("page-${stack.size}")
            stack.removeAt(stack.lastIndex)
        } else tab = MainTab.SPEAK
    }
    fun refresh() { saved = configStore.getSavedPhrases() }
    fun toggle(phrase: SavedPhrase) {
        val existing = saved.firstOrNull { it.kannada == phrase.kannada }
        if (existing == null) configStore.savePhrase(phrase) else configStore.removePhrase(existing.id)
        refresh()
    }
    fun award(points: Int, situation: String) {
        progress = configStore.awardXp(points, practicedSituation = situation)
    }
    fun show(phrase: SavedPhrase) {
        audioPlayer.stop()
        fullscreen = phrase
    }
    fun translate(situation: String) = open(Destination.Translate(situation))
    fun lesson(step: LessonStep) = open(Destination.Lesson(step))

    BackHandler(enabled = page != null || tab != MainTab.SPEAK, onBack = ::back)
    DisposableEffect(screenKey) { onDispose { audioPlayer.stop() } }
    val map = page == null && tab == MainTab.LEARN
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Box(Modifier.fillMaxSize()
            .then(if (map) Modifier else Modifier.statusBarsPadding())
            .then(if (page != null) Modifier.navigationBarsPadding() else Modifier)
        ) {
            state.SaveableStateProvider(screenKey) {
                when (page) {
                    is Destination.Phrases -> BrowseQuickPhrasesScreen(
                        page.situation, apiClient, audioPlayer, saved, ::toggle, ::show, ::award,
                        onSaySomethingElse = ::translate,
                        onOpenHelp = { open(Destination.Live(help = true)) },
                        onPractice = { situation ->
                            open(Destination.Practice(practiceScenarios.first { it.situation == situation }))
                        },
                        onBack = ::back
                    )
                    is Destination.Translate -> SayItFlowScreen(
                        page.situation, apiClient, audioPlayer, saved, ::toggle, ::show,
                        onListenReply = { phrase, english -> open(Destination.Live(phrase, english)) },
                        onAwardXp = ::award, onBack = ::back
                    )
                    is Destination.Live, is Destination.Practice -> ConversationScreen(
                        apiClient, audioPlayer, saved, ::toggle, ::show, ::award, ::back,
                        scene = (page as? Destination.Practice)?.scenario,
                        firstPhrase = (page as? Destination.Live)?.first,
                        firstFromEnglish = (page as? Destination.Live)?.fromEnglish ?: true,
                        showHelpInitially = (page as? Destination.Live)?.help == true
                    )
                    Destination.Lessons -> LessonIndex(progress, ::lesson, ::back)
                    is Destination.Lesson -> LessonPlayerScreen(
                        page.lesson, apiClient, audioPlayer, saved, ::toggle,
                        onCompleteLesson = {
                            progress = configStore.awardXp(30, it.id, it.situation)
                            back()
                        }, onExit = ::back
                    )
                    Destination.Prices -> PriceDrillScreen(
                        apiClient, audioPlayer,
                        onSavePair = { configStore.savePhrase(it); refresh() },
                        onAwardXp = { award(it, "Buying") }, onExit = ::back
                    )
                    Destination.Review -> SavedReviewScreen(
                        saved, apiClient, audioPlayer, onAwardXp = ::award, onExit = ::back
                    )
                    Destination.Variations -> SavedVariationScreen(
                        apiClient, audioPlayer, onAwardXp = ::award, onExit = ::back
                    )
                    is Destination.Lab -> when (page.page) {
                        ApiLabPage.HUB -> ApiLabScreen(
                            configStore, onBack = ::back, onSelectPage = { open(Destination.Lab(it)) },
                            onOpenKeySettings = { open(Destination.Settings) }
                        )
                        ApiLabPage.SARVAM_105B -> Sarvam105bTestScreen(apiClient, ::back)
                        ApiLabPage.SAARAS -> SaarasTestScreen(apiClient, ::back)
                        ApiLabPage.BULBUL -> BulbulTestScreen(apiClient, audioPlayer, ::back)
                        ApiLabPage.DICTATE -> DictateTestScreen(apiClient, ::back)
                        ApiLabPage.TRANSLATE -> TranslateTestScreen(apiClient, audioPlayer, ::back)
                        ApiLabPage.VOICE_AGENTS -> VoiceAgentsTestScreen(apiClient, audioPlayer, ::back)
                    }
                    Destination.Settings, null -> when (if (page == Destination.Settings) MainTab.SAVED else tab) {
                        MainTab.SPEAK -> SpeakScreen(
                            progress = progress,
                            onOpenSayIt = { open(Destination.Phrases(it)) },
                            onOpenSayItComposer = ::translate,
                            onOpenConversation = { open(Destination.Live()) },
                            onOpenTrail = { tab = MainTab.LEARN },
                            onOpenAskAgain = { open(Destination.Live(help = true)) },
                            onOpenPreferences = { open(Destination.Settings) },
                            onOpenApiLab = { open(Destination.Lab()) }
                        )
                        MainTab.LEARN -> LearnScreen(progress, { open(Destination.Lessons) }, ::lesson)
                        MainTab.PRACTICE -> PracticeScreen(
                            onStartRoleplay = { open(Destination.Practice(it)) },
                            onStartPriceDrill = { open(Destination.Prices) },
                            onStartVariations = { open(Destination.Variations) },
                            onOpenSavedTab = { tab = MainTab.SAVED }
                        )
                        MainTab.SAVED -> SavedScreen(
                            saved, { translate("General") }, configStore, apiClient, audioPlayer,
                            showPreferences = page == Destination.Settings,
                            onPreferences = { open(Destination.Settings) },
                            onBack = ::back,
                            onPhrasesChanged = ::refresh,
                            onStartReviewSession = { open(Destination.Review) },
                            onReplayOnboarding = onReplayOnboarding,
                            onShowFullscreen = ::show
                        )
                    }
                }
            }
        }
        if (page == null) Box(Modifier.align(Alignment.BottomCenter)) {
            SwalpaBottomNavBar(selectedTab = tab, onSelectTab = { tab = it })
        }
    }

    // Keep the underlying draft, recording controls and conversation in composition.
    fullscreen?.let { phrase ->
        fun close() { audioPlayer.stop(); fullscreen = null }
        Dialog(onDismissRequest = ::close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            ShowFullscreenOverlay(
                phrase, apiClient, audioPlayer,
                inConversation = page is Destination.Live || page is Destination.Practice,
                onUnderstandReply = { close(); open(Destination.Live(phrase)) },
                onClose = ::close
            )
        }
    }
}
