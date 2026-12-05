package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.GlobalStageRecord
import com.example.data.PlayerProgressBundle
import com.example.data.StageRecord
import com.example.game.JourneyChapter
import com.example.game.StageCatalog
import com.example.ui.components.resolveStageBackdrop
import com.example.ui.theme.AlpineJade
import com.example.ui.theme.AlpineSlate
import com.example.ui.theme.AlpineSurfaceHigh
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MistSilver
import com.example.ui.theme.SacredIndigo
import com.example.ui.theme.SnowWhite

@Composable
fun StageMapScreen(
    bundle: PlayerProgressBundle,
    language: AppLanguage,
    isGuestMode: Boolean,
    currentUserId: String,
    onSelectStage: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isNepali = language != AppLanguage.ENGLISH
    val unlockedStage = bundle.profile.highestUnlockedStage.toInt().coerceIn(1, 100)
    var selectedChapterFilter by remember { mutableIntStateOf(0) }

    val displayedChapters = remember(selectedChapterFilter) {
        if (selectedChapterFilter == 0) {
            StageCatalog.chapters
        } else {
            StageCatalog.chapters.filter { it.index == selectedChapterFilter }
        }
    }

    val userWorldRecordCount = remember(bundle.globalStageRecords, currentUserId, isGuestMode) {
        if (isGuestMode) 0 else bundle.globalStageRecords.values.count { it.recordHolderUid == currentUserId }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SacredIndigo)
            .statusBarsPadding()
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("stage_map_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = SnowWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isNepali) "१–१०० स्टेज हिमाली यात्रा" else "1–100 Himalayan Journey",
                        style = MaterialTheme.typography.titleLarge,
                        color = MarigoldGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (!isGuestMode && userWorldRecordCount > 0) {
                            if (isNepali) "🏆 तपाईंको विश्व रेकर्ड: $userWorldRecordCount स्टेज"
                            else "🏆 Your World Records: $userWorldRecordCount stages"
                        } else {
                            if (isNepali) "हरेक अध्यायमा मौलिक नेपाली ब्याकग्राउन्ड"
                            else "10 Chapters with Authentic Nepali Backdrops"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (!isGuestMode && userWorldRecordCount > 0) AlpineJade else MistSilver
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = AlpineSlate,
                modifier = Modifier.border(1.dp, MarigoldGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MarigoldGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${bundle.profile.totalStars}/300",
                        style = MaterialTheme.typography.labelMedium,
                        color = SnowWhite
                    )
                }
            }
        }

        // Chapter Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedChapterFilter == 0,
                    onClick = { selectedChapterFilter = 0 },
                    label = {
                        Text(if (isNepali) "सबै (१–१००)" else "All (1–100)")
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HimalayanCrimson,
                        selectedLabelColor = SnowWhite,
                        containerColor = AlpineSlate,
                        labelColor = MistSilver
                    )
                )
            }
            items(StageCatalog.chapters) { chapter ->
                FilterChip(
                    selected = selectedChapterFilter == chapter.index,
                    onClick = { selectedChapterFilter = chapter.index },
                    label = {
                        Text(
                            if (isNepali) "अध्याय ${chapter.index} (${chapter.startStage}-${chapter.endStage})"
                            else "Ch ${chapter.index} (${chapter.startStage}-${chapter.endStage})"
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = chapter.accentColor,
                        selectedLabelColor = SnowWhite,
                        containerColor = AlpineSlate,
                        labelColor = MistSilver
                    )
                )
            }
        }

        // 1–100 Stage Chapters List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(displayedChapters, key = { it.index }) { chapter ->
                ChapterStageCard(
                    chapter = chapter,
                    unlockedStage = unlockedStage,
                    stageRecords = bundle.stageRecords,
                    globalRecords = bundle.globalStageRecords,
                    isGuestMode = isGuestMode,
                    currentUserId = currentUserId,
                    isNepali = isNepali,
                    onSelectStage = onSelectStage
                )
            }
        }
    }
}

