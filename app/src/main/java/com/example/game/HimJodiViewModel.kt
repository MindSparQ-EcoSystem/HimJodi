package com.example.game

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.VibrationSensitivity
import com.example.data.AppLanguage
import com.example.data.BoardViewMode
import com.example.data.PlayerProfile
import com.example.data.PlayerProgressBundle
import com.example.data.ProgressRepository
import com.example.data.StageRecord
import com.example.data.StageRecordComparison
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MAX_TRAY_SLOTS = 4

data class MatchParticleBurst(
    val id: Long,
    val gxA: Int,
    val gyA: Int,
    val layerA: Int,
    val gxB: Int,
    val gyB: Int,
    val layerB: Int,
    val tileType: NepaliTileType,
    val comboCount: Int
)

data class FlyingTileEvent(
    val id: Long,
    val tiles: List<BoardTile>,
    val isMatch: Boolean,
    val pointsEarned: Int = 0
)

sealed interface UndoAction {
    data class PlacedInTray(val tileId: Int) : UndoAction
    data class MatchedPair(val trayTileId: Int, val boardTileId: Int) : UndoAction
    data class MatchedBoardPair(val tileAId: Int, val tileBId: Int) : UndoAction
}

/**
 * Full Audio, Sound, Vibration, and Sensitivity/Visual Cues Settings.
 */
data class PlayerSettings(
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val voiceOverEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val vibrationSensitivity: VibrationSensitivity = VibrationSensitivity.MEDIUM,
    val highlightFreeTiles: Boolean = true,
    val visualCuesEnabled: Boolean = true
)

/**
 * Persistent Pro Mahjong Booster Inventory earned by winning stages or via optional Free Bonus gifts!
 */
data class BoosterInventory(
    val hints: Int = 5,
    val reverses: Int = 5,
    val shuffles: Int = 3,
    val clearTrays: Int = 2,
    val oneChances: Int = 2,
    val winStreak: Int = 0
)

data class VictoryReward(
    val hintsEarned: Int,
    val reversesEarned: Int,
    val shufflesEarned: Int,
    val clearTraysEarned: Int,
    val oneChancesEarned: Int,
    val newWinStreak: Int
)

sealed interface GameAudioCue {
    data class StageEntered(val config: StageConfig) : GameAudioCue
    data class MysteryPeeked(val tile: NepaliTileType) : GameAudioCue
    data object TileDroppedToTray : GameAudioCue
    data class PairMatched(val tile: NepaliTileType, val combo: Int) : GameAudioCue
    data object TrayWarning : GameAudioCue
    data object TileBlocked : GameAudioCue
    data class StageVictory(val stageNumber: Int, val stars: Int) : GameAudioCue
    data object TrayFullLoss : GameAudioCue
    data object HintUsed : GameAudioCue
    data object UndoUsed : GameAudioCue
    data object TrayCleared : GameAudioCue
    data object OneChanceUsed : GameAudioCue
    data object BonusClaimed : GameAudioCue
    data object BoardShuffled : GameAudioCue
    data class LanguageChanged(val language: AppLanguage) : GameAudioCue
}

data class StageVictorySummary(
    val stageNumber: Int,
    val score: Int,
    val stars: Int,
    val elapsedSeconds: Int,
    val speedPairsPerMin: Int = 0,
    val maxCombo: Int,
    val isNewBest: Boolean,
    val cloudSaved: Boolean,
    val isCloudBacked: Boolean = true,
    val reward: VictoryReward? = null,
    val recordComparison: StageRecordComparison? = null
)

data class ActiveGameState(
    val stageConfig: StageConfig = StageCatalog.getStage(1),
    val tiles: List<BoardTile> = emptyList(),
    /** Ordered list of up to 4 tiles currently sitting in the Top 4-Slot Holding Tray. */
    val trayTileIds: List<Int> = emptyList(),
    /** Currently peeked covered (mystery) tile ID. 2nd tap sends to tray; other tap re-covers! */
    val peekedTileId: Int? = null,
    val lastMatchedType: NepaliTileType? = null,
    val lastMatchEventId: Long = 0L,
    val hintTileIds: Set<Int> = emptySet(),
    val blockedShakeTileId: Int? = null,
    val undoStack: List<UndoAction> = emptyList(),
    val score: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val elapsedSeconds: Int = 0,
    val availableMoves: Int = 0,
    val paused: Boolean = false,
    val trayFullGameOver: Boolean = false,
    val dealGeneration: Int = 0,
    val lastBurst: MatchParticleBurst? = null,
    val lastFlight: FlyingTileEvent? = null,
    val victorySummary: StageVictorySummary? = null,
    val deadlocked: Boolean = false,
    val statusBanner: String? = null
) {
    val trayTiles: List<BoardTile>
        get() {
            val byId = tiles.associateBy { it.id }
            return trayTileIds.mapNotNull { byId[it] }
        }
    val remainingTileCount: Int get() = tiles.count { !it.removed }
    val totalTileCount: Int get() = tiles.size
    val matchedPairsCount: Int get() = tiles.count { it.removed } / 2
    val liveSpeedPairsPerMin: Int
        get() = if (matchedPairsCount > 0 && elapsedSeconds > 0) {
            ((matchedPairsCount * 60) / elapsedSeconds).coerceIn(1, 600)
        } else {
            0
        }
    val coveredRemainingCount: Int get() = tiles.count { it.onBoard && it.covered }
}

