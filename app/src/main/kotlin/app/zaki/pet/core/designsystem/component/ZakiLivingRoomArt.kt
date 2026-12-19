package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import app.zaki.pet.core.designsystem.theme.ZakiGold
import app.zaki.pet.core.designsystem.theme.ZakiLeaf
import app.zaki.pet.core.designsystem.theme.ZakiOrange
import app.zaki.pet.core.designsystem.theme.ZakiRoomGlass
import app.zaki.pet.core.designsystem.theme.ZakiRoomPalette
import app.zaki.pet.core.designsystem.theme.ZakiRoomShadow
import app.zaki.pet.core.designsystem.theme.ZakiSparkleCream

internal fun DrawScope.drawLivingFurniture(palette: ZakiRoomPalette, accent: Color, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val floorTop = height * 0.74f
    drawLivingWindow(width = width, height = height, side = side, palette = palette)
    drawLivingPicture(width = width, height = height, side = side, palette = palette)
    drawLivingFireplace(palette = palette, accent = accent, phase = phase)
    drawLivingSofa(palette = palette, floorTop = floorTop, side = side)
}

private fun DrawScope.drawLivingWindow(width: Float, height: Float, side: Float, palette: ZakiRoomPalette) {
    val windowLeft = width * 0.05f
    val windowTop = height * 0.12f
    val windowWidth = side * 0.21f
    val windowHeight = side * 0.26f
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(windowLeft - 3f, windowTop - 3f),
        size = Size(windowWidth + 6f, windowHeight + 6f),
        cornerRadius = CornerRadius(side * 0.022f, side * 0.022f)
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(ZakiRoomGlass, palette.glow),
            start = Offset(windowLeft, windowTop),
            end = Offset(windowLeft + windowWidth, windowTop + windowHeight)
        ),
        topLeft = Offset(windowLeft, windowTop),
        size = Size(windowWidth, windowHeight),
        cornerRadius = CornerRadius(side * 0.014f, side * 0.014f)
    )
    drawLine(
        color = palette.wood,
        start = Offset(windowLeft + windowWidth / 2f, windowTop),
        end = Offset(windowLeft + windowWidth / 2f, windowTop + windowHeight),
        strokeWidth = 2.4f
    )
    drawLine(
        color = palette.wood,
        start = Offset(windowLeft, windowTop + windowHeight / 2f),
        end = Offset(windowLeft + windowWidth, windowTop + windowHeight / 2f),
        strokeWidth = 2.4f
    )
    drawRoundRect(
        color = palette.accent,
        topLeft = Offset(windowLeft - windowWidth * 0.22f, windowTop - 2f),
        size = Size(windowWidth * 0.20f, windowHeight * 0.86f),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawRoundRect(
        color = palette.accent,
        topLeft = Offset(windowLeft + windowWidth * 1.02f, windowTop - 2f),
        size = Size(windowWidth * 0.20f, windowHeight * 0.86f),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawLine(
        color = palette.wood,
        start = Offset(windowLeft - windowWidth * 0.30f, windowTop - side * 0.02f),
        end = Offset(windowLeft + windowWidth * 1.30f, windowTop - side * 0.02f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawLivingPicture(width: Float, height: Float, side: Float, palette: ZakiRoomPalette) {
    val frameLeft = width * 0.36f
    val frameTop = height * 0.13f
    val frameSize = side * 0.15f
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(frameLeft, frameTop),
        size = Size(frameSize, frameSize * 0.78f),
        cornerRadius = CornerRadius(side * 0.012f, side * 0.012f)
    )
    drawRect(
        color = palette.trim,
        topLeft = Offset(frameLeft + 4f, frameTop + 4f),
        size = Size(frameSize - 8f, frameSize * 0.78f - 8f)
    )
    drawCircle(
        color = ZakiGold,
        radius = frameSize * 0.09f,
        center = Offset(frameLeft + frameSize * 0.68f, frameTop + frameSize * 0.22f)
    )
    drawPath(
        path = Path().apply {
            moveTo(frameLeft + 4f, frameTop + frameSize * 0.62f)
            quadraticTo(
                frameLeft + frameSize * 0.34f,
                frameTop + frameSize * 0.28f,
                frameLeft + frameSize * 0.58f,
                frameTop + frameSize * 0.56f
            )
            quadraticTo(
                frameLeft + frameSize * 0.78f,
                frameTop + frameSize * 0.38f,
                frameLeft + frameSize - 4f,
                frameTop + frameSize * 0.60f
            )
            lineTo(frameLeft + frameSize - 4f, frameTop + frameSize * 0.78f - 4f)
            lineTo(frameLeft + 4f, frameTop + frameSize * 0.78f - 4f)
            close()
        },
        color = ZakiLeaf
    )
}

private fun DrawScope.drawLivingFireplace(palette: ZakiRoomPalette, accent: Color, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val floorTop = height * 0.74f
    val fireWidth = side * 0.26f
    val fireLeft = width * 0.72f
    val fireTop = floorTop - side * 0.34f
    drawLivingFireplaceShell(
        palette = palette,
        fireLeft = fireLeft,
        fireWidth = fireWidth,
        fireTop = fireTop,
        floorTop = floorTop,
        side = side
    )
    val boxLeft = fireLeft + fireWidth * 0.16f
    val boxWidth = fireWidth * 0.68f
    val boxTop = fireTop + side * 0.09f
    val boxBottom = floorTop - side * 0.02f
    drawRoundRect(
        color = ZakiRoomShadow,
        topLeft = Offset(boxLeft, boxTop),
        size = Size(boxWidth, boxBottom - boxTop),
        cornerRadius = CornerRadius(side * 0.045f, side * 0.045f)
    )
    drawLivingFlames(
        boxWidth = boxWidth,
        boxTop = boxTop,
        boxBottom = boxBottom,
        fireLeft = fireLeft,
        fireWidth = fireWidth,
        side = side,
        phase = phase
    )
    drawLivingMantelAccents(
        accent = accent,
        accentFill = palette.accent,
        fireLeft = fireLeft,
        fireWidth = fireWidth,
        fireTop = fireTop,
        boxLeft = boxLeft,
        boxWidth = boxWidth,
        boxTop = boxTop,
        side = side
    )
}

private fun DrawScope.drawLivingFireplaceShell(
    palette: ZakiRoomPalette,
    fireLeft: Float,
    fireWidth: Float,
    fireTop: Float,
    floorTop: Float,
    side: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.glow.copy(alpha = 0.52f), palette.glow.copy(alpha = 0f)),
            center = Offset(fireLeft + fireWidth / 2f, floorTop - side * 0.13f),
            radius = side * 0.25f
        ),
        radius = side * 0.25f,
        center = Offset(fireLeft + fireWidth / 2f, floorTop - side * 0.13f)
    )
    drawRoundRect(
        color = palette.trim,
        topLeft = Offset(fireLeft, fireTop),
        size = Size(fireWidth, floorTop - fireTop),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(fireLeft - side * 0.025f, fireTop - side * 0.03f),
        size = Size(fireWidth + side * 0.05f, side * 0.05f),
        cornerRadius = CornerRadius(side * 0.015f, side * 0.015f)
    )
}

