package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.game.NepaliTileType
import com.example.game.StageCatalog
import com.example.ui.components.NepaliTile3DCard
import com.example.ui.theme.AlpineJade
import com.example.ui.theme.AlpineSlate
import com.example.ui.theme.AlpineSurfaceHigh
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MistSilver
import com.example.ui.theme.SacredIndigo
import com.example.ui.theme.SnowWhite

@Composable
fun TileGalleryAndPlanScreen(
    initialTab: Int, // 0 = 22 Nepali 3D Tiles, 1 = 1-100 Step-by-Step Plan
    language: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isNepali = language != AppLanguage.ENGLISH
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SacredIndigo)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("gallery_plan_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = SnowWhite
                )
            }
            Column {
                Text(
                    text = if (isNepali) "नेपाली ३डी कला र १–१०० योजना" else "Nepali 3D Art & 1–100 Plan",
                    style = MaterialTheme.typography.titleLarge,
                    color = MarigoldGold
                )
                Text(
                    text = if (isNepali) "माइन्डस्पार्क एजुकेशन एण्ड टेक्नोलोजी मानक"
                    else "MindSpark Education & Technology Standard",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSilver
                )
            }
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = AlpineSlate,
            contentColor = MarigoldGold,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = MarigoldGold
                    )
                }
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = if (isNepali) "२२ नेपाली ३डी गोटी" else "22 Nepali 3D Tiles",
                        color = if (selectedTab == 0) MarigoldGold else MistSilver
                    )
                },
                modifier = Modifier.testTag("tab_tile_gallery")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = if (isNepali) "१–१०० स्टेज योजना" else "1–100 Stage Plan",
                        color = if (selectedTab == 1) MarigoldGold else MistSilver
                    )
                },
                modifier = Modifier.testTag("tab_roadmap_plan")
            )
        }

        if (selectedTab == 0) {
            NepaliTileGalleryContent(isNepali = isNepali)
        } else {
            StageRoadmapPlanContent(isNepali = isNepali)
        }
    }
}

@Composable
private fun NepaliTileGalleryContent(isNepali: Boolean) {
    var inspectedTile by remember { mutableStateOf(NepaliTileType.HIMAL) }
    var flipToggle by remember { mutableStateOf(false) }
    val rotationY by animateFloatAsState(
        targetValue = if (flipToggle) 22f else -22f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 200f),
        label = "gallery_tile_3d_spin"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Spotlight Interactive 3D Inspector Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AlpineSlate,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, MarigoldGold.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                    .clickable { flipToggle = !flipToggle }
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    NepaliTile3DCard(
                        type = inspectedTile,
                        size = 96.dp,
                        highlighted = true,
                        rotationYDegrees = rotationY
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = inspectedTile.suit.badgeColor.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = if (isNepali) inspectedTile.suit.titleNe else inspectedTile.suit.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MarigoldGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = inspectedTile.localizedName(isNepali),
                            style = MaterialTheme.typography.titleLarge,
                            color = SnowWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = inspectedTile.localizedDesc(isNepali),
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSilver
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isNepali) "३डी घुमाउन गोटीमा थिच्नुहोस्" else "Tap card to tilt 3D angle",
                            style = MaterialTheme.typography.labelSmall,
                            color = AlpineJade
                        )
                    }
                }
            }
        }

        // All 22 Tiles Grid (3 per row)
        items(NepaliTileType.entries.chunked(3)) { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowTiles.forEach { tile ->
                    val selected = tile == inspectedTile
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) AlpineSurfaceHigh else AlpineSlate,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MarigoldGold else Color(0xFF28395C),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                inspectedTile = tile
                                flipToggle = !flipToggle
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            NepaliTile3DCard(
                                type = tile,
                                size = 56.dp,
                                highlighted = selected
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = tile.localizedName(isNepali),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MarigoldGold else SnowWhite,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
                repeat(3 - rowTiles.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StageRoadmapPlanContent(isNepali: Boolean) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Executive MindSpark Architecture Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF2B1222),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, MarigoldGold.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = MarigoldGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isNepali) "हिमजोडी १–१०० प्रोफेसनल निर्माण योजना"
                            else "HimJodi 1–100 Professional Master Plan",
                            style = MaterialTheme.typography.titleMedium,
                            color = MarigoldGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isNepali) {
                            "माइन्डस्पार्क एजुकेशन एण्ड टेक्नोलोजीद्वारा तयार पारिएको १००-स्टेज ३डी गेम इन्जिनमा हरेक स्टेज गणितीय रूपमा १००% समाधानयोग्य (Reverse-Peeling Solvable), २२ नेपाली सांस्कृतिक गोटी, २.५डी/३डी आइसोमेट्रिक दृश्य र क्लाउड सेभ सुविधासहित निर्माण गरिएको छ।"
                        } else {
                            "Engineered by MindSpark Education & Technology: 100 mathematically guaranteed-solvable 3D stages across 10 iconic Nepali regions, 22 custom cultural tiles, dual 3D Isometric/2.5D views, particle animations, and cloud progression."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SnowWhite
                    )
                }
            }
        }

        // Step-by-Step 10 Chapters (Stages 1 to 100)
        items(StageCatalog.chapters) { chapter ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AlpineSlate,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, chapter.accentColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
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
                        Text(
                            text = if (isNepali) chapter.titleNe else chapter.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MarigoldGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = chapter.accentColor.copy(alpha = 0.28f)
                        ) {
                            Text(
                                text = if (isNepali) "स्टेज ${chapter.startStage}–${chapter.endStage}"
                                else "Stages ${chapter.startStage}–${chapter.endStage}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SnowWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = chapter.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isNepali) "३डी आकार: ${chapter.formation.titleNe}"
                            else "3D Blueprint: ${chapter.formation.titleEn}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SnowWhite
                        )
                    }

                    Text(
                        text = if (isNepali) chapter.planFocusNe else chapter.planFocusEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSilver
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MarigoldGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = chapter.featuredTiles.take(4).joinToString(" • ") { it.localizedName(isNepali) },
                            style = MaterialTheme.typography.labelSmall,
                            color = AlpineJade
                        )
                    }
                }
            }
        }
    }
}
