package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import app.zaki.pet.core.designsystem.theme.ZakiCreamLight
import app.zaki.pet.core.designsystem.theme.ZakiRoomGlass
import app.zaki.pet.core.designsystem.theme.ZakiRoomMetal
import app.zaki.pet.core.designsystem.theme.ZakiRoomNight
import app.zaki.pet.core.designsystem.theme.ZakiRoomNightSoft
import app.zaki.pet.core.designsystem.theme.ZakiRoomPalette
import app.zaki.pet.core.designsystem.theme.ZakiSparkleCream
import app.zaki.pet.core.designsystem.theme.ZakiZzzGold

internal fun DrawScope.drawBathroomFurniture(palette: ZakiRoomPalette, decoration: Color) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val floorTop = height * 0.78f
    drawBathroomMirror(palette = palette, width = width, height = height, side = side)
    drawBathroomVanity(palette = palette, width = width, height = height, side = side)
    drawBathroomTowel(palette = palette, width = width, height = height, side = side)
    drawBathroomTub(palette = palette, width = width, height = height, side = side, floorTop = floorTop)
    drawBathroomShowerPipe(width = width, height = height, side = side, decoration = decoration)
}

private fun DrawScope.drawBathroomMirror(palette: ZakiRoomPalette, width: Float, height: Float, side: Float) {
    val mirrorLeft = width * 0.06f
    val mirrorTop = height * 0.10f
    val mirrorWidth = side * 0.19f
    val mirrorHeight = side * 0.25f
    drawRoundRect(
        color = palette.furniture,
        topLeft = Offset(mirrorLeft - side * 0.016f, mirrorTop - side * 0.016f),
        size = Size(mirrorWidth + side * 0.032f, mirrorHeight + side * 0.032f),
        cornerRadius = CornerRadius(mirrorWidth * 0.38f, mirrorWidth * 0.38f)
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(ZakiRoomGlass, palette.water),
            start = Offset(mirrorLeft, mirrorTop),
            end = Offset(mirrorLeft + mirrorWidth, mirrorTop + mirrorHeight)
        ),
        topLeft = Offset(mirrorLeft, mirrorTop),
        size = Size(mirrorWidth, mirrorHeight),
        cornerRadius = CornerRadius(mirrorWidth * 0.36f, mirrorWidth * 0.36f)
    )
    drawLine(
        color = ZakiCreamLight.copy(alpha = 0.65f),
        start = Offset(mirrorLeft + mirrorWidth * 0.28f, mirrorTop + mirrorHeight * 0.24f),
        end = Offset(mirrorLeft + mirrorWidth * 0.52f, mirrorTop + mirrorHeight * 0.58f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = ZakiCreamLight.copy(alpha = 0.45f),
        start = Offset(mirrorLeft + mirrorWidth * 0.40f, mirrorTop + mirrorHeight * 0.20f),
        end = Offset(mirrorLeft + mirrorWidth * 0.58f, mirrorTop + mirrorHeight * 0.44f),
        strokeWidth = 1.8f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawBathroomVanity(palette: ZakiRoomPalette, width: Float, height: Float, side: Float) {
    val vanityLeft = width * 0.05f
    val vanityTop = height * 0.48f
    val vanityWidth = side * 0.27f
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(vanityLeft, vanityTop),
        size = Size(vanityWidth, height * 0.20f),
        cornerRadius = CornerRadius(side * 0.02f, side * 0.02f)
    )
    drawRoundRect(
        color = palette.trim,
        topLeft = Offset(vanityLeft - side * 0.014f, vanityTop - side * 0.022f),
        size = Size(vanityWidth + side * 0.028f, side * 0.05f),
        cornerRadius = CornerRadius(side * 0.018f, side * 0.018f)
    )
    drawOval(
        color = palette.water.copy(alpha = 0.75f),
        topLeft = Offset(vanityLeft + vanityWidth * 0.18f, vanityTop - side * 0.008f),
        size = Size(vanityWidth * 0.64f, side * 0.038f)
    )
    drawPath(
        path = Path().apply {
            moveTo(vanityLeft + vanityWidth * 0.5f, vanityTop - side * 0.01f)
            lineTo(vanityLeft + vanityWidth * 0.5f, vanityTop - side * 0.065f)
            quadraticTo(
                vanityLeft + vanityWidth * 0.52f,
                vanityTop - side * 0.085f,
                vanityLeft + vanityWidth * 0.68f,
                vanityTop - side * 0.078f
            )
        },
        color = ZakiRoomMetal,
        style = Stroke(width = side * 0.018f, cap = StrokeCap.Round)
    )
    drawLine(
        color = palette.trim,
        start = Offset(vanityLeft + side * 0.01f, vanityTop + height * 0.10f),
        end = Offset(vanityLeft + vanityWidth - side * 0.01f, vanityTop + height * 0.10f),
        strokeWidth = 1.4f
    )
}

private fun DrawScope.drawBathroomTowel(palette: ZakiRoomPalette, width: Float, height: Float, side: Float) {
    val towelBarLeft = width * 0.35f
    val towelBarTop = height * 0.22f
    drawLine(
        color = ZakiRoomMetal,
        start = Offset(towelBarLeft, towelBarTop),
        end = Offset(towelBarLeft + side * 0.15f, towelBarTop),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = palette.accent,
        topLeft = Offset(towelBarLeft + side * 0.018f, towelBarTop),
        size = Size(side * 0.11f, side * 0.17f),
        cornerRadius = CornerRadius(side * 0.02f, side * 0.02f)
    )
    drawLine(
        color = ZakiCreamLight.copy(alpha = 0.5f),
        start = Offset(towelBarLeft + side * 0.035f, towelBarTop + side * 0.10f),
        end = Offset(towelBarLeft + side * 0.11f, towelBarTop + side * 0.10f),
        strokeWidth = 1.6f
    )
}

private fun DrawScope.drawBathroomTub(
    palette: ZakiRoomPalette,
    width: Float,
    height: Float,
    side: Float,
    floorTop: Float
) {
    val tubLeft = width * 0.62f
    val tubTop = height * 0.62f
    val tubWidth = width * 0.35f
    val tubHeight = side * 0.23f
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(palette.furniture, palette.shade.copy(alpha = 0.35f)),
            startY = tubTop,
            endY = tubTop + tubHeight
        ),
        topLeft = Offset(tubLeft, tubTop),
        size = Size(tubWidth, tubHeight),
        cornerRadius = CornerRadius(side * 0.09f, side * 0.09f)
    )
    drawOval(
        color = palette.water,
        topLeft = Offset(tubLeft + tubWidth * 0.06f, tubTop + side * 0.025f),
        size = Size(tubWidth * 0.88f, side * 0.09f)
    )
    drawOval(
        color = ZakiCreamLight.copy(alpha = 0.45f),
        topLeft = Offset(tubLeft + tubWidth * 0.12f, tubTop + side * 0.03f),
        size = Size(tubWidth * 0.52f, side * 0.022f)
    )
    drawRoundRect(
        color = palette.trim,
        topLeft = Offset(tubLeft + tubWidth * 0.78f, tubTop - side * 0.09f),
        size = Size(side * 0.022f, side * 0.11f),
        cornerRadius = CornerRadius(side * 0.01f, side * 0.01f)
    )
    drawPath(
        path = Path().apply {
            moveTo(tubLeft + tubWidth * 0.79f, tubTop - side * 0.09f)
            quadraticTo(
                tubLeft + tubWidth * 0.76f,
                tubTop - side * 0.14f,
                tubLeft + tubWidth * 0.68f,
                tubTop - side * 0.115f
            )
        },
        color = ZakiRoomMetal,
        style = Stroke(width = side * 0.02f, cap = StrokeCap.Round)
    )
    drawRoundRect(
        color = palette.accent,
        topLeft = Offset(tubLeft + tubWidth * 0.14f, floorTop - side * 0.005f),
        size = Size(tubWidth * 0.72f, side * 0.04f),
        cornerRadius = CornerRadius(side * 0.015f, side * 0.015f)
    )
    drawCircle(
        palette.wood,
        radius = side * 0.018f,
        center = Offset(tubLeft + tubWidth * 0.10f, floorTop + side * 0.03f)
    )
    drawCircle(
        palette.wood,
        radius = side * 0.018f,
        center = Offset(tubLeft + tubWidth * 0.90f, floorTop + side * 0.03f)
    )
}

