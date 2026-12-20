package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import app.zaki.pet.core.designsystem.theme.ZakiBubbleShade
import app.zaki.pet.core.designsystem.theme.ZakiBubbleWhite
import app.zaki.pet.core.designsystem.theme.ZakiGold
import app.zaki.pet.core.designsystem.theme.ZakiRoomNight
import app.zaki.pet.core.designsystem.theme.ZakiRoomNightSoft
import app.zaki.pet.core.designsystem.theme.ZakiRoomPalette
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.designsystem.theme.ZakiSparkleCream
import app.zaki.pet.core.designsystem.theme.ZakiSteamWhite
import app.zaki.pet.core.designsystem.theme.ZakiZzzGold
import kotlin.math.sin

private const val TWO_PI = 6.2831855f

internal fun sineWave(phase: Float, offset: Float = 0f, cycles: Float = 1f): Float =
    sin(((phase * cycles + offset) * TWO_PI)).toFloat()

internal fun DrawScope.drawZakiRoomBackdrop(
    roomStyle: ZakiRoomStyle,
    palette: ZakiRoomPalette,
    decoration: Color,
    accent: Color,
    phase: Float
) {
    when (roomStyle) {
        ZakiRoomStyle.LIVING_ROOM -> drawLivingBackdrop(palette, decoration, accent)
        ZakiRoomStyle.KITCHEN -> drawKitchenBackdrop(palette, decoration)
        ZakiRoomStyle.BATHROOM -> drawBathroomBackdrop(palette, decoration)
        ZakiRoomStyle.BEDROOM -> drawBedroomBackdrop(palette, decoration, accent, phase)
    }
}

private fun DrawScope.drawLivingBackdrop(palette: ZakiRoomPalette, decoration: Color, accent: Color) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val floorTop = height * 0.74f
    drawCircle(
        color = palette.glow.copy(alpha = 0.45f),
        radius = side * 0.30f,
        center = Offset(width * 0.17f, height * 0.27f)
    )
    val panelTop = height * 0.55f
    drawRect(
        color = palette.trim.copy(alpha = 0.32f),
        topLeft = Offset(0f, panelTop),
        size = Size(width, floorTop - panelTop)
    )
    for (index in 0..7) {
        val x = width * index / 7f
        drawLine(
            color = palette.trim.copy(alpha = 0.45f),
            start = Offset(x, panelTop),
            end = Offset(x, floorTop),
            strokeWidth = 1.2f
        )
    }
    drawLine(
        color = palette.trim.copy(alpha = 0.65f),
        start = Offset(0f, panelTop),
        end = Offset(width, panelTop),
        strokeWidth = 2f
    )
    drawRect(
        color = palette.floor.copy(alpha = 0.92f),
        topLeft = Offset(0f, floorTop),
        size = Size(width, height - floorTop)
    )
    for (index in 1..3) {
        val y = floorTop + (height - floorTop) * index / 4f
        drawLine(
            color = palette.shade.copy(alpha = 0.22f),
            start = Offset(0f, y),
            end = Offset(width, y),
            strokeWidth = 1f
        )
    }
    drawRect(
        color = palette.trim.copy(alpha = 0.75f),
        topLeft = Offset(0f, floorTop - side * 0.018f),
        size = Size(width, side * 0.024f)
    )
    drawOval(
        color = accent.copy(alpha = 0.36f),
        topLeft = Offset(width * 0.20f, floorTop + side * 0.02f),
        size = Size(width * 0.60f, side * 0.13f)
    )
    drawOval(
        color = palette.trim.copy(alpha = 0.55f),
        topLeft = Offset(width * 0.24f, floorTop + side * 0.036f),
        size = Size(width * 0.52f, side * 0.10f),
        style = Stroke(width = 1.4f)
    )
    drawCircle(
        color = ZakiSparkleCream.copy(alpha = 0.28f),
        radius = side * 0.015f,
        center = Offset(width * 0.62f, height * 0.22f)
    )
    drawCircle(
        color = decoration.copy(alpha = 0.08f),
        radius = side * 0.04f,
        center = Offset(width * 0.58f, height * 0.30f)
    )
}

