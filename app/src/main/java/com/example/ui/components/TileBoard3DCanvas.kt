package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.BoardViewMode
import com.example.game.BoardGenerator
import com.example.game.BoardTile
import com.example.game.FlyingTileEvent
import com.example.game.MatchParticleBurst
import com.example.game.NepaliTileType
import com.example.ui.theme.AlpineJade
import com.example.ui.theme.HimalayanCrimson
import com.example.ui.theme.IvoryTileFace
import com.example.ui.theme.IvoryTileWarm
import com.example.ui.theme.MarigoldGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private data class RenderedTileHitbox(
    val tile: BoardTile,
    val faceRect: Rect
)

/**
 * Commercial-Grade 3D Sculpted Mahjong Board Canvas.
 *
 * Features:
 * - Large, readable sculpted 3D rounded-bevel tiles utilizing ~96% of canvas space.
 * - Real 3D Card-Flip Reveal animation when opening hidden/covered Dhaka tiles.
 * - Real Flying Tile Trajectory animation soaring upward into the Top 4-Slot Tray on every drop
 *   or 1-tap instant pair auto-match, accompanied by crisp radiant match bursts.
 */
@Composable
fun TileBoard3DCanvas(
    tiles: List<BoardTile>,
    peekedTileId: Int?,
    hintTileIds: Set<Int>,
    blockedShakeTileId: Int?,
    viewMode: BoardViewMode,
    dealGeneration: Int,
    lastBurst: MatchParticleBurst?,
    lastFlight: FlyingTileEvent? = null,
    onTileTapped: (Int) -> Unit,
    highlightFreeTiles: Boolean = true,
    visualCuesEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val onBoardTiles = remember(tiles) { tiles.filter { it.onBoard } }
    val freeIds = remember(onBoardTiles) {
        BoardGenerator.findFreeTiles(onBoardTiles).map { it.id }.toSet()
    }

    val easeOutCubic = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    val depthMultiplier by animateFloatAsState(
        targetValue = if (viewMode == BoardViewMode.ISO_3D) 1.30f else 0.58f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "board_3d_depth"
    )

    // Choreographed board deal animation
    val dealProgress = remember(dealGeneration) { Animatable(0f) }
    LaunchedEffect(dealGeneration) {
        dealProgress.snapTo(0f)
        dealProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = easeOutCubic)
        )
    }

    // Smooth 3D card-flip reveal animation for hidden Dhaka tiles
    val peekFlipAnim = remember { Animatable(1f) }
    LaunchedEffect(peekedTileId) {
        if (peekedTileId != null) {
            peekFlipAnim.snapTo(0f)
            peekFlipAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 220, easing = easeOutCubic)
            )
        } else {
            peekFlipAnim.snapTo(1f)
        }
    }

    // Smooth blocked-tile tactile shake
    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(blockedShakeTileId) {
        if (blockedShakeTileId != null) {
            shakeAnim.snapTo(0f)
            shakeAnim.animateTo(1f, animationSpec = tween(240, easing = LinearEasing))
        }
    }

    // Flying tile trajectory animation soaring smoothly from board up into the Top 4-Slot Tray!
    val flightAnim = remember { Animatable(1f) }
    var activeFlight by remember { mutableStateOf<FlyingTileEvent?>(null) }
    LaunchedEffect(lastFlight?.id) {
        if (lastFlight != null) {
            activeFlight = lastFlight
            flightAnim.snapTo(0f)
            flightAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 290, easing = easeOutCubic)
            )
        }
    }

    // Match sparkle starburst animation
    val burstAnim = remember { Animatable(1f) }
    var activeBurst by remember { mutableStateOf<MatchParticleBurst?>(null) }
    LaunchedEffect(lastBurst?.id) {
        if (lastBurst != null && visualCuesEnabled) {
            activeBurst = lastBurst
            burstAnim.snapTo(0f)
            burstAnim.animateTo(1f, animationSpec = tween(420, easing = easeOutCubic))
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "tile_pulse")
    val rawPulse by pulseTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val pulse = if (visualCuesEnabled) rawPulse else 0.90f

    var latestHitboxes by remember { mutableStateOf<List<RenderedTileHitbox>>(emptyList()) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("game_3d_board_canvas"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(onBoardTiles, latestHitboxes) {
                    detectTapGestures { tapOffset ->
                        val hit = latestHitboxes.asReversed().firstOrNull { hitbox ->
                            hitbox.faceRect.inflate(8f).contains(tapOffset)
                        }
                        if (hit != null) {
                            onTileTapped(hit.tile.id)
                        }
                    }
                }
        ) {
            if (tiles.isEmpty()) return@Canvas

            val maxGx = (tiles.maxOfOrNull { it.gx } ?: 0) + 2
            val maxGy = (tiles.maxOfOrNull { it.gy } ?: 0) + 2
            val maxLayer = tiles.maxOfOrNull { it.layer } ?: 0

            val padX = size.width * 0.020f
            val padY = size.height * 0.018f
            val availW = (size.width - padX * 2f).coerceAtLeast(120f)
            val availH = (size.height - padY * 2f).coerceAtLeast(120f)

            val aspect = 0.81f
            val layerReserveUnits = (maxLayer + 1) * 0.19f * depthMultiplier
            val unitWFromWidth = availW / (maxGx + layerReserveUnits * 1.85f)
            val unitWFromHeight = availH / (maxGy / aspect + layerReserveUnits * 1.85f)
            val halfUnitW = min(unitWFromWidth, unitWFromHeight).coerceIn(18f, 110f)
            val halfUnitH = halfUnitW / aspect

            val tileW = halfUnitW * 2f
            val tileH = halfUnitH * 2f
            val extrudeX = tileW * 0.105f * depthMultiplier
            val extrudeY = tileH * 0.115f * depthMultiplier

            val boardTotalW = maxGx * halfUnitW
            val boardTotalH = maxGy * halfUnitH
            val originX = (size.width - boardTotalW) * 0.5f + maxLayer * extrudeX * 0.32f
            val originY = (size.height - boardTotalH) * 0.5f + maxLayer * extrudeY * 0.32f

            val ordered = onBoardTiles.sortedWith(
                compareBy<BoardTile> { it.layer }
                    .thenBy { it.gy }
                    .thenBy { it.gx }
            )

            val hitboxes = ArrayList<RenderedTileHitbox>(ordered.size)

            ordered.forEach { tile ->
                val layerFraction = if (maxLayer == 0) 0f else tile.layer.toFloat() / (maxLayer + 1)
                val localDeal = ((dealProgress.value - layerFraction * 0.40f) / 0.60f).coerceIn(0f, 1f)
                val dropOffsetY = (1f - localDeal) * -tileH * 0.60f

                val shakeDx = if (tile.id == blockedShakeTileId) {
                    sin(shakeAnim.value * 4f * PI).toFloat() * tileW * 0.075f
                } else {
                    0f
                }

                val isPeeked = tile.id == peekedTileId
                val isHinted = tile.id in hintTileIds
                val isFree = tile.id in freeIds
                val flipVal = if (isPeeked) peekFlipAnim.value else 1f
                val showBackDuringFlip = isPeeked && tile.covered && flipVal < 0.5f
                val isFaceDown = (tile.covered && !isPeeked) || showBackDuringFlip
                val flipScaleX = if (isPeeked && tile.covered) {
                    abs(flipVal * 2f - 1f).coerceAtLeast(0.06f)
                } else {
                    1f
                }
                val liftY = if (isPeeked) -tileH * 0.09f * flipVal else 0f

                val left = originX + tile.gx * halfUnitW - tile.layer * extrudeX + shakeDx
                val top = originY + tile.gy * halfUnitH - tile.layer * extrudeY + dropOffsetY + liftY
                val faceRect = Rect(left, top, left + tileW, top + tileH)

                if (flipScaleX < 0.99f) {
                    scale(scaleX = flipScaleX, scaleY = 1f, pivot = faceRect.center) {
                        drawSculpted3DTile(
                            tile = tile,
                            faceRect = faceRect,
                            extrudeX = extrudeX,
                            extrudeY = extrudeY,
                            isFree = if (highlightFreeTiles) isFree else true,
                            isFaceDown = isFaceDown,
                            isPeeked = isPeeked && !showBackDuringFlip,
                            isHinted = isHinted,
                            pulse = pulse,
                            alpha = localDeal
                        )
                    }
                } else {
                    drawSculpted3DTile(
                        tile = tile,
                        faceRect = faceRect,
                        extrudeX = extrudeX,
                        extrudeY = extrudeY,
                        isFree = if (highlightFreeTiles) isFree else true,
                        isFaceDown = isFaceDown,
                        isPeeked = isPeeked,
                        isHinted = isHinted,
                        pulse = pulse,
                        alpha = localDeal
                    )
                }

                hitboxes.add(RenderedTileHitbox(tile, faceRect))
            }

            latestHitboxes = hitboxes

            // Flying Tile Trajectory Animation soaring upward into the Top 4-Slot Tray!
            val flight = activeFlight
            if (flight != null && flightAnim.value < 0.99f) {
                val p = flightAnim.value
                val inv = 1f - p
                val flightAlpha = if (flight.isMatch) (1f - (p * p * 0.85f)).coerceIn(0f, 1f) else (1f - p * 0.25f)
                val flightScale = 1f + sin(p * PI).toFloat() * 0.14f - p * 0.26f

                flight.tiles.forEachIndexed { idx, fTile ->
                    val startLeft = originX + fTile.gx * halfUnitW - fTile.layer * extrudeX
                    val startTop = originY + fTile.gy * halfUnitH - fTile.layer * extrudeY
                    val spreadOffset = if (flight.tiles.size == 2) {
                        if (idx == 0) -tileW * 0.34f else tileW * 0.34f
                    } else {
                        0f
                    }
                    val targetLeft = size.width * 0.5f - tileW * 0.5f + spreadOffset
                    val targetTop = -tileH * 0.28f

                    val curLeft = startLeft + (targetLeft - startLeft) * p
                    val arcLift = sin(p * PI).toFloat() * tileH * 0.38f
                    val curTop = startTop + (targetTop - startTop) * p - arcLift
                    val curRect = Rect(curLeft, curTop, curLeft + tileW, curTop + tileH)

                    // Luminous golden trail halo behind flying matched tile
                    if (flight.isMatch && visualCuesEnabled) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    MarigoldGold.copy(alpha = 0.42f * inv),
                                    Color.Transparent
                                ),
                                center = curRect.center,
                                radius = tileW * 0.85f
                            ),
                            radius = tileW * 0.85f,
                            center = curRect.center
                        )
                    }

                    scale(scaleX = flightScale, scaleY = flightScale, pivot = curRect.center) {
                        drawSculpted3DTile(
                            tile = fTile,
                            faceRect = curRect,
                            extrudeX = extrudeX * 0.85f,
                            extrudeY = extrudeY * 0.85f,
                            isFree = true,
                            isFaceDown = false,
                            isPeeked = flight.isMatch,
                            isHinted = false,
                            pulse = 1f,
                            alpha = flightAlpha
                        )
                    }
                }
            }

            // Radiant Match Sparkle Burst at cleared coordinates
            val burst = activeBurst
            if (burst != null && burstAnim.value < 0.99f) {
                val p = burstAnim.value
                val centerB = Offset(
                    originX + (burst.gxB + 1) * halfUnitW - burst.layerB * extrudeX,
                    originY + (burst.gyB + 1) * halfUnitH - burst.layerB * extrudeY
                )
                drawMatchBurst(centerB, p, burst.tileType.accentColor, tileW)
            }
        }
    }
}