private fun DrawScope.drawBathroomShowerPipe(width: Float, height: Float, side: Float, decoration: Color) {
    val pipeX = width * 0.90f
    drawLine(
        color = ZakiRoomMetal,
        start = Offset(pipeX, 0f),
        end = Offset(pipeX, height * 0.13f),
        strokeWidth = side * 0.018f
    )
    drawPath(
        path = Path().apply {
            moveTo(pipeX, height * 0.13f)
            quadraticTo(pipeX, height * 0.18f, width * 0.82f, height * 0.17f)
        },
        color = ZakiRoomMetal,
        style = Stroke(width = side * 0.018f, cap = StrokeCap.Round)
    )
    drawRoundRect(
        color = ZakiRoomMetal,
        topLeft = Offset(width * 0.78f, height * 0.165f),
        size = Size(side * 0.09f, side * 0.035f),
        cornerRadius = CornerRadius(side * 0.015f, side * 0.015f)
    )
    drawCircle(
        color = decoration.copy(alpha = 0.2f),
        radius = side * 0.01f,
        center = Offset(width * 0.815f, height * 0.195f)
    )
}

internal fun DrawScope.drawBedroomFurniture(palette: ZakiRoomPalette, accent: Color, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    drawBedroomWindow(palette = palette, width = width, height = height, side = side, phase = phase)
    drawBedroomCurtains(
        palette = palette,
        winLeft = width * 0.62f,
        winTop = height * 0.08f,
        winWidth = width * 0.28f,
        winHeight = height * 0.38f,
        side = side
    )
    drawBedroomBed(palette = palette, width = width, height = height, side = side)
    drawBedroomNightstand(palette = palette, accent = accent, width = width, height = height, side = side)
}

