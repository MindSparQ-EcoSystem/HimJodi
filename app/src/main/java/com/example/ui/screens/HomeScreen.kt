package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.text.font.FontStyle
import com.example.R
import com.example.data.AppLanguage
import com.example.data.BoardViewMode
import com.example.data.HimJodiStrings
import com.example.data.PlayerProgressBundle
import com.example.game.BoosterInventory
import com.example.game.NepaliTileType
import com.example.game.PlayerSettings
import com.example.game.StageCatalog
import com.example.ui.components.AnimatedHimalayanAtmosphere
import com.example.ui.components.NepaliTile3DCard
import com.example.ui.components.resolveStageBackdrop
import com.example.ui.theme.AlpineJade
import com.example.ui.theme.AlpineSlate
import com.example.ui.theme.AlpineSurfaceHigh
import com.example.ui.theme.GlassHairline
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.HimalayanCrimsonBright
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MistSilver
import com.example.ui.theme.SacredBlue
import com.example.ui.theme.SacredIndigo
import com.example.ui.theme.SnowWhite

@Composable
fun HomeScreen(
    bundle: PlayerProgressBundle,
    language: AppLanguage,
    viewMode: BoardViewMode,
    settings: PlayerSettings,
    boosters: BoosterInventory,
    onContinueStage: (Int) -> Unit,
    onOpenStageMap: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenPlan: () -> Unit,
    onReplayIntro: () -> Unit,
    onClaimFreeBonus: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenAudioStudio: () -> Unit,
    onToggleViewMode: () -> Unit,
    onSignOut: () -> Unit,
    isGuestMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isNepali = language != AppLanguage.ENGLISH
    val profile = bundle.profile
    val currentStage = profile.highestUnlockedStage.toInt().coerceIn(1, 100)
    val stageInfo = remember(currentStage) { StageCatalog.getStage(currentStage) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var insightIndex by remember(stageInfo.chapter.index) {
        mutableIntStateOf((stageInfo.chapter.index - 1).coerceIn(0, 9))
    }

    val infinite = rememberInfiniteTransition(label = "home_carousel")
    val gentleTilt by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "carousel_tilt"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SacredIndigo)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Full-Bleed Animated Himalayan Hero Banner (matches current unlocked stage region!)
            val currentHeroBackdrop = remember(stageInfo.stageNumber) {
                resolveStageBackdrop(stageInfo).imageRes
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
            ) {
                Image(
                    painter = painterResource(id = currentHeroBackdrop),
                    contentDescription = stageInfo.chapter.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xA80E172B),
                                    Color(0x520E172B),
                                    SacredIndigo
                                )
                            )
                        )
                )
                AnimatedHimalayanAtmosphere(
                    showPrayerFlags = true,
                    showPetalMotes = true
                )

                // Top Utility Row (Language, 3D Intro Reel, MindSpark Info)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xCC5E0D1B),
                        modifier = Modifier.border(1.dp, MarigoldGold.copy(alpha = 0.65f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = HimJodiStrings.madeInNepalBadge(language, isGuest = isGuestMode),
                            style = MaterialTheme.typography.labelMedium,
                            color = MarigoldGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onOpenAudioStudio,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x9916223C))
                                .testTag("home_audio_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings, Audio & Sensitivity",
                                tint = if (settings.musicEnabled || settings.sfxEnabled || settings.vibrationEnabled) MarigoldGold else MistSilver
                            )
                        }
                        IconButton(
                            onClick = onOpenLanguagePicker,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x9916223C))
                                .testTag("home_language_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = "Choose Language",
                                tint = SnowWhite
                            )
                        }
                        IconButton(
                            onClick = { showAboutDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x9916223C))
                                .testTag("home_about_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "MindSpark Settings & About",
                                tint = SnowWhite
                            )
                        }
                    }
                }

                // Bottom Hero Title + MindSpark Signature
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "${language.greeting} ${profile.displayName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MarigoldGold
                    )
                    Text(
                        text = HimJodiStrings.appTitle(language),
                        style = MaterialTheme.typography.displayMedium,
                        color = SnowWhite
                    )
                    Text(
                        text = if (isNepali) "माइन्डस्पार्क एजुकेशन एण्ड टेक्नोलोजी • ${language.nativeName}"
                        else "MindSpark Education & Technology • 3D Nepali Tile Match",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSilver
                    )
                }
            }

            // Constrained responsive main content container
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 2. Primary Play Card + 1–100 Progress Tracker
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = AlpineSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, GoldHairline, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isNepali) stageInfo.chapter.titleNe else stageInfo.chapter.titleEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MarigoldGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isNepali) {
                                        "स्टेज $currentStage • ${stageInfo.formation.titleNe}"
                                    } else {
                                        "Stage $currentStage • ${stageInfo.formation.titleEn}"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SnowWhite
                                )
                                Text(
                                    text = if (isNepali) {
                                        "${stageInfo.targetPairCount * 2} गोटी • ${stageInfo.maxLayers} तहको ३डी संरचना"
                                    } else {
                                        "${stageInfo.targetPairCount * 2} Tiles • ${stageInfo.maxLayers}-Layer 3D Stack"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistSilver
                                )
                            }

                            // 3D Mode quick pill
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = AlpineSurfaceHigh,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onToggleViewMode)
                                    .testTag("home_toggle_3d_mode")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ViewInAr,
                                        contentDescription = "Toggle 3D Perspective",
                                        tint = MarigoldGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (viewMode == BoardViewMode.ISO_3D) "3D" else "2.5D",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SnowWhite
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { onContinueStage(currentStage) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HimalayanCrimson,
                                contentColor = SnowWhite
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .border(1.5.dp, MarigoldGold, RoundedCornerShape(16.dp))
                                .testTag("home_play_current_stage_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = MarigoldGold,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = HimJodiStrings.playStageButton(language, currentStage),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 1–100 Progress bar & stats row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isNepali) "१–१०० यात्रा: ${profile.stagesCompleted}/100"
                                else "1–100 Journey: ${profile.stagesCompleted}/100",
                                style = MaterialTheme.typography.labelMedium,
                                color = MistSilver
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Stars",
                                    tint = MarigoldGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${profile.totalStars}/300",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MarigoldGold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (profile.stagesCompleted.toFloat() / 100f).coerceIn(0f, 1f) },
                            color = MarigoldGold,
                            trackColor = AlpineSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatMiniChip(
                                label = if (isNepali) "कुल स्कोर" else "Total Score",
                                value = "${profile.totalScore}"
                            )
                            StatMiniChip(
                                label = if (isNepali) "अधिकतम कम्बो" else "Best Combo",
                                value = "x${profile.bestCombo}"
                            )
                            StatMiniChip(
                                label = if (isNepali) "विन स्ट्रिक" else "Win Streak",
                                value = "🔥 ${boosters.winStreak}"
                            )
                        }
                    }
                }

                // 2B. Pro Mahjong Boosters Bag + Optional Free Bonus Gift Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AlpineSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassHairline, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = MarigoldGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isNepali) "पावर-अप र फ्री बोनस" else "Power-Ups & Free Bonus",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MarigoldGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = onClaimFreeBonus,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AlpineJade,
                                    contentColor = SacredIndigo
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("home_claim_free_bonus_button")
                            ) {
                                Text(
                                    text = if (isNepali) "+ फ्री बोनस लिनुहोस्" else "+ Free Bonus",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatMiniChip(
                                label = if (isNepali) "हिन्ट" else "Hints",
                                value = "${boosters.hints}"
                            )
                            StatMiniChip(
                                label = if (isNepali) "रिभर्स" else "Reverse",
                                value = "${boosters.reverses}"
                            )
                            StatMiniChip(
                                label = if (isNepali) "ट्रे खाली" else "Clear 4",
                                value = "${boosters.clearTrays}"
                            )
                            StatMiniChip(
                                label = if (isNepali) "वान चान्स" else "1-Chance",
                                value = "${boosters.oneChances}"
                            )
                        }
                    }
                }

                // 2C. Gmail-Authenticated Speed & Global World Records Card
                // Strictly hidden when playing without login (Guest Mode); appears immediately after Gmail sign-in!
                if (!isGuestMode) {
                    val globalValues = bundle.globalStageRecords.values
                    val myGlobalRecords = globalValues.filter { it.recordHolderUid == profile.userId }
                    val myFastestPersonal = bundle.stageRecords.values.minByOrNull { it.bestTimeSeconds }
                    val rivalRecord = globalValues
                        .filter { it.recordHolderUid != profile.userId && it.stageNumber <= currentStage }
                        .minByOrNull { it.fastestTimeSeconds }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AlpineSlate,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, GlassHairline, RoundedCornerShape(20.dp))
                            .testTag("home_global_records_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = MarigoldGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (isNepali) "गति तथा विश्व रेकर्ड विवरण (Gmail)"
                                    else "Speed & World Records (Gmail)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MarigoldGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatMiniChip(
                                    label = if (isNepali) "मेरो विश्व रेकर्ड" else "My World Recs",
                                    value = "👑 ${myGlobalRecords.size}"
                                )
                                StatMiniChip(
                                    label = if (isNepali) "मेरो छिटो समय" else "My Fastest",
                                    value = myFastestPersonal?.let { "${it.bestTimeSeconds}s" } ?: "--"
                                )
                                StatMiniChip(
                                    label = if (isNepali) "रेकर्ड स्टेज" else "Tracked Stages",
                                    value = "${globalValues.size}"
                                )
                            }

                            val statusLine = when {
                                rivalRecord != null -> {
                                    if (isNepali) {
                                        "⚡ स्टेज ${rivalRecord.stageNumber}: ${rivalRecord.recordHolderName} ले ${rivalRecord.fastestTimeSeconds} से. मा विश्व रेकर्ड राखेका छन् — तोड्न तयार हुनुहुन्छ?"
                                    } else {
                                        "⚡ Stage ${rivalRecord.stageNumber}: ${rivalRecord.recordHolderName} holds the ${rivalRecord.fastestTimeSeconds}s World Record — ready to break it?"
                                    }
                                }
                                myGlobalRecords.isNotEmpty() -> {
                                    val fastestMine = myGlobalRecords.minBy { it.fastestTimeSeconds }
                                    if (isNepali) {
                                        "👑 स्टेज ${fastestMine.stageNumber} मा तपाईंको ${fastestMine.fastestTimeSeconds} से. को विश्व रेकर्ड अरू कसैले तोडेको छैन!"
                                    } else {
                                        "👑 Your ${fastestMine.fastestTimeSeconds}s World Record on Stage ${fastestMine.stageNumber} is still unbroken!"
                                    }
                                }
                                else -> {
                                    if (isNepali) "स्टेज पूरा गर्नुहोस् र नेपालकै पहिलो विश्व गति रेकर्ड आफ्नो नाममा दर्ता गर्नुहोस्!"
                                    else "Clear any stage to set your first live Global Speed Record!"
                                }
                            }

                            Text(
                                text = statusLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = SnowWhite.copy(alpha = 0.92f)
                            )

                            if (rivalRecord != null) {
                                Button(
                                    onClick = { onContinueStage(rivalRecord.stageNumber.toInt()) },
                                    colors = ButtonDefaults.buttonColors(containerColor = HimalayanCrimson),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                        .border(1.dp, MarigoldGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                ) {
                                    Text(
                                        text = if (isNepali) "स्टेज ${rivalRecord.stageNumber} को रेकर्ड तोड्न खेल्नुहोस्"
                                        else "Challenge Stage ${rivalRecord.stageNumber} Record",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SnowWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Live 3D Nepali Signature Tile Showcase Carousel
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isNepali) "३डी नेपाली सांस्कृतिक गोटीहरू" else "3D Nepali Cultural Tiles",
                            style = MaterialTheme.typography.titleMedium,
                            color = SnowWhite
                        )
                        TextButton(
                            onClick = onOpenGallery,
                            modifier = Modifier.testTag("home_see_all_tiles_button")
                        ) {
                            Text(
                                text = if (isNepali) "सबै २२ हेर्नुहोस्" else "See all 22",
                                color = MarigoldGold
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(NepaliTileType.featuredShowcase) { idx, tile ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenGallery)
                                    .padding(vertical = 4.dp, horizontal = 2.dp)
                            ) {
                                NepaliTile3DCard(
                                    type = tile,
                                    size = 86.dp,
                                    highlighted = idx == 0 || idx == 1,
                                    rotationYDegrees = if (idx % 2 == 0) gentleTilt else -gentleTilt
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tile.localizedName(isNepali),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistSilver,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 4. Navigation Action Grid (1-100 Map, Tile Gallery, 1-100 Plan, 3D Showcase)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeFeatureCard(
                        title = if (isNepali) "१–१०० स्टेज नक्सा" else "1–100 Stage Map",
                        subtitle = if (isNepali) "१० नेपाली अध्यायहरू" else "10 Nepali Chapters",
                        icon = Icons.Rounded.Map,
                        accent = HimalayanCrimsonBright,
                        onClick = onOpenStageMap,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_stage_map_card")
                    )
                    HomeFeatureCard(
                        title = if (isNepali) "१–१०० स्टेज योजना" else "1–100 Roadmap Plan",
                        subtitle = if (isNepali) "स्टेप-बाइ-स्टेप प्लान" else "Step-by-Step Plan",
                        icon = Icons.Rounded.Route,
                        accent = AlpineJade,
                        onClick = onOpenPlan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_roadmap_plan_card")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeFeatureCard(
                        title = if (isNepali) "२२ नेपाली गोटी कला" else "22 Tile Art Gallery",
                        subtitle = if (isNepali) "हिमाल, यती, बाघ, टोपी" else "Everest, Yeti, Tiger",
                        icon = Icons.Rounded.GridView,
                        accent = MarigoldGold,
                        onClick = onOpenGallery,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_gallery_card")
                    )
                    HomeFeatureCard(
                        title = if (isNepali) "३डी एनिमेटेड झलक" else "3D Animated Intro",
                        subtitle = if (isNepali) "सिनेम्याटिक ३डी प्रदर्शन" else "Cinematic 3D Reel",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = SacredBlue,
                        onClick = onReplayIntro,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_intro_reel_card")
                    )
                }

                // 5. Standard Nepali Cultural Heritage Insight Card (Tap to explore 10 Himalayan chapters)
                val activeInsight = HimJodiStrings.chapterInsights[insightIndex % HimJodiStrings.chapterInsights.size]
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AlpineSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, GlassHairline, RoundedCornerShape(20.dp))
                        .clickable {
                            insightIndex = (insightIndex + 1) % HimJodiStrings.chapterInsights.size
                        }
                        .testTag("home_cultural_insight_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = AlpineJade,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isNepali) "नेपाली सांस्कृतिक ज्ञान (${activeInsight.chapterIndex}/10)"
                                    else "Nepali Cultural Insight (${activeInsight.chapterIndex}/10)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AlpineJade,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (isNepali) "अर्को हेर्न थिच्नुहोस् ▸" else "Tap for next ▸",
                                style = MaterialTheme.typography.labelSmall,
                                color = MarigoldGold
                            )
                        }

                        AnimatedContent(
                            targetState = activeInsight,
                            transitionSpec = {
                                (fadeIn(tween(260)) + slideInHorizontally { it / 5 }) togetherWith
                                    (fadeOut(tween(200)) + slideOutHorizontally { -it / 5 })
                            },
                            label = "cultural_insight_flip"
                        ) { lore ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isNepali) lore.titleNe else lore.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MarigoldGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isNepali) lore.factNe else lore.factEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SnowWhite
                                )
                                Text(
                                    text = if (isNepali) lore.proverbNe else lore.proverbEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontStyle = FontStyle.Italic,
                                    color = MistSilver
                                )
                            }
                        }
                    }
                }

                // 6. Nepali Cultural Heritage Story Banner (Mother, Children, Yeti & Tiger artwork)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = AlpineSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassHairline, RoundedCornerShape(22.dp))
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_nepali_heritage_card_1796463022863),
                                contentDescription = "Nepali mother and children with Yeti and Tiger in traditional dress",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xCC0E172B))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = if (isNepali) "नेपाली संस्कार, परिवार र प्रकृतिको उत्सव"
                                    else "Celebrating Nepali Culture, Family & Nature",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MarigoldGold
                                )
                                Text(
                                    text = if (isNepali) "नेपाली आमा र नानीबाबु, ढाका टोपी, चन्द्र-सूर्य, पाटे बाघ र हिममानव यती एउटै ३डी खेलमा!"
                                    else "Nepali mother & kids in traditional attire, Dhaka Topi, Chandra-Surya, Tiger & Yeti!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SnowWhite
                                )
                            }
                        }
                    }
                }

                // 6. MindSpark Education & Technology Brand Seal Footer
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF10182C),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassHairline, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isNepali) "माइन्डस्पार्क एजुकेशन एण्ड टेक्नोलोजी"
                            else "MindSpark Education & Technology",
                            style = MaterialTheme.typography.titleSmall,
                            color = MarigoldGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isNepali) "नेपालकै मौलिक प्रविधि र सांस्कृतिक सृजना • हिमजोडी संस्करण १.०"
                            else "Original Nepali Craftsmanship & Educational Game Engineering • HimJodi v1.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSilver
                        )
                    }
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = AlpineSlate,
            title = {
                Text(
                    text = if (isNepali) "हिमजोडी • माइन्डस्पार्क" else "HimJodi • MindSpark",
                    color = MarigoldGold,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isNepali) {
                            "यो एप्लिकेसन माइन्डस्पार्क एजुकेशन एण्ड टेक्नोलोजी (MindSpark Education & Technology) को तर्फबाट नेपालको मौलिक संस्कृति, हिमाल, पोशाक र लोककथालाई विश्वस्तरीय ३डी खेलमा प्रस्तुत गर्न निर्माण गरिएको हो।"
                        } else {
                            "Created by MindSpark Education & Technology to celebrate Nepal's Himalayan heritage, traditional attire, wildlife, and folklore in a modern 1–100 stage 3D tile-matching experience."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SnowWhite
                    )
                    OutlinedButton(
                        onClick = onToggleViewMode,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.ViewInAr, contentDescription = null, tint = MarigoldGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (viewMode == BoardViewMode.ISO_3D) {
                                if (isNepali) "हालको दृश्य: ३डी आइसोमेट्रिक" else "View: 3D Isometric"
                            } else {
                                if (isNepali) "हालको दृश्य: क्लासिक २.५डी" else "View: Classic 2.5D"
                            },
                            color = SnowWhite
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showAboutDialog = false
                            onSignOut()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("about_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = HimalayanCrimsonBright)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isGuestMode) {
                                if (isNepali) "Google बाट साइन इन गर्नुहोस्" else "Sign in with Google"
                            } else {
                                if (isNepali) "साइन आउट गर्नुहोस्" else "Sign Out"
                            },
                            color = SnowWhite
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(
                        text = if (isNepali) "बन्द गर्नुहोस्" else "Close",
                        color = MarigoldGold
                    )
                }
            }
        )
    }
}

@Composable
private fun StatMiniChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = SnowWhite,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MistSilver
        )
    }
}

@Composable
private fun HomeFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AlpineSlate,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, GlassHairline, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = SnowWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MistSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