/**
 * Standalone sculpted 3D Nepali Tile Card used in the Top 4-Slot Tray,
 * Animated Intro, Home Carousel, and 22-Tile Cultural Gallery.
 */
@Composable
fun NepaliTile3DCard(
    type: NepaliTileType,
    size: Dp = 90.dp,
    highlighted: Boolean = false,
    rotationYDegrees: Float = 0f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = size, height = size * 1.18f)
            .graphicsLayer {
                rotationY = rotationYDegrees
                cameraDistance = 16f * density
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val extrudeX = this.size.width * 0.095f
            val extrudeY = this.size.height * 0.088f
            val faceW = this.size.width - extrudeX * 1.25f
            val faceH = this.size.height - extrudeY * 1.25f
            val faceRect = Rect(
                left = extrudeX * 0.14f,
                top = extrudeY * 0.14f,
                right = extrudeX * 0.14f + faceW,
                bottom = extrudeY * 0.14f + faceH
            )
            drawSculpted3DTile(
                tile = BoardTile(id = 0, type = type, gx = 0, gy = 0, layer = 1),
                faceRect = faceRect,
                extrudeX = extrudeX,
                extrudeY = extrudeY,
                isFree = true,
                isFaceDown = false,
                isPeeked = highlighted,
                isHinted = false,
                pulse = 1f,
                alpha = 1f
            )
        }
    }
}

