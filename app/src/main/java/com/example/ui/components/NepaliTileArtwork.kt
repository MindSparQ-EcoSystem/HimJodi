package com.example.ui.components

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
import com.example.game.NepaliTileType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders crisp, bespoke vector artwork for all 22 Nepali cultural tile types
 * inside the given [bounds] rectangle on a 3D Mahjong tile face.
 */
fun DrawScope.drawNepaliTileEmblem(type: NepaliTileType, bounds: Rect) {
    when (type) {
        NepaliTileType.HIMAL -> drawHimal(bounds)
        NepaliTileType.NEPAL_FLAG -> drawNepalFlag(bounds)
        NepaliTileType.CHANDRA_SURYA -> drawChandraSurya(bounds)
        NepaliTileType.PRAYER_FLAGS -> drawPrayerFlags(bounds)
        NepaliTileType.DHAKA_TOPI -> drawDhakaTopi(bounds)
        NepaliTileType.BHADGAUNLE_TOPI -> drawBhadgaunleTopi(bounds)
        NepaliTileType.NEPALI_MOTHER_CHILD -> drawNepaliMotherChild(bounds)
        NepaliTileType.NEPALI_CHILDREN -> drawNepaliChildren(bounds)
        NepaliTileType.TIGER -> drawBengalTiger(bounds)
        NepaliTileType.YETI -> drawHimalayanYeti(bounds)
        NepaliTileType.DANPHE -> drawDanphe(bounds)
        NepaliTileType.RHINO -> drawRhino(bounds)
        NepaliTileType.YAK -> drawYak(bounds)
        NepaliTileType.LALI_GURANS -> drawLaliGurans(bounds)
        NepaliTileType.KHUKURI -> drawKhukuri(bounds)
        NepaliTileType.MADAL -> drawMadal(bounds)
        NepaliTileType.SARANGI -> drawSarangi(bounds)
        NepaliTileType.STUPA -> drawStupa(bounds)
        NepaliTileType.PAGODA -> drawPagoda(bounds)
        NepaliTileType.KALASH -> drawKalash(bounds)
        NepaliTileType.DIYO -> drawDiyo(bounds)
        NepaliTileType.MOMO -> drawMomo(bounds)
    }
}

private fun DrawScope.drawHimal(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // Golden sunrise halo behind Everest
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFD54F), Color(0xFFFF8F00), Color.Transparent),
            center = Offset(cx, b.top + h * 0.34f),
            radius = w * 0.44f
        ),
        radius = w * 0.44f,
        center = Offset(cx, b.top + h * 0.34f)
    )
    // Back left & right ridges
    val backPeak = Path().apply {
        moveTo(b.left + w * 0.04f, b.bottom - h * 0.12f)
        lineTo(b.left + w * 0.28f, b.top + h * 0.36f)
        lineTo(b.left + w * 0.50f, b.bottom - h * 0.12f)
        close()
    }
    drawPath(backPeak, Color(0xFF3B6EA5))

    val rightPeak = Path().apply {
        moveTo(b.left + w * 0.50f, b.bottom - h * 0.12f)
        lineTo(b.left + w * 0.78f, b.top + h * 0.32f)
        lineTo(b.right - w * 0.04f, b.bottom - h * 0.12f)
        close()
    }
    drawPath(rightPeak, Color(0xFF2B5482))

    // Main Mount Everest central peak
    val mainPeak = Path().apply {
        moveTo(b.left + w * 0.14f, b.bottom - h * 0.08f)
        lineTo(cx, b.top + h * 0.12f)
        lineTo(b.right - w * 0.14f, b.bottom - h * 0.08f)
        close()
    }
    drawPath(mainPeak, Color(0xFF1A3A63))

    // Snow cap on Everest
    val snowCap = Path().apply {
        moveTo(cx, b.top + h * 0.12f)
        lineTo(cx - w * 0.16f, b.top + h * 0.44f)
        lineTo(cx - w * 0.06f, b.top + h * 0.38f)
        lineTo(cx + w * 0.02f, b.top + h * 0.46f)
        lineTo(cx + w * 0.16f, b.top + h * 0.42f)
        close()
    }
    drawPath(snowCap, Color(0xFFFFFDF9))

    // Snow caps on side peaks
    val leftSnow = Path().apply {
        moveTo(b.left + w * 0.28f, b.top + h * 0.36f)
        lineTo(b.left + w * 0.20f, b.top + h * 0.52f)
        lineTo(b.left + w * 0.34f, b.top + h * 0.50f)
        close()
    }
    drawPath(leftSnow, Color(0xFFEFF6FF))
    val rightSnow = Path().apply {
        moveTo(b.left + w * 0.78f, b.top + h * 0.32f)
        lineTo(b.left + w * 0.70f, b.top + h * 0.50f)
        lineTo(b.left + w * 0.85f, b.top + h * 0.48f)
        close()
    }
    drawPath(rightSnow, Color(0xFFEFF6FF))

    // Alpine foothill mist stripe
    drawRoundRect(
        color = Color(0xFF0F766E),
        topLeft = Offset(b.left + w * 0.08f, b.bottom - h * 0.15f),
        size = Size(w * 0.84f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
}

private fun DrawScope.drawNepalFlag(b: Rect) {
    val w = b.width
    val h = b.height
    val poleX = b.left + w * 0.22f
    // Golden flagpole
    drawLine(
        color = Color(0xFFB87314),
        start = Offset(poleX, b.top + h * 0.08f),
        end = Offset(poleX, b.bottom - h * 0.06f),
        strokeWidth = w * 0.065f,
        cap = StrokeCap.Round
    )
    drawCircle(Color(0xFFF5B700), radius = w * 0.055f, center = Offset(poleX, b.top + h * 0.08f))

    // Iconic double-pennant shape
    val flagPath = Path().apply {
        moveTo(poleX + w * 0.03f, b.top + h * 0.12f)
        lineTo(b.right - w * 0.12f, b.top + h * 0.42f)
        lineTo(poleX + w * 0.28f, b.top + h * 0.44f)
        lineTo(b.right - w * 0.08f, b.bottom - h * 0.14f)
        lineTo(poleX + w * 0.03f, b.bottom - h * 0.14f)
        close()
    }
    // Deep blue outer border + crimson fill
    drawPath(flagPath, Color(0xFFDC143C))
    drawPath(
        flagPath,
        color = Color(0xFF003893),
        style = Stroke(width = w * 0.065f, join = StrokeJoin.Miter)
    )

    // Upper crescent moon (white)
    val moonCenter = Offset(poleX + w * 0.24f, b.top + h * 0.34f)
    drawCircle(Color.White, radius = w * 0.085f, center = moonCenter)
    drawCircle(Color(0xFFDC143C), radius = w * 0.075f, center = Offset(moonCenter.x, moonCenter.y - w * 0.045f))
    drawCircle(Color.White, radius = w * 0.038f, center = Offset(moonCenter.x, moonCenter.y - w * 0.005f))

    // Lower radiant sun (white)
    val sunCenter = Offset(poleX + w * 0.26f, b.top + h * 0.68f)
    drawStarBurst(sunCenter, outerR = w * 0.12f, innerR = w * 0.068f, points = 12, color = Color.White)
}

private fun DrawScope.drawChandraSurya(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // Royal crimson-indigo medallion backdrop
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF1E3A8A), Color(0xFF0F172A)),
            center = b.center,
            radius = w * 0.46f
        ),
        radius = w * 0.46f,
        center = b.center
    )
    drawCircle(
        color = Color(0xFFF5B700),
        radius = w * 0.46f,
        center = b.center,
        style = Stroke(width = w * 0.04f)
    )
    // Upper Crescent Moon (Chandra)
    val moonC = Offset(cx, b.top + h * 0.36f)
    drawCircle(Color(0xFFFFF8E1), radius = w * 0.19f, center = moonC)
    drawCircle(Color(0xFF182E6F), radius = w * 0.17f, center = Offset(cx, moonC.y - w * 0.09f))
    drawStarBurst(Offset(cx, moonC.y - w * 0.01f), w * 0.085f, w * 0.045f, 8, Color(0xFFFFF8E1))

    // Lower Twelve-Rayed Sun (Surya)
    val sunC = Offset(cx, b.top + h * 0.69f)
    drawStarBurst(sunC, w * 0.19f, w * 0.105f, 12, Color(0xFFF5B700))
    drawCircle(Color(0xFFFFF176), radius = w * 0.085f, center = sunC)
}