private fun DrawScope.drawKitchenBackdrop(palette: ZakiRoomPalette, decoration: Color) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val floorTop = height * 0.84f
    val splashTop = height * 0.28f
    val counterTop = height * 0.58f
    drawRect(
        color = palette.trim.copy(alpha = 0.42f),
        topLeft = Offset(0f, splashTop),
        size = Size(width, counterTop - splashTop)
    )
    val tile = side * 0.085f
    var x = 0f
    while (x <= width) {
        drawLine(
            color = palette.shade.copy(alpha = 0.16f),
            start = Offset(x, splashTop),
            end = Offset(x, counterTop),
            strokeWidth = 1.2f
        )
        x += tile
    }
    var y = splashTop
    while (y <= counterTop) {
        drawLine(
            color = palette.shade.copy(alpha = 0.16f),
            start = Offset(0f, y),
            end = Offset(width, y),
            strokeWidth = 1.2f
        )
        y += tile
    }
    drawRect(
        color = palette.floor.copy(alpha = 0.92f),
        topLeft = Offset(0f, floorTop),
        size = Size(width, height - floorTop)
    )
    val floorTile = side * 0.14f
    var tileX = 0f
    while (tileX <= width) {
        drawLine(
            color = palette.shade.copy(alpha = 0.2f),
            start = Offset(tileX, floorTop),
            end = Offset(tileX, height),
            strokeWidth = 1f
        )
        tileX += floorTile
    }
    val tileY = floorTop + floorTile * 0.75f
    if (tileY < height) {
        drawLine(
            color = palette.shade.copy(alpha = 0.2f),
            start = Offset(0f, tileY),
            end = Offset(width, tileY),
            strokeWidth = 1f
        )
    }
    drawRect(
        color = decoration.copy(alpha = 0.08f),
        topLeft = Offset(0f, floorTop),
        size = Size(width, side * 0.02f)
    )
}

private fun DrawScope.drawBathroomBackdrop(palette: ZakiRoomPalette, decoration: Color) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val floorTop = height * 0.78f
    val tileWidth = side * 0.11f
    val tileHeight = side * 0.085f
    var column = 0
    var x = 0f
    while (x <= width) {
        drawLine(
            color = palette.trim.copy(alpha = 0.55f),
            start = Offset(x, 0f),
            end = Offset(x, floorTop),
            strokeWidth = 1.2f
        )
        if (column % 2 == 0) {
            drawRect(
                color = palette.trim.copy(alpha = 0.12f),
                topLeft = Offset(x, 0f),
                size = Size(tileWidth, floorTop)
            )
        }
        x += tileWidth
        column += 1
    }
    var row = 0
    var y = 0f
    while (y <= floorTop) {
        drawLine(
            color = palette.trim.copy(alpha = 0.5f),
            start = Offset(0f, y),
            end = Offset(width, y),
            strokeWidth = 1.2f
        )
        if (row % 2 == 1) {
            drawRect(
                color = palette.water.copy(alpha = 0.08f),
                topLeft = Offset(0f, y),
                size = Size(width, tileHeight)
            )
        }
        y += tileHeight
        row += 1
    }
    drawRect(
        color = palette.floor.copy(alpha = 0.94f),
        topLeft = Offset(0f, floorTop),
        size = Size(width, height - floorTop)
    )
    val floorTile = side * 0.13f
    var tileX = 0f
    var checker = 0
    while (tileX < width) {
        if (checker % 2 == 0) {
            drawRect(
                color = palette.shade.copy(alpha = 0.10f),
                topLeft = Offset(tileX, floorTop),
                size = Size(floorTile, floorTile * 0.7f)
            )
        }
        tileX += floorTile
        checker += 1
    }
    drawLine(
        color = decoration.copy(alpha = 0.12f),
        start = Offset(0f, floorTop),
        end = Offset(width, floorTop),
        strokeWidth = 2f
    )
    drawOval(
        color = palette.accent.copy(alpha = 0.35f),
        topLeft = Offset(width * 0.34f, floorTop + side * 0.025f),
        size = Size(width * 0.34f, side * 0.11f)
    )
}