private fun DrawScope.drawLivingFlames(
    boxWidth: Float,
    boxTop: Float,
    boxBottom: Float,
    fireLeft: Float,
    fireWidth: Float,
    side: Float,
    phase: Float
) {
    val flicker = sineWave(phase, cycles = 4f)
    val flameBase = Offset(fireLeft + fireWidth / 2f, boxBottom - side * 0.015f)
    drawFlame(
        base = flameBase,
        flameWidth = boxWidth * 0.52f,
        flameHeight = (boxBottom - boxTop) * (0.72f + 0.08f * flicker),
        color = ZakiOrange,
        sway = sineWave(phase, offset = 0.2f, cycles = 3f) * side * 0.014f
    )
    drawFlame(
        base = flameBase + Offset(0f, -side * 0.004f),
        flameWidth = boxWidth * 0.34f,
        flameHeight = (boxBottom - boxTop) * (0.50f + 0.06f * flicker),
        color = ZakiGold,
        sway = sineWave(phase, offset = 0.45f, cycles = 3f) * side * 0.010f
    )
    drawFlame(
        base = flameBase + Offset(0f, -side * 0.002f),
        flameWidth = boxWidth * 0.18f,
        flameHeight = (boxBottom - boxTop) * 0.28f,
        color = ZakiSparkleCream,
        sway = sineWave(phase, offset = 0.65f, cycles = 4f) * side * 0.006f
    )
}