private fun DrawScope.drawPrayerFlags(b: Rect) {
    val w = b.width
    val h = b.height
    val colors = listOf(
        Color(0xFF2563EB),
        Color(0xFFF8FAFC),
        Color(0xFFDC2626),
        Color(0xFF16A34A),
        Color(0xFFFACC15)
    )
    // Top string arc
    val rope1 = Path().apply {
        moveTo(b.left + w * 0.05f, b.top + h * 0.22f)
        quadraticTo(b.center.x, b.top + h * 0.42f, b.right - w * 0.05f, b.top + h * 0.18f)
    }
    drawPath(rope1, Color(0xFF475569), style = Stroke(w * 0.03f))
    colors.forEachIndexed { idx, color ->
        val t = (idx + 0.5f) / colors.size
        val fx = b.left + w * (0.10f + t * 0.80f)
        val sag = sin(t * PI).toFloat() * h * 0.13f
        val fy = b.top + h * 0.22f + sag
        drawRect(
            color = color,
            topLeft = Offset(fx - w * 0.065f, fy),
            size = Size(w * 0.13f, h * 0.18f)
        )
        drawRect(
            color = Color(0x33000000),
            topLeft = Offset(fx - w * 0.065f, fy),
            size = Size(w * 0.13f, h * 0.18f),
            style = Stroke(w * 0.015f)
        )
    }
    // Second lower garland
    val rope2 = Path().apply {
        moveTo(b.left + w * 0.05f, b.top + h * 0.58f)
        quadraticTo(b.center.x, b.top + h * 0.78f, b.right - w * 0.05f, b.top + h * 0.54f)
    }
    drawPath(rope2, Color(0xFF475569), style = Stroke(w * 0.03f))
    colors.reversed().forEachIndexed { idx, color ->
        val t = (idx + 0.5f) / colors.size
        val fx = b.left + w * (0.10f + t * 0.80f)
        val sag = sin(t * PI).toFloat() * h * 0.13f
        val fy = b.top + h * 0.58f + sag
        drawRect(
            color = color,
            topLeft = Offset(fx - w * 0.065f, fy),
            size = Size(w * 0.13f, h * 0.18f)
        )
    }
}

