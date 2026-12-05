package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.game.BoardFormation
import com.example.game.StageConfig
import kotlin.math.PI
import kotlin.math.sin

data class StageBackdropTheme(
    @DrawableRes val imageRes: Int,
    val topTint: Color,
    val centerTint: Color,
    val bottomTint: Color,
    val moteColorA: Color,
    val moteColorB: Color,
    val ambientStyle: AmbientStyle
)

enum class AmbientStyle {
    LANTERN_WARM,
    LAKE_SHIMMER,
    LOTUS_GLOW,
    JUNGLE_FIREFLIES,
    DHAKA_SPARKLE,
    FORTRESS_EMBERS,
    MUSTANG_STARS,
    ALPINE_SNOW,
    RARA_AURORA,
    EVEREST_GOLD
}

/**
 * Resolves the exact Nepali landscape background artwork and atmospheric lighting
 * matching the stage's named region/chapter and board formation!
 */
fun resolveStageBackdrop(config: StageConfig): StageBackdropTheme {
    // Also honor special named formations when mixed in later stages of a chapter
    return when (config.formation) {
        BoardFormation.PHEWA_TWIN -> StageBackdropTheme(
            imageRes = R.drawable.img_bg_pokhara_phewa,
            topTint = Color(0x88071B33),
            centerTint = Color(0x5209263D),
            bottomTint = Color(0xBA061424),
            moteColorA = Color(0xFF38BDF8),
            moteColorB = Color(0xFFFDE68A),
            ambientStyle = AmbientStyle.LAKE_SHIMMER
        )
        BoardFormation.LOTUS_MANDALA -> StageBackdropTheme(
            imageRes = R.drawable.img_bg_lumbini_peace,
            topTint = Color(0x8A0A1636),
            centerTint = Color(0x55122042),
            bottomTint = Color(0xBC091026),
            moteColorA = Color(0xFFFBBF24),
            moteColorB = Color(0xFFF9A8D4),
            ambientStyle = AmbientStyle.LOTUS_GLOW
        )
        BoardFormation.TIGER_FORTRESS -> StageBackdropTheme(
            imageRes = R.drawable.img_bg_chitwan_jungle,
            topTint = Color(0x82061D15),
            centerTint = Color(0x4E09271C),
            bottomTint = Color(0xC205140E),
            moteColorA = Color(0xFFFDE047),
            moteColorB = Color(0xFF4ADE80),
            ambientStyle = AmbientStyle.JUNGLE_FIREFLIES
        )
        BoardFormation.DHAKA_DIAMOND -> StageBackdropTheme(
            imageRes = R.drawable.img_bg_palpa_gorkha,
            topTint = Color(0x8E2D0916),
            centerTint = Color(0x5E380F1E),
            bottomTint = Color(0xC41A0710),
            moteColorA = Color(0xFFF5B700),
            moteColorB = Color(0xFFFB7185),
            ambientStyle = AmbientStyle.DHAKA_SPARKLE
        )
        BoardFormation.KHUKURI_CROSS -> StageBackdropTheme(
            imageRes = R.drawable.img_bg_palpa_gorkha,
            topTint = Color(0x8C171B2A),
            centerTint = Color(0x58241C28),
            bottomTint = Color(0xC20E121E),
            moteColorA = Color(0xFFFB923C),
            moteColorB = Color(0xFFFCD34D),
            ambientStyle = AmbientStyle.FORTRESS_EMBERS
        )
        BoardFormation.MUSTANG_CITADEL -> StageBackdropTheme(
            imageRes = R.drawable.img_bg_mustang_citadel,
            topTint = Color(0x840D132B),
            centerTint = Color(0x522E1712),
            bottomTint = Color(0xC0140B0D),
            moteColorA = Color(0xFFFDBA74),
            moteColorB = Color(0xFFE2E8F0),
            ambientStyle = AmbientStyle.MUSTANG_STARS
        )
        BoardFormation.YETI_SUMMIT -> StageBackdropTheme(
            imageRes = R.drawable.img_himalaya_hero_1796463021382,
            topTint = Color(0x86071D2E),
            centerTint = Color(0x560B2A3C),
            bottomTint = Color(0xBE061421),
            moteColorA = Color(0xFFFFFFFF),
            moteColorB = Color(0xFFBAE6FD),
            ambientStyle = AmbientStyle.ALPINE_SNOW
        )
        BoardFormation.NEPAL_FLAG_PYRAMID -> StageBackdropTheme(
            imageRes = R.drawable.img_bg_pokhara_phewa,
            topTint = Color(0x8A170D36),
            centerTint = Color(0x5A1C1647),
            bottomTint = Color(0xC40D0A24),
            moteColorA = Color(0xFFC4B5FD),
            moteColorB = Color(0xFFFCD34D),
            ambientStyle = AmbientStyle.RARA_AURORA
        )
        BoardFormation.EVEREST_CROWN -> StageBackdropTheme(
            imageRes = R.drawable.img_everest_celebration_1796463022694,
            topTint = Color(0x80091329),
            centerTint = Color(0x4E162442),
            bottomTint = Color(0xBC081021),
            moteColorA = Color(0xFFFFD54F),
            moteColorB = Color(0xFFFFFFFF),
            ambientStyle = AmbientStyle.EVEREST_GOLD
        )
        BoardFormation.PAGODA_TEMPLE -> StageBackdropTheme(
            imageRes = R.drawable.img_nepali_heritage_card_1796463022863,
            topTint = Color(0x881F0C18),
            centerTint = Color(0x5629121F),
            bottomTint = Color(0xC4100A18),
            moteColorA = Color(0xFFF5B700),
            moteColorB = Color(0xFFFFB74D),
            ambientStyle = AmbientStyle.LANTERN_WARM
        )
    }
}