private fun DrawScope.drawBedroomWindow(
    palette: ZakiRoomPalette,
    width: Float,
    height: Float,
    side: Float,
    phase: Float
) {
    val winLeft = width * 0.62f
    val winTop = height * 0.08f
    val winWidth = width * 0.28f
    val winHeight = height * 0.38f
    val arch = winWidth * 0.42f
    val windowPath = Path().apply {
        moveTo(winLeft, winTop + winHeight)
        lineTo(winLeft, winTop + arch)
        quadraticTo(winLeft, winTop, winLeft + winWidth / 2f, winTop - arch * 0.35f)
        quadraticTo(winLeft + winWidth, winTop, winLeft + winWidth, winTop + arch)
        lineTo(winLeft + winWidth, winTop + winHeight)
        close()
    }
    drawPath(windowPath, palette.trim)
    val skyPath = Path().apply {
        val inset = side * 0.022f
        moveTo(winLeft + inset, winTop + winHeight - inset)
        lineTo(winLeft + inset, winTop + arch)
        quadraticTo(winLeft + inset, winTop + inset, winLeft + winWidth / 2f, winTop - arch * 0.35f + inset)
        quadraticTo(winLeft + winWidth - inset, winTop + inset, winLeft + winWidth - inset, winTop + arch)
        lineTo(winLeft + winWidth - inset, winTop + winHeight - inset)
        close()
    }
    drawPath(
        path = skyPath,
        brush = Brush.verticalGradient(
            colors = listOf(ZakiRoomNight, ZakiRoomNightSoft, palette.gradientStart),
            startY = winTop - arch * 0.3f,
            endY = winTop + winHeight
        )
    )
    clipPath(skyPath) {
        drawBedroomSkyDetails(
            phase = phase,
            winLeft = winLeft,
            winTop = winTop,
            winWidth = winWidth,
            winHeight = winHeight,
            side = side,
            arch = arch
        )
    }
    drawPath(windowPath, palette.trim, style = Stroke(width = side * 0.014f, join = StrokeJoin.Round))
    drawLine(
        color = palette.trim,
        start = Offset(winLeft + winWidth / 2f, winTop - arch * 0.25f),
        end = Offset(winLeft + winWidth / 2f, winTop + winHeight),
        strokeWidth = side * 0.012f
    )
    drawLine(
        color = palette.trim,
        start = Offset(winLeft, winTop + winHeight * 0.58f),
        end = Offset(winLeft + winWidth, winTop + winHeight * 0.58f),
        strokeWidth = side * 0.012f
    )
}

private fun DrawScope.drawBedroomSkyDetails(
    phase: Float,
    winLeft: Float,
    winTop: Float,
    winWidth: Float,
    winHeight: Float,
    side: Float,
    arch: Float
) {
    val moonCenter = Offset(winLeft + winWidth * 0.68f, winTop + winHeight * 0.34f)
    val moonRadius = side * 0.042f
    drawCircle(color = ZakiZzzGold, radius = moonRadius, center = moonCenter)
    drawCircle(
        color = ZakiRoomNight,
        radius = moonRadius * 0.86f,
        center = moonCenter + Offset(-moonRadius * 0.42f, -moonRadius * 0.18f)
    )
    val stars = listOf(
        Offset(0.20f, 0.30f),
        Offset(0.34f, 0.48f),
        Offset(0.34f, 0.15f),
        Offset(0.52f, 0.60f),
        Offset(0.80f, 0.68f),
        Offset(0.18f, 0.72f)
    )
    stars.forEachIndexed { index, star ->
        val twinkle = 0.5f + 0.45f * sineWave(phase, offset = index * 0.23f, cycles = 2f)
        drawCircle(
            color = ZakiSparkleCream.copy(alpha = twinkle.coerceIn(0.2f, 0.95f)),
            radius = side * if (index % 2 == 0) 0.009f else 0.006f,
            center = Offset(
                x = winLeft + winWidth * star.x,
                y = winTop + winHeight * star.y - arch * 0.15f
            )
        )
    }
}