private fun DrawScope.drawLivingMantelAccents(
    accent: Color,
    accentFill: Color,
    fireLeft: Float,
    fireWidth: Float,
    fireTop: Float,
    boxLeft: Float,
    boxWidth: Float,
    boxTop: Float,
    side: Float
) {
    drawRoundRect(
        color = accentFill,
        topLeft = Offset(boxLeft - side * 0.018f, boxTop - side * 0.012f),
        size = Size(boxWidth + side * 0.036f, side * 0.03f),
        cornerRadius = CornerRadius(side * 0.012f, side * 0.012f)
    )
    drawCircle(
        color = accent.copy(alpha = 0.9f),
        radius = side * 0.012f,
        center = Offset(fireLeft + fireWidth * 0.2f, fireTop + side * 0.035f)
    )
    drawCircle(
        color = accent.copy(alpha = 0.9f),
        radius = side * 0.012f,
        center = Offset(fireLeft + fireWidth * 0.8f, fireTop + side * 0.035f)
    )
}

private fun DrawScope.drawFlame(base: Offset, flameWidth: Float, flameHeight: Float, color: Color, sway: Float) {
    val path = Path().apply {
        moveTo(base.x - flameWidth / 2f, base.y)
        quadraticTo(base.x - flameWidth * 0.55f, base.y - flameHeight * 0.45f, base.x + sway, base.y - flameHeight)
        quadraticTo(base.x + flameWidth * 0.55f, base.y - flameHeight * 0.45f, base.x + flameWidth / 2f, base.y)
        quadraticTo(base.x, base.y + flameHeight * 0.10f, base.x - flameWidth / 2f, base.y)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawLivingSofa(palette: ZakiRoomPalette, floorTop: Float, side: Float) {
    val width = size.width
    val sofaLeft = width * 0.02f
    val sofaWidth = side * 0.23f
    val backTop = floorTop - side * 0.15f
    val seatTop = floorTop - side * 0.04f
    drawRoundRect(
        color = palette.furniture,
        topLeft = Offset(sofaLeft + side * 0.02f, backTop),
        size = Size(sofaWidth - side * 0.04f, side * 0.18f),
        cornerRadius = CornerRadius(side * 0.045f, side * 0.045f)
    )
    drawRoundRect(
        color = palette.furniture.copy(alpha = 0.85f),
        topLeft = Offset(sofaLeft, seatTop),
        size = Size(sofaWidth, side * 0.11f),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawRoundRect(
        color = palette.accent.copy(alpha = 0.85f),
        topLeft = Offset(sofaLeft + sofaWidth * 0.20f, seatTop - side * 0.025f),
        size = Size(sofaWidth * 0.28f, side * 0.07f),
        cornerRadius = CornerRadius(side * 0.02f, side * 0.02f)
    )
    drawRoundRect(
        color = palette.shade.copy(alpha = 0.55f),
        topLeft = Offset(sofaLeft, seatTop - side * 0.02f),
        size = Size(sofaWidth * 0.12f, side * 0.16f),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawRoundRect(
        color = palette.shade.copy(alpha = 0.55f),
        topLeft = Offset(sofaLeft + sofaWidth * 0.88f, seatTop - side * 0.02f),
        size = Size(sofaWidth * 0.12f, side * 0.16f),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(sofaLeft + side * 0.03f, seatTop + side * 0.10f),
        size = Size(side * 0.035f, side * 0.035f),
        cornerRadius = CornerRadius(side * 0.01f, side * 0.01f)
    )
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(sofaLeft + sofaWidth - side * 0.065f, seatTop + side * 0.10f),
        size = Size(side * 0.035f, side * 0.035f),
        cornerRadius = CornerRadius(side * 0.01f, side * 0.01f)
    )
}