/**
 * Full-bleed Stage-Matched Scenic Backdrop with smooth Crossfade between stages
 * and region-specific live ambient particles (snow in Langtang, fireflies in Chitwan,
 * lake shimmer in Pokhara, golden lanterns in Kathmandu/Lumbini, etc.).
 */
@Composable
fun StageThemedBackdrop(
    stageConfig: StageConfig,
    visualCuesEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val theme = resolveStageBackdrop(stageConfig)

    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(
            targetState = theme,
            animationSpec = tween(durationMillis = 520),
            label = "stage_backdrop_crossfade"
        ) { activeTheme ->
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = activeTheme.imageRes),
                    contentDescription = stageConfig.chapter.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Balanced readability veil so the 3D ivory tiles pop crisply against the scenery
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    activeTheme.topTint,
                                    activeTheme.centerTint,
                                    activeTheme.bottomTint
                                )
                            )
                        )
                )
            }
        }

        if (visualCuesEnabled) {
            StageAmbientOverlay(theme = theme)
        }
    }
}

@Composable
private fun StageAmbientOverlay(theme: StageBackdropTheme) {
    val infinite = rememberInfiniteTransition(label = "stage_ambient_particles")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val count = 18
        val isSnow = theme.ambientStyle == AmbientStyle.ALPINE_SNOW
        val isShimmer = theme.ambientStyle == AmbientStyle.LAKE_SHIMMER
        for (i in 0 until count) {
            val seedX = ((i * 67 + 23) % 100) / 100f
            val speed = 0.45f + (i % 4) * 0.2f
            val progress = (phase * speed + i * 0.17f) % 1f
            // Snow drifts gently downward; fireflies, embers & lantern motes float upward
            val normY = if (isSnow) progress else (1f - progress)
            val sway = sin((phase * 2.0 * PI) + i * 0.9).toFloat() * (if (isSnow) 18f else 11f)
            val x = size.width * seedX + sway
            val y = size.height * normY
            val alpha = (0.15f + 0.38f * sin(normY * PI).toFloat()).coerceIn(0f, 0.52f)
            val color = if (i % 2 == 0) theme.moteColorA else theme.moteColorB
            val radius = when {
                isSnow -> 2.4f + (i % 3) * 1.5f
                isShimmer -> 3.0f + (i % 2) * 1.6f
                else -> 2.2f + (i % 3) * 1.4f
            }
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}
