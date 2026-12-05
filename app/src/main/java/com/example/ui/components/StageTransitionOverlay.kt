package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.HimJodiStrings
import com.example.game.NepaliTileType
import com.example.game.StageConfig
import com.example.ui.theme.AlpineJade
import com.example.ui.theme.AlpineSlate
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MistSilver
import com.example.ui.theme.SnowWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Seamless, Zero-Seam Cinematic Stage Transition Overlay.
 *
 * Replaces split curtains (eliminating any vertical seam or silver line) with a sleek,
 * region-matched frosted backdrop crossfade, subtle stage medallion entrance, and instant
 * close/skip control. Total cycle ~1.05s for crisp, non-intrusive commercial pacing.
 */
@Composable
fun StageTransitionOverlay(
    stageConfig: StageConfig,
    language: AppLanguage,
    transitionKey: Long,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = language == AppLanguage.ENGLISH
    val insight = remember(stageConfig.chapter.index) {
        HimJodiStrings.insightForChapter(stageConfig.chapter.index)
    }
    val backdropTheme = remember(stageConfig.stageNumber) {
        resolveStageBackdrop(stageConfig)
    }
    val featuredA = stageConfig.chapter.featuredTiles.getOrElse(0) { NepaliTileType.HIMAL }
    val featuredB = stageConfig.chapter.featuredTiles.getOrElse(1) { NepaliTileType.NEPAL_FLAG }

    val overlayAlpha = remember(transitionKey) { Animatable(0f) }
    val cardScale = remember(transitionKey) { Animatable(0.94f) }
    val easeOutExpo = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }

    val infinite = rememberInfiniteTransition(label = "stage_card_sway")
    val tileSway by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_sway"
    )

    LaunchedEffect(transitionKey) {
        launch {
            overlayAlpha.animateTo(1f, animationSpec = tween(220, easing = easeOutExpo))
        }
        cardScale.animateTo(1f, animationSpec = tween(260, easing = easeOutExpo))
        delay(780L)
        launch {
            cardScale.animateTo(1.03f, animationSpec = tween(220, easing = FastOutSlowInEasing))
        }
        overlayAlpha.animateTo(0f, animationSpec = tween(220, easing = FastOutSlowInEasing))
        onFinished()
    }

    val coveredPct = (stageConfig.coveredRatio * 100).toInt()

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("stage_transition_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Seamless full-bleed stage region landscape — zero split curtains, zero vertical lines!
        Image(
            painter = painterResource(id = backdropTheme.imageRes),
            contentDescription = stageConfig.chapter.titleEn,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Luxury deep obsidian radial vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xD6080D1A),
                            Color(0xB80B1222),
                            Color(0xE8080D1A)
                        )
                    )
                )
        )

        // Top-right crisp instant close button so players can dismiss immediately if desired
        IconButton(
            onClick = onFinished,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x6616223C))
                .border(1.dp, Color(0x33FFF5E0), CircleShape)
                .testTag("stage_transition_close_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close stage transition",
                tint = SnowWhite,
                modifier = Modifier.size(22.dp)
            )
        }

        // Frosted Glass Stage Medallion Card
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xD8111A2E),
            modifier = Modifier
                .widthIn(max = 390.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .scale(cardScale.value)
                .border(1.dp, Color(0x38F3C969), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Chapter region tag
                Surface(
                    shape = RoundedCornerShape(50),
                    color = stageConfig.chapter.accentColor.copy(alpha = 0.24f),
                    modifier = Modifier.border(
                        1.dp,
                        stageConfig.chapter.accentColor.copy(alpha = 0.7f),
                        RoundedCornerShape(50)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MarigoldGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isEnglish) stageConfig.chapter.titleEn else stageConfig.chapter.titleNe,
                            style = MaterialTheme.typography.labelMedium,
                            color = SnowWhite,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Clean Stage Title & Formation Name
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isEnglish) "STAGE ${stageConfig.stageNumber}" else "स्टेज ${stageConfig.stageNumber}",
                        style = MaterialTheme.typography.displaySmall,
                        color = MarigoldGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEnglish) stageConfig.formation.titleEn else stageConfig.formation.titleNe,
                        style = MaterialTheme.typography.titleMedium,
                        color = SnowWhite
                    )
                }

                // Sculpted 3D Signature Tile Pair
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NepaliTile3DCard(
                        type = featuredA,
                        size = 78.dp,
                        highlighted = false,
                        rotationYDegrees = tileSway
                    )
                    NepaliTile3DCard(
                        type = featuredB,
                        size = 78.dp,
                        highlighted = false,
                        rotationYDegrees = -tileSway
                    )
                }

                // Compact Telemetry Pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransitionStatPill(
                        label = if (isEnglish) "${stageConfig.targetPairCount * 2} Tiles" else "${stageConfig.targetPairCount * 2} गोटी",
                        color = AlpineJade
                    )
                    TransitionStatPill(
                        icon = Icons.Rounded.Layers,
                        label = if (isEnglish) "${stageConfig.maxLayers}D" else "${stageConfig.maxLayers} तह",
                        color = MarigoldGold
                    )
                    if (coveredPct > 0) {
                        TransitionStatPill(
                            icon = Icons.Rounded.VisibilityOff,
                            label = if (isEnglish) "$coveredPct%" else "$coveredPct% लुकेको",
                            color = HimalayanCrimson
                        )
                    }
                }

                // Subtle Nepali Cultural Wisdom Line
                Text(
                    text = if (isEnglish) insight.proverbEn else insight.proverbNe,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MistSilver,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun TransitionStatPill(
    label: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = AlpineSlate.copy(alpha = 0.85f),
        modifier = Modifier.border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SnowWhite,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
