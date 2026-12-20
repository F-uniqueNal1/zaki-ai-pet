package app.zaki.pet.feature.play

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import app.zaki.pet.core.designsystem.component.MascotMood
import app.zaki.pet.core.designsystem.component.ZakiMascotOutfit
import app.zaki.pet.core.designsystem.component.ZakiMascotStage
import app.zaki.pet.core.designsystem.component.drawBody
import app.zaki.pet.core.designsystem.component.drawCheekFluff
import app.zaki.pet.core.designsystem.component.drawEars
import app.zaki.pet.core.designsystem.component.drawEyebrows
import app.zaki.pet.core.designsystem.component.drawEyes
import app.zaki.pet.core.designsystem.component.drawHead
import app.zaki.pet.core.designsystem.component.drawHeadRimLight
import app.zaki.pet.core.designsystem.component.drawMuzzle
import app.zaki.pet.core.designsystem.component.drawNeckAmbientOcclusion
import app.zaki.pet.core.designsystem.component.drawNoseAndMouth
import app.zaki.pet.core.designsystem.component.drawOutfit
import app.zaki.pet.core.designsystem.theme.ZakiCreamLight
import app.zaki.pet.core.designsystem.theme.ZakiExtendedColors
import app.zaki.pet.core.designsystem.theme.ZakiLeaf
import app.zaki.pet.core.designsystem.theme.ZakiSparkleCream
import app.zaki.pet.feature.play.domain.DashEntity
import app.zaki.pet.feature.play.domain.DashEntityType
import app.zaki.pet.feature.play.domain.DashLane
import app.zaki.pet.feature.play.domain.DashObstacleType
import app.zaki.pet.feature.play.domain.DashPhase
import app.zaki.pet.feature.play.domain.TreatDashEngine
import app.zaki.pet.feature.play.domain.TreatDashState
import app.zaki.pet.feature.play.domain.TreatKind
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private const val HORIZON_FRACTION = 0.30f
private const val PLAYER_LINE_FRACTION = 0.84f
private const val PERSPECTIVE_POWER = 1.45f
private const val ENTITY_RADIUS_FRACTION = 0.055f
private const val MASCOT_DESIGN_SIZE = 108f

@Suppress("MagicNumber")
internal fun DrawScope.dashProjectPoint(lane: DashLane, z: Float): Offset {
    val depth = (1f - z.coerceIn(0f, 1f)).pow(PERSPECTIVE_POWER)
    val horizonY = size.height * HORIZON_FRACTION
    val playerY = size.height * PLAYER_LINE_FRACTION
    val spread = 0.16f + 0.84f * depth
    val x = size.width * (0.5f + (lane.centerFraction - 0.5f) * spread)
    val y = horizonY + (playerY - horizonY) * depth
    return Offset(x, y)
}

@Suppress("MagicNumber")
internal fun DrawScope.dashProjectScale(z: Float): Float {
    val depth = (1f - z.coerceIn(0f, 1f)).pow(PERSPECTIVE_POWER)
    return 0.22f + 0.78f * depth
}