@Composable
private fun ChapterStageCard(
    chapter: JourneyChapter,
    unlockedStage: Int,
    stageRecords: Map<Int, StageRecord>,
    globalRecords: Map<Int, GlobalStageRecord>,
    isGuestMode: Boolean,
    currentUserId: String,
    isNepali: Boolean,
    onSelectStage: (Int) -> Unit
) {
    val chapterStars = (chapter.startStage..chapter.endStage).sumOf { stageRecords[it]?.stars?.toInt() ?: 0 }
    val backdropTheme = remember(chapter.index) {
        resolveStageBackdrop(StageCatalog.getStage(chapter.startStage))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = AlpineSlate,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.2.dp, chapter.accentColor.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
    ) {
        Column {
            // Chapter Scenic Banner Header (matching the exact backdrop of this chapter's stages!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
            ) {
                Image(
                    painter = painterResource(id = backdropTheme.imageRes),
                    contentDescription = chapter.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xDC0A1224),
                                    Color(0x990E172B),
                                    Color(0xCC0A1224)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isNepali) chapter.titleNe else chapter.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MarigoldGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isNepali) chapter.subtitleNe else chapter.subtitleEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = SnowWhite.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xCC0E172B),
                        modifier = Modifier.border(1.dp, MarigoldGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = "★ $chapterStars/30",
                            style = MaterialTheme.typography.labelMedium,
                            color = MarigoldGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                val stages = (chapter.startStage..chapter.endStage).toList()
                stages.chunked(5).forEach { rowStages ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowStages.forEach { stageNum ->
                            val record = stageRecords[stageNum]
                            val globalRec = if (isGuestMode) null else globalRecords[stageNum]
                            val unlocked = stageNum <= unlockedStage
                            val isCurrent = stageNum == unlockedStage
                            StageTileCell(
                                stageNumber = stageNum,
                                stars = record?.stars?.toInt() ?: 0,
                                personalBestSec = record?.bestTimeSeconds?.toInt(),
                                globalRecord = globalRec,
                                isUserGlobalHolder = globalRec != null && globalRec.recordHolderUid == currentUserId,
                                showGlobalRecords = !isGuestMode,
                                unlocked = unlocked,
                                isCurrent = isCurrent,
                                accent = chapter.accentColor,
                                onClick = { if (unlocked) onSelectStage(stageNum) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // When Gmail-logged-in, display the fastest chapter Global Record highlight if any exists
                if (!isGuestMode) {
                    val chapterGlobal = (chapter.startStage..chapter.endStage)
                        .mapNotNull { globalRecords[it] }
                        .minByOrNull { it.fastestTimeSeconds }
                    if (chapterGlobal != null) {
                        Spacer(Modifier.height(6.dp))
                        val isMine = chapterGlobal.recordHolderUid == currentUserId
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isMine) Color(0x2810B981) else AlpineSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (isMine) AlpineJade.copy(alpha = 0.55f) else MarigoldGold.copy(alpha = 0.35f),
                                    RoundedCornerShape(12.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (isMine) AlpineJade else MarigoldGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isNepali) {
                                        if (isMine) {
                                            "स्टेज ${chapterGlobal.stageNumber} विश्व रेकर्ड: तपाईं (${chapterGlobal.fastestTimeSeconds} से.) • अरू कसैले तोडेको छैन!"
                                        } else {
                                            "स्टेज ${chapterGlobal.stageNumber} विश्व रेकर्ड: ${chapterGlobal.recordHolderName} (${chapterGlobal.fastestTimeSeconds} से.)"
                                        }
                                    } else {
                                        if (isMine) {
                                            "Stage ${chapterGlobal.stageNumber} World Record: You (${chapterGlobal.fastestTimeSeconds}s) • Unbroken!"
                                        } else {
                                            "Stage ${chapterGlobal.stageNumber} World Record: ${chapterGlobal.recordHolderName} (${chapterGlobal.fastestTimeSeconds}s)"
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMine) AlpineJade else SnowWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun StageTileCell(
    stageNumber: Int,
    stars: Int,
    personalBestSec: Int?,
    globalRecord: GlobalStageRecord?,
    isUserGlobalHolder: Boolean,
    showGlobalRecords: Boolean,
    unlocked: Boolean,
    isCurrent: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isCurrent -> HimalayanCrimson
        stars > 0 -> accent.copy(alpha = 0.34f)
        unlocked -> AlpineSurfaceHigh
        else -> Color(0xFF10192E)
    }
    val borderColor = when {
        isCurrent -> MarigoldGold
        isUserGlobalHolder && showGlobalRecords -> AlpineJade
        stars > 0 -> accent.copy(alpha = 0.8f)
        unlocked -> Color(0xFF3E527D)
        else -> Color(0xFF1E2942)
    }

    Box(
        modifier = modifier
            .height(if (showGlobalRecords && (personalBestSec != null || globalRecord != null)) 74.dp else 64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(if (isCurrent || (isUserGlobalHolder && showGlobalRecords)) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("stage_cell_$stageNumber"),
        contentAlignment = Alignment.Center
    ) {
        if (!unlocked) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked stage $stageNumber",
                    tint = Color(0xFF475569),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "$stageNumber",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF475569)
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$stageNumber",
                        style = MaterialTheme.typography.titleMedium,
                        color = SnowWhite,
                        fontWeight = FontWeight.Bold
                    )
                    if (isCurrent) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Current stage",
                            tint = MarigoldGold,
                            modifier = Modifier.size(15.dp)
                        )
                    } else if (showGlobalRecords && isUserGlobalHolder) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "World Record Holder",
                            tint = AlpineJade,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (i <= stars) MarigoldGold else Color(0x44FFFFFF),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                if (showGlobalRecords) {
                    val timeLabel = when {
                        globalRecord != null -> {
                            if (isUserGlobalHolder) "👑${globalRecord.fastestTimeSeconds}s"
                            else "⚡${globalRecord.fastestTimeSeconds}s"
                        }
                        personalBestSec != null -> "${personalBestSec}s"
                        else -> null
                    }
                    if (timeLabel != null) {
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUserGlobalHolder) AlpineJade else MarigoldGold,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