/**
 * AAA-style Continuous Smooth Rounded-Bevel 3D Mahjong Tile Renderer.
 */
private fun DrawScope.drawSculpted3DTile(
    tile: BoardTile,
    faceRect: Rect,
    extrudeX: Float,
    extrudeY: Float,
    isFree: Boolean,
    isFaceDown: Boolean,
    isPeeked: Boolean,
    isHinted: Boolean,
    pulse: Float,
    alpha: Float
) {
    val corner = faceRect.width * 0.18f
    val cornerRadius = CornerRadius(corner, corner)

    val baseDeep = when {
        isFaceDown -> Color(0xFF420813)
        tile.layer % 5 == 0 -> Color(0xFF5A200C)
        tile.layer % 5 == 1 -> Color(0xFF6B1120)
        tile.layer % 5 == 2 -> Color(0xFF0A4741)
        tile.layer % 5 == 3 -> Color(0xFF123663)
        else -> Color(0xFF8A3E07)
    }
    val baseMid = when {
        isFaceDown -> Color(0xFF7B1324)
        tile.layer % 5 == 0 -> Color(0xFF8C3618)
        tile.layer % 5 == 1 -> Color(0xFF9F1D32)
        tile.layer % 5 == 2 -> Color(0xFF136B63)
        tile.layer % 5 == 3 -> Color(0xFF1F5494)
        else -> Color(0xFFC2610E)
    }
    val collarWarm = if (isFaceDown) Color(0xFFC58A28) else Color(0xFFE7CE9F)

    // 1. Soft 2-pass feathered ambient drop shadow
    drawRoundRect(
        color = Color(0xFF030712).copy(alpha = 0.22f * alpha),
        topLeft = Offset(faceRect.left + extrudeX * 1.48f, faceRect.top + extrudeY * 1.56f),
        size = Size(faceRect.width * 1.01f, faceRect.height * 1.01f),
        cornerRadius = CornerRadius(corner * 1.15f, corner * 1.15f)
    )
    drawRoundRect(
        color = Color(0xFF030712).copy(alpha = 0.34f * alpha),
        topLeft = Offset(faceRect.left + extrudeX * 1.14f, faceRect.top + extrudeY * 1.22f),
        size = faceRect.size,
        cornerRadius = cornerRadius
    )

    // 2. Smooth Continuous Rounded 3D Extruded Shell
    val steps = 7
    for (s in steps downTo 1) {
        val t = s.toFloat() / steps.toFloat()
        val dx = extrudeX * t
        val dy = extrudeY * t
        val sliceTopLeft = Offset(faceRect.left + dx, faceRect.top + dy)

        val sliceBrush = if (s <= 2) {
            Brush.linearGradient(
                colors = listOf(
                    collarWarm.copy(alpha = alpha),
                    Color(0xFFC9A670).copy(alpha = alpha)
                ),
                start = sliceTopLeft,
                end = Offset(sliceTopLeft.x + faceRect.width, sliceTopLeft.y + faceRect.height)
            )
        } else {
            val shadeFraction = 1f - ((s - 2).toFloat() / (steps - 2).toFloat()) * 0.35f
            Brush.linearGradient(
                colors = listOf(
                    lerpColor(baseDeep, baseMid, shadeFraction).copy(alpha = alpha),
                    baseDeep.copy(alpha = alpha)
                ),
                start = Offset(sliceTopLeft.x, sliceTopLeft.y + faceRect.height),
                end = Offset(sliceTopLeft.x + faceRect.width, sliceTopLeft.y)
            )
        }

        drawRoundRect(
            brush = sliceBrush,
            topLeft = sliceTopLeft,
            size = faceRect.size,
            cornerRadius = cornerRadius
        )
    }

    drawRoundRect(
        color = Color(0x33FFFFFF).copy(alpha = 0.22f * alpha),
        topLeft = Offset(faceRect.left + extrudeX * 0.28f, faceRect.top + extrudeY * 0.28f),
        size = faceRect.size,
        cornerRadius = cornerRadius,
        style = Stroke(width = (faceRect.width * 0.016f).coerceAtLeast(1f))
    )

    // 3. Top Sculpted Face
    if (isFaceDown) {
        val coverBrush = if (isFree) {
            Brush.linearGradient(
                colors = listOf(Color(0xFFB3203A), Color(0xFF6B0F20)),
                start = faceRect.topLeft,
                end = faceRect.bottomRight
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0xFF5A2430), Color(0xFF2E1118)),
                start = faceRect.topLeft,
                end = faceRect.bottomRight
            )
        }
        drawRoundRect(
            brush = coverBrush,
            topLeft = faceRect.topLeft,
            size = faceRect.size,
            cornerRadius = cornerRadius,
            alpha = alpha
        )
        drawMysteryDhakaBack(faceRect, isFree, alpha)
    } else {
        val faceBrush = when {
            isPeeked -> Brush.linearGradient(
                colors = listOf(Color(0xFFFFFDF0), Color(0xFFFFE58F)),
                start = faceRect.topLeft,
                end = faceRect.bottomRight
            )
            isFree -> Brush.linearGradient(
                colors = listOf(Color(0xFFFFFEFA), IvoryTileFace, IvoryTileWarm),
                start = faceRect.topLeft,
                end = faceRect.bottomRight
            )
            else -> Brush.linearGradient(
                colors = listOf(Color(0xFFDAD2C3), Color(0xFFBDB3A1)),
                start = faceRect.topLeft,
                end = faceRect.bottomRight
            )
        }
        drawRoundRect(
            brush = faceBrush,
            topLeft = faceRect.topLeft,
            size = faceRect.size,
            cornerRadius = cornerRadius,
            alpha = alpha
        )

        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = (if (isFree) 0.65f else 0.25f) * alpha),
                    Color.Transparent
                ),
                startY = faceRect.top,
                endY = faceRect.top + faceRect.height * 0.36f
            ),
            topLeft = Offset(faceRect.left + faceRect.width * 0.04f, faceRect.top + faceRect.height * 0.025f),
            size = Size(faceRect.width * 0.92f, faceRect.height * 0.34f),
            cornerRadius = CornerRadius(corner * 0.85f, corner * 0.85f)
        )

        val innerPad = faceRect.width * 0.055f
        val innerRect = Rect(
            faceRect.left + innerPad,
            faceRect.top + innerPad,
            faceRect.right - innerPad,
            faceRect.bottom - innerPad
        )
        drawRoundRect(
            color = tile.type.suit.badgeColor.copy(alpha = (if (isFree) 0.30f else 0.14f) * alpha),
            topLeft = innerRect.topLeft,
            size = innerRect.size,
            cornerRadius = CornerRadius(corner * 0.72f, corner * 0.72f),
            style = Stroke(width = (faceRect.width * 0.020f).coerceAtLeast(1.1f))
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    tile.type.accentColor.copy(alpha = (if (isFree) 0.11f else 0.05f) * alpha),
                    Color.Transparent
                ),
                center = faceRect.center,
                radius = faceRect.width * 0.44f
            ),
            radius = faceRect.width * 0.44f,
            center = faceRect.center
        )

        val artPadX = faceRect.width * 0.072f
        val artPadY = faceRect.height * 0.080f
        val artRect = Rect(
            faceRect.left + artPadX,
            faceRect.top + artPadY,
            faceRect.right - artPadX,
            faceRect.bottom - artPadY
        )
        drawNepaliTileEmblem(tile.type, artRect)

        if (isPeeked) {
            val badgeR = faceRect.width * 0.155f
            val badgeC = Offset(faceRect.right - badgeR * 1.05f, faceRect.top + badgeR * 1.05f)
            drawCircle(AlpineJade, radius = badgeR, center = badgeC)
            val arrow = Path().apply {
                moveTo(badgeC.x, badgeC.y - badgeR * 0.46f)
                lineTo(badgeC.x + badgeR * 0.40f, badgeC.y + badgeR * 0.10f)
                moveTo(badgeC.x, badgeC.y - badgeR * 0.46f)
                lineTo(badgeC.x - badgeR * 0.40f, badgeC.y + badgeR * 0.10f)
                moveTo(badgeC.x, badgeC.y - badgeR * 0.42f)
                lineTo(badgeC.x, badgeC.y + badgeR * 0.46f)
            }
            drawPath(
                arrow,
                color = Color.White,
                style = Stroke(
                    width = (badgeR * 0.24f).coerceAtLeast(1.6f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }

    if (!isFree) {
        drawRoundRect(
            color = Color(0xFF0A1120).copy(alpha = 0.28f * alpha),
            topLeft = faceRect.topLeft,
            size = faceRect.size,
            cornerRadius = cornerRadius
        )
    }

    val borderColor = when {
        isPeeked -> MarigoldGold.copy(alpha = (0.84f + 0.16f * pulse) * alpha)
        isHinted -> Color(0xFF2DD4BF).copy(alpha = (0.76f + 0.24f * pulse) * alpha)
        isFaceDown && isFree -> MarigoldGold.copy(alpha = 0.78f * alpha)
        isFree -> Color(0xFFD8BA8B).copy(alpha = 0.92f * alpha)
        else -> Color(0xFF6B6256).copy(alpha = 0.78f * alpha)
    }
    val borderWidth = if (isPeeked || isHinted) {
        (faceRect.width * 0.068f).coerceAtLeast(3.2f)
    } else {
        (faceRect.width * 0.024f).coerceAtLeast(1.25f)
    }
    drawRoundRect(
        color = borderColor,
        topLeft = faceRect.topLeft,
        size = faceRect.size,
        cornerRadius = cornerRadius,
        style = Stroke(width = borderWidth, join = StrokeJoin.Round)
    )
}

private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val clamped = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * clamped,
        green = a.green + (b.green - a.green) * clamped,
        blue = a.blue + (b.blue - a.blue) * clamped,
        alpha = a.alpha + (b.alpha - a.alpha) * clamped
    )
}

