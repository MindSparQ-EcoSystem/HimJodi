package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.HapticFeedbackEngine
import com.example.audio.HimalayanAudioEngine
import com.example.audio.HumanizedVoiceOverEngine
import com.example.audio.VoiceMood
import com.example.data.AppLanguage
import com.example.data.HimJodiStrings
import com.example.data.LocalGuestProgressRepository
import com.example.data.PlayerProgressRepository
import com.example.data.UiState
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.game.GameAudioCue
import com.example.game.HimJodiViewModel
import com.example.game.StageCatalog
import com.example.game.StageConfig
import com.example.ui.components.AudioMixerDialog
import com.example.ui.components.CinematicIntroShowcase
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.StageTransitionOverlay
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StageMapScreen
import com.example.ui.screens.TileGalleryAndPlanScreen
import com.example.ui.theme.HimJodiTheme
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MistSilver
import com.example.ui.theme.SacredIndigo
import com.example.ui.theme.SnowWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppDestination(val depth: Int) {
    INTRO_REEL(0),
    HOME(1),
    STAGE_MAP(2),
    TILE_GALLERY(2),
    ROADMAP_PLAN(2),
    GAME_PLAY(3)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HimJodiTheme {
                HimJodiAppRoot()
            }
        }
    }
}

@Composable
private fun HimJodiAppRoot(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var continueAsGuest by rememberSaveable { mutableStateOf(false) }

    val devicePrefs = remember(context) {
        context.applicationContext.getSharedPreferences("himjodi_device_settings", Context.MODE_PRIVATE)
    }
    var authLanguage by remember {
        mutableStateOf(AppLanguage.fromWire(devicePrefs.getString("saved_app_language", null)))
    }

    val user = currentUser

    if (user == null && !continueAsGuest) {
        AuthScreen(
            language = authLanguage,
            onSelectLanguage = { chosen ->
                authLanguage = chosen
                devicePrefs.edit().putString("saved_app_language", chosen.wireValue).apply()
            },
            onAuthSuccess = { continueAsGuest = false },
            onContinueWithoutLogin = { continueAsGuest = true }
        )
    } else if (user != null) {
        key(user.uid) {
            AuthenticatedHimJodiShell(
                currentUserId = user.uid,
                displayName = user.displayName,
                isGuestMode = false,
                onExitGuestMode = {}
            )
        }
    } else {
        key(LocalGuestProgressRepository.GUEST_USER_ID) {
            AuthenticatedHimJodiShell(
                currentUserId = LocalGuestProgressRepository.GUEST_USER_ID,
                displayName = "अतिथि खेलाडी",
                isGuestMode = true,
                onExitGuestMode = { continueAsGuest = false }
            )
        }
    }
}