private fun DrawScope.drawBedroomBackdrop(palette: ZakiRoomPalette, decoration: Color, accent: Color, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val floorTop = height * 0.78f
    drawBedroomNightBase(
        palette = palette,
        accent = accent,
        phase = phase,
        floorTop = floorTop
    )
    drawBedroomMoonlight(
        accent = accent,
        floorTop = floorTop
    )
    drawRect(
        color = decoration.copy(alpha = 0.03f),
        topLeft = Offset(0f, 0f),
        size = Size(width, height)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawBedroomNightBase(palette: ZakiRoomPalette, accent: Color, phase: Float, floorTop: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(ZakiRoomNightSoft.copy(alpha = 0.45f), palette.gradientStart.copy(alpha = 0.1f)),
            startY = 0f,
            endY = floorTop
        ),
        size = Size(width, floorTop)
    )
    val wallpaperStars = listOf(
        Offset(0.10f, 0.16f),
        Offset(0.24f, 0.10f),
        Offset(0.44f, 0.20f),
        Offset(0.54f, 0.08f),
        Offset(0.48f, 0.42f),
        Offset(0.14f, 0.40f)
    )
    wallpaperStars.forEachIndexed { index, position ->
        val twinkle = 0.45f + 0.35f * sineWave(phase, offset = index * 0.17f, cycles = 2f)
        drawCircle(
            color = accent.copy(alpha = twinkle.coerceIn(0.15f, 0.85f)),
            radius = side * if (index % 2 == 0) 0.013f else 0.009f,
            center = Offset(width * position.x, height * position.y)
        )
    }
    drawRect(
        color = palette.floor.copy(alpha = 0.94f),
        topLeft = Offset(0f, floorTop),
        size = Size(width, height - floorTop)
    )
    for (index in 1..3) {
        val plankY = floorTop + (height - floorTop) * index / 4f
        drawLine(
            color = palette.shade.copy(alpha = 0.35f),
            start = Offset(0f, plankY),
            end = Offset(width, plankY),
            strokeWidth = 1f
        )
    }
    drawOval(
        color = palette.accent.copy(alpha = 0.28f),
        topLeft = Offset(width * 0.28f, floorTop + side * 0.025f),
        size = Size(width * 0.44f, side * 0.12f)
    )
    drawOval(
        color = ZakiSparkleCream.copy(alpha = 0.24f),
        topLeft = Offset(width * 0.31f, floorTop + side * 0.04f),
        size = Size(width * 0.38f, side * 0.09f),
        style = Stroke(width = 1.2f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawBedroomMoonlight(accent: Color, floorTop: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                ZakiRoomNight.copy(alpha = 0.30f),
                ZakiRoomNight.copy(alpha = 0.06f),
                ZakiRoomNight.copy(alpha = 0.18f)
            ),
            startY = 0f,
            endY = height
        ),
        size = Size(width, height)
    )
    val moonBeam = Path().apply {
        moveTo(width * 0.80f, 0f)
        lineTo(width * 0.96f, 0f)
        lineTo(width * 0.66f, floorTop + side * 0.10f)
        lineTo(width * 0.40f, floorTop + side * 0.10f)
        close()
    }
    drawPath(
        path = moonBeam,
        brush = Brush.verticalGradient(
            colors = listOf(ZakiSparkleCream.copy(alpha = 0.16f), ZakiSparkleCream.copy(alpha = 0.02f)),
            startY = 0f,
            endY = floorTop + side * 0.10f
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.20f), accent.copy(alpha = 0f)),
            center = Offset(width * 0.86f, height * 0.16f),
            radius = side * 0.20f
        ),
        radius = side * 0.20f,
        center = Offset(width * 0.86f, height * 0.16f)
    )
    drawCircle(
        color = ZakiSparkleCream.copy(alpha = 0.72f),
        radius = side * 0.036f,
        center = Offset(width * 0.86f, height * 0.16f)
    )
    drawCircle(
        color = ZakiRoomNightSoft.copy(alpha = 0.86f),
        radius = side * 0.030f,
        center = Offset(width * 0.875f, height * 0.152f)
    )
}