private fun DrawScope.drawDhakaTopi(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // Classic slanted Nepali Dhaka Topi silhouette
    val topiBody = Path().apply {
        moveTo(b.left + w * 0.14f, b.bottom - h * 0.16f)
        lineTo(b.left + w * 0.22f, b.top + h * 0.26f)
        lineTo(b.right - w * 0.18f, b.top + h * 0.16f)
        lineTo(b.right - w * 0.12f, b.bottom - h * 0.16f)
        close()
    }
    drawPath(topiBody, Color(0xFFB91C1C))

    // Iconic Palpali Dhaka geometric diamond bands
    val diamondColors = listOf(Color(0xFFFACC15), Color(0xFF0D9488), Color(0xFFFFFDF7), Color(0xFFF97316))
    for (row in 0..1) {
        val cy = b.top + h * (0.42f + row * 0.22f)
        for (col in 0..3) {
            val dx = b.left + w * (0.27f + col * 0.155f)
            val dPath = Path().apply {
                moveTo(dx, cy - h * 0.085f)
                lineTo(dx + w * 0.065f, cy)
                lineTo(dx, cy + h * 0.085f)
                lineTo(dx - w * 0.065f, cy)
                close()
            }
            drawPath(dPath, diamondColors[(row + col) % diamondColors.size])
        }
    }
    // Folded top crease accent
    drawLine(
        color = Color(0xFFFFF8E1),
        start = Offset(b.left + w * 0.22f, b.top + h * 0.26f),
        end = Offset(b.right - w * 0.18f, b.top + h * 0.16f),
        strokeWidth = w * 0.045f,
        cap = StrokeCap.Round
    )
    // Lower woven rim
    drawRoundRect(
        color = Color(0xFF7F1D1D),
        topLeft = Offset(b.left + w * 0.12f, b.bottom - h * 0.20f),
        size = Size(w * 0.76f, h * 0.08f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawPath(topiBody, Color(0xFF450A0A), style = Stroke(w * 0.03f, join = StrokeJoin.Round))
    // Tiny gold crest dot
    drawCircle(Color(0xFFF5B700), radius = w * 0.03f, center = Offset(cx, b.top + h * 0.24f))
}

private fun DrawScope.drawBhadgaunleTopi(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // Royal black Bhadgaunle Topi
    val topiBody = Path().apply {
        moveTo(b.left + w * 0.12f, b.bottom - h * 0.16f)
        lineTo(b.left + w * 0.20f, b.top + h * 0.26f)
        lineTo(b.right - w * 0.16f, b.top + h * 0.15f)
        lineTo(b.right - w * 0.10f, b.bottom - h * 0.16f)
        close()
    }
    drawPath(
        topiBody,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF334155), Color(0xFF0F172A)),
            start = Offset(b.left, b.top),
            end = Offset(b.right, b.bottom)
        )
    )
    drawPath(topiBody, Color(0xFFF5B700), style = Stroke(w * 0.035f, join = StrokeJoin.Round))

    // Golden crossed Khukuri pin emblem on the cap
    val pinY = b.top + h * 0.54f
    drawLine(
        color = Color(0xFFF5B700),
        start = Offset(cx - w * 0.16f, pinY - h * 0.10f),
        end = Offset(cx + w * 0.16f, pinY + h * 0.10f),
        strokeWidth = w * 0.05f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFF5B700),
        start = Offset(cx + w * 0.16f, pinY - h * 0.10f),
        end = Offset(cx - w * 0.16f, pinY + h * 0.10f),
        strokeWidth = w * 0.05f,
        cap = StrokeCap.Round
    )
    drawCircle(Color(0xFFDC143C), radius = w * 0.055f, center = Offset(cx, pinY))
    drawCircle(Color(0xFFFFF8E1), radius = w * 0.025f, center = Offset(cx, pinY))
}

