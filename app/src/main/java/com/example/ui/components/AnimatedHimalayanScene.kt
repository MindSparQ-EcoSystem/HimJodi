package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.NepaliTileType
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.PrayerBlue
import com.example.ui.theme.PrayerGreen
import com.example.ui.theme.PrayerRed
import com.example.ui.theme.PrayerWhite
import com.example.ui.theme.PrayerYellow
import com.example.ui.theme.SacredIndigo
import com.example.ui.theme.SnowWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/**
 * Live animated Himalayan ambient motion layer:
 * fluttering 5-color Nepali prayer flags (लुङ्दार), drifting golden marigold motes,
 * and gentle mountain clouds.
 */
@Composable
fun AnimatedHimalayanAtmosphere(
    showPrayerFlags: Boolean = true,
    showPetalMotes: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "himalayan_ambient")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "prayer_flag_wave"
    )
    val driftProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mote_drift"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        if (showPrayerFlags) {
            val flagColors = listOf(PrayerBlue, PrayerWhite, PrayerRed, PrayerGreen, PrayerYellow)
            val ropeY = size.height * 0.04f
            val sagMax = size.height * 0.055f

            val ropePath = Path().apply {
                moveTo(0f, ropeY)
                quadraticTo(size.width * 0.5f, ropeY + sagMax * 1.4f, size.width, ropeY + size.height * 0.015f)
            }
            drawPath(ropePath, Color(0x88CBD5E1), style = Stroke(width = 2.5f))

            val count = 11
            for (i in 0 until count) {
                val t = (i + 0.5f) / count
                val x = size.width * t
                val baseSag = sin(t * PI).toFloat() * sagMax * 0.72f
                val flutter = sin(wavePhase + i * 0.75f) * 5.5f
                val y = ropeY + baseSag + flutter * 0.35f
                val fw = size.width / (count * 1.32f)
                val fh = fw * 1.15f
                val path = Path().apply {
                    moveTo(x - fw * 0.5f, y)
                    lineTo(x + fw * 0.5f, y + flutter * 0.25f)
                    lineTo(x + fw * 0.5f + flutter * 0.45f, y + fh)
                    lineTo(x - fw * 0.5f + flutter * 0.35f, y + fh - flutter * 0.2f)
                    close()
                }
                drawPath(path, flagColors[i % flagColors.size].copy(alpha = 0.88f))
            }
        }

        if (showPetalMotes) {
            val moteCount = 16
            for (i in 0 until moteCount) {
                val seedX = ((i * 73 + 19) % 100) / 100f
                val speed = 0.6f + (i % 4) * 0.25f
                val rawY = (1f - ((driftProgress * speed + i * 0.13f) % 1f))
                val x = size.width * seedX + sin(wavePhase + i) * 14f
                val y = size.height * rawY
                val radius = 2.5f + (i % 3) * 1.8f
                val color = if (i % 3 == 0) MarigoldGold else if (i % 3 == 1) Color(0xFFFFB74D) else SnowWhite
                drawCircle(
                    color = color.copy(alpha = (0.18f + 0.35f * sin(rawY * PI).toFloat()).coerceIn(0f, 0.55f)),
                    radius = radius,
                    center = Offset(x, y)
                )
            }
        }
    }
}

/**
 * Animated 3D Cinematic Intro Showcase ("एनिमेटेड ३डी झलक") celebrating
 * MindSpark Education & Technology and all iconic Nepali 3D tiles before entering the game.
 */
@Composable
fun CinematicIntroShowcase(
    isNepali: Boolean,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showcaseTiles = NepaliTileType.featuredShowcase
    var activeTileIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1700L)
            activeTileIndex = (activeTileIndex + 1) % showcaseTiles.size
        }
    }

    val infinite = rememberInfiniteTransition(label = "intro_3d_reel")
    val spinY by infinite.animateFloat(
        initialValue = -22f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_spin"
    )
    val floatY by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_float"
    )
    val panScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_ken_burns"
    )

    val currentTile = showcaseTiles[activeTileIndex]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SacredIndigo)
    ) {
        // Ken Burns cinematic animated Himalayan backdrop
        Image(
            painter = painterResource(id = R.drawable.img_himalaya_hero_1796463021382),
            contentDescription = "Himalayan golden sunrise backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = panScale
                    scaleY = panScale
                }
        )

        // Rich alpine vignette overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xB80E172B),
                            Color(0x7814213D),
                            Color(0xEB0E172B)
                        )
                    )
                )
        )

        AnimatedHimalayanAtmosphere(
            showPrayerFlags = true,
            showPetalMotes = true
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top MindSpark Nepal badge
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xCC5E0D1B),
                modifier = Modifier
                    .padding(top = 28.dp)
                    .border(1.dp, MarigoldGold.copy(alpha = 0.7f), RoundedCornerShape(50))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MarigoldGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isNepali) "नेपालकै उत्पादन • माइन्डस्पार्क एजुकेशन एण्ड टेक्नोलोजी"
                        else "Made in Nepal • MindSpark Education & Technology",
                        style = MaterialTheme.typography.labelMedium,
                        color = SnowWhite
                    )
                }
            }

            // Center 3D Animated Tile Spotlight
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "हिमजोडी",
                    style = MaterialTheme.typography.displayLarge,
                    color = MarigoldGold
                )
                Text(
                    text = if (isNepali) "३डी नेपाली टाइल जोडी • १–१०० स्टेज यात्रा"
                    else "HimJodi 3D Nepali Tile Match • 1–100 Stages",
                    style = MaterialTheme.typography.titleMedium,
                    color = SnowWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                // Floating 3D rotating showcase trio
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val prevTile = showcaseTiles[(activeTileIndex - 1 + showcaseTiles.size) % showcaseTiles.size]
                    val nextTile = showcaseTiles[(activeTileIndex + 1) % showcaseTiles.size]

                    NepaliTile3DCard(
                        type = prevTile,
                        size = 64.dp,
                        rotationYDegrees = 18f,
                        modifier = Modifier.graphicsLayer { alpha = 0.72f }
                    )

                    NepaliTile3DCard(
                        type = currentTile,
                        size = 112.dp,
                        highlighted = true,
                        rotationYDegrees = spinY,
                        modifier = Modifier.graphicsLayer { translationY = floatY }
                    )

                    NepaliTile3DCard(
                        type = nextTile,
                        size = 64.dp,
                        rotationYDegrees = -18f,
                        modifier = Modifier.graphicsLayer { alpha = 0.72f }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xCC16223C),
                    modifier = Modifier.border(1.dp, MarigoldGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentTile.localizedName(isNepali),
                            style = MaterialTheme.typography.titleMedium,
                            color = MarigoldGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentTile.localizedDesc(isNepali),
                            style = MaterialTheme.typography.bodySmall,
                            color = SnowWhite.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Reel indicator dots
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    showcaseTiles.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .size(if (idx == activeTileIndex) 10.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == activeTileIndex) MarigoldGold else SnowWhite.copy(alpha = 0.35f)
                                )
                        )
                    }
                }
            }

            // Bottom CTA
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HimalayanCrimson,
                        contentColor = SnowWhite
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .border(1.5.dp, MarigoldGold, RoundedCornerShape(18.dp))
                        .testTag("intro_start_game_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = MarigoldGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (isNepali) "हिमजोडी सुरु गर्नुहोस्" else "Enter HimJodi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