@Composable
private fun AuthenticatedHimJodiShell(
    currentUserId: String,
    displayName: String?,
    isGuestMode: Boolean,
    onExitGuestMode: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: HimJodiViewModel = viewModel(
        key = "${currentUserId}_guest_$isGuestMode",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = if (isGuestMode) {
                    LocalGuestProgressRepository(app)
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    PlayerProgressRepository(FirebaseFirestore.getInstance(databaseId))
                }
                HimJodiViewModel(
                    repository = repo,
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    appContext = app
                )
            }
        }
    )

    val progressUiState by viewModel.progressState.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val viewMode by viewModel.viewMode.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val boosters by viewModel.boosters.collectAsStateWithLifecycle()

    // ---- Studio 44.1kHz Audio, Haptic Feedback & Humanized Voice-Over Engines ----
    val audioEngine = remember { HimalayanAudioEngine() }
    val hapticEngine = remember(context) { HapticFeedbackEngine(context) }
    val voiceEngine = remember(context) {
        HumanizedVoiceOverEngine(context = context) { isSpeaking ->
            audioEngine.setVoiceDucking(isSpeaking)
        }
    }

    val voiceCaption by voiceEngine.activeCaption.collectAsStateWithLifecycle()
    val voiceSpeaking by voiceEngine.isSpeaking.collectAsStateWithLifecycle()

    DisposableEffect(lifecycleOwner, audioEngine, voiceEngine) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> audioEngine.onAppResume()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    audioEngine.onAppPause()
                    voiceEngine.stopSpeaking()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopGameTimer()
            voiceEngine.release()
            audioEngine.release()
        }
    }

    // Sync Audio, Sound, Voice-Over, Vibration & Sensitivity settings reactively
    LaunchedEffect(settings) {
        audioEngine.setMusicEnabled(settings.musicEnabled)
        audioEngine.setSfxEnabled(settings.sfxEnabled)
        voiceEngine.setEnabled(settings.voiceOverEnabled)
        hapticEngine.updateSettings(settings.vibrationEnabled, settings.vibrationSensitivity)
    }

    LaunchedEffect(language) {
        voiceEngine.setLanguage(language)
    }

    var hasWelcomed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(progressUiState) {
        if (!hasWelcomed && progressUiState is UiState.Success) {
            hasWelcomed = true
            voiceEngine.speak(
                text = HimJodiStrings.voiceWelcome(language),
                mood = VoiceMood.WARM_WELCOME,
                language = language
            )
        }
    }

    LaunchedEffect(viewModel) {
        var cheerSeed = 0
        viewModel.audioCues.collect { cue ->
            val lang = viewModel.language.value
            when (cue) {
                is GameAudioCue.StageEntered -> {
                    audioEngine.playStageTransitionGong()
                    hapticEngine.powerUpPulse()
                    voiceEngine.speak(
                        text = HimJodiStrings.voiceStageIntro(lang, cue.config),
                        mood = VoiceMood.STAGE_NARRATOR,
                        language = lang
                    )
                }
                is GameAudioCue.MysteryPeeked -> {
                    audioEngine.playMysteryPeek()
                    hapticEngine.mysteryPeek()
                    voiceEngine.speak(
                        text = HimJodiStrings.voiceMysteryPeek(lang, cue.tile),
                        mood = VoiceMood.MYSTERY_INTRIGUE,
                        language = lang
                    )
                }
                GameAudioCue.TileDroppedToTray -> {
                    audioEngine.playTileDrop()
                    hapticEngine.tileTap()
                }
                is GameAudioCue.PairMatched -> {
                    audioEngine.playMatchChime(cue.combo)
                    hapticEngine.matchSuccess(cue.combo)
                    cheerSeed++
                    if (cue.combo >= 2 || cheerSeed % 2 == 1) {
                        voiceEngine.speak(
                            text = HimJodiStrings.voiceMatchCheer(lang, cue.tile, cue.combo, cheerSeed),
                            mood = VoiceMood.COMBO_EXCITEMENT,
                            language = lang,
                            comboBoost = cue.combo
                        )
                    }
                }
                GameAudioCue.TrayWarning -> {
                    audioEngine.playTrayWarning()
                    hapticEngine.trayWarning()
                    voiceEngine.speak(
                        text = HimJodiStrings.voiceTrayWarning(lang),
                        mood = VoiceMood.TRAY_WARNING,
                        language = lang
                    )
                }
                GameAudioCue.TileBlocked -> {
                    audioEngine.playBlockedThud()
                    hapticEngine.blockedBuzz()
                }
                is GameAudioCue.StageVictory -> {
                    audioEngine.playVictoryFanfare()
                    hapticEngine.victoryCelebration()
                    voiceEngine.speak(
                        text = HimJodiStrings.voiceVictory(lang, cue.stageNumber, cue.stars),
                        mood = VoiceMood.VICTORY_CELEBRATION,
                        language = lang
                    )
                }
                GameAudioCue.TrayFullLoss -> {
                    audioEngine.playGameOverBell()
                    hapticEngine.gameOverThud()
                    voiceEngine.speak(
                        text = HimJodiStrings.voiceGameOver(lang),
                        mood = VoiceMood.ENCOURAGE_RETRY,
                        language = lang
                    )
                }
                GameAudioCue.HintUsed -> {
                    audioEngine.playMysteryPeek()
                    hapticEngine.tileTap()
                }
                GameAudioCue.UndoUsed -> {
                    audioEngine.playTileDrop()
                    hapticEngine.tileTap()
                }
                GameAudioCue.TrayCleared -> {
                    audioEngine.playTrayClearWhoosh()
                    hapticEngine.powerUpPulse()
                }
                GameAudioCue.OneChanceUsed -> {
                    audioEngine.playTrayClearWhoosh()
                    hapticEngine.victoryCelebration()
                    voiceEngine.speak(
                        text = if (lang == AppLanguage.ENGLISH) {
                            "One Chance activated! All four slots are clear — keep going!"
                        } else {
                            "वान चान्स सक्रिय भयो! चारवटै स्लट खाली भयो — अब जित्नुहोस्!"
                        },
                        mood = VoiceMood.COMBO_EXCITEMENT,
                        language = lang
                    )
                }
                GameAudioCue.BonusClaimed -> {
                    audioEngine.playMatchChime(3)
                    hapticEngine.powerUpPulse()
                }
                GameAudioCue.BoardShuffled -> {
                    audioEngine.playStageTransitionGong()
                    hapticEngine.powerUpPulse()
                }
                is GameAudioCue.LanguageChanged -> {
                    voiceEngine.setLanguage(cue.language)
                    voiceEngine.speak(
                        text = HimJodiStrings.voiceLanguageSwitched(cue.language),
                        mood = VoiceMood.WARM_WELCOME,
                        language = cue.language
                    )
                }
            }
        }
    }

    var destination by rememberSaveable {
        mutableStateOf(if (isGuestMode) AppDestination.HOME else AppDestination.INTRO_REEL)
    }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var showAudioStudio by remember { mutableStateOf(false) }

    var stageTransitionConfig by remember { mutableStateOf<StageConfig?>(null) }
    var stageTransitionKey by remember { mutableLongStateOf(0L) }

    fun launchStageWithTransition(stageNum: Int) {
        val config = StageCatalog.getStage(stageNum)
        stageTransitionKey += 1L
        stageTransitionConfig = config
        viewModel.startStage(stageNum)
        destination = AppDestination.GAME_PLAY
    }

    when (val state = progressUiState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SacredIndigo),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = MarigoldGold,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "हिमजोडी लोड हुँदैछ...",
                        style = MaterialTheme.typography.titleMedium,
                        color = SnowWhite
                    )
                    Text(
                        text = "MindSpark Education & Technology",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSilver
                    )
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SacredIndigo)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "हिमजोडी",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MarigoldGold
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SnowWhite,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { signOutUser(credentialManager, scope) },
                        colors = ButtonDefaults.buttonColors(containerColor = HimalayanCrimson)
                    ) {
                        Text("फेरि साइन इन गर्नुहोस् / Sign In Again", color = SnowWhite)
                    }
                }
            }
        }

        is UiState.Success -> {
            val bundle = state.data
            Box(modifier = Modifier.fillMaxSize()) {
                // Ultra-stable smooth directional screen transition (no jarring scale jump)
                AnimatedContent(
                    targetState = destination,
                    transitionSpec = {
                        val forward = targetState.depth >= initialState.depth
                        val spec = tween<androidx.compose.ui.unit.IntOffset>(240, easing = FastOutSlowInEasing)
                        if (forward) {
                            (slideInHorizontally(spec) { it / 12 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(spec) { -it / 16 } + fadeOut(tween(180)))
                        } else {
                            (slideInHorizontally(spec) { -it / 12 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(spec) { it / 16 } + fadeOut(tween(180)))
                        }
                    },
                    label = "screen_transition"
                ) { currentDest ->
                    when (currentDest) {
                        AppDestination.INTRO_REEL -> {
                            CinematicIntroShowcase(
                                isNepali = language != AppLanguage.ENGLISH,
                                onContinue = { destination = AppDestination.HOME }
                            )
                        }

                        AppDestination.HOME -> {
                            HomeScreen(
                                bundle = bundle,
                                language = language,
                                viewMode = viewMode,
                                settings = settings,
                                boosters = boosters,
                                onContinueStage = { stageNum -> launchStageWithTransition(stageNum) },
                                onOpenStageMap = { destination = AppDestination.STAGE_MAP },
                                onOpenGallery = { destination = AppDestination.TILE_GALLERY },
                                onOpenPlan = { destination = AppDestination.ROADMAP_PLAN },
                                onReplayIntro = { destination = AppDestination.INTRO_REEL },
                                onClaimFreeBonus = { viewModel.claimFreeBonusPack() },
                                onOpenLanguagePicker = { showLanguagePicker = true },
                                onOpenAudioStudio = { showAudioStudio = true },
                                onToggleViewMode = { viewModel.toggleViewMode() },
                                onSignOut = {
                                    viewModel.stopGameTimer()
                                    if (isGuestMode) {
                                        onExitGuestMode()
                                    } else {
                                        signOutUser(credentialManager, scope)
                                    }
                                },
                                isGuestMode = isGuestMode
                            )
                        }

                        AppDestination.STAGE_MAP -> {
                            StageMapScreen(
                                bundle = bundle,
                                language = language,
                                isGuestMode = isGuestMode,
                                currentUserId = currentUserId,
                                onSelectStage = { stageNum -> launchStageWithTransition(stageNum) },
                                onBack = { destination = AppDestination.HOME }
                            )
                        }

                        AppDestination.GAME_PLAY -> {
                            val activeStageNum = gameState.stageConfig.stageNumber
                            GamePlayScreen(
                                gameState = gameState,
                                language = language,
                                viewMode = viewMode,
                                settings = settings,
                                boosters = boosters,
                                isGuestMode = isGuestMode,
                                currentUserId = currentUserId,
                                personalRecord = bundle.stageRecords[activeStageNum],
                                globalRecord = if (isGuestMode) null else bundle.globalStageRecords[activeStageNum],
                                voiceCaption = voiceCaption,
                                voiceSpeaking = voiceSpeaking,
                                onTileTapped = { viewModel.onTileTapped(it) },
                                onUndo = { viewModel.undoLastMove() },
                                onHint = { viewModel.useHint() },
                                onClearTray = { viewModel.useClearTray() },
                                onShuffle = { viewModel.useShuffle() },
                                onUseOneChance = { viewModel.useOneChanceRevive() },
                                onClaimFreeBonus = { viewModel.claimFreeBonusPack() },
                                onToggleViewMode = { viewModel.toggleViewMode() },
                                onOpenAudioStudio = { showAudioStudio = true },
                                onTogglePause = { viewModel.togglePause() },
                                onRestartStage = { launchStageWithTransition(gameState.stageConfig.stageNumber) },
                                onNextStage = { nextNum -> launchStageWithTransition(nextNum) },
                                onExitToMap = {
                                    viewModel.stopGameTimer()
                                    voiceEngine.stopSpeaking()
                                    destination = AppDestination.STAGE_MAP
                                }
                            )
                        }

                        AppDestination.TILE_GALLERY -> {
                            TileGalleryAndPlanScreen(
                                initialTab = 0,
                                language = language,
                                onBack = { destination = AppDestination.HOME }
                            )
                        }

                        AppDestination.ROADMAP_PLAN -> {
                            TileGalleryAndPlanScreen(
                                initialTab = 1,
                                language = language,
                                onBack = { destination = AppDestination.HOME }
                            )
                        }
                    }
                }

                val activeTransition = stageTransitionConfig
                if (activeTransition != null) {
                    StageTransitionOverlay(
                        stageConfig = activeTransition,
                        language = language,
                        transitionKey = stageTransitionKey,
                        onFinished = { stageTransitionConfig = null }
                    )
                }

                if (showLanguagePicker) {
                    LanguagePickerDialog(
                        currentLanguage = language,
                        onSelectLanguage = { viewModel.selectLanguage(it) },
                        onDismiss = { showLanguagePicker = false }
                    )
                }

                if (showAudioStudio) {
                    AudioMixerDialog(
                        language = language,
                        settings = settings,
                        onUpdateSettings = { transform -> viewModel.updateSettings(transform) },
                        onTestVibration = { level ->
                            hapticEngine.updateSettings(true, level)
                            hapticEngine.powerUpPulse()
                        },
                        onTestVoiceOver = {
                            voiceEngine.setEnabled(true)
                            viewModel.updateSettings { it.copy(voiceOverEnabled = true) }
                            voiceEngine.speak(
                                text = HimJodiStrings.voiceWelcome(language),
                                mood = VoiceMood.WARM_WELCOME,
                                language = language
                            )
                        },
                        onOpenLanguagePicker = { showLanguagePicker = true },
                        onDismiss = { showAudioStudio = false }
                    )
                }
            }
        }
    }
}
