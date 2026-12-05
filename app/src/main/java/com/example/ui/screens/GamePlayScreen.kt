package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.BoardViewMode
import com.example.data.GlobalRecordOutcome
import com.example.data.GlobalStageRecord
import com.example.data.HimJodiStrings
import com.example.data.StageRecord
import com.example.data.StageRecordComparison
import com.example.game.ActiveGameState
import com.example.game.BoardTile
import com.example.game.BoosterInventory
import com.example.game.MAX_TRAY_SLOTS
import com.example.game.PlayerSettings
import com.example.game.StageVictorySummary
import com.example.ui.components.AnimatedHimalayanAtmosphere
import com.example.ui.components.NepaliTile3DCard
import com.example.ui.components.StageThemedBackdrop
import com.example.ui.components.TileBoard3DCanvas
import com.example.ui.components.VoiceOverWavePill
import com.example.ui.theme.AlpineJade
import com.example.ui.theme.AlpineSlate
import com.example.ui.theme.AlpineSurfaceHigh
import com.example.ui.theme.GlassHairline
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.HimalayanCrimsonBright
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MistSilver
import com.example.ui.theme.RhododendronRose
import com.example.ui.theme.SnowWhite

@Composable
fun GamePlayScreen(
    gameState: ActiveGameState,
    language: AppLanguage,
    viewMode: BoardViewMode,
    settings: PlayerSettings,
    boosters: BoosterInventory,
    isGuestMode: Boolean,
    currentUserId: String,
    personalRecord: StageRecord?,
    globalRecord: GlobalStageRecord?,
    voiceCaption: String?,
    voiceSpeaking: Boolean,
    onTileTapped: (Int) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onClearTray: () -> Unit,
    onShuffle: () -> Unit,
    onUseOneChance: () -> Unit,
    onClaimFreeBonus: () -> Unit,
    onToggleViewMode: () -> Unit,
    onOpenAudioStudio: () -> Unit,
    onTogglePause: () -> Unit,
    onRestartStage: () -> Unit,
    onNextStage: (Int) -> Unit,
    onExitToMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        if (gameState.victorySummary != null || gameState.trayFullGameOver) {
            onExitToMap()
        } else {
            onTogglePause()
        }
    }

    val isNepali = language != AppLanguage.ENGLISH
    val config = gameState.stageConfig

    Box(modifier = modifier.fillMaxSize()) {
        // Stage-Matched Authentic Nepali Region Backdrop (Kathmandu, Pokhara, Lumbini, Chitwan, Palpa, Gorkha, Mustang, Langtang, Rara, Everest)
        StageThemedBackdrop(
            stageConfig = config,
            visualCuesEnabled = settings.visualCuesEnabled
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 1. Top Compact Frosted Glass HUD Bar
            Surface(
                color = Color(0xD60C1324),
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 0.8.dp,
                        color = GlassHairline,
                        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onExitToMap,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("game_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to stage map",
                                    tint = SnowWhite
                                )
                            }
                            Column {
                                Text(
                                    text = if (isNepali) {
                                        "स्टेज ${config.stageNumber}/100 • ${config.formation.titleNe}"
                                    } else {
                                        "Stage ${config.stageNumber}/100 • ${config.formation.titleEn}"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MarigoldGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${if (isNepali) "स्कोर" else "Score"}: ${gameState.score}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SnowWhite
                                    )
                                    Text(
                                        text = formatTimer(gameState.elapsedSeconds),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistSilver
                                    )
                                    Text(
                                        text = "${gameState.remainingTileCount}/${gameState.totalTileCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AlpineJade
                                    )
                                    if (gameState.coveredRemainingCount > 0) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.VisibilityOff,
                                                contentDescription = "Covered mystery tiles",
                                                tint = MarigoldGold,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(Modifier.width(2.dp))
                                            Text(
                                                text = "${gameState.coveredRemainingCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MarigoldGold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenAudioStudio,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("game_audio_studio_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Settings, Audio & Sensitivity",
                                    tint = MarigoldGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            IconButton(
                                onClick = onTogglePause,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("game_pause_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Pause,
                                    contentDescription = "Pause game",
                                    tint = SnowWhite,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    // Gmail-Authenticated Live Speed & Global World Record Benchmark Strip
                    // Hidden during Guest ("Continue without login") mode; immediately visible after Gmail sign-in!
                    if (!isGuestMode) {
                        Spacer(Modifier.height(4.dp))
                        LiveSpeedAndRecordStrip(
                            elapsedSeconds = gameState.elapsedSeconds,
                            liveSpeedPpm = gameState.liveSpeedPairsPerMin,
                            personalBestSeconds = personalRecord?.bestTimeSeconds?.toInt(),
                            globalRecord = globalRecord,
                            currentUserId = currentUserId,
                            isNepali = isNepali
                        )
                    }
                }
            }

            // 2. TOP 4-SLOT HOLDING TRAY DOCK (माथिको ४-स्लट गोटी ट्रे!)
            TopFourSlotTrayDock(
                trayTiles = gameState.trayTiles,
                language = language,
                combo = gameState.combo,
                lastMatchEventId = gameState.lastMatchEventId,
                visualCuesEnabled = settings.visualCuesEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            )

            // Live Humanized Voice-Over Equalizer Subtitle Pill
            VoiceOverWavePill(
                caption = voiceCaption,
                isSpeaking = voiceSpeaking,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 1.dp)
            )

            // Sleek Live Guidance / Combo / Status Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    gameState.deadlocked -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = HimalayanCrimson,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onShuffle)
                                .border(1.dp, GoldHairline, RoundedCornerShape(50))
                        ) {
                            Text(
                                text = if (isNepali) "जोडी बाँकी छैन — नि:शुल्क मिसाउनुहोस्!"
                                else "No moves — Tap for Free Shuffle!",
                                style = MaterialTheme.typography.labelSmall,
                                color = SnowWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                            )
                        }
                    }
                    gameState.statusBanner != null -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (gameState.trayTiles.size >= MAX_TRAY_SLOTS - 1) {
                                HimalayanCrimson.copy(alpha = 0.92f)
                            } else {
                                Color(0xCC131C31)
                            },
                            modifier = Modifier.border(
                                0.9.dp,
                                if (gameState.trayTiles.size >= MAX_TRAY_SLOTS - 1) GoldHairline else GlassHairline,
                                RoundedCornerShape(50)
                            )
                        ) {
                            Text(
                                text = gameState.statusBanner,
                                style = MaterialTheme.typography.labelSmall,
                                color = SnowWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                            )
                        }
                    }
                    else -> {
                        Text(
                            text = if (gameState.coveredRemainingCount > 0) {
                                if (isNepali) "लुकेको गोटी मिल्ने बित्तिकै १ क्लिकमै स्वतः माथि गएर जोडी मिल्छ!"
                                else "Smart 1-Tap: Matching hidden tiles fly up & clear automatically!"
                            } else {
                                if (isNepali) "खुला गोटी थिचेर माथि ४-स्लटमा पठाउनुहोस् — २ मिल्दा खाली हुन्छ!"
                                else "Tap open tiles to drop into the 4-slot tray — match 2 to clear!"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSilver.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 3. Centerpiece 3D Isometric Stacked Board with Flying Tiles & 3D Flip
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                TileBoard3DCanvas(
                    tiles = gameState.tiles,
                    peekedTileId = gameState.peekedTileId,
                    hintTileIds = gameState.hintTileIds,
                    blockedShakeTileId = gameState.blockedShakeTileId,
                    viewMode = viewMode,
                    dealGeneration = gameState.dealGeneration,
                    lastBurst = gameState.lastBurst,
                    lastFlight = gameState.lastFlight,
                    onTileTapped = onTileTapped,
                    highlightFreeTiles = settings.highlightFreeTiles,
                    visualCuesEnabled = settings.visualCuesEnabled,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 4. Floating Glass Capsule Pro Mahjong Power Dock
            Surface(
                color = Color(0xE20C1324),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .border(
                        width = 1.dp,
                        color = GlassHairline,
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GameDockButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = if (isNepali) "रिभर्स" else "Reverse",
                        badge = if (boosters.reverses > 0) "${boosters.reverses}" else "+",
                        enabled = (gameState.undoStack.isNotEmpty() || boosters.reverses == 0) && !gameState.trayFullGameOver,
                        accent = MistSilver,
                        onClick = { if (boosters.reverses > 0) onUndo() else onClaimFreeBonus() },
                        testTag = "game_undo_button"
                    )
                    GameDockButton(
                        icon = Icons.Rounded.Lightbulb,
                        label = if (isNepali) "हिन्ट" else "Hint",
                        badge = if (boosters.hints > 0) "${boosters.hints}" else "+",
                        enabled = !gameState.trayFullGameOver,
                        accent = MarigoldGold,
                        onClick = { if (boosters.hints > 0) onHint() else onClaimFreeBonus() },
                        testTag = "game_hint_button"
                    )
                    GameDockButton(
                        icon = Icons.Rounded.CleaningServices,
                        label = if (isNepali) "ट्रे खाली" else "Clear 4",
                        badge = if (boosters.clearTrays > 0) "${boosters.clearTrays}" else "+",
                        enabled = (gameState.trayTiles.isNotEmpty() || boosters.clearTrays == 0) && !gameState.trayFullGameOver,
                        accent = RhododendronRose,
                        onClick = { if (boosters.clearTrays > 0) onClearTray() else onClaimFreeBonus() },
                        testTag = "game_clear_tray_button"
                    )
                    GameDockButton(
                        icon = Icons.Rounded.Shuffle,
                        label = if (isNepali) "मिसाउ" else "Shuffle",
                        badge = when {
                            gameState.deadlocked -> "∞"
                            boosters.shuffles > 0 -> "${boosters.shuffles}"
                            else -> "+"
                        },
                        enabled = !gameState.trayFullGameOver,
                        accent = AlpineJade,
                        onClick = { if (boosters.shuffles > 0 || gameState.deadlocked) onShuffle() else onClaimFreeBonus() },
                        testTag = "game_shuffle_button"
                    )
                    GameDockButton(
                        icon = Icons.Rounded.ViewInAr,
                        label = if (viewMode == BoardViewMode.ISO_3D) "3D" else "2.5D",
                        badge = null,
                        enabled = true,
                        accent = HimalayanCrimsonBright,
                        onClick = onToggleViewMode,
                        testTag = "game_toggle_3d_button"
                    )
                }
            }
        }

        // 5. Pause Overlay
        AnimatedVisibility(
            visible = gameState.paused && gameState.victorySummary == null && !gameState.trayFullGameOver,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC070D1B)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = AlpineSlate,
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .border(1.5.dp, MarigoldGold.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isNepali) "खेल रोकियो" else "Game Paused",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MarigoldGold
                        )
                        Text(
                            text = if (isNepali) "स्टेज ${config.stageNumber} • ${config.formation.titleNe}"
                            else "Stage ${config.stageNumber} • ${config.formation.titleEn}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSilver
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onTogglePause,
                            colors = ButtonDefaults.buttonColors(containerColor = HimalayanCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pause_resume_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MarigoldGold)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isNepali) "जारी राख्नुहोस्" else "Resume", color = SnowWhite)
                        }
                        OutlinedButton(
                            onClick = onRestartStage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pause_restart_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MarigoldGold)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isNepali) "फेरि सुरु गर्नुहोस्" else "Restart Stage", color = SnowWhite)
                        }
                        OutlinedButton(
                            onClick = onExitToMap,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pause_exit_button")
                        ) {
                            Text(if (isNepali) "१–१०० स्टेज नक्सा" else "1–100 Stage Map", color = MistSilver)
                        }
                    }
                }
            }
        }

        // 6. TRAY FULL — GAME OVER / ONE CHANCE REVIVE OVERLAY
        AnimatedVisibility(
            visible = gameState.trayFullGameOver,
            enter = fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.94f),
            exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.96f)
        ) {
            TrayFullGameOverOverlay(
                stageNumber = config.stageNumber,
                trayTiles = gameState.trayTiles,
                score = gameState.score,
                oneChancesLeft = boosters.oneChances,
                isNepali = isNepali,
                onUseOneChance = onUseOneChance,
                onRestartStage = onRestartStage,
                onStageMap = onExitToMap
            )
        }

        // 7. Animated Everest Victory Celebration Overlay
        AnimatedVisibility(
            visible = gameState.victorySummary != null,
            enter = fadeIn(tween(240)) + scaleIn(tween(240), initialScale = 0.94f),
            exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.96f)
        ) {
            val summary = gameState.victorySummary
            if (summary != null) {
                VictoryCelebrationOverlay(
                    summary = summary,
                    isGuestMode = isGuestMode,
                    isNepali = isNepali,
                    onReplay = onRestartStage,
                    onNextStage = {
                        if (summary.stageNumber < 100) {
                            onNextStage(summary.stageNumber + 1)
                        } else {
                            onExitToMap()
                        }
                    },
                    onStageMap = onExitToMap
                )
            }
        }
    }
}