private fun DrawScope.drawBedroomCurtains(
    palette: ZakiRoomPalette,
    winLeft: Float,
    winTop: Float,
    winWidth: Float,
    winHeight: Float,
    side: Float
) {
    drawRoundRect(
        color = palette.furniture,
        topLeft = Offset(winLeft - side * 0.055f, winTop - side * 0.015f),
        size = Size(side * 0.065f, winHeight + side * 0.06f),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawRoundRect(
        color = palette.furniture,
        topLeft = Offset(winLeft + winWidth - side * 0.01f, winTop - side * 0.015f),
        size = Size(side * 0.065f, winHeight + side * 0.06f),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
}

private fun DrawScope.drawBedroomBed(palette: ZakiRoomPalette, width: Float, height: Float, side: Float) {
    val floorTop = height * 0.78f
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(width * 0.015f, height * 0.50f),
        size = Size(side * 0.055f, floorTop - height * 0.48f),
        cornerRadius = CornerRadius(side * 0.025f, side * 0.025f)
    )
    val bedLeft = width * 0.05f
    val bedTop = height * 0.65f
    val bedWidth = width * 0.34f
    val bedHeight = side * 0.12f
    drawRoundRect(
        color = palette.trim,
        topLeft = Offset(bedLeft, bedTop),
        size = Size(bedWidth, bedHeight),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawRoundRect(
        color = palette.furniture,
        topLeft = Offset(bedLeft + bedWidth * 0.28f, bedTop - side * 0.015f),
        size = Size(bedWidth * 0.72f, bedHeight * 0.88f),
        cornerRadius = CornerRadius(side * 0.035f, side * 0.035f)
    )
    drawRoundRect(
        color = palette.accent.copy(alpha = 0.55f),
        topLeft = Offset(bedLeft + bedWidth * 0.28f, bedTop - side * 0.015f),
        size = Size(bedWidth * 0.12f, bedHeight * 0.88f),
        cornerRadius = CornerRadius(side * 0.02f, side * 0.02f)
    )
    drawRoundRect(
        color = ZakiCreamLight,
        topLeft = Offset(bedLeft + bedWidth * 0.06f, bedTop - side * 0.035f),
        size = Size(bedWidth * 0.22f, side * 0.065f),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(bedLeft + side * 0.02f, bedTop + bedHeight),
        size = Size(side * 0.03f, side * 0.045f),
        cornerRadius = CornerRadius(side * 0.01f, side * 0.01f)
    )
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(bedLeft + bedWidth - side * 0.05f, bedTop + bedHeight),
        size = Size(side * 0.03f, side * 0.045f),
        cornerRadius = CornerRadius(side * 0.01f, side * 0.01f)
    )
}

private fun DrawScope.drawBedroomNightstand(
    palette: ZakiRoomPalette,
    accent: Color,
    width: Float,
    height: Float,
    side: Float
) {
    val standLeft = width * 0.42f
    val standTop = height * 0.66f
    val standWidth = side * 0.115f
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(standLeft, standTop),
        size = Size(standWidth, height * 0.13f),
        cornerRadius = CornerRadius(side * 0.018f, side * 0.018f)
    )
    drawCircle(
        palette.accent,
        radius = side * 0.011f,
        center = Offset(standLeft + standWidth / 2f, standTop + side * 0.055f)
    )
    drawRoundRect(
        color = ZakiRoomMetal,
        topLeft = Offset(standLeft + standWidth * 0.44f, standTop - side * 0.075f),
        size = Size(side * 0.016f, side * 0.075f),
        cornerRadius = CornerRadius(side * 0.008f, side * 0.008f)
    )
    drawPath(
        path = Path().apply {
            moveTo(standLeft + standWidth * 0.24f, standTop - side * 0.065f)
            lineTo(standLeft + standWidth * 0.76f, standTop - side * 0.065f)
            lineTo(standLeft + standWidth * 0.62f, standTop - side * 0.14f)
            lineTo(standLeft + standWidth * 0.38f, standTop - side * 0.14f)
            close()
        },
        color = palette.accent
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.glow.copy(alpha = 0.55f), palette.glow.copy(alpha = 0f)),
            center = Offset(standLeft + standWidth / 2f, standTop - side * 0.09f),
            radius = side * 0.16f
        ),
        radius = side * 0.16f,
        center = Offset(standLeft + standWidth / 2f, standTop - side * 0.09f)
    )
    drawCircle(
        color = accent.copy(alpha = 0.75f),
        radius = side * 0.01f,
        center = Offset(width * 0.58f, height * 0.14f)
    )
}