@Suppress("MagicNumber")
internal fun DrawScope.drawDashBackdrop(
    colorScheme: ColorScheme,
    extendedColors: ZakiExtendedColors,
    worldPhase: Float,
    laneFraction: Float
) {
    val horizonY = size.height * HORIZON_FRACTION
    drawDashSky(colorScheme = colorScheme, extendedColors = extendedColors, laneFraction = laneFraction)
    drawDashDunes(colorScheme = colorScheme, horizonY = horizonY, laneFraction = laneFraction)
    drawDashTrack(colorScheme = colorScheme, horizonY = horizonY, worldPhase = worldPhase)
    drawDashHorizonGlow(colorScheme = colorScheme, horizonY = horizonY)
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashSky(colorScheme: ColorScheme, extendedColors: ZakiExtendedColors, laneFraction: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val parX = (laneFraction - 0.5f) * width * 0.05f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                colorScheme.primaryContainer,
                colorScheme.secondaryContainer.copy(alpha = 0.92f),
                colorScheme.surfaceContainerLow
            ),
            startY = 0f,
            endY = height
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(extendedColors.star.copy(alpha = 0.55f), extendedColors.star.copy(alpha = 0f)),
            center = Offset(width * 0.76f - parX * 0.4f, height * 0.14f),
            radius = side * 0.34f
        ),
        radius = side * 0.34f,
        center = Offset(width * 0.76f - parX * 0.4f, height * 0.14f)
    )
    drawCircle(
        color = extendedColors.star.copy(alpha = 0.90f),
        radius = side * 0.060f,
        center = Offset(width * 0.78f - parX * 0.4f, height * 0.13f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashDunes(colorScheme: ColorScheme, horizonY: Float, laneFraction: Float) {
    val width = size.width
    val side = minOf(width, size.height)
    val parX = (laneFraction - 0.5f) * width * 0.05f
    val duneBack = Path().apply {
        moveTo(0f, horizonY + side * 0.02f)
        quadraticTo(width * 0.20f - parX, horizonY - side * 0.12f, width * 0.42f, horizonY + side * 0.015f)
        quadraticTo(width * 0.66f - parX, horizonY - side * 0.10f, width, horizonY + side * 0.025f)
        lineTo(width, horizonY + side * 0.09f)
        lineTo(0f, horizonY + side * 0.09f)
        close()
    }
    drawPath(duneBack, colorScheme.primary.copy(alpha = 0.30f))
    val duneFront = Path().apply {
        moveTo(0f, horizonY + side * 0.05f)
        quadraticTo(width * 0.30f + parX, horizonY - side * 0.05f, width * 0.60f, horizonY + side * 0.055f)
        quadraticTo(width * 0.82f + parX, horizonY - side * 0.035f, width, horizonY + side * 0.045f)
        lineTo(width, horizonY + side * 0.12f)
        lineTo(0f, horizonY + side * 0.12f)
        close()
    }
    drawPath(duneFront, colorScheme.primary.copy(alpha = 0.20f))
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashTrack(colorScheme: ColorScheme, horizonY: Float, worldPhase: Float) {
    val width = size.width
    val height = size.height
    val farHalf = width * 0.075f
    val nearHalf = width * 0.48f
    val track = Path().apply {
        moveTo(width * 0.5f - farHalf, horizonY)
        lineTo(width * 0.5f + farHalf, horizonY)
        lineTo(width * 0.5f + nearHalf, height)
        lineTo(width * 0.5f - nearHalf, height)
        close()
    }
    drawPath(
        path = track,
        brush = Brush.verticalGradient(
            colors = listOf(
                colorScheme.surfaceVariant.copy(alpha = 0.75f),
                colorScheme.primary.copy(alpha = 0.26f),
                colorScheme.surfaceContainerHigh
            ),
            startY = horizonY,
            endY = height
        )
    )
    for (sideSign in listOf(-1f, 1f)) {
        drawLine(
            color = colorScheme.onSurface.copy(alpha = 0.20f),
            start = Offset(width * 0.5f + sideSign * farHalf, horizonY),
            end = Offset(width * 0.5f + sideSign * nearHalf, height),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
    }
    for (divider in listOf(0.37f, 0.63f)) {
        drawLine(
            color = colorScheme.onSurface.copy(alpha = 0.24f),
            start = Offset(width * 0.5f, horizonY),
            end = Offset(width * divider, height),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
    }
    for (index in 0 until 8) {
        val raw = (index / 8f + 1f - worldPhase % 1f) % 1f
        val depth = (1f - raw).coerceIn(0f, 1f).pow(PERSPECTIVE_POWER)
        val y = horizonY + (height - horizonY) * depth
        val half = farHalf + (nearHalf - farHalf) * depth
        drawLine(
            color = colorScheme.onSurface.copy(alpha = 0.07f + 0.16f * depth),
            start = Offset(width * 0.5f - half, y),
            end = Offset(width * 0.5f + half, y),
            strokeWidth = 1f + 2.2f * depth,
            cap = StrokeCap.Round
        )
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashHorizonGlow(colorScheme: ColorScheme, horizonY: Float) {
    val width = size.width
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(ZakiSparkleCream.copy(alpha = 0.30f), ZakiSparkleCream.copy(alpha = 0f)),
            center = Offset(width * 0.5f, horizonY),
            radius = width * 0.32f
        ),
        radius = width * 0.32f,
        center = Offset(width * 0.5f, horizonY)
    )
    drawLine(
        color = colorScheme.onSurface.copy(alpha = 0.18f),
        start = Offset(0f, horizonY),
        end = Offset(width, horizonY),
        strokeWidth = 2f
    )
}

@Suppress("MagicNumber")
internal fun DrawScope.drawDashEntity(
    entity: DashEntity,
    elapsedMillis: Long,
    extendedColors: ZakiExtendedColors,
    colorScheme: ColorScheme
) {
    val ground = dashProjectPoint(entity.lane, entity.z)
    val scale = dashProjectScale(entity.z)
    val radius = size.minDimension * ENTITY_RADIUS_FRACTION * scale
    val hover = radius * 0.55f
    val shadowAlpha = (0.22f * scale).coerceIn(0.04f, 0.24f)
    drawOval(
        color = colorScheme.onSurface.copy(alpha = shadowAlpha),
        topLeft = Offset(ground.x - radius * 0.95f, ground.y - radius * 0.22f),
        size = Size(radius * 1.9f, radius * 0.44f)
    )
    when (entity.type) {
        DashEntityType.TREAT -> drawDashTreat3D(
            kind = entity.treatKind ?: TreatKind.BERRY,
            center = Offset(ground.x, ground.y - hover),
            radius = radius,
            extendedColors = extendedColors,
            colorScheme = colorScheme
        )
        DashEntityType.COIN -> drawDashCoin3D(
            center = Offset(ground.x, ground.y - hover),
            radius = radius * 0.92f,
            spinSeed = elapsedMillis * 0.012f + entity.id,
            extendedColors = extendedColors,
            colorScheme = colorScheme
        )
        DashEntityType.OBSTACLE -> if (entity.obstacleType == DashObstacleType.HIGH) {
            drawDashHighObstacle3D(
                ground = ground,
                radius = radius,
                colorScheme = colorScheme,
                extendedColors = extendedColors
            )
        } else {
            drawDashLowObstacle3D(
                ground = ground,
                radius = radius,
                colorScheme = colorScheme,
                extendedColors = extendedColors
            )
        }
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashTreat3D(
    kind: TreatKind,
    center: Offset,
    radius: Float,
    extendedColors: ZakiExtendedColors,
    colorScheme: ColorScheme
) {
    val base = when (kind) {
        TreatKind.BERRY -> extendedColors.treatBerry
        TreatKind.CRICKET -> extendedColors.treatCricket
        TreatKind.FIG -> extendedColors.treatFig
        TreatKind.POMEGRANATE -> extendedColors.treatPomegranate
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                ZakiCreamLight.copy(alpha = 0.92f),
                base,
                base.copy(alpha = 0.78f)
            ),
            center = center + Offset(-radius * 0.36f, -radius * 0.40f),
            radius = radius * 1.65f
        ),
        radius = radius,
        center = center
    )
    drawArc(
        color = colorScheme.onSurface.copy(alpha = 0.20f),
        startAngle = 18f,
        sweepAngle = 126f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.80f, center.y - radius * 0.82f),
        size = Size(radius * 1.60f, radius * 1.64f),
        style = Stroke(width = (radius * 0.18f).coerceAtLeast(1f), cap = StrokeCap.Round)
    )
    drawCircle(
        color = ZakiCreamLight.copy(alpha = 0.72f),
        radius = radius * 0.22f,
        center = center + Offset(-radius * 0.34f, -radius * 0.38f)
    )
    drawTreatAccent(
        kind = kind,
        center = center,
        radius = radius,
        colorScheme = colorScheme,
        extendedColors = extendedColors
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawTreatAccent(
    kind: TreatKind,
    center: Offset,
    radius: Float,
    colorScheme: ColorScheme,
    extendedColors: ZakiExtendedColors
) {
    val stroke = (radius * 0.12f).coerceAtLeast(1f)
    when (kind) {
        TreatKind.BERRY -> drawBerryAccent(center, radius, stroke)
        TreatKind.CRICKET -> drawCricketAccent(center, radius, stroke, colorScheme)
        TreatKind.FIG -> drawFigAccent(center, radius, stroke, colorScheme)
        TreatKind.POMEGRANATE -> drawPomegranateAccent(center, radius, colorScheme, extendedColors)
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawBerryAccent(center: Offset, radius: Float, stroke: Float) {
    drawOval(
        color = ZakiLeaf,
        topLeft = Offset(center.x - radius * 0.05f, center.y - radius * 1.14f),
        size = Size(radius * 0.78f, radius * 0.34f)
    )
    drawLine(
        color = ZakiLeaf.copy(alpha = 0.75f),
        start = Offset(center.x, center.y - radius * 0.92f),
        end = Offset(center.x, center.y - radius * 0.64f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawCricketAccent(center: Offset, radius: Float, stroke: Float, colorScheme: ColorScheme) {
    drawLine(
        color = colorScheme.onSurface.copy(alpha = 0.68f),
        start = Offset(center.x - radius * 0.20f, center.y - radius * 0.78f),
        end = Offset(center.x - radius * 0.58f, center.y - radius * 1.26f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = colorScheme.onSurface.copy(alpha = 0.68f),
        start = Offset(center.x + radius * 0.20f, center.y - radius * 0.78f),
        end = Offset(center.x + radius * 0.58f, center.y - radius * 1.26f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = colorScheme.surface,
        radius = radius * 0.16f,
        center = Offset(center.x - radius * 0.24f, center.y - radius * 0.20f)
    )
    drawCircle(
        color = colorScheme.surface,
        radius = radius * 0.16f,
        center = Offset(center.x + radius * 0.24f, center.y - radius * 0.20f)
    )
    drawCircle(
        color = colorScheme.onSurface,
        radius = radius * 0.08f,
        center = Offset(center.x - radius * 0.24f, center.y - radius * 0.20f)
    )
    drawCircle(
        color = colorScheme.onSurface,
        radius = radius * 0.08f,
        center = Offset(center.x + radius * 0.24f, center.y - radius * 0.20f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawFigAccent(center: Offset, radius: Float, stroke: Float, colorScheme: ColorScheme) {
    drawLine(
        color = ZakiLeaf,
        start = Offset(center.x, center.y - radius * 0.88f),
        end = Offset(center.x + radius * 0.30f, center.y - radius * 1.20f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = colorScheme.surface.copy(alpha = 0.52f),
        radius = radius * 0.13f,
        center = center + Offset(-radius * 0.20f, radius * 0.26f)
    )
    drawCircle(
        color = colorScheme.surface.copy(alpha = 0.52f),
        radius = radius * 0.13f,
        center = center + Offset(radius * 0.26f, radius * 0.12f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawPomegranateAccent(
    center: Offset,
    radius: Float,
    colorScheme: ColorScheme,
    extendedColors: ZakiExtendedColors
) {
    val crown = Path().apply {
        moveTo(center.x - radius * 0.34f, center.y - radius * 0.78f)
        lineTo(center.x - radius * 0.42f, center.y - radius * 1.16f)
        lineTo(center.x - radius * 0.08f, center.y - radius * 0.90f)
        lineTo(center.x + radius * 0.10f, center.y - radius * 1.20f)
        lineTo(center.x + radius * 0.24f, center.y - radius * 0.90f)
        lineTo(center.x + radius * 0.44f, center.y - radius * 1.12f)
        lineTo(center.x + radius * 0.34f, center.y - radius * 0.76f)
        close()
    }
    drawPath(crown, extendedColors.treatPomegranate)
    drawCircle(
        color = colorScheme.surface.copy(alpha = 0.55f),
        radius = radius * 0.12f,
        center = center + Offset(radius * 0.14f, radius * 0.30f)
    )
    drawCircle(
        color = colorScheme.surface.copy(alpha = 0.55f),
        radius = radius * 0.12f,
        center = center + Offset(-radius * 0.20f, radius * 0.12f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashCoin3D(
    center: Offset,
    radius: Float,
    spinSeed: Float,
    extendedColors: ZakiExtendedColors,
    colorScheme: ColorScheme
) {
    val spin = 0.34f + 0.66f * abs(cos(spinSeed))
    val halfWidth = radius * spin
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                ZakiCreamLight.copy(alpha = 0.95f),
                extendedColors.coin,
                extendedColors.onCoin.copy(alpha = 0.88f)
            ),
            center = center + Offset(-halfWidth * 0.32f, -radius * 0.36f),
            radius = radius * 1.55f
        ),
        topLeft = Offset(center.x - halfWidth, center.y - radius),
        size = Size(halfWidth * 2f, radius * 2f)
    )
    drawOval(
        color = extendedColors.onCoin.copy(alpha = 0.55f),
        topLeft = Offset(center.x - halfWidth * 0.72f, center.y - radius * 0.72f),
        size = Size(halfWidth * 1.44f, radius * 1.44f),
        style = Stroke(width = (radius * 0.12f).coerceAtLeast(1f))
    )
    drawOval(
        color = extendedColors.coin.copy(alpha = 0.85f),
        topLeft = Offset(center.x - halfWidth * 0.42f, center.y - radius * 0.42f),
        size = Size(halfWidth * 0.84f, radius * 0.84f)
    )
    drawOval(
        color = ZakiCreamLight.copy(alpha = 0.72f),
        topLeft = Offset(center.x - halfWidth * 0.58f, center.y - radius * 0.72f),
        size = Size(halfWidth * 0.36f, radius * 0.30f)
    )
    drawCircle(
        color = colorScheme.surface.copy(alpha = 0.35f),
        radius = radius * 0.06f,
        center = center + Offset(-halfWidth * 0.18f, radius * 0.96f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashLowObstacle3D(
    ground: Offset,
    radius: Float,
    colorScheme: ColorScheme,
    extendedColors: ZakiExtendedColors
) {
    val width = radius * 2.3f
    val height = radius * 1.55f
    val topLeft = Offset(ground.x - width / 2f, ground.y - height)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(extendedColors.success, ZakiLeaf, extendedColors.success.copy(alpha = 0.72f)),
            startY = ground.y - height,
            endY = ground.y
        ),
        topLeft = topLeft,
        size = Size(width, height),
        cornerRadius = CornerRadius(radius * 0.62f, radius * 0.62f)
    )
    drawRoundRect(
        color = colorScheme.onSurface.copy(alpha = 0.24f),
        topLeft = topLeft,
        size = Size(width, height),
        cornerRadius = CornerRadius(radius * 0.62f, radius * 0.62f),
        style = Stroke(width = (radius * 0.10f).coerceAtLeast(1f))
    )
    drawLine(
        color = ZakiCreamLight.copy(alpha = 0.55f),
        start = Offset(ground.x - width * 0.26f, ground.y - height * 0.84f),
        end = Offset(ground.x - width * 0.26f, ground.y - height * 0.30f),
        strokeWidth = radius * 0.16f,
        cap = StrokeCap.Round
    )
    for (index in 0 until 4) {
        val spineX = ground.x - width * 0.30f + index * width * 0.20f
        drawLine(
            color = colorScheme.surface.copy(alpha = 0.72f),
            start = Offset(spineX, ground.y - height * 0.70f),
            end = Offset(spineX + radius * 0.10f, ground.y - height * 0.80f),
            strokeWidth = (radius * 0.07f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
    }
    drawOval(
        color = colorScheme.onSurface.copy(alpha = 0.14f),
        topLeft = Offset(ground.x - width * 0.56f, ground.y - radius * 0.20f),
        size = Size(width * 1.12f, radius * 0.42f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashHighObstacle3D(
    ground: Offset,
    radius: Float,
    colorScheme: ColorScheme,
    extendedColors: ZakiExtendedColors
) {
    val barWidth = radius * 3.1f
    val barHeight = radius * 0.72f
    val barY = ground.y - radius * 3.05f
    val topLeft = Offset(ground.x - barWidth / 2f, barY)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(colorScheme.error, extendedColors.star, colorScheme.error.copy(alpha = 0.80f)),
            startY = barY,
            endY = barY + barHeight
        ),
        topLeft = topLeft,
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(barHeight * 0.45f, barHeight * 0.45f)
    )
    for (index in 0 until 4) {
        val stripeX = topLeft.x + barWidth * (0.14f + index * 0.24f)
        drawLine(
            color = colorScheme.surface.copy(alpha = 0.78f),
            start = Offset(stripeX, barY + barHeight * 0.16f),
            end = Offset(stripeX + barHeight * 0.38f, barY + barHeight * 0.84f),
            strokeWidth = (barHeight * 0.22f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
    }
    drawRoundRect(
        color = colorScheme.onSurface.copy(alpha = 0.30f),
        topLeft = topLeft,
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(barHeight * 0.45f, barHeight * 0.45f),
        style = Stroke(width = (radius * 0.09f).coerceAtLeast(1f))
    )
    drawLine(
        color = ZakiCreamLight.copy(alpha = 0.55f),
        start = Offset(topLeft.x + barWidth * 0.12f, barY + barHeight * 0.20f),
        end = Offset(topLeft.x + barWidth * 0.52f, barY + barHeight * 0.20f),
        strokeWidth = barHeight * 0.14f,
        cap = StrokeCap.Round
    )
    for (sideSign in listOf(-1f, 1f)) {
        val postX = ground.x + sideSign * barWidth * 0.50f
        drawLine(
            color = colorScheme.onSurface.copy(alpha = 0.24f),
            start = Offset(postX, barY + barHeight * 0.4f),
            end = Offset(postX, ground.y),
            strokeWidth = (radius * 0.11f).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
    }
    drawOval(
        color = colorScheme.onSurface.copy(alpha = 0.10f),
        topLeft = Offset(ground.x - barWidth * 0.46f, ground.y - radius * 0.16f),
        size = Size(barWidth * 0.92f, radius * 0.34f)
    )
}

private data class DashPose(
    val jumpLift: Float,
    val bob: Float,
    val ducking: Boolean,
    val mouthOpen: Float,
    val mood: MascotMood,
    val blink: Float,
    val tilt: Float,
    val scaleX: Float,
    val scaleY: Float
)

@Suppress("MagicNumber")
private fun DrawScope.resolveDashPose(state: TreatDashState, laneFraction: Float): DashPose {
    val height = size.height
    val jumpProgress = if (state.jumpRemainingMillis > 0L) {
        1f - state.jumpRemainingMillis.toFloat() / TreatDashEngine.JUMP_DURATION_MILLIS.toFloat()
    } else {
        0f
    }
    val ducking = state.isDucking
    val running = state.phase == DashPhase.PLAYING && !state.isJumping && !ducking
    return DashPose(
        jumpLift = sin((PI * jumpProgress).toFloat()) * height * 0.16f,
        bob = if (running) sin(state.elapsedMillis * 0.022f) * height * 0.008f else 0f,
        ducking = ducking,
        mouthOpen = resolveDashMouth(state),
        mood = resolveDashMood(state),
        blink = if (state.elapsedMillis > 0L && state.elapsedMillis % 3200L < 110L) 1f else 0f,
        tilt = (laneFraction - 0.5f) * 16f,
        scaleX = if (ducking) 1.10f else 1f,
        scaleY = if (ducking) 0.74f else 1f
    )
}

@Suppress("MagicNumber")
private fun resolveDashMouth(state: TreatDashState): Float = when {
    state.isDucking -> 0.08f
    state.isJumping -> 0.56f
    state.combo >= TreatDashState.COMBO_TIER -> 0.42f
    else -> 0.22f
}

@Suppress("MagicNumber")
private fun resolveDashMood(state: TreatDashState): MascotMood = when {
    state.isDucking -> MascotMood.CALM
    state.isJumping -> MascotMood.SURPRISED
    state.combo >= TreatDashState.COMBO_TIER -> MascotMood.CHEERFUL
    else -> MascotMood.HAPPY
}

@Suppress("MagicNumber")
internal fun DrawScope.drawDashPlayer(
    state: TreatDashState,
    laneFraction: Float,
    stage: ZakiMascotStage,
    outfit: ZakiMascotOutfit,
    colorScheme: ColorScheme,
    extendedColors: ZakiExtendedColors
) {
    val width = size.width
    val height = size.height
    val playerX = width * laneFraction
    val baseY = height * PLAYER_LINE_FRACTION
    val mascotScale = height * 0.335f / MASCOT_DESIGN_SIZE
    val pose = resolveDashPose(state = state, laneFraction = laneFraction)
    val shadowScale = 1f - (pose.jumpLift / (height * 0.16f)) * 0.34f
    val shadowRadius = width * 0.125f * (if (pose.ducking) 1.10f else 1f) * shadowScale
    drawOval(
        color = colorScheme.onSurface.copy(alpha = 0.22f - (1f - shadowScale) * 0.35f),
        topLeft = Offset(playerX - shadowRadius, baseY - shadowRadius * 0.22f),
        size = Size(shadowRadius * 2f, shadowRadius * 0.42f)
    )
    withTransform({
        translate(left = playerX, top = baseY - pose.jumpLift + pose.bob)
        rotate(degrees = pose.tilt, pivot = Offset.Zero)
        scale(scaleX = mascotScale * pose.scaleX, scaleY = mascotScale * pose.scaleY, pivot = Offset.Zero)
        translate(left = -54f, top = -101f)
    }) {
        drawDashZakiBody(
            state = state,
            pose = pose,
            laneFraction = laneFraction,
            stage = stage,
            outfit = outfit
        )
    }
    if (state.combo >= TreatDashState.COMBO_TIER) {
        drawDashComboAura(
            playerX = playerX,
            centerY = baseY - height * 0.16f,
            radius = width * 0.18f,
            elapsedMillis = state.elapsedMillis,
            extendedColors = extendedColors
        )
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashZakiBody(
    state: TreatDashState,
    pose: DashPose,
    laneFraction: Float,
    stage: ZakiMascotStage,
    outfit: ZakiMascotOutfit
) {
    drawBody(stage = stage)
    drawNeckAmbientOcclusion()
    drawEars(
        stage = stage,
        earPerk = if (state.isJumping || pose.ducking) 0.85f else 0.34f,
        twitch = if (state.combo >= TreatDashState.COMBO_TIER) 0.55f else 0f
    )
    drawHead(stage = stage)
    drawHeadRimLight()
    drawCheekFluff()
    drawMuzzle()
    drawEyes(
        gaze = Offset((laneFraction - 0.5f) * 1.1f, if (state.isJumping) -0.35f else 0.18f),
        blink = pose.blink,
        mood = pose.mood
    )
    drawEyebrows(mood = pose.mood)
    drawNoseAndMouth(mood = pose.mood, mouthOpen = pose.mouthOpen)
    drawOutfit(outfit = outfit)
}

@Suppress("MagicNumber")
private fun DrawScope.drawDashComboAura(
    playerX: Float,
    centerY: Float,
    radius: Float,
    elapsedMillis: Long,
    extendedColors: ZakiExtendedColors
) {
    val center = Offset(playerX, centerY)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                extendedColors.star.copy(alpha = 0.16f + 0.05f * sin(elapsedMillis * 0.01f)),
                ZakiSparkleCream.copy(alpha = 0f)
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}