internal fun DrawScope.drawZakiRoomFurniture(
    roomStyle: ZakiRoomStyle,
    palette: ZakiRoomPalette,
    decoration: Color,
    accent: Color,
    phase: Float
) {
    when (roomStyle) {
        ZakiRoomStyle.LIVING_ROOM -> drawLivingFurniture(palette, accent, phase)
        ZakiRoomStyle.KITCHEN -> drawKitchenFurniture(palette, accent)
        ZakiRoomStyle.BATHROOM -> drawBathroomFurniture(palette, decoration)
        ZakiRoomStyle.BEDROOM -> drawBedroomFurniture(palette, accent, phase)
    }
}

internal fun DrawScope.drawZakiRoomForeground(
    roomStyle: ZakiRoomStyle,
    palette: ZakiRoomPalette,
    accent: Color,
    phase: Float
) {
    when (roomStyle) {
        ZakiRoomStyle.LIVING_ROOM -> drawLivingEmbers(accent = accent, phase = phase)
        ZakiRoomStyle.KITCHEN -> drawKitchenSteam(palette = palette, phase = phase)
        ZakiRoomStyle.BATHROOM -> drawBathroomBubbles(palette = palette, phase = phase)
        ZakiRoomStyle.BEDROOM -> {
            drawRect(color = ZakiRoomNight.copy(alpha = 0.12f), size = size)
            drawBedroomAmbientZzz(palette = palette, phase = phase)
        }
    }
}

private fun DrawScope.drawLivingEmbers(accent: Color, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    for (index in 0 until 5) {
        val rise = (phase + index * 0.19f) % 1f
        val alpha = (1f - rise) * 0.7f
        val emberX = width * 0.85f + sineWave(phase, offset = index * 0.31f, cycles = 2f) * side * 0.03f
        val emberY = height * 0.56f - rise * height * 0.28f
        drawCircle(
            color = if (index % 2 == 0) ZakiGold.copy(alpha = alpha) else accent.copy(alpha = alpha),
            radius = side * (0.010f + (index % 3) * 0.004f),
            center = Offset(emberX, emberY)
        )
    }
}

internal fun DrawScope.drawKitchenSteam(palette: ZakiRoomPalette, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val steamOriginX = width * 0.804f
    val steamOriginY = height * 0.45f
    for (index in 0 until 4) {
        val rise = (phase * 1.4f + index * 0.27f) % 1f
        val puffX =
            steamOriginX + sineWave(phase, offset = index * 0.24f, cycles = 2f) * side * 0.028f +
                (index - 1.5f) * side * 0.02f
        val puffY = steamOriginY - rise * side * 0.17f
        val radius = side * (0.018f + rise * 0.018f)
        drawCircle(
            color = ZakiSteamWhite.copy(alpha = (1f - rise) * 0.48f),
            radius = radius,
            center = Offset(puffX, puffY)
        )
    }
    val rippleAlpha = 0.25f + 0.15f * sineWave(phase, cycles = 3f)
    drawOval(
        color = palette.water.copy(alpha = rippleAlpha),
        topLeft = Offset(steamOriginX - side * 0.045f, height * 0.50f),
        size = Size(side * 0.09f, side * 0.018f)
    )
}

private fun DrawScope.drawBathroomBubbles(palette: ZakiRoomPalette, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(palette.water.copy(alpha = 0.28f), palette.water.copy(alpha = 0f)),
            center = Offset(width * 0.76f, height * 0.70f),
            radius = side * 0.34f
        ),
        topLeft = Offset(width * 0.42f, height * 0.56f),
        size = Size(width * 0.68f, side * 0.30f)
    )
    for (index in 0 until 9) {
        val rise = (phase + index * 0.13f) % 1f
        val depth = 0.42f + (index % 4) * 0.19f
        val drift = sineWave(phase, offset = index * 0.21f, cycles = 3f)
        val bubbleX = width * (0.62f + index * 0.036f) + drift * side * 0.030f * depth
        val bubbleY = height * 0.72f - rise * height * 0.40f
        val radius = side * (0.010f + (index % 3) * 0.007f) * (0.6f + depth * 0.8f)
        if (bubbleX < width + radius) {
            drawSoapBubble3D(
                center = Offset(bubbleX.coerceAtMost(width - radius), bubbleY),
                radius = radius,
                alpha = ((1f - rise * 0.50f) * (0.55f + depth * 0.45f)).coerceIn(0.18f, 1f),
                drift = drift * depth
            )
        }
    }
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(palette.water.copy(alpha = 0.55f), palette.water.copy(alpha = 0f)),
            center = Offset(width * 0.80f, height * 0.66f),
            radius = side * 0.14f
        ),
        topLeft = Offset(width * 0.64f, height * 0.60f),
        size = Size(width * 0.30f, side * 0.07f)
    )
}

