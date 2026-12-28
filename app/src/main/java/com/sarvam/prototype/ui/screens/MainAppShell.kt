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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import com.sarvam.prototype.audio.AudioPlayer
import com.sarvam.prototype.data.*
import com.sarvam.prototype.ui.components.LocalReading
import com.sarvam.prototype.ui.components.LocalStudy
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
    data class Translate(val situation: String = "General", val first: SavedPhrase? = null) : Destination
    data class Live(val first: SavedPhrase? = null, val fromEnglish: Boolean = true, val help: Boolean = false) : Destination
    data class Lesson(val lesson: LessonStep) : Destination
    data class SnapChat(val session: SnapSession) : Destination
    data class Snap(val session: SnapSession = SnapSession()) : Destination
    data object Lessons : Destination
    data class Practice(val scenario: RoleplayScenario) : Destination
    data object Prices : Destination
    data class Review(val items: List<SavedPhrase>) : Destination
    data object Listen : Destination
    data object Variations : Destination
    data object Settings : Destination
    data class Lab(val page: ApiLabPage = ApiLabPage.HUB) : Destination
}

@Composable
fun MainAppShell(
    initial: EntryPoint,
    firstPhrase: SavedPhrase?,
    configStore: SarvamConfigStore,
    apiClient: SarvamApiClient,
    audioPlayer: AudioPlayer,
    onReplayOnboarding: () -> Unit
) {
    var tab by rememberSaveable { mutableStateOf(if (initial == EntryPoint.LEARN) MainTab.LEARN else MainTab.SPEAK) }
    // Android can recreate this activity while the external picker or camera is in front.
    // Restore its result handler without writing any image data into the saved state bundle.
    var restoreSnap by rememberSaveable { mutableStateOf(false) }
    val stack = remember {
        mutableStateListOf<Destination>().apply {
            if (restoreSnap) add(Destination.Snap()) else when (initial) {
                EntryPoint.TRANSLATE -> add(Destination.Translate(first = firstPhrase))
                EntryPoint.LIVE -> add(Destination.Live(first = firstPhrase))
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

    val study = configStore.study
    var mode by remember { mutableStateOf(study.readingMode) }
    var due by remember { mutableStateOf(study.due()) }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        progress = configStore.getProgress()
        due = study.due()
    }
    fun recall(p: SavedPhrase, matched: Boolean) {
        if (study.assess(p, matched)) progress = configStore.awardXp(5, practicedSituation = p.situation)
        due = study.due()
    }
    fun open(destination: Destination) {
        if (stack.lastOrNull() != destination) stack.add(destination)
        restoreSnap = destination is Destination.Snap
    }
    fun back() {
        if (stack.isNotEmpty()) {
            state.removeState("page-${stack.size}")
            stack.removeAt(stack.lastIndex)
            restoreSnap = stack.lastOrNull() is Destination.Snap
        } else tab = MainTab.SPEAK
    }
    fun refresh() { saved = configStore.getSavedPhrases(); due = study.due() }
    fun toggle(phrase: SavedPhrase) {
        val existing = saved.firstOrNull { it.kannada == phrase.kannada }
        if (existing == null) configStore.savePhrase(phrase) else configStore.removePhrase(existing.id)
        refresh()
    }
    fun award(points: Int, situation: String) {
        progress = configStore.awardXp(points, practicedSituation = situation)
    }
    val focus = LocalFocusManager.current
    fun show(phrase: SavedPhrase) {
        focus.clearFocus(force = true)
        audioPlayer.stop()
        fullscreen = phrase
    }
    fun translate(situation: String) = open(Destination.Translate(situation))
    fun lesson(step: LessonStep) = open(Destination.Lesson(step))

    BackHandler(enabled = page != null || tab != MainTab.SPEAK, onBack = ::back)
    DisposableEffect(screenKey) { onDispose { audioPlayer.stop() } }
    CompositionLocalProvider(LocalStudy provides study, LocalReading provides mode) {
        val map = page == null && tab == MainTab.LEARN
        Box(Modifier.fillMaxSize().background(Color.White)) {
            Box(Modifier.fillMaxSize()
                .then(if (fullscreen != null) Modifier.clearAndSetSemantics { } else Modifier)
                .then(if (map) Modifier else Modifier.statusBarsPadding())
                .then(if (page != null) Modifier.navigationBarsPadding() else Modifier)
            ) {
                state.SaveableStateProvider(screenKey) {
                    when (page) {
                        is Destination.SnapChat -> SnapChatScreen(
                            page.session, apiClient, audioPlayer, saved, ::toggle, ::show,
                            onLive = { open(Destination.Live(it)) }, onBack = ::back
                        )
                        is Destination.Snap -> SnapScreen(
                            page.session, apiClient, audioPlayer, saved, ::toggle, ::show,
                            onLive = { open(Destination.Live(it)) },
                            onPractice = { open(Destination.Practice(it)) },
                            onAsk = { open(Destination.SnapChat(page.session)) },
                            onReview = { open(Destination.Review(it)) },
                            onBack = ::back
                        )
                        is Destination.Phrases -> BrowseQuickPhrasesScreen(
                            page.situation, apiClient, audioPlayer, saved, ::toggle, ::show,
                            onSaySomethingElse = ::translate,
                            onOpenHelp = { open(Destination.Live(help = true)) },
                            onPractice = { situation ->
                                open(Destination.Practice(practiceScenarios.first { it.situation == situation }))
                            },
                            onBack = ::back
                        )
                        is Destination.Translate -> SayItFlowScreen(
                            page.situation, apiClient, audioPlayer, saved, ::toggle, ::show,
                            firstPhrase = page.first,
                            onListenReply = { phrase, english -> open(Destination.Live(phrase, english)) },
                            onBack = ::back
                        )
                        is Destination.Live, is Destination.Practice -> ConversationScreen(
                            apiClient, audioPlayer, saved, ::toggle, ::show, ::award, ::back,
                            scene = (page as? Destination.Practice)?.scenario,
                            firstPhrase = (page as? Destination.Live)?.first,
                            firstFromEnglish = (page as? Destination.Live)?.fromEnglish ?: true,
                            showHelpInitially = (page as? Destination.Live)?.help == true
                        )
                        Destination.Lessons -> LessonIndex(progress, ::lesson, ::back, due.size) { open(Destination.Review(due)) }
                        is Destination.Lesson -> LessonPlayerScreen(
                            page.lesson, apiClient, audioPlayer, saved, ::toggle,
                            completed = page.lesson.id in progress.completedLessonIds,
                            onRecall = ::recall,
                            onCompleteLesson = { lesson ->
                                progress = configStore.awardXp(10, lesson.id, lesson.situation)
                                lesson.phrases().forEach(study::introduce)
                                due = study.due()
                            },
                            onPractice = { open(Destination.Practice(it)) }, onExit = ::back
                        )
                        Destination.Prices -> PriceDrillScreen(
                            apiClient, audioPlayer,
                            onSavePair = { configStore.savePhrase(it); refresh() },
                            onAwardXp = { award(it, "Buying") }, onExit = ::back
                        )
                        is Destination.Review -> SavedReviewScreen(
                            page.items, apiClient, audioPlayer, ::recall, ::back
                        )
                        Destination.Listen -> com.sarvam.prototype.ui.screens.practice.ListenScreen(
                            apiClient, audioPlayer, ::award, ::back
                        )
                        Destination.Variations -> SavedVariationScreen(
                            apiClient, audioPlayer, onExit = ::back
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
                                onSnap = { open(Destination.Snap()) },
                                onOpenSayIt = { open(Destination.Phrases(it)) },
                                onOpenSayItComposer = ::translate,
                                onOpenConversation = { open(Destination.Live()) },
                                onOpenTrail = { tab = MainTab.LEARN },
                                onOpenAskAgain = { open(Destination.Live(help = true)) },
                                onOpenPreferences = { open(Destination.Settings) },
                                dueCount = due.size, onReview = { open(Destination.Review(due)) }
                            )
                            MainTab.LEARN -> LearnScreen(progress, { open(Destination.Lessons) }, ::lesson)
                            MainTab.PRACTICE -> PracticeScreen(
                                onStartRoleplay = { open(Destination.Practice(it)) },
                                progress = progress,
                                onListen = { open(Destination.Listen) },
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
                                onStartReviewSession = { open(Destination.Review(it)) },
                                dueCount = due.size, onDue = { open(Destination.Review(due)) },
                                onMode = { mode = it; study.readingMode = it },
                                onLab = { open(Destination.Lab()) },
                                onReplayOnboarding = onReplayOnboarding,
                                onShowFullscreen = ::show
                            )
                        }
                    }
                }
            }
            if (page == null && fullscreen == null) Box(Modifier.align(Alignment.BottomCenter)) {
                SwalpaBottomNavBar(selectedTab = tab, onSelectTab = { tab = it })
            }
            // Keep the conversation mounted. The overlay owns back and blocks taps on the page below.
            fullscreen?.let { phrase ->
                fun close() { audioPlayer.stop(); fullscreen = null }
                BackHandler(onBack = ::close)
                Box(Modifier.matchParentSize().pointerInput(Unit) { }.semantics { paneTitle = "Show phrase" }) {
                    ShowFullscreenOverlay(
                        phrase, apiClient, audioPlayer,
                        inConversation = page is Destination.Live || page is Destination.Practice,
                        onUnderstandReply = { close(); open(Destination.Live(phrase)) },
                        onClose = ::close
                    )
                }
            }
        }
    }
}