@Composable
private fun LiveSpeedAndRecordStrip(
    elapsedSeconds: Int,
    liveSpeedPpm: Int,
    personalBestSeconds: Int?,
    globalRecord: GlobalStageRecord?,
    currentUserId: String,
    isNepali: Boolean
) {
    val isUserHolder = globalRecord != null && globalRecord.recordHolderUid == currentUserId
    val beatingGlobal = globalRecord == null || elapsedSeconds < globalRecord.fastestTimeSeconds
    val recordAccent = when {
        isUserHolder -> AlpineJade
        beatingGlobal -> MarigoldGold
        else -> RhododendronRose
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xCC0A1326),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, recordAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .testTag("live_speed_record_strip")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Live Speed Indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = "Live speed",
                    tint = AlpineJade,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (liveSpeedPpm > 0) {
                        if (isNepali) "गति: $liveSpeedPpm जोडी/मि." else "Speed: $liveSpeedPpm/m"
                    } else {
                        if (isNepali) "गति: मापन हुँदै" else "Speed: Live"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = SnowWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // World Record vs Personal Best live target
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Global speed record",
                    tint = recordAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = when {
                        globalRecord != null && isUserHolder -> {
                            if (isNepali) "विश्व रेकर्ड: तपाईं (${globalRecord.fastestTimeSeconds} से.)"
                            else "World Rec: You (${globalRecord.fastestTimeSeconds}s)"
                        }
                        globalRecord != null -> {
                            if (isNepali) "विश्व: ${globalRecord.fastestTimeSeconds} से. (${globalRecord.recordHolderName.take(10)})"
                            else "World: ${globalRecord.fastestTimeSeconds}s (${globalRecord.recordHolderName.take(10)})"
                        }
                        personalBestSeconds != null -> {
                            if (isNepali) "मेरो रेकर्ड: ${personalBestSeconds} से."
                            else "My Best: ${personalBestSeconds}s"
                        }
                        else -> {
                            if (isNepali) "पहिलो विश्व रेकर्ड बनाउनुहोस्!"
                            else "Set 1st World Record!"
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = recordAccent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Carved Himalayan 4-Slot Holding Tray at the top of the board.
 * Players drop open tiles (1 tap) or peeked mystery tiles (2nd tap) here.
 * Any 2 matching tiles clear immediately; filling all 4 with non-matching tiles loses the stage!
 */
@Composable
private fun TopFourSlotTrayDock(
    trayTiles: List<BoardTile>,
    language: AppLanguage,
    combo: Int,
    lastMatchEventId: Long,
    visualCuesEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val isNepali = language != AppLanguage.ENGLISH
    val isDanger = trayTiles.size == MAX_TRAY_SLOTS - 1
    val isFull = trayTiles.size >= MAX_TRAY_SLOTS

    val matchFlash = remember { Animatable(0f) }
    LaunchedEffect(lastMatchEventId) {
        if (lastMatchEventId > 0L && visualCuesEnabled) {
            matchFlash.snapTo(1f)
            matchFlash.animateTo(
                targetValue = 0f,
                animationSpec = tween(420, easing = FastOutSlowInEasing)
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "tray_danger_pulse")
    val rawPulse by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "danger_alpha"
    )
    val dangerPulse = if (visualCuesEnabled) rawPulse else 0.9f

    val dockBorderColor by animateColorAsState(
        targetValue = when {
            isFull -> RhododendronRose
            isDanger -> RhododendronRose.copy(alpha = dangerPulse)
            matchFlash.value > 0.15f -> MarigoldGold.copy(alpha = 0.55f + 0.4f * matchFlash.value)
            combo >= 2 -> GoldHairline
            else -> GlassHairline
        },
        label = "dock_border"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xDC0E1528),
        modifier = modifier
            .widthIn(max = 520.dp)
            .border(
                width = if (isDanger || isFull || matchFlash.value > 0.2f) 1.5.dp else 1.dp,
                color = dockBorderColor,
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("top_four_slot_tray")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MarigoldGold.copy(alpha = 0.14f * matchFlash.value),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${HimJodiStrings.trayTitle(language)} (${trayTiles.size}/$MAX_TRAY_SLOTS)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDanger || isFull) RhododendronRose else MarigoldGold,
                        fontWeight = FontWeight.Bold
                    )
                    if (combo >= 2) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = HimalayanCrimson
                        ) {
                            Text(
                                text = if (isNepali) "कम्बो x$combo!" else "Combo x$combo!",
                                style = MaterialTheme.typography.labelSmall,
                                color = MarigoldGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Text(
                            text = if (isDanger) {
                                if (isNepali) "सावधान! अन्तिम स्लट!" else "Last slot warning!"
                            } else {
                                HimJodiStrings.trayRuleHint(language)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDanger) RhododendronRose else MistSilver
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (slotIndex in 0 until MAX_TRAY_SLOTS) {
                        val tile = trayTiles.getOrNull(slotIndex)
                        val isLastEmptyDangerSlot = tile == null && isDanger && slotIndex == MAX_TRAY_SLOTS - 1

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        tile != null -> Color(0xFF1A233A)
                                        isLastEmptyDangerSlot -> RhododendronRose.copy(alpha = 0.16f * dangerPulse)
                                        else -> Color(0xCC090F1E)
                                    }
                                )
                                .border(
                                    width = if (isLastEmptyDangerSlot) 1.5.dp else 1.dp,
                                    color = when {
                                        tile != null -> GoldHairline
                                        isLastEmptyDangerSlot -> RhododendronRose.copy(alpha = dangerPulse)
                                        else -> GlassHairline
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .testTag("tray_slot_$slotIndex"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (tile != null) {
                                val popScale = remember(tile.id) { Animatable(0.84f) }
                                LaunchedEffect(tile.id) {
                                    popScale.animateTo(
                                        targetValue = 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.scale(popScale.value)
                                ) {
                                    NepaliTile3DCard(
                                        type = tile.type,
                                        size = 54.dp,
                                        highlighted = false
                                    )
                                    Text(
                                        text = tile.type.localizedName(isNepali),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SnowWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 3.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "${slotIndex + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isLastEmptyDangerSlot) {
                                        RhododendronRose.copy(alpha = dangerPulse)
                                    } else {
                                        Color(0xFF334366)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrayFullGameOverOverlay(
    stageNumber: Int,
    trayTiles: List<BoardTile>,
    score: Int,
    oneChancesLeft: Int,
    isNepali: Boolean,
    onUseOneChance: () -> Unit,
    onRestartStage: () -> Unit,
    onStageMap: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE0070B16)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = AlpineSlate,
            modifier = Modifier
                .padding(22.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .border(2.dp, RhododendronRose, RoundedCornerShape(28.dp))
                .testTag("game_over_tray_full_dialog")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(RhododendronRose.copy(alpha = 0.2f))
                        .border(1.5.dp, RhododendronRose, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = "Tray Full Game Over",
                        tint = RhododendronRose,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = if (isNepali) "ट्रे भरियो! खेल समाप्त" else "Tray Full! Stage Lost",
                    style = MaterialTheme.typography.headlineSmall,
                    color = RhododendronRose,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isNepali) {
                        "चारवटै स्लट भरियो! 'वान चान्स' प्रयोग गरी ४ स्लट खाली गरेर खेल जारी राख्नुहोस् वा सुरुबाट खेल्नुहोस्।"
                    } else {
                        "All 4 holding slots filled! Use One Chance to clear all 4 slots and continue, or restart Stage $stageNumber."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSilver,
                    textAlign = TextAlign.Center
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    trayTiles.take(MAX_TRAY_SLOTS).forEach { tile ->
                        NepaliTile3DCard(
                            type = tile.type,
                            size = 48.dp
                        )
                    }
                }

                Text(
                    text = if (isNepali) "प्राप्त स्कोर: $score" else "Score Reached: $score",
                    style = MaterialTheme.typography.labelLarge,
                    color = MarigoldGold
                )

                // ONE CHANCE REVIVE BUTTON (Clears all 4 tray slots & keeps playing!)
                Button(
                    onClick = onUseOneChance,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlpineJade,
                        contentColor = Color(0xFF0A1224)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(1.5.dp, MarigoldGold, RoundedCornerShape(16.dp))
                        .testTag("game_over_one_chance_button")
                ) {
                    Icon(
                        imageVector = if (oneChancesLeft > 0) Icons.Rounded.Favorite else Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = Color(0xFF0A1224)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (oneChancesLeft > 0) {
                            if (isNepali) "वान चान्स ($oneChancesLeft) • ४ स्लट खाली गर्नुहोस्"
                            else "One Chance ($oneChancesLeft) • Clear 4 Slots"
                        } else {
                            if (isNepali) "फ्री वान चान्स बोनस लिनुहोस्!"
                            else "Claim Free One Chance Bonus!"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onRestartStage,
                    colors = ButtonDefaults.buttonColors(containerColor = HimalayanCrimson),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .border(1.dp, MarigoldGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .testTag("game_over_restart_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MarigoldGold)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isNepali) "सुरुबाट फेरि खेल्नुहोस्" else "Restart Stage $stageNumber",
                        color = SnowWhite,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onStageMap,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("game_over_stage_map_button")
                ) {
                    Text(
                        text = if (isNepali) "१–१०० स्टेज नक्सा" else "1–100 Stage Map",
                        color = MistSilver
                    )
                }
            }
        }
    }
}

@Composable
private fun VictoryCelebrationOverlay(
    summary: StageVictorySummary,
    isGuestMode: Boolean,
    isNepali: Boolean,
    onReplay: () -> Unit,
    onNextStage: () -> Unit,
    onStageMap: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDD070D1B)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedHimalayanAtmosphere(showPrayerFlags = false, showPetalMotes = true)

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = AlpineSlate,
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .border(2.dp, MarigoldGold, RoundedCornerShape(28.dp))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_everest_celebration_1796463022694),
                        contentDescription = "Mount Everest celebration with Nepal flag",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x330E172B), AlpineSlate)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (summary.stageNumber == 100) {
                                if (isNepali) "सगरमाथा महाविजय! १००/१००" else "EVEREST GRANDMASTER! 100/100"
                            } else {
                                if (isNepali) "बधाई छ! स्टेज ${summary.stageNumber} पूरा भयो!"
                                else "Stage ${summary.stageNumber} Cleared!"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = MarigoldGold,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Star $i",
                                tint = if (i <= summary.stars) MarigoldGold else Color(0x44FFFFFF),
                                modifier = Modifier.size(if (i == 2) 48.dp else 38.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        VictoryStat(
                            label = if (isNepali) "स्कोर" else "Score",
                            value = "${summary.score}"
                        )
                        VictoryStat(
                            label = if (isNepali) "समय" else "Time",
                            value = formatTimer(summary.elapsedSeconds)
                        )
                        VictoryStat(
                            label = if (isNepali) "कम्बो" else "Max Combo",
                            value = "x${summary.maxCombo}"
                        )
                    }

                    // Victory Free Power-Up Rewards Strip!
                    summary.reward?.let { reward ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AlpineSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MarigoldGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = MarigoldGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isNepali) "विजय पुरस्कार (🔥 स्ट्रिक ${reward.newWinStreak})"
                                        else "Victory Rewards (🔥 Streak ${reward.newWinStreak})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MarigoldGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                val rewardChips = buildList {
                                    if (reward.hintsEarned > 0) add(if (isNepali) "+${reward.hintsEarned} हिन्ट" else "+${reward.hintsEarned} Hint")
                                    if (reward.reversesEarned > 0) add(if (isNepali) "+${reward.reversesEarned} रिभर्स" else "+${reward.reversesEarned} Rev")
                                    if (reward.clearTraysEarned > 0) add(if (isNepali) "+${reward.clearTraysEarned} ट्रे खाली" else "+${reward.clearTraysEarned} Clear")
                                    if (reward.oneChancesEarned > 0) add(if (isNepali) "+${reward.oneChancesEarned} वान चान्स" else "+${reward.oneChancesEarned} 1-Chance")
                                }
                                Text(
                                    text = rewardChips.joinToString("  •  "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AlpineJade,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Gmail-Authenticated Speed & Global World Record Detailed Comparison Card!
                    // Shown ONLY when signed in with Gmail (hidden in Guest / Demo Mode).
                    if (!isGuestMode && summary.recordComparison != null) {
                        VictoryGlobalRecordCard(
                            comparison = summary.recordComparison,
                            isNepali = isNepali
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (summary.cloudSaved) AlpineJade else MistSilver,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                summary.cloudSaved && summary.isCloudBacked ->
                                    if (isNepali) "प्रगति क्लाउडमा सुरक्षित भयो" else "Progress synced to cloud"
                                summary.cloudSaved ->
                                    if (isNepali) "प्रगति डिभाइसमा सुरक्षित भयो (डेमो मोड)" else "Progress saved on device (Demo Mode)"
                                else ->
                                    if (isNepali) "सुरक्षित हुँदैछ..." else "Saving progress..."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (summary.cloudSaved) AlpineJade else MistSilver
                        )
                    }

                    Button(
                        onClick = onNextStage,
                        colors = ButtonDefaults.buttonColors(containerColor = HimalayanCrimson),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .border(1.5.dp, MarigoldGold, RoundedCornerShape(16.dp))
                            .testTag("victory_next_stage_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MarigoldGold)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (summary.stageNumber < 100) {
                                if (isNepali) "अर्को स्टेज (${summary.stageNumber + 1})"
                                else "Next Stage (${summary.stageNumber + 1})"
                            } else {
                                if (isNepali) "१–१०० यात्रा हेर्नुहोस्" else "View 1–100 Journey"
                            },
                            color = SnowWhite,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReplay,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("victory_replay_button")
                        ) {
                            Text(if (isNepali) "फेरि खेल्नुहोस्" else "Replay", color = SnowWhite)
                        }
                        OutlinedButton(
                            onClick = onStageMap,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("victory_map_button")
                        ) {
                            Text(if (isNepali) "स्टेज नक्सा" else "Stage Map", color = MistSilver)
                        }
                    }

                    Text(
                        text = if (isNepali) "माइन्डस्पार्क एजुकेशन एण्ड टेक्नोलोजी • हिमजोडी"
                        else "MindSpark Education & Technology • HimJodi",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSilver.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun VictoryStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = SnowWhite, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MistSilver)
    }
}

@Composable
private fun VictoryGlobalRecordCard(
    comparison: StageRecordComparison,
    isNepali: Boolean
) {
    val brokeWorld = comparison.outcome == GlobalRecordOutcome.FIRST_GLOBAL_RECORD ||
        comparison.outcome == GlobalRecordOutcome.BROKE_OTHER_GLOBAL_RECORD ||
        comparison.outcome == GlobalRecordOutcome.IMPROVED_OWN_GLOBAL_RECORD
    val isHolder = brokeWorld || comparison.outcome == GlobalRecordOutcome.STILL_GLOBAL_HOLDER
    val borderAccent = if (isHolder) AlpineJade else MarigoldGold

    val headline = when (comparison.outcome) {
        GlobalRecordOutcome.FIRST_GLOBAL_RECORD ->
            if (isNepali) "👑 नयाँ विश्व रेकर्ड! (${comparison.elapsedSeconds} से.)"
            else "👑 First World Record! (${comparison.elapsedSeconds}s)"
        GlobalRecordOutcome.BROKE_OTHER_GLOBAL_RECORD ->
            if (isNepali) "🔥 विश्व रेकर्ड तोडियो! (${comparison.elapsedSeconds} से.)"
            else "🔥 World Record Broken! (${comparison.elapsedSeconds}s)"
        GlobalRecordOutcome.IMPROVED_OWN_GLOBAL_RECORD ->
            if (isNepali) "⚡ आफ्नै विश्व रेकर्ड तोड्नुभयो! (${comparison.elapsedSeconds} से.)"
            else "⚡ Beat Your Own World Record! (${comparison.elapsedSeconds}s)"
        GlobalRecordOutcome.STILL_GLOBAL_HOLDER ->
            if (isNepali) "👑 तपाईं नै विश्व रेकर्ड होल्डर हुनुहुन्छ!"
            else "👑 You Still Hold the World Record!"
        GlobalRecordOutcome.BEHIND_GLOBAL_RECORD ->
            if (comparison.isPersonalBest) {
                if (isNepali) "🏅 तपाईंको व्यक्तिगत रेकर्ड! (${comparison.elapsedSeconds} से.)"
                else "🏅 New Personal Best! (${comparison.elapsedSeconds}s)"
            } else {
                if (isNepali) "⏱️ पूरा समय: ${comparison.elapsedSeconds} से. • गति तुलना"
                else "⏱️ Cleared in ${comparison.elapsedSeconds}s • Record Comparison"
            }
    }

    val detailLine = when (comparison.outcome) {
        GlobalRecordOutcome.FIRST_GLOBAL_RECORD ->
            if (isNepali) "यो स्टेजमा अरू कसैले रेकर्ड बनाएको थिएन — तपाईं पहिलो विश्व विजेता हुनुहुन्छ!"
            else "No one had set a record on this stage yet — you are the first global record holder!"
        GlobalRecordOutcome.BROKE_OTHER_GLOBAL_RECORD -> {
            val savedSec = (comparison.previousGlobalFastestSeconds - comparison.elapsedSeconds).coerceAtLeast(1)
            if (isNepali) "तपाईंले ${comparison.previousGlobalHolderName} को ${comparison.previousGlobalFastestSeconds} से. को रेकर्ड ${savedSec} से. छिटो तोड्नुभयो!"
            else "You beat ${comparison.previousGlobalHolderName}'s ${comparison.previousGlobalFastestSeconds}s record by ${savedSec}s!"
        }
        GlobalRecordOutcome.IMPROVED_OWN_GLOBAL_RECORD -> {
            val savedSec = (comparison.previousGlobalFastestSeconds - comparison.elapsedSeconds).coerceAtLeast(1)
            if (isNepali) "अघिल्लो ${comparison.previousGlobalFastestSeconds} से. बाट ${savedSec} से. छिटो — अरू कसैले तपाईंको रेकर्ड तोडेको छैन!"
            else "Improved from ${comparison.previousGlobalFastestSeconds}s by ${savedSec}s — nobody else has broken your record!"
        }
        GlobalRecordOutcome.STILL_GLOBAL_HOLDER ->
            if (isNepali) "तपाईंको उत्कृष्ट ${comparison.globalFastestSeconds} से. को विश्व रेकर्ड अझै अरू कसैले तोडेको छैन!"
            else "Your ${comparison.globalFastestSeconds}s World Record is still unbroken by anyone else!"
        GlobalRecordOutcome.BEHIND_GLOBAL_RECORD -> {
            val diff = (comparison.elapsedSeconds - comparison.globalFastestSeconds).coerceAtLeast(0)
            if (isNepali) "यो रेकर्ड ${comparison.globalHolderName} (${comparison.globalFastestSeconds} से.) को नाममा छ — तपाईं ${diff} से. पछाडि हुनुहुन्छ।"
            else "Current World Record is held by ${comparison.globalHolderName} (${comparison.globalFastestSeconds}s) — ${diff}s faster than this run."
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isHolder) Color(0x2810B981) else AlpineSurfaceHigh,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.4.dp, borderAccent.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .testTag("victory_global_record_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = headline,
                style = MaterialTheme.typography.labelLarge,
                color = borderAccent,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = detailLine,
                style = MaterialTheme.typography.bodySmall,
                color = SnowWhite,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = if (isNepali) "⚡ गति: ${comparison.speedPairsPerMin} जोडी/मि."
                    else "⚡ Speed: ${comparison.speedPairsPerMin}/min",
                    style = MaterialTheme.typography.labelSmall,
                    color = MarigoldGold,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isNepali) "रेकर्ड ब्रेक: ${comparison.recordBreakCount} • विजेता: ${comparison.totalClearCount}"
                    else "Breaks: ${comparison.recordBreakCount} • Clears: ${comparison.totalClearCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistSilver
                )
            }
        }
    }
}

@Composable
private fun GameDockButton(
    icon: ImageVector,
    label: String,
    badge: String?,
    enabled: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (enabled) accent.copy(alpha = 0.16f) else Color(0xFF141E33))
                    .border(
                        1.dp,
                        if (enabled) accent.copy(alpha = 0.55f) else GlassHairline,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) accent else Color(0xFF4B5B78),
                    modifier = Modifier.size(24.dp)
                )
            }
            if (badge != null) {
                Surface(
                    shape = CircleShape,
                    color = HimalayanCrimson,
                    modifier = Modifier.size(21.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = SnowWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) SnowWhite else Color(0xFF64748B),
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatTimer(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(mins, secs)
}