private fun DrawScope.drawBedroomAmbientZzz(palette: ZakiRoomPalette, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                ZakiRoomNight.copy(alpha = 0.32f),
                ZakiRoomNight.copy(alpha = 0.06f),
                ZakiRoomNight.copy(alpha = 0.26f)
            )
        ),
        size = Size(width, height)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.glow.copy(alpha = 0.22f), palette.glow.copy(alpha = 0f)),
            center = Offset(width * 0.24f, height * 0.36f),
            radius = side * 0.30f
        ),
        radius = side * 0.30f,
        center = Offset(width * 0.24f, height * 0.36f)
    )
    for (index in 0 until 4) {
        val drift = (phase * 0.7f + index * 0.34f) % 1f
        val depth = 0.55f + index * 0.15f
        val bob = sineWave(phase, offset = index * 0.3f, cycles = 2f) * side * 0.012f
        val alpha = 0.50f * (1f - drift * 0.62f) * (0.65f + 0.35f * sineWave(phase, offset = index * 0.3f, cycles = 2f))
        val center = Offset(
            x = width * 0.66f + drift * side * 0.12f * depth + index * side * 0.038f,
            y = height * 0.36f - drift * side * 0.12f * depth - index * side * 0.030f + bob
        )
        val glyphSize = side * (0.046f + index * 0.015f) * depth
        drawZLetter(
            center = center + Offset(glyphSize * 0.10f, glyphSize * 0.12f),
            glyphSize = glyphSize,
            color = ZakiRoomNight,
            alpha = (alpha * 0.55f).coerceIn(0.05f, 0.5f)
        )
        drawZLetter(
            center = center,
            glyphSize = glyphSize,
            color = ZakiZzzGold,
            alpha = alpha.coerceIn(0.08f, 0.72f)
        )
        drawCircle(
            color = ZakiSparkleCream.copy(alpha = alpha * 0.45f),
            radius = glyphSize * 0.12f,
            center = center + Offset(-glyphSize * 0.55f, -glyphSize * 0.42f)
        )
    }
}

internal fun DrawScope.drawBubble(center: Offset, radius: Float, alpha: Float) {
    drawCircle(
        color = ZakiBubbleShade.copy(alpha = 0.34f * alpha),
        radius = radius,
        center = center
    )
    drawCircle(
        color = ZakiBubbleShade.copy(alpha = 0.85f * alpha),
        radius = radius,
        center = center,
        style = Stroke(width = (radius * 0.16f).coerceAtLeast(1f))
    )
    drawCircle(
        color = ZakiBubbleWhite.copy(alpha = 0.92f * alpha),
        radius = radius * 0.27f,
        center = center + Offset(-radius * 0.34f, -radius * 0.36f)
    )
    drawArc(
        color = ZakiBubbleWhite.copy(alpha = 0.65f * alpha),
        startAngle = 20f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.72f, center.y - radius * 0.72f),
        size = Size(radius * 1.44f, radius * 1.44f),
        style = Stroke(width = (radius * 0.12f).coerceAtLeast(0.8f), cap = StrokeCap.Round)
    )
}

internal fun DrawScope.drawZLetter(center: Offset, glyphSize: Float, color: Color, alpha: Float) {
    val half = glyphSize * 0.5f
    val path = Path().apply {
        moveTo(center.x - half, center.y - half)
        lineTo(center.x + half, center.y - half)
        lineTo(center.x - half, center.y + half)
        lineTo(center.x + half, center.y + half)
    }
    drawPath(
        path = path,
        color = color.copy(alpha = alpha.coerceIn(0f, 1f)),
        style = Stroke(
            width = (glyphSize * 0.22f).coerceAtLeast(1f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}