private fun DrawScope.drawNepaliMotherChild(b: Rect) {
    val w = b.width
    val h = b.height
    // Warm golden aura behind mother & child
    drawCircle(Color(0x33F5B700), radius = w * 0.44f, center = b.center)

    // Mother (left-center)
    val mx = b.left + w * 0.40f
    val my = b.top + h * 0.33f
    // Mother dark hair bun
    drawCircle(Color(0xFF1E1B18), radius = w * 0.17f, center = Offset(mx, my - h * 0.02f))
    drawCircle(Color(0xFFDC143C), radius = w * 0.055f, center = Offset(mx - w * 0.14f, my - h * 0.04f)) // hair ribbon
    // Mother face
    drawCircle(Color(0xFFF1B98A), radius = w * 0.14f, center = Offset(mx, my + h * 0.02f))
    // Red Sindoor & Tika
    drawCircle(Color(0xFFDC143C), radius = w * 0.026f, center = Offset(mx, my - h * 0.025f))
    // Eyes & warm smile
    drawCircle(Color(0xFF1E1B18), radius = w * 0.018f, center = Offset(mx - w * 0.045f, my + h * 0.02f))
    drawCircle(Color(0xFF1E1B18), radius = w * 0.018f, center = Offset(mx + w * 0.045f, my + h * 0.02f))
    drawArc(
        color = Color(0xFF9E1B32),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(mx - w * 0.05f, my + h * 0.03f),
        size = Size(w * 0.10f, h * 0.06f),
        style = Stroke(w * 0.02f, cap = StrokeCap.Round)
    )
    // Mother crimson Gunyo Cholo / Sari body + Pote green-gold necklace
    val motherDress = Path().apply {
        moveTo(mx - w * 0.24f, b.bottom - h * 0.08f)
        lineTo(mx - w * 0.16f, my + h * 0.17f)
        lineTo(mx + w * 0.18f, my + h * 0.17f)
        lineTo(mx + w * 0.24f, b.bottom - h * 0.08f)
        close()
    }
    drawPath(motherDress, Color(0xFFC41E3A))
    // Golden shawl stripe across sari
    drawLine(
        color = Color(0xFFF5B700),
        start = Offset(mx - w * 0.14f, my + h * 0.20f),
        end = Offset(mx + w * 0.16f, b.bottom - h * 0.12f),
        strokeWidth = w * 0.055f
    )
    // Green Pote beads + Tilahari gold pendant
    drawArc(
        color = Color(0xFF15803D),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(mx - w * 0.09f, my + h * 0.14f),
        size = Size(w * 0.18f, h * 0.11f),
        style = Stroke(w * 0.025f)
    )
    drawCircle(Color(0xFFF5B700), radius = w * 0.028f, center = Offset(mx, my + h * 0.25f))

    // Small Child in Nepali dress (right side, held close)
    val kx = b.left + w * 0.70f
    val ky = b.top + h * 0.52f
    // Child face
    drawCircle(Color(0xFFF4C59B), radius = w * 0.115f, center = Offset(kx, ky))
    // Tiny colorful Dhaka Topi on child's head!
    val miniTopi = Path().apply {
        moveTo(kx - w * 0.11f, ky - h * 0.04f)
        lineTo(kx - w * 0.08f, ky - h * 0.17f)
        lineTo(kx + w * 0.10f, ky - h * 0.19f)
        lineTo(kx + w * 0.11f, ky - h * 0.04f)
        close()
    }
    drawPath(miniTopi, Color(0xFF0D9488))
    drawCircle(Color(0xFFFACC15), radius = w * 0.025f, center = Offset(kx, ky - h * 0.11f))
    // Child eyes & happy smile
    drawCircle(Color(0xFF1E1B18), radius = w * 0.016f, center = Offset(kx - w * 0.038f, ky))
    drawCircle(Color(0xFF1E1B18), radius = w * 0.016f, center = Offset(kx + w * 0.038f, ky))
    drawCircle(Color(0xFFDC143C), radius = w * 0.018f, center = Offset(kx, ky - h * 0.035f))
    // Child traditional Daura / Cholo tunic
    drawRoundRect(
        color = Color(0xFFF59E0B),
        topLeft = Offset(kx - w * 0.13f, ky + h * 0.12f),
        size = Size(w * 0.26f, h * 0.26f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawLine(
        color = Color(0xFF9E1B32),
        start = Offset(kx - w * 0.12f, ky + h * 0.24f),
        end = Offset(kx + w * 0.12f, ky + h * 0.24f),
        strokeWidth = w * 0.04f
    )
}

private fun DrawScope.drawNepaliChildren(b: Rect) {
    val w = b.width
    val h = b.height
    // Left child: Boy in Dhaka Topi & Daura Suruwal
    val bx = b.left + w * 0.30f
    val by = b.top + h * 0.40f
    drawCircle(Color(0xFFF2C094), radius = w * 0.13f, center = Offset(bx, by))
    // Dhaka Topi on boy
    val boyTopi = Path().apply {
        moveTo(bx - w * 0.13f, by - h * 0.05f)
        lineTo(bx - w * 0.10f, by - h * 0.21f)
        lineTo(bx + w * 0.12f, by - h * 0.23f)
        lineTo(bx + w * 0.13f, by - h * 0.05f)
        close()
    }
    drawPath(boyTopi, Color(0xFFBE123C))
    drawCircle(Color(0xFFFACC15), radius = w * 0.025f, center = Offset(bx - w * 0.03f, by - h * 0.13f))
    drawCircle(Color(0xFF0D9488), radius = w * 0.025f, center = Offset(bx + w * 0.04f, by - h * 0.13f))
    // Boy Daura coat
    drawRoundRect(
        color = Color(0xFF1D4E89),
        topLeft = Offset(bx - w * 0.15f, by + h * 0.14f),
        size = Size(w * 0.30f, h * 0.34f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawLine(
        color = Color(0xFFF5B700),
        start = Offset(bx - w * 0.14f, by + h * 0.30f),
        end = Offset(bx + w * 0.14f, by + h * 0.30f),
        strokeWidth = w * 0.045f
    )
    drawCircle(Color(0xFF1E1B18), radius = w * 0.017f, center = Offset(bx - w * 0.04f, by))
    drawCircle(Color(0xFF1E1B18), radius = w * 0.017f, center = Offset(bx + w * 0.04f, by))

    // Right child: Girl in Gunyo Cholo & red Tika
    val gx = b.left + w * 0.70f
    val gy = b.top + h * 0.42f
    drawCircle(Color(0xFF1E1B18), radius = w * 0.15f, center = Offset(gx, gy - h * 0.02f))
    drawCircle(Color(0xFFF4C59B), radius = w * 0.125f, center = Offset(gx, gy + h * 0.01f))
    drawCircle(Color(0xFFDC143C), radius = w * 0.024f, center = Offset(gx, gy - h * 0.04f)) // Red Tika
    drawCircle(Color(0xFF1E1B18), radius = w * 0.017f, center = Offset(gx - w * 0.04f, gy + h * 0.01f))
    drawCircle(Color(0xFF1E1B18), radius = w * 0.017f, center = Offset(gx + w * 0.04f, gy + h * 0.01f))
    // Girl crimson Gunyo Cholo skirt
    val girlDress = Path().apply {
        moveTo(gx - w * 0.19f, b.bottom - h * 0.10f)
        lineTo(gx - w * 0.12f, gy + h * 0.14f)
        lineTo(gx + w * 0.12f, gy + h * 0.14f)
        lineTo(gx + w * 0.19f, b.bottom - h * 0.10f)
        close()
    }
    drawPath(girlDress, Color(0xFFDC2626))
    drawLine(
        color = Color(0xFFFACC15),
        start = Offset(gx - w * 0.17f, b.bottom - h * 0.16f),
        end = Offset(gx + w * 0.17f, b.bottom - h * 0.16f),
        strokeWidth = w * 0.04f
    )
}

private fun DrawScope.drawBengalTiger(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    val cy = b.center.y + h * 0.03f
    // Rounded ears
    drawCircle(Color(0xFFEA580C), radius = w * 0.12f, center = Offset(cx - w * 0.28f, cy - h * 0.28f))
    drawCircle(Color(0xFF1E1B18), radius = w * 0.06f, center = Offset(cx - w * 0.28f, cy - h * 0.28f))
    drawCircle(Color(0xFFEA580C), radius = w * 0.12f, center = Offset(cx + w * 0.28f, cy - h * 0.28f))
    drawCircle(Color(0xFF1E1B18), radius = w * 0.06f, center = Offset(cx + w * 0.28f, cy - h * 0.28f))
    // Main orange tiger head
    drawCircle(Color(0xFFF97316), radius = w * 0.36f, center = Offset(cx, cy))
    // White cheek fluff & chin
    drawOval(
        color = Color(0xFFFFFBF2),
        topLeft = Offset(cx - w * 0.28f, cy + h * 0.04f),
        size = Size(w * 0.56f, h * 0.28f)
    )
    // Forehead & cheek black stripes
    val stripeColor = Color(0xFF18181B)
    drawLine(stripeColor, Offset(cx, cy - h * 0.32f), Offset(cx, cy - h * 0.14f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    drawLine(stripeColor, Offset(cx - w * 0.12f, cy - h * 0.28f), Offset(cx - w * 0.07f, cy - h * 0.15f), strokeWidth = w * 0.038f, cap = StrokeCap.Round)
    drawLine(stripeColor, Offset(cx + w * 0.12f, cy - h * 0.28f), Offset(cx + w * 0.07f, cy - h * 0.15f), strokeWidth = w * 0.038f, cap = StrokeCap.Round)
    drawLine(stripeColor, Offset(cx - w * 0.34f, cy - h * 0.02f), Offset(cx - w * 0.20f, cy + h * 0.02f), strokeWidth = w * 0.038f, cap = StrokeCap.Round)
    drawLine(stripeColor, Offset(cx + w * 0.34f, cy - h * 0.02f), Offset(cx + w * 0.20f, cy + h * 0.02f), strokeWidth = w * 0.038f, cap = StrokeCap.Round)
    // Fierce golden eyes
    drawCircle(Color(0xFFFACC15), radius = w * 0.06f, center = Offset(cx - w * 0.13f, cy - h * 0.03f))
    drawCircle(Color(0xFFFACC15), radius = w * 0.06f, center = Offset(cx + w * 0.13f, cy - h * 0.03f))
    drawCircle(stripeColor, radius = w * 0.028f, center = Offset(cx - w * 0.13f, cy - h * 0.03f))
    drawCircle(stripeColor, radius = w * 0.028f, center = Offset(cx + w * 0.13f, cy - h * 0.03f))
    // Triangle nose
    val nose = Path().apply {
        moveTo(cx - w * 0.07f, cy + h * 0.08f)
        lineTo(cx + w * 0.07f, cy + h * 0.08f)
        lineTo(cx, cy + h * 0.16f)
        close()
    }
    drawPath(nose, Color(0xFFBE123C))
}

private fun DrawScope.drawHimalayanYeti(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    val cy = b.center.y - h * 0.02f
    // Snowy blue shadow backdrop
    drawCircle(Color(0xFFE0F2FE), radius = w * 0.42f, center = Offset(cx, cy))
    // Fluffy white Yeti fur silhouette with horns/tufts
    val yetiFur = Path().apply {
        moveTo(cx - w * 0.34f, b.bottom - h * 0.12f)
        lineTo(cx - w * 0.36f, cy - h * 0.10f)
        lineTo(cx - w * 0.24f, cy - h * 0.34f)
        lineTo(cx - w * 0.08f, cy - h * 0.26f)
        lineTo(cx, cy - h * 0.38f)
        lineTo(cx + w * 0.08f, cy - h * 0.26f)
        lineTo(cx + w * 0.24f, cy - h * 0.34f)
        lineTo(cx + w * 0.36f, cy - h * 0.10f)
        lineTo(cx + w * 0.34f, b.bottom - h * 0.12f)
        close()
    }
    drawPath(yetiFur, Color(0xFFFFFFFF))
    drawPath(yetiFur, Color(0xFF60A5FA), style = Stroke(w * 0.035f, join = StrokeJoin.Round))

    // Yeti friendly blue-gray face oval
    drawOval(
        color = Color(0xFF93C5FD),
        topLeft = Offset(cx - w * 0.22f, cy - h * 0.15f),
        size = Size(w * 0.44f, h * 0.34f)
    )
    // Bright eyes
    drawCircle(Color(0xFF0F172A), radius = w * 0.042f, center = Offset(cx - w * 0.09f, cy - h * 0.02f))
    drawCircle(Color(0xFF0F172A), radius = w * 0.042f, center = Offset(cx + w * 0.09f, cy - h * 0.02f))
    drawCircle(Color.White, radius = w * 0.016f, center = Offset(cx - w * 0.10f, cy - h * 0.03f))
    drawCircle(Color.White, radius = w * 0.016f, center = Offset(cx + w * 0.08f, cy - h * 0.03f))
    // Big cheerful Yeti grin with cute fangs
    drawArc(
        color = Color(0xFF1E3A8A),
        startAngle = 10f,
        sweepAngle = 160f,
        useCenter = true,
        topLeft = Offset(cx - w * 0.13f, cy + h * 0.03f),
        size = Size(w * 0.26f, h * 0.13f)
    )
    // Warm crimson Nepali scarf around Yeti's neck
    drawRoundRect(
        color = Color(0xFFDC143C),
        topLeft = Offset(cx - w * 0.30f, cy + h * 0.22f),
        size = Size(w * 0.60f, h * 0.13f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    drawLine(
        color = Color(0xFFFACC15),
        start = Offset(cx - w * 0.26f, cy + h * 0.285f),
        end = Offset(cx + w * 0.26f, cy + h * 0.285f),
        strokeWidth = w * 0.03f
    )
}

private fun DrawScope.drawDanphe(b: Rect) {
    val w = b.width
    val h = b.height
    // Tail fan in iridescent teal, purple & orange
    val tail = Path().apply {
        moveTo(b.left + w * 0.35f, b.bottom - h * 0.30f)
        lineTo(b.left + w * 0.08f, b.top + h * 0.34f)
        lineTo(b.left + w * 0.26f, b.top + h * 0.22f)
        lineTo(b.left + w * 0.48f, b.bottom - h * 0.36f)
        close()
    }
    drawPath(
        tail,
        brush = Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFF0D9488), Color(0xFFF59E0B)))
    )
    // Body
    drawOval(
        brush = Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF0F766E))),
        topLeft = Offset(b.left + w * 0.28f, b.top + h * 0.42f),
        size = Size(w * 0.48f, h * 0.34f)
    )
    // Head & crown crest
    val hx = b.left + w * 0.68f
    val hy = b.top + h * 0.32f
    drawCircle(Color(0xFF059669), radius = w * 0.13f, center = Offset(hx, hy))
    drawCircle(Color.White, radius = w * 0.03f, center = Offset(hx + w * 0.03f, hy - h * 0.02f))
    // Crest feathers
    drawLine(Color(0xFF0D9488), Offset(hx, hy - h * 0.12f), Offset(hx - w * 0.06f, b.top + h * 0.10f), strokeWidth = w * 0.03f)
    drawLine(Color(0xFFF5B700), Offset(hx + w * 0.03f, hy - h * 0.12f), Offset(hx + w * 0.05f, b.top + h * 0.09f), strokeWidth = w * 0.03f)
    // Golden beak
    val beak = Path().apply {
        moveTo(hx + w * 0.11f, hy - h * 0.02f)
        lineTo(b.right - w * 0.06f, hy + h * 0.04f)
        lineTo(hx + w * 0.11f, hy + h * 0.07f)
        close()
    }
    drawPath(beak, Color(0xFFF59E0B))
}

private fun DrawScope.drawRhino(b: Rect) {
    val w = b.width
    val h = b.height
    // Armored body
    drawRoundRect(
        color = Color(0xFF475569),
        topLeft = Offset(b.left + w * 0.12f, b.top + h * 0.36f),
        size = Size(w * 0.56f, h * 0.36f),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
    )
    // Legs
    drawRoundRect(Color(0xFF334155), Offset(b.left + w * 0.18f, b.top + h * 0.64f), Size(w * 0.12f, h * 0.22f), CornerRadius(w * 0.04f))
    drawRoundRect(Color(0xFF334155), Offset(b.left + w * 0.48f, b.top + h * 0.64f), Size(w * 0.12f, h * 0.22f), CornerRadius(w * 0.04f))
    // Head
    drawRoundRect(
        color = Color(0xFF64748B),
        topLeft = Offset(b.left + w * 0.56f, b.top + h * 0.34f),
        size = Size(w * 0.30f, h * 0.28f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
    )
    // Iconic single horn!
    val horn = Path().apply {
        moveTo(b.left + w * 0.78f, b.top + h * 0.38f)
        lineTo(b.right - w * 0.05f, b.top + h * 0.18f)
        lineTo(b.left + w * 0.86f, b.top + h * 0.44f)
        close()
    }
    drawPath(horn, Color(0xFFE2E8F0))
    drawCircle(Color(0xFF0F172A), radius = w * 0.025f, center = Offset(b.left + w * 0.70f, b.top + h * 0.45f))
}

private fun DrawScope.drawYak(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    val cy = b.center.y + h * 0.06f
    // Curved Himalayan Yak horns
    val leftHorn = Path().apply {
        moveTo(cx - w * 0.16f, cy - h * 0.14f)
        quadraticTo(cx - w * 0.42f, cy - h * 0.16f, cx - w * 0.30f, b.top + h * 0.12f)
    }
    drawPath(leftHorn, Color(0xFFE5D5B5), style = Stroke(w * 0.075f, cap = StrokeCap.Round))
    val rightHorn = Path().apply {
        moveTo(cx + w * 0.16f, cy - h * 0.14f)
        quadraticTo(cx + w * 0.42f, cy - h * 0.16f, cx + w * 0.30f, b.top + h * 0.12f)
    }
    drawPath(rightHorn, Color(0xFFE5D5B5), style = Stroke(w * 0.075f, cap = StrokeCap.Round))
    // Shaggy brown head
    drawOval(Color(0xFF5C3418), Offset(cx - w * 0.28f, cy - h * 0.22f), Size(w * 0.56f, h * 0.48f))
    // Festive red forehead tassel & brass bell
    drawCircle(Color(0xFFDC143C), radius = w * 0.065f, center = Offset(cx, cy - h * 0.14f))
    drawCircle(Color(0xFFF5B700), radius = w * 0.055f, center = Offset(cx, cy + h * 0.28f))
    // Eyes & snout
    drawCircle(Color.White, radius = w * 0.03f, center = Offset(cx - w * 0.10f, cy - h * 0.02f))
    drawCircle(Color.White, radius = w * 0.03f, center = Offset(cx + w * 0.10f, cy - h * 0.02f))
    drawOval(Color(0xFF8C5A32), Offset(cx - w * 0.14f, cy + h * 0.06f), Size(w * 0.28f, h * 0.14f))
}

private fun DrawScope.drawLaliGurans(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    val cy = b.center.y
    // Green leaves
    drawOval(Color(0xFF15803D), Offset(cx - w * 0.42f, cy + h * 0.12f), Size(w * 0.36f, h * 0.20f))
    drawOval(Color(0xFF166534), Offset(cx + w * 0.06f, cy + h * 0.12f), Size(w * 0.36f, h * 0.20f))
    // 6 lush crimson Rhododendron petals
    val petalR = w * 0.18f
    for (i in 0 until 6) {
        val angle = (i * 60.0 - 90.0) * PI / 180.0
        val px = cx + (cos(angle) * w * 0.19f).toFloat()
        val py = cy + (sin(angle) * h * 0.19f).toFloat()
        drawCircle(Color(0xFFE11D48), radius = petalR, center = Offset(px, py))
        drawCircle(Color(0xFFFB7185), radius = petalR * 0.55f, center = Offset(px, py))
    }
    // Golden pollen heart
    drawCircle(Color(0xFFFACC15), radius = w * 0.11f, center = Offset(cx, cy))
    drawCircle(Color(0xFFB45309), radius = w * 0.045f, center = Offset(cx, cy))
}

private fun DrawScope.drawKhukuri(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    val cy = b.center.y
    // Two crossed curved Gurkha Khukuri blades
    fun drawBlade(flip: Float) {
        val blade = Path().apply {
            moveTo(cx - flip * w * 0.28f, cy + h * 0.28f)
            quadraticTo(cx, cy, cx + flip * w * 0.34f, cy - h * 0.30f)
            quadraticTo(cx + flip * w * 0.16f, cy + h * 0.04f, cx - flip * w * 0.18f, cy + h * 0.32f)
            close()
        }
        drawPath(blade, Color(0xFFCBD5E1))
        drawPath(blade, Color(0xFF334155), style = Stroke(w * 0.03f, join = StrokeJoin.Round))
        // Hilt
        drawLine(
            color = Color(0xFF78350F),
            start = Offset(cx - flip * w * 0.22f, cy + h * 0.24f),
            end = Offset(cx - flip * w * 0.36f, cy + h * 0.36f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
    }
    drawBlade(1f)
    drawBlade(-1f)
    // Center brass emblem
    drawCircle(Color(0xFFF5B700), radius = w * 0.09f, center = Offset(cx, cy))
    drawCircle(Color(0xFFDC143C), radius = w * 0.045f, center = Offset(cx, cy))
}

private fun DrawScope.drawMadal(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    val cy = b.center.y
    // Barrel drum body
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFB45309), Color(0xFF78350F))),
        topLeft = Offset(b.left + w * 0.10f, cy - h * 0.22f),
        size = Size(w * 0.80f, h * 0.44f)
    )
    // Drum heads (khari black tuning circle on ivory leather)
    drawOval(Color(0xFFFFF8E1), Offset(b.left + w * 0.06f, cy - h * 0.18f), Size(w * 0.16f, h * 0.36f))
    drawOval(Color(0xFF1E1B18), Offset(b.left + w * 0.10f, cy - h * 0.09f), Size(w * 0.08f, h * 0.18f))
    drawOval(Color(0xFFFFF8E1), Offset(b.right - w * 0.22f, cy - h * 0.18f), Size(w * 0.16f, h * 0.36f))
    drawOval(Color(0xFF1E1B18), Offset(b.right - w * 0.18f, cy - h * 0.09f), Size(w * 0.08f, h * 0.18f))
    // Leather lacing straps
    for (i in 0..3) {
        val lx = b.left + w * (0.26f + i * 0.15f)
        drawLine(Color(0xFFFDE68A), Offset(lx, cy - h * 0.20f), Offset(lx + w * 0.05f, cy + h * 0.20f), strokeWidth = w * 0.03f)
    }
    // Red shoulder strap loop
    drawArc(
        color = Color(0xFFDC143C),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.30f, b.top + h * 0.08f),
        size = Size(w * 0.60f, h * 0.32f),
        style = Stroke(w * 0.04f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSarangi(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // Carved hourglass Nepali Sarangi body
    drawRoundRect(Color(0xFF92400E), Offset(cx - w * 0.18f, b.top + h * 0.44f), Size(w * 0.36f, h * 0.44f), CornerRadius(w * 0.10f))
    drawRoundRect(Color(0xFF78350F), Offset(cx - w * 0.08f, b.top + h * 0.14f), Size(w * 0.16f, h * 0.36f), CornerRadius(w * 0.05f))
    // Soundboard ivory patch
    drawRoundRect(Color(0xFFFEF3C7), Offset(cx - w * 0.13f, b.top + h * 0.62f), Size(w * 0.26f, h * 0.20f), CornerRadius(w * 0.06f))
    // 4 Strings
    for (s in -1..1) {
        val sx = cx + s * w * 0.04f
        drawLine(Color(0xFFF5B700), Offset(sx, b.top + h * 0.18f), Offset(sx, b.bottom - h * 0.14f), strokeWidth = w * 0.015f)
    }
    // Diagonal bow
    drawLine(
        color = Color(0xFFDC143C),
        start = Offset(b.left + w * 0.10f, b.top + h * 0.72f),
        end = Offset(b.right - w * 0.10f, b.top + h * 0.48f),
        strokeWidth = w * 0.045f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawStupa(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // White hemisphere dome (Boudhanath)
    drawArc(
        color = Color(0xFFF8FAFC),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(b.left + w * 0.10f, b.top + h * 0.46f),
        size = Size(w * 0.80f, h * 0.72f)
    )
    drawArc(
        color = Color(0xFFCBD5E1),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(b.left + w * 0.10f, b.top + h * 0.46f),
        size = Size(w * 0.80f, h * 0.72f),
        style = Stroke(w * 0.03f)
    )
    // Harmika gold cube with Buddha Wisdom Eyes
    drawRect(Color(0xFFF5B700), Offset(cx - w * 0.16f, b.top + h * 0.34f), Size(w * 0.32f, h * 0.18f))
    drawCircle(Color(0xFF0F172A), radius = w * 0.028f, center = Offset(cx - w * 0.07f, b.top + h * 0.42f))
    drawCircle(Color(0xFF0F172A), radius = w * 0.028f, center = Offset(cx + w * 0.07f, b.top + h * 0.42f))
    drawCircle(Color(0xFFDC143C), radius = w * 0.02f, center = Offset(cx, b.top + h * 0.38f))
    // Golden spire (13 steps of enlightenment)
    val spire = Path().apply {
        moveTo(cx - w * 0.14f, b.top + h * 0.34f)
        lineTo(cx, b.top + h * 0.08f)
        lineTo(cx + w * 0.14f, b.top + h * 0.34f)
        close()
    }
    drawPath(spire, Color(0xFFD97706))
    // Base terrace
    drawRect(Color(0xFF9E1B32), Offset(b.left + w * 0.08f, b.bottom - h * 0.18f), Size(w * 0.84f, h * 0.10f))
}

private fun DrawScope.drawPagoda(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // Golden Gajur pinnacle
    drawLine(Color(0xFFF5B700), Offset(cx, b.top + h * 0.06f), Offset(cx, b.top + h * 0.20f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    // 3 tiered Pagoda roofs
    val tiers = listOf(
        Triple(0.18f, 0.32f, 0.50f),
        Triple(0.38f, 0.52f, 0.72f),
        Triple(0.60f, 0.74f, 0.90f)
    )
    tiers.forEach { (topY, botY, widthRatio) ->
        val half = w * widthRatio * 0.5f
        val roof = Path().apply {
            moveTo(cx, b.top + h * topY)
            lineTo(cx + half, b.top + h * botY)
            lineTo(cx - half, b.top + h * botY)
            close()
        }
        drawPath(roof, Color(0xFFF5B700))
        drawPath(roof, Color(0xFF92400E), style = Stroke(w * 0.025f, join = StrokeJoin.Round))
    }
    // Red brick temple walls
    drawRect(Color(0xFF9E1B32), Offset(cx - w * 0.24f, b.top + h * 0.74f), Size(w * 0.48f, h * 0.18f))
    drawRect(Color(0xFF451A03), Offset(cx - w * 0.08f, b.top + h * 0.78f), Size(w * 0.16f, h * 0.14f))
}

private fun DrawScope.drawKalash(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // Green mango leaves fanning out
    drawOval(Color(0xFF16A34A), Offset(cx - w * 0.32f, b.top + h * 0.18f), Size(w * 0.26f, h * 0.14f))
    drawOval(Color(0xFF16A34A), Offset(cx + w * 0.06f, b.top + h * 0.18f), Size(w * 0.26f, h * 0.14f))
    // Sacred coconut on top
    drawCircle(Color(0xFF92400E), radius = w * 0.14f, center = Offset(cx, b.top + h * 0.22f))
    // Golden brass vessel belly
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE082), Color(0xFFD97706)),
            center = Offset(cx - w * 0.06f, b.top + h * 0.58f),
            radius = w * 0.34f
        ),
        radius = w * 0.30f,
        center = Offset(cx, b.top + h * 0.62f)
    )
    // Rim & base
    drawRoundRect(Color(0xFFB45309), Offset(cx - w * 0.18f, b.top + h * 0.33f), Size(w * 0.36f, h * 0.08f), CornerRadius(w * 0.04f))
    drawRoundRect(Color(0xFFB45309), Offset(cx - w * 0.20f, b.bottom - h * 0.14f), Size(w * 0.40f, h * 0.08f), CornerRadius(w * 0.04f))
    // Red auspicious swastika-dot motif
    drawCircle(Color(0xFFDC143C), radius = w * 0.065f, center = Offset(cx, b.top + h * 0.62f))
}

private fun DrawScope.drawDiyo(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // Warm glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x99FACC15), Color.Transparent),
            center = Offset(cx, b.top + h * 0.32f),
            radius = w * 0.38f
        ),
        radius = w * 0.38f,
        center = Offset(cx, b.top + h * 0.32f)
    )
    // Flame teardrop
    val flame = Path().apply {
        moveTo(cx, b.top + h * 0.10f)
        quadraticTo(cx + w * 0.18f, b.top + h * 0.38f, cx, b.top + h * 0.52f)
        quadraticTo(cx - w * 0.18f, b.top + h * 0.38f, cx, b.top + h * 0.10f)
        close()
    }
    drawPath(flame, Color(0xFFF97316))
    val innerFlame = Path().apply {
        moveTo(cx, b.top + h * 0.22f)
        quadraticTo(cx + w * 0.09f, b.top + h * 0.40f, cx, b.top + h * 0.50f)
        quadraticTo(cx - w * 0.09f, b.top + h * 0.40f, cx, b.top + h * 0.22f)
        close()
    }
    drawPath(innerFlame, Color(0xFFFFF176))
    // Terracotta clay bowl
    drawArc(
        color = Color(0xFFC2410C),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(b.left + w * 0.10f, b.top + h * 0.36f),
        size = Size(w * 0.80f, h * 0.52f)
    )
    drawOval(Color(0xFFF5B700), Offset(b.left + w * 0.14f, b.top + h * 0.56f), Size(w * 0.72f, h * 0.10f))
}

private fun DrawScope.drawMomo(b: Rect) {
    val w = b.width
    val h = b.height
    val cx = b.center.x
    // Steam wisps
    for (s in -1..1) {
        val sx = cx + s * w * 0.18f
        drawLine(Color(0xFF94A3B8), Offset(sx, b.top + h * 0.28f), Offset(sx + w * 0.04f, b.top + h * 0.12f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
    }
    // Bamboo steamer basket
    drawOval(Color(0xFFD97706), Offset(b.left + w * 0.08f, b.top + h * 0.42f), Size(w * 0.84f, h * 0.46f))
    drawOval(Color(0xFF92400E), Offset(b.left + w * 0.14f, b.top + h * 0.48f), Size(w * 0.72f, h * 0.34f))
    // 3 plump pleated Nepali Momos + red tomato achar bowl
    val momoPositions = listOf(
        Offset(cx - w * 0.18f, b.top + h * 0.58f),
        Offset(cx + w * 0.18f, b.top + h * 0.58f),
        Offset(cx, b.top + h * 0.70f)
    )
    momoPositions.forEach { pos ->
        drawCircle(Color(0xFFFFFBF2), radius = w * 0.13f, center = pos)
        drawCircle(Color(0xFFD6C7AE), radius = w * 0.13f, center = pos, style = Stroke(w * 0.025f))
        drawCircle(Color(0xFFE2D3BA), radius = w * 0.035f, center = pos)
    }
    // Spicy tomato achar dot
    drawCircle(Color(0xFFDC2626), radius = w * 0.075f, center = Offset(cx, b.top + h * 0.54f))
}

private fun DrawScope.drawStarBurst(
    center: Offset,
    outerR: Float,
    innerR: Float,
    points: Int,
    color: Color
) {
    val path = Path()
    val totalVerts = points * 2
    for (i in 0 until totalVerts) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (i * PI / points) - PI / 2.0
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}