class HimJodiViewModel(
    private val repository: ProgressRepository,
    private val currentUserId: String,
    initialDisplayName: String?,
    appContext: Context? = null
) : ViewModel() {

    private val devicePrefs = appContext?.applicationContext?.getSharedPreferences(
        DEVICE_SETTINGS_PREFS,
        Context.MODE_PRIVATE
    )

    val progressState: StateFlow<UiState<PlayerProgressBundle>> = combine(
        repository.observeProfile(currentUserId),
        repository.observeStageRecords(currentUserId),
        repository.observeGlobalStageRecords()
    ) { profile, records, globalRecords ->
        val safeProfile = profile ?: PlayerProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = initialDisplayName?.take(60)?.ifBlank { "हिमाली खेलाडी" } ?: "हिमाली खेलाडी"
        )
        UiState.Success(PlayerProgressBundle(safeProfile, records, globalRecords))
    }
        .catch<UiState<PlayerProgressBundle>> { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing player progress", rootError)
            emit(UiState.Error(rootError.message ?: "क्लाउड डाटा लोड गर्न समस्या आयो"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _gameState = MutableStateFlow(ActiveGameState())
    val gameState: StateFlow<ActiveGameState> = _gameState.asStateFlow()

    private val _localViewMode = MutableStateFlow(BoardViewMode.ISO_3D)
    val viewMode: StateFlow<BoardViewMode> = _localViewMode.asStateFlow()

    private val _localLanguage = MutableStateFlow(
        AppLanguage.fromWire(devicePrefs?.getString(KEY_SAVED_LANGUAGE, null))
    )
    val language: StateFlow<AppLanguage> = _localLanguage.asStateFlow()

    private val _settings = MutableStateFlow(
        PlayerSettings(
            musicEnabled = devicePrefs?.getBoolean(KEY_MUSIC_ENABLED, true) ?: true,
            sfxEnabled = devicePrefs?.getBoolean(KEY_SFX_ENABLED, true) ?: true,
            voiceOverEnabled = devicePrefs?.getBoolean(KEY_VOICE_ENABLED, true) ?: true,
            vibrationEnabled = devicePrefs?.getBoolean(KEY_VIBRATION_ENABLED, true) ?: true,
            vibrationSensitivity = VibrationSensitivity.fromWire(
                devicePrefs?.getString(KEY_VIBRATION_SENSITIVITY, null)
            ),
            highlightFreeTiles = devicePrefs?.getBoolean(KEY_HIGHLIGHT_FREE_TILES, true) ?: true,
            visualCuesEnabled = devicePrefs?.getBoolean(KEY_VISUAL_CUES, true) ?: true
        )
    )
    val settings: StateFlow<PlayerSettings> = _settings.asStateFlow()

    private val _boosters = MutableStateFlow(
        BoosterInventory(
            hints = devicePrefs?.getInt(KEY_INV_HINTS, 5) ?: 5,
            reverses = devicePrefs?.getInt(KEY_INV_REVERSES, 5) ?: 5,
            shuffles = devicePrefs?.getInt(KEY_INV_SHUFFLES, 3) ?: 3,
            clearTrays = devicePrefs?.getInt(KEY_INV_CLEAR_TRAYS, 2) ?: 2,
            oneChances = devicePrefs?.getInt(KEY_INV_ONE_CHANCES, 2) ?: 2,
            winStreak = devicePrefs?.getInt(KEY_WIN_STREAK, 0) ?: 0
        )
    )
    val boosters: StateFlow<BoosterInventory> = _boosters.asStateFlow()

    private val _audioCues = MutableSharedFlow<GameAudioCue>(extraBufferCapacity = 32)
    val audioCues: SharedFlow<GameAudioCue> = _audioCues.asSharedFlow()

    private var timerJob: Job? = null
    private var lastMatchTimeMillis: Long = 0L

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized(initialDisplayName)
        }
        viewModelScope.launch {
            progressState.collect { state ->
                if (state is UiState.Success) {
                    _localViewMode.value = state.data.profile.viewMode
                    if (devicePrefs?.contains(KEY_SAVED_LANGUAGE) != true) {
                        _localLanguage.value = state.data.profile.language
                    }
                }
            }
        }
    }

    // ---- SETTINGS & SENSITIVITY ----

    fun selectLanguage(next: AppLanguage) {
        _localLanguage.value = next
        devicePrefs?.edit()?.putString(KEY_SAVED_LANGUAGE, next.wireValue)?.apply()
        _audioCues.tryEmit(GameAudioCue.LanguageChanged(next))
        viewModelScope.launch {
            repository.updatePreferences(_localViewMode.value, next)
        }
    }

    fun updateSettings(transform: (PlayerSettings) -> PlayerSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        devicePrefs?.edit()
            ?.putBoolean(KEY_MUSIC_ENABLED, updated.musicEnabled)
            ?.putBoolean(KEY_SFX_ENABLED, updated.sfxEnabled)
            ?.putBoolean(KEY_VOICE_ENABLED, updated.voiceOverEnabled)
            ?.putBoolean(KEY_VIBRATION_ENABLED, updated.vibrationEnabled)
            ?.putString(KEY_VIBRATION_SENSITIVITY, updated.vibrationSensitivity.wireValue)
            ?.putBoolean(KEY_HIGHLIGHT_FREE_TILES, updated.highlightFreeTiles)
            ?.putBoolean(KEY_VISUAL_CUES, updated.visualCuesEnabled)
            ?.apply()
    }

    private fun updateBoosters(transform: (BoosterInventory) -> BoosterInventory) {
        val updated = transform(_boosters.value)
        _boosters.value = updated
        devicePrefs?.edit()
            ?.putInt(KEY_INV_HINTS, updated.hints)
            ?.putInt(KEY_INV_REVERSES, updated.reverses)
            ?.putInt(KEY_INV_SHUFFLES, updated.shuffles)
            ?.putInt(KEY_INV_CLEAR_TRAYS, updated.clearTrays)
            ?.putInt(KEY_INV_ONE_CHANCES, updated.oneChances)
            ?.putInt(KEY_WIN_STREAK, updated.winStreak)
            ?.apply()
    }

    /**
     * Optional Free Bonus Pack: awards free Hint, Reverse/Undo, Shuffle, Clear 4-Slot Tray, and One Chance!
     */
    fun claimFreeBonusPack() {
        updateBoosters { inv ->
            inv.copy(
                hints = (inv.hints + 2).coerceAtMost(99),
                reverses = (inv.reverses + 2).coerceAtMost(99),
                shuffles = (inv.shuffles + 1).coerceAtMost(99),
                clearTrays = (inv.clearTrays + 1).coerceAtMost(99),
                oneChances = (inv.oneChances + 1).coerceAtMost(99)
            )
        }
        val isNepali = _localLanguage.value != AppLanguage.ENGLISH
        _gameState.update {
            it.copy(
                statusBanner = if (isNepali) {
                    "फ्री बोनस मिल्यो! +२ हिन्ट, +२ रिभर्स, +१ ट्रे खाली, +१ वान चान्स!"
                } else {
                    "Free Bonus! +2 Hints, +2 Reverse, +1 Clear Tray, +1 One Chance!"
                }
            )
        }
        _audioCues.tryEmit(GameAudioCue.BonusClaimed)
    }

    fun toggleViewMode() {
        val next = if (_localViewMode.value == BoardViewMode.ISO_3D) {
            BoardViewMode.CLASSIC_2D
        } else {
            BoardViewMode.ISO_3D
        }
        _localViewMode.value = next
        viewModelScope.launch {
            repository.updatePreferences(next, _localLanguage.value)
        }
    }

    // ---- GAMEPLAY ENGINE ----

    fun startStage(stageNumber: Int) {
        val config = StageCatalog.getStage(stageNumber)
        val board = BoardGenerator.generateStageBoard(config)
        val moves = BoardGenerator.countAvailableMoves(board, emptyList())
        lastMatchTimeMillis = 0L

        _gameState.update { prev ->
            ActiveGameState(
                stageConfig = config,
                tiles = board,
                trayTileIds = emptyList(),
                peekedTileId = null,
                availableMoves = moves,
                trayFullGameOver = false,
                dealGeneration = prev.dealGeneration + 1
            )
        }
        _audioCues.tryEmit(GameAudioCue.StageEntered(config))
        startTimer()
    }

    fun stopGameTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun togglePause() {
        val s = _gameState.value
        if (s.victorySummary != null || s.trayFullGameOver) return
        _gameState.update { it.copy(paused = !it.paused) }
    }

    fun onTileTapped(tileId: Int) {
        val current = _gameState.value
        if (current.paused || current.victorySummary != null || current.trayFullGameOver) return

        val tapped = current.tiles.firstOrNull { it.id == tileId && it.onBoard } ?: return
        val onBoardTiles = current.tiles.filter { it.onBoard }

        if (!BoardGenerator.isTileFree(tapped, onBoardTiles)) {
            triggerBlockedShake(tileId)
            return
        }

        val isNepali = _localLanguage.value != AppLanguage.ENGLISH
        val trayMatch = current.trayTiles.firstOrNull { it.type == tapped.type }
        val peekedTile = current.peekedTileId?.let { pid ->
            current.tiles.firstOrNull { it.id == pid && it.onBoard }
        }

        // 1. SMART INSTANT AUTO-MATCH WITH TOP 4-SLOT TRAY (Even for hidden/covered tiles — 1 tap!)
        if (trayMatch != null) {
            dropTileIntoTray(tapped.copy(covered = false))
            return
        }

        // 2. SMART INSTANT AUTO-PAIR WITH CURRENTLY PEEKED TILE ON BOARD (1 tap, zero double-tap!)
        if (peekedTile != null && peekedTile.id != tapped.id && peekedTile.type == tapped.type) {
            autoMatchBoardPair(peekedTile, tapped)
            return
        }

        // 3. Covered (hidden) tile with no instant match yet: flip open smoothly to reveal!
        if (tapped.covered && current.peekedTileId != tapped.id) {
            _gameState.update {
                it.copy(
                    peekedTileId = tapped.id,
                    statusBanner = if (isNepali) {
                        "${tapped.type.nameNe} देखियो — मिल्ने गोटी वा यही गोटी थिच्नुहोस्!"
                    } else {
                        "${tapped.type.nameEn} revealed — Tap a matching tile or tap again!"
                    }
                )
            }
            _audioCues.tryEmit(GameAudioCue.MysteryPeeked(tapped.type))
            return
        }

        // 4. Open tile (or 2nd tap on a non-matching peeked tile): fly up into Top 4-Slot Tray!
        dropTileIntoTray(tapped)
    }

    /**
     * Instant 1-tap auto-match when a player reveals/taps two matching tiles (e.g., two hidden tiles
     * or one peeked hidden tile + one open tile). Both soar up together and clear cleanly!
     */
    private fun autoMatchBoardPair(tileA: BoardTile, tileB: BoardTile) {
        val current = _gameState.value
        val now = System.currentTimeMillis()
        val newCombo = if (lastMatchTimeMillis > 0L && now - lastMatchTimeMillis <= 6000L) {
            current.combo + 1
        } else {
            1
        }
        lastMatchTimeMillis = now
        val newMaxCombo = maxOf(current.maxCombo, newCombo)
        val mysteryBonus = if (tileA.covered || tileB.covered) 75 else 0
        val pointsEarned = 140 + (newCombo - 1) * 50 + (tileA.layer + tileB.layer) * 20 + mysteryBonus

        val updatedTiles = current.tiles.map { t ->
            if (t.id == tileA.id || t.id == tileB.id) {
                t.copy(inTray = false, removed = true)
            } else {
                t
            }
        }
        val updatedTrayTiles = updatedTiles.filter { it.id in current.trayTileIds }
        val remaining = updatedTiles.count { !it.removed }
        val nextMoves = BoardGenerator.countAvailableMoves(updatedTiles, updatedTrayTiles)

        val burst = MatchParticleBurst(
            id = now,
            gxA = tileA.gx,
            gyA = tileA.gy,
            layerA = tileA.layer,
            gxB = tileB.gx,
            gyB = tileB.gy,
            layerB = tileB.layer,
            tileType = tileB.type,
            comboCount = newCombo
        )
        val flight = FlyingTileEvent(
            id = now,
            tiles = listOf(tileA.copy(covered = false), tileB.copy(covered = false)),
            isMatch = true,
            pointsEarned = pointsEarned
        )

        val isNepali = _localLanguage.value != AppLanguage.ENGLISH
        _gameState.update {
            it.copy(
                tiles = updatedTiles,
                peekedTileId = null,
                lastMatchedType = tileB.type,
                lastMatchEventId = now,
                hintTileIds = emptySet(),
                undoStack = it.undoStack + UndoAction.MatchedBoardPair(tileA.id, tileB.id),
                score = it.score + pointsEarned,
                combo = newCombo,
                maxCombo = newMaxCombo,
                availableMoves = nextMoves,
                lastBurst = burst,
                lastFlight = flight,
                deadlocked = remaining > 0 && nextMoves == 0 && current.trayTileIds.size >= MAX_TRAY_SLOTS - 1,
                statusBanner = if (isNepali) {
                    "⚡ सिधै मिल्यो! ${tileB.type.nameNe} (+$pointsEarned)"
                } else {
                    "⚡ Instant Match! ${tileB.type.nameEn} (+$pointsEarned)"
                }
            )
        }

        if (remaining == 0) {
            completeStage()
        } else {
            _audioCues.tryEmit(GameAudioCue.PairMatched(tileB.type, newCombo))
        }
    }

    private fun dropTileIntoTray(droppedTile: BoardTile) {
        val current = _gameState.value
        val currentTrayTiles = current.trayTiles
        val matchingInTray = currentTrayTiles.firstOrNull { it.type == droppedTile.type }

        if (matchingInTray != null) {
            val now = System.currentTimeMillis()
            val newCombo = if (lastMatchTimeMillis > 0L && now - lastMatchTimeMillis <= 6000L) {
                current.combo + 1
            } else {
                1
            }
            lastMatchTimeMillis = now
            val newMaxCombo = maxOf(current.maxCombo, newCombo)
            val originalBoardTile = current.tiles.firstOrNull { it.id == droppedTile.id }
            val mysteryBonus = if (originalBoardTile?.covered == true || matchingInTray.covered) 65 else 0
            val pointsEarned = 120 + (newCombo - 1) * 50 + (droppedTile.layer + matchingInTray.layer) * 20 + mysteryBonus

            val updatedTiles = current.tiles.map { t ->
                if (t.id == matchingInTray.id || t.id == droppedTile.id) {
                    t.copy(inTray = false, removed = true)
                } else {
                    t
                }
            }
            val updatedTrayIds = current.trayTileIds.filter { it != matchingInTray.id }
            val updatedTrayTiles = updatedTiles.filter { it.id in updatedTrayIds }
            val remaining = updatedTiles.count { !it.removed }
            val nextMoves = BoardGenerator.countAvailableMoves(updatedTiles, updatedTrayTiles)

            val burst = MatchParticleBurst(
                id = now,
                gxA = matchingInTray.gx,
                gyA = matchingInTray.gy,
                layerA = matchingInTray.layer,
                gxB = droppedTile.gx,
                gyB = droppedTile.gy,
                layerB = droppedTile.layer,
                tileType = droppedTile.type,
                comboCount = newCombo
            )
            val flight = FlyingTileEvent(
                id = now,
                tiles = listOf(droppedTile.copy(covered = false)),
                isMatch = true,
                pointsEarned = pointsEarned
            )

            val isNepali = _localLanguage.value != AppLanguage.ENGLISH
            _gameState.update {
                it.copy(
                    tiles = updatedTiles,
                    trayTileIds = updatedTrayIds,
                    peekedTileId = null,
                    lastMatchedType = droppedTile.type,
                    lastMatchEventId = now,
                    hintTileIds = emptySet(),
                    undoStack = it.undoStack + UndoAction.MatchedPair(matchingInTray.id, droppedTile.id),
                    score = it.score + pointsEarned,
                    combo = newCombo,
                    maxCombo = newMaxCombo,
                    availableMoves = nextMoves,
                    lastBurst = burst,
                    lastFlight = flight,
                    deadlocked = remaining > 0 && nextMoves == 0 && updatedTrayIds.size >= MAX_TRAY_SLOTS - 1,
                    statusBanner = if (isNepali) {
                        "वाह! ${droppedTile.type.nameNe} जोडी मिल्यो (+$pointsEarned)"
                    } else {
                        "Matched ${droppedTile.type.nameEn}! (+$pointsEarned)"
                    }
                )
            }

            if (remaining == 0) {
                completeStage()
            } else {
                _audioCues.tryEmit(GameAudioCue.PairMatched(droppedTile.type, newCombo))
            }
        } else {
            val now = System.currentTimeMillis()
            val updatedTiles = current.tiles.map { t ->
                if (t.id == droppedTile.id) t.copy(inTray = true) else t
            }
            val updatedTrayIds = current.trayTileIds + droppedTile.id
            val updatedTrayTiles = updatedTiles.filter { it.id in updatedTrayIds }
            val isTrayFullLoss = updatedTrayIds.size >= MAX_TRAY_SLOTS
            val nextMoves = BoardGenerator.countAvailableMoves(updatedTiles, updatedTrayTiles)

            val flight = FlyingTileEvent(
                id = now,
                tiles = listOf(droppedTile.copy(covered = false)),
                isMatch = false,
                pointsEarned = 0
            )

            val isNepali = _localLanguage.value != AppLanguage.ENGLISH
            _gameState.update {
                it.copy(
                    tiles = updatedTiles,
                    trayTileIds = updatedTrayIds,
                    peekedTileId = null,
                    hintTileIds = emptySet(),
                    undoStack = it.undoStack + UndoAction.PlacedInTray(droppedTile.id),
                    availableMoves = nextMoves,
                    lastFlight = flight,
                    trayFullGameOver = isTrayFullLoss,
                    combo = 0,
                    statusBanner = when {
                        isTrayFullLoss -> if (isNepali) "चारवटै स्लट भरियो! वान चान्स वा फेरि सुरु गर्नुहोस्!" else "All 4 slots filled! Use One Chance or Restart!"
                        updatedTrayIds.size == MAX_TRAY_SLOTS - 1 -> if (isNepali) "सावधान! अब मात्र १ स्लट बाँकी छ!" else "Warning! Only 1 slot left in tray!"
                        else -> null
                    }
                )
            }

            when {
                isTrayFullLoss -> {
                    stopGameTimer()
                    _audioCues.tryEmit(GameAudioCue.TrayFullLoss)
                }
                updatedTrayIds.size == MAX_TRAY_SLOTS - 1 -> {
                    _audioCues.tryEmit(GameAudioCue.TrayWarning)
                }
                else -> {
                    _audioCues.tryEmit(GameAudioCue.TileDroppedToTray)
                }
            }
        }
    }

    // ---- PRO MAHJONG POWER-UPS (HINT, REVERSE/UNDO, CLEAR 4-SLOT TRAY, ONE CHANCE, SHUFFLE) ----

    fun useHint() {
        val current = _gameState.value
        if (current.paused || current.victorySummary != null || current.trayFullGameOver) return
        val isNepali = _localLanguage.value != AppLanguage.ENGLISH
        if (_boosters.value.hints <= 0) {
            _gameState.update {
                it.copy(
                    statusBanner = if (isNepali) "हिन्ट सकियो — फ्री बोनस दाबी गर्नुहोस्!" else "Out of Hints — Tap Free Bonus!"
                )
            }
            return
        }

        val hintTiles = BoardGenerator.findSmartHintTiles(current.tiles, current.trayTiles)
        if (hintTiles.isNotEmpty()) {
            val firstHint = hintTiles.first()
            updateBoosters { it.copy(hints = (it.hints - 1).coerceAtLeast(0)) }
            _gameState.update {
                it.copy(
                    hintTileIds = hintTiles.map { t -> t.id }.toSet(),
                    peekedTileId = if (firstHint.covered) firstHint.id else it.peekedTileId,
                    statusBanner = if (hintTiles.size == 1) {
                        if (isNepali) "ट्रेसँग मिल्ने गोटी भेटियो: ${firstHint.type.nameNe}!"
                        else "Found match for your tray: ${firstHint.type.nameEn}!"
                    } else {
                        if (isNepali) "मिल्ने जोडी: ${firstHint.type.nameNe}"
                        else "Matching pair: ${firstHint.type.nameEn}"
                    }
                )
            }
            _audioCues.tryEmit(GameAudioCue.HintUsed)
        } else {
            _gameState.update { it.copy(deadlocked = true) }
        }
    }

    fun useShuffle() {
        val current = _gameState.value
        if (current.paused || current.victorySummary != null || current.trayFullGameOver) return
        val isNepali = _localLanguage.value != AppLanguage.ENGLISH
        if (_boosters.value.shuffles <= 0 && !current.deadlocked) {
            _gameState.update {
                it.copy(statusBanner = if (isNepali) "मिसाउने मौका सकियो — फ्री बोनस लिनुहोस्!" else "No shuffles left — Claim Free Bonus!")
            }
            return
        }

        val shuffled = BoardGenerator.smartShuffle(current.tiles, current.trayTiles)
        val trayTiles = shuffled.filter { it.id in current.trayTileIds }
        val moves = BoardGenerator.countAvailableMoves(shuffled, trayTiles)
        if (!current.deadlocked) {
            updateBoosters { it.copy(shuffles = (it.shuffles - 1).coerceAtLeast(0)) }
        }
        _gameState.update {
            it.copy(
                tiles = shuffled,
                peekedTileId = null,
                hintTileIds = emptySet(),
                availableMoves = moves,
                deadlocked = false,
                combo = 0,
                dealGeneration = it.dealGeneration + 1,
                statusBanner = if (isNepali) "गोटीहरू नयाँ क्रममा मिलाइयो!" else "Tiles freshly shuffled!"
            )
        }
        _audioCues.tryEmit(GameAudioCue.BoardShuffled)
    }

    /**
     * Reverse / Undo last move (pulls tile out of 4-slot tray or restores last matched pair).
     */
    fun undoLastMove() {
        val current = _gameState.value
        if (current.paused || current.victorySummary != null || current.trayFullGameOver) return
        val lastAction = current.undoStack.lastOrNull() ?: return
        val isNepali = _localLanguage.value != AppLanguage.ENGLISH
        if (_boosters.value.reverses <= 0) {
            _gameState.update {
                it.copy(statusBanner = if (isNepali) "रिभर्स सकियो — फ्री बोनस लिनुहोस्!" else "Out of Reverse — Claim Free Bonus!")
            }
            return
        }

        val updatedTiles: List<BoardTile>
        val updatedTrayIds: List<Int>
        when (lastAction) {
            is UndoAction.PlacedInTray -> {
                updatedTiles = current.tiles.map { t ->
                    if (t.id == lastAction.tileId) t.copy(inTray = false) else t
                }
                updatedTrayIds = current.trayTileIds.filter { it != lastAction.tileId }
            }
            is UndoAction.MatchedPair -> {
                updatedTiles = current.tiles.map { t ->
                    when (t.id) {
                        lastAction.trayTileId -> t.copy(removed = false, inTray = true)
                        lastAction.boardTileId -> t.copy(removed = false, inTray = false)
                        else -> t
                    }
                }
                updatedTrayIds = current.trayTileIds + lastAction.trayTileId
            }
            is UndoAction.MatchedBoardPair -> {
                updatedTiles = current.tiles.map { t ->
                    if (t.id == lastAction.tileAId || t.id == lastAction.tileBId) {
                        t.copy(removed = false, inTray = false)
                    } else {
                        t
                    }
                }
                updatedTrayIds = current.trayTileIds
            }
        }

        updateBoosters { it.copy(reverses = (it.reverses - 1).coerceAtLeast(0)) }
        val trayTiles = updatedTiles.filter { it.id in updatedTrayIds }
        val moves = BoardGenerator.countAvailableMoves(updatedTiles, trayTiles)
        _gameState.update {
            it.copy(
                tiles = updatedTiles,
                trayTileIds = updatedTrayIds,
                undoStack = it.undoStack.dropLast(1),
                peekedTileId = null,
                hintTileIds = emptySet(),
                combo = 0,
                availableMoves = moves,
                deadlocked = false,
                statusBanner = if (isNepali) "अघिल्लो चाल रिभर्स गरियो!" else "Last move reversed!"
            )
        }
        _audioCues.tryEmit(GameAudioCue.UndoUsed)
    }

    /**
     * Clear 4-Slot Tray Power-Up ("चारवटा ब्लक खाली गर्ने"):
     * Safely returns all tiles currently sitting in the Top 4-Slot Tray back onto the 3D board!
     */
    fun useClearTray() {
        val current = _gameState.value
        if (current.paused || current.victorySummary != null || current.trayFullGameOver) return
        if (current.trayTileIds.isEmpty()) return
        val isNepali = _localLanguage.value != AppLanguage.ENGLISH
        if (_boosters.value.clearTrays <= 0) {
            _gameState.update {
                it.copy(statusBanner = if (isNepali) "ट्रे खाली गर्ने पावर सकियो — फ्री बोनस लिनुहोस्!" else "Out of Clear Tray — Claim Free Bonus!")
            }
            return
        }

        val traySet = current.trayTileIds.toSet()
        val updatedTiles = current.tiles.map { t ->
            if (t.id in traySet) t.copy(inTray = false) else t
        }
        val moves = BoardGenerator.countAvailableMoves(updatedTiles, emptyList())
        updateBoosters { it.copy(clearTrays = (it.clearTrays - 1).coerceAtLeast(0)) }

        _gameState.update {
            it.copy(
                tiles = updatedTiles,
                trayTileIds = emptyList(),
                peekedTileId = null,
                hintTileIds = emptySet(),
                availableMoves = moves,
                deadlocked = false,
                combo = 0,
                statusBanner = if (isNepali) "माथिको ४-स्लट ट्रे पूर्ण रूपमा खाली गरियो!" else "All 4 holding tray slots cleared!"
            )
        }
        _audioCues.tryEmit(GameAudioCue.TrayCleared)
    }

    /**
     * One Chance Revive ("वान चान्स"):
     * Rescues the player from Tray Full Game Over by returning all 4 tray tiles safely back onto
     * the board, resuming the timer, and letting them continue the stage!
     */
    fun useOneChanceRevive() {
        val current = _gameState.value
        if (!current.trayFullGameOver || current.victorySummary != null) return
        val isNepali = _localLanguage.value != AppLanguage.ENGLISH
        if (_boosters.value.oneChances <= 0) {
            claimFreeBonusPack()
            return
        }

        val traySet = current.trayTileIds.toSet()
        val updatedTiles = current.tiles.map { t ->
            if (t.id in traySet) t.copy(inTray = false) else t
        }
        val moves = BoardGenerator.countAvailableMoves(updatedTiles, emptyList())
        updateBoosters { it.copy(oneChances = (it.oneChances - 1).coerceAtLeast(0)) }

        _gameState.update {
            it.copy(
                tiles = updatedTiles,
                trayTileIds = emptyList(),
                trayFullGameOver = false,
                peekedTileId = null,
                hintTileIds = emptySet(),
                availableMoves = moves,
                deadlocked = false,
                combo = 0,
                statusBanner = if (isNepali) "वान चान्स सक्रिय! चारवटै स्लट खाली भयो — खेल जारी राख्नुहोस्!" else "One Chance active! 4 slots cleared — keep going!"
            )
        }
        _audioCues.tryEmit(GameAudioCue.OneChanceUsed)
        startTimer()
    }

    private fun triggerBlockedShake(tileId: Int) {
        val isNepali = _localLanguage.value != AppLanguage.ENGLISH
        _gameState.update {
            it.copy(
                peekedTileId = null,
                blockedShakeTileId = tileId,
                statusBanner = if (isNepali) "यो गोटी अरू गोटीले छेकिएको छ!" else "This tile is blocked by neighbors!"
            )
        }
        _audioCues.tryEmit(GameAudioCue.TileBlocked)
        viewModelScope.launch {
            delay(340)
            _gameState.update { state ->
                if (state.blockedShakeTileId == tileId) state.copy(blockedShakeTileId = null) else state
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _gameState.update { state ->
                    if (!state.paused && state.victorySummary == null && !state.trayFullGameOver) {
                        state.copy(elapsedSeconds = state.elapsedSeconds + 1)
                    } else {
                        state
                    }
                }
            }
        }
    }

    private fun completeStage() {
        stopGameTimer()
        val state = _gameState.value
        val config = state.stageConfig
        val elapsed = state.elapsedSeconds.coerceAtLeast(1)

        val stars = when {
            elapsed <= config.threeStarSeconds -> 3
            elapsed <= config.twoStarSeconds -> 2
            else -> 1
        }
        val timeBonus = ((config.twoStarSeconds - elapsed).coerceAtLeast(0)) * 12
        val finalScore = (state.score + timeBonus + stars * 250).coerceAtMost(1_000_000)

        // Award generous Victory Power-Up Rewards + Increment Win Streak!
        val hintsEarned = if (stars == 3) 2 else 1
        val reversesEarned = 1
        val shufflesEarned = if (stars >= 2) 1 else 0
        val clearTraysEarned = if (config.stageNumber % 2 == 1 || stars == 3) 1 else 0
        val oneChancesEarned = if (config.stageNumber % 3 == 0 || stars == 3) 1 else 0
        val nextStreak = _boosters.value.winStreak + 1

        updateBoosters { inv ->
            inv.copy(
                hints = (inv.hints + hintsEarned).coerceAtMost(99),
                reverses = (inv.reverses + reversesEarned).coerceAtMost(99),
                shuffles = (inv.shuffles + shufflesEarned).coerceAtMost(99),
                clearTrays = (inv.clearTrays + clearTraysEarned).coerceAtMost(99),
                oneChances = (inv.oneChances + oneChancesEarned).coerceAtMost(99),
                winStreak = nextStreak
            )
        }

        val reward = VictoryReward(
            hintsEarned = hintsEarned,
            reversesEarned = reversesEarned,
            shufflesEarned = shufflesEarned,
            clearTraysEarned = clearTraysEarned,
            oneChancesEarned = oneChancesEarned,
            newWinStreak = nextStreak
        )

        val currentBundle = (progressState.value as? UiState.Success)?.data
        val previousRecord = currentBundle?.stageRecords?.get(config.stageNumber)
        val isNewBest = previousRecord == null || elapsed < previousRecord.bestTimeSeconds || finalScore > previousRecord.bestScore
        val speedPpm = ((config.targetPairCount.coerceAtLeast(1) * 60) / elapsed).coerceIn(1, 600)

        _gameState.update {
            it.copy(
                score = finalScore,
                victorySummary = StageVictorySummary(
                    stageNumber = config.stageNumber,
                    score = finalScore,
                    stars = stars,
                    elapsedSeconds = elapsed,
                    speedPairsPerMin = speedPpm,
                    maxCombo = state.maxCombo,
                    isNewBest = isNewBest,
                    cloudSaved = false,
                    isCloudBacked = repository.isCloudBacked,
                    reward = reward,
                    recordComparison = null
                )
            )
        }

        _audioCues.tryEmit(GameAudioCue.StageVictory(config.stageNumber, stars))

        viewModelScope.launch {
            val bundle = (progressState.value as? UiState.Success)?.data
            val profile = bundle?.profile ?: PlayerProfile(id = currentUserId, userId = currentUserId)
            val records = bundle?.stageRecords ?: emptyMap()
            val result = repository.recordStageCompletion(
                stageNumber = config.stageNumber,
                starsEarned = stars,
                scoreEarned = finalScore,
                elapsedSeconds = elapsed,
                pairCount = config.targetPairCount,
                maxComboInStage = state.maxCombo,
                currentRecords = records,
                currentProfile = profile
            )
            if (result.isSuccess) {
                val comparison = result.getOrNull()
                _gameState.update { s ->
                    s.copy(
                        victorySummary = s.victorySummary?.copy(
                            cloudSaved = true,
                            recordComparison = comparison
                        )
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopGameTimer()
    }

    private companion object {
        const val TAG = "HimJodiVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
        const val DEVICE_SETTINGS_PREFS = "himjodi_device_settings"
        const val KEY_SAVED_LANGUAGE = "saved_app_language"
        const val KEY_MUSIC_ENABLED = "music_enabled"
        const val KEY_SFX_ENABLED = "sfx_enabled"
        const val KEY_VOICE_ENABLED = "voice_over_enabled"
        const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        const val KEY_VIBRATION_SENSITIVITY = "vibration_sensitivity"
        const val KEY_HIGHLIGHT_FREE_TILES = "highlight_free_tiles"
        const val KEY_VISUAL_CUES = "visual_cues_enabled"
        const val KEY_INV_HINTS = "inv_hints"
        const val KEY_INV_REVERSES = "inv_reverses"
        const val KEY_INV_SHUFFLES = "inv_shuffles"
        const val KEY_INV_CLEAR_TRAYS = "inv_clear_trays"
        const val KEY_INV_ONE_CHANCES = "inv_one_chances"
        const val KEY_WIN_STREAK = "win_streak"
    }
}