private fun DrawScope.drawMysteryDhakaBack(faceRect: Rect, isFree: Boolean, alpha: Float) {
    val gold = (if (isFree) MarigoldGold else Color(0xFFA88332)).copy(alpha = 0.88f * alpha)
    val pad = faceRect.width * 0.09f
    val inner = Rect(faceRect.left + pad, faceRect.top + pad, faceRect.right - pad, faceRect.bottom - pad)
    val corner = faceRect.width * 0.11f

    drawRoundRect(
        color = gold.copy(alpha = 0.58f * alpha),
        topLeft = inner.topLeft,
        size = inner.size,
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = (faceRect.width * 0.026f).coerceAtLeast(1.25f), join = StrokeJoin.Round)
    )

    val cx = faceRect.center.x
    val cy = faceRect.center.y
    val rx = inner.width * 0.36f
    val ry = inner.height * 0.36f
    val diamond = Path().apply {
        moveTo(cx, cy - ry)
        lineTo(cx + rx, cy)
        lineTo(cx, cy + ry)
        lineTo(cx - rx, cy)
        close()
    }
    drawPath(diamond, color = Color(0x33F5B700))
    drawPath(
        diamond,
        color = gold,
        style = Stroke(width = (faceRect.width * 0.030f).coerceAtLeast(1.4f), join = StrokeJoin.Round)
    )

    val qR = faceRect.width * 0.15f
    drawArc(
        color = gold,
        startAngle = 200f,
        sweepAngle = 230f,
        useCenter = false,
        topLeft = Offset(cx - qR, cy - qR * 1.45f),
        size = Size(qR * 2f, qR * 1.75f),
        style = Stroke(width = (faceRect.width * 0.062f).coerceAtLeast(2.4f), cap = StrokeCap.Round)
    )
    drawLine(
        color = gold,
        start = Offset(cx, cy + qR * 0.25f),
        end = Offset(cx, cy + qR * 0.72f),
        strokeWidth = (faceRect.width * 0.062f).coerceAtLeast(2.4f),
        cap = StrokeCap.Round
    )
    drawCircle(
        color = gold,
        radius = (faceRect.width * 0.045f).coerceAtLeast(2.0f),
        center = Offset(cx, cy + qR * 1.25f)
    )
}

private fun DrawScope.drawMatchBurst(
    center: Offset,
    progress: Float,
    accent: Color,
    tileW: Float
) {
    val inv = (1f - progress).coerceIn(0f, 1f)
    drawCircle(
        color = MarigoldGold.copy(alpha = inv * 0.85f),
        radius = tileW * (0.28f + progress * 1.15f),
        center = center,
        style = Stroke(width = (inv * 5.2f).coerceAtLeast(1.2f))
    )
    val petalCount = 10
    for (i in 0 until petalCount) {
        val angle = (i * (360.0 / petalCount) + progress * 45.0) * PI / 180.0
        val dist = tileW * (0.20f + progress * 1.3f)
        val px = center.x + (cos(angle) * dist).toFloat()
        val py = center.y + (sin(angle) * dist).toFloat()
        val color = when (i % 3) {
            0 -> MarigoldGold
            1 -> HimalayanCrimson
            else -> accent
        }
        drawCircle(
            color = color.copy(alpha = inv),
            radius = (tileW * 0.095f * inv).coerceAtLeast(1.6f),
            center = Offset(px, py)
        )
    }
}
