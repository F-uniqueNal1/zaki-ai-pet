package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import app.zaki.pet.core.designsystem.theme.ZakiBlush
import app.zaki.pet.core.designsystem.theme.ZakiCreamLight
import app.zaki.pet.core.designsystem.theme.ZakiCrumbDark
import app.zaki.pet.core.designsystem.theme.ZakiCrumbLight
import app.zaki.pet.core.designsystem.theme.ZakiGold
import app.zaki.pet.core.designsystem.theme.ZakiHeartPink
import app.zaki.pet.core.designsystem.theme.ZakiLeaf
import app.zaki.pet.core.designsystem.theme.ZakiRoomPalette
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.designsystem.theme.ZakiSparkleCream
import app.zaki.pet.core.designsystem.theme.ZakiZzzGold
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private const val HALF = 0.5f
private const val FULL = 1f
private const val TAU = 6.2831855f
private const val FEED_FLIGHT_END = 0.64f
private const val DEG_TO_RAD = 0.017453292f

internal fun DrawScope.drawZakiRoomEffect(
    roomStyle: ZakiRoomStyle,
    palette: ZakiRoomPalette,
    effect: ZakiRoomEffect,
    progress: Float,
    phase: Float
) {
    if (effect == ZakiRoomEffect.NONE || progress >= FULL) return
    val t = progress.coerceIn(0f, FULL)
    when (roomStyle) {
        ZakiRoomStyle.LIVING_ROOM -> drawLivingRoomEffect(effect = effect, t = t, phase = phase)
        ZakiRoomStyle.KITCHEN -> drawKitchenRoomEffect(palette = palette, effect = effect, t = t, phase = phase)
        ZakiRoomStyle.BATHROOM -> drawBathroomRoomEffect(palette = palette, effect = effect, t = t, phase = phase)
        ZakiRoomStyle.BEDROOM -> drawBedroomRoomEffect(effect = effect, t = t, phase = phase)
    }
    if (effect == ZakiRoomEffect.POKE || effect == ZakiRoomEffect.TICKLE || effect == ZakiRoomEffect.PET) {
        drawInteractionEffect(effect = effect, t = t)
    }
}

private fun DrawScope.drawLivingRoomEffect(effect: ZakiRoomEffect, t: Float, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    when (effect) {
        ZakiRoomEffect.FEED, ZakiRoomEffect.PLAY -> {
            val start = Offset(width * 0.84f, height * 0.84f)
            val control = Offset(width * 0.66f, height * 0.22f)
            val end = mascotMouth()
            val flightT = (t / 0.72f).coerceIn(0f, FULL)
            val position = quadraticPoint(start, control, end, flightT)
            if (t < 0.80f) {
                drawTreat(
                    center = position,
                    radius = side * 0.038f * (1f - 0.3f * flightT),
                    isCookie = effect == ZakiRoomEffect.FEED
                )
            }
            val sparkleCenter = if (effect == ZakiRoomEffect.FEED) end else position
            for (index in 0 until 4) {
                val angle = index * TAU / 4f + t * 2f
                drawSparkle(
                    center = sparkleCenter + Offset(cos(angle) * side * 0.06f, sin(angle) * side * 0.06f),
                    radius = side * 0.022f * (FULL - t * 0.6f)
                )
            }
            drawRisingHearts(t = t, phase = phase, count = 2, baseY = height * 0.62f, spread = 0.24f)
        }
        ZakiRoomEffect.REST -> {
            drawSoftGlow(
                center = Offset(width * 0.5f, height * 0.56f),
                radius = side * 0.34f,
                alpha =
                (FULL - t) * 0.28f
            )
            drawRisingHearts(t = t, phase = phase, count = 4, baseY = height * 0.68f, spread = 0.34f)
            for (index in 0 until 3) {
                val local = (t * 1.15f - index * 0.12f).coerceIn(0f, FULL)
                val x =
                    width * (0.54f + index * 0.055f) + sineWave(t, offset = index * 0.24f, cycles = 2f) * side * 0.02f
                val y = height * 0.34f - local * height * 0.18f
                drawCircle(
                    color = ZakiCreamLight.copy(alpha = (1f - local) * 0.35f),
                    radius = side * (0.02f + local * 0.02f),
                    center = Offset(x, y)
                )
            }
        }
        ZakiRoomEffect.POKE, ZakiRoomEffect.TICKLE, ZakiRoomEffect.PET -> {
            drawSoftGlow(
                center = Offset(width * 0.5f, height * 0.52f),
                radius = side * 0.30f,
                alpha =
                (FULL - t) * 0.22f
            )
        }
        ZakiRoomEffect.NONE -> Unit
    }
}

private fun DrawScope.drawKitchenRoomEffect(palette: ZakiRoomPalette, effect: ZakiRoomEffect, t: Float, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    when (effect) {
        ZakiRoomEffect.FEED -> {
            drawKitchenFeeding3D(palette = palette, t = t, phase = phase)
            drawKitchenSteam(palette = palette, phase = t * 0.8f)
        }
        ZakiRoomEffect.PLAY -> {
            val start = Offset(width * 0.22f, height * 0.82f)
            val control = Offset(width * 0.42f, height * 0.20f)
            val end = Offset(width * 0.68f, height * 0.78f)
            val position = quadraticPoint(start, control, end, t)
            drawTreat(center = position, radius = side * 0.034f, isCookie = false)
            val secondStart = Offset(width * 0.78f, height * 0.82f)
            val secondControl = Offset(width * 0.56f, height * 0.24f)
            val secondEnd = Offset(width * 0.32f, height * 0.78f)
            drawTreat(
                center = quadraticPoint(secondStart, secondControl, secondEnd, t),
                radius = side * 0.028f,
                isCookie = true
            )
            drawRisingHearts(t = t, phase = phase, count = 3, baseY = height * 0.66f, spread = 0.30f)
        }
        ZakiRoomEffect.REST -> {
            drawSoftGlow(
                center = Offset(width * 0.5f, height * 0.58f),
                radius = side * 0.32f,
                alpha =
                (FULL - t) * 0.24f
            )
            for (index in 0 until 4) {
                val local = (t * 1.25f - index * 0.08f).coerceIn(0f, FULL)
                val x = width * 0.80f + sineWave(t, offset = index * 0.22f, cycles = 2f) * side * 0.04f
                val y = height * 0.44f - local * height * 0.26f
                drawCircle(
                    color = ZakiSparkleCream.copy(alpha = (1f - local) * 0.55f),
                    radius = side * (0.020f + local * 0.025f),
                    center = Offset(x, y)
                )
            }
        }
        ZakiRoomEffect.POKE, ZakiRoomEffect.TICKLE, ZakiRoomEffect.PET -> {
            drawSoftGlow(
                center = Offset(width * 0.5f, height * 0.52f),
                radius = side * 0.30f,
                alpha =
                (FULL - t) * 0.22f
            )
        }
        ZakiRoomEffect.NONE -> Unit
    }
}

private fun DrawScope.drawBathroomRoomEffect(palette: ZakiRoomPalette, effect: ZakiRoomEffect, t: Float, phase: Float) {
    val height = size.height
    when (effect) {
        ZakiRoomEffect.PLAY -> {
            drawSoapBubbles3D(t = t, phase = phase, originY = height * 0.76f, count = 12)
            drawShowerSplash3D(palette = palette, t = t)
        }
        ZakiRoomEffect.REST -> {
            drawShowerSplash3D(palette = palette, t = t)
            drawSoapBubbles3D(t = t, phase = phase, originY = height * 0.74f, count = 8)
        }
        ZakiRoomEffect.FEED -> drawSoapBubbles3D(t = t, phase = phase, originY = height * 0.74f, count = 10)
        ZakiRoomEffect.POKE, ZakiRoomEffect.TICKLE, ZakiRoomEffect.PET -> {
            drawSoapBubbles3D(t = t, phase = phase, originY = height * 0.70f, count = 7)
        }
        ZakiRoomEffect.NONE -> Unit
    }
}

private fun DrawScope.drawBedroomRoomEffect(effect: ZakiRoomEffect, t: Float, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    when (effect) {
        ZakiRoomEffect.REST -> drawBedroomSleepZzz(t = t)
        ZakiRoomEffect.PLAY -> {
            drawBedroomTwinkles(t = t, phase = phase)
            drawRisingHearts(t = t, phase = phase, count = 3, baseY = height * 0.68f, spread = 0.26f)
        }
        ZakiRoomEffect.FEED -> {
            drawBedroomTwinkles(t = t, phase = phase)
            drawSoftGlow(center = mascotMouth(), radius = side * 0.18f, alpha = (FULL - t) * 0.25f)
        }
        ZakiRoomEffect.POKE, ZakiRoomEffect.TICKLE, ZakiRoomEffect.PET -> {
            drawBedroomTwinkles(t = t, phase = phase)
            drawSoftGlow(
                center = Offset(width * 0.5f, height * 0.52f),
                radius = side * 0.28f,
                alpha =
                (FULL - t) * 0.20f
            )
        }
        ZakiRoomEffect.NONE -> Unit
    }
}

private fun DrawScope.drawKitchenFeeding3D(palette: ZakiRoomPalette, t: Float, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val mouth = mascotMouth()
    val start = Offset(width * 0.80f, height * 0.90f)
    val control = Offset(width * 0.58f, height * 0.16f)
    val flightT = (t / FEED_FLIGHT_END).coerceIn(0f, FULL)
    if (t < FEED_FLIGHT_END) {
        val position = quadraticPoint(start, control, mouth, flightT)
        val depthScale = 1f - 0.64f * flightT.pow(1.25f)
        val radius = side * 0.064f * depthScale
        val groundShadow = Offset(position.x + radius * 0.12f, position.y + radius * 1.5f)
        drawOval(
            color = ZakiCrumbDark.copy(alpha = 0.16f + 0.14f * flightT),
            topLeft = Offset(groundShadow.x - radius * 0.82f, groundShadow.y - radius * 0.20f),
            size = Size(radius * 1.64f, radius * 0.40f)
        )
        drawFeedingFood3D(
            center = position,
            radius = radius,
            rotation = flightT * 540f,
            palette = palette
        )
        for (index in 1..4) {
            val trailT = (flightT - index * 0.06f).coerceAtLeast(0f)
            val trailPos = quadraticPoint(start, control, mouth, trailT)
            val trailRadius = side * 0.016f * (1f - index * 0.18f) * depthScale
            drawCircle(
                color = ZakiCrumbLight.copy(alpha = (FULL - flightT) * 0.42f / index),
                radius = trailRadius,
                center = trailPos
            )
        }
    } else {
        val localT = ((t - FEED_FLIGHT_END) / (FULL - FEED_FLIGHT_END)).coerceIn(0f, FULL)
        val alpha = (FULL - localT * 0.88f).coerceIn(0f, FULL)
        drawOval(
            color = ZakiCrumbLight.copy(alpha = alpha * 0.24f),
            topLeft = Offset(mouth.x - side * 0.05f, mouth.y - side * 0.03f),
            size = Size(side * 0.10f, side * 0.07f)
        )
        for (index in 0 until 11) {
            val angle = (index * 33f + 12f) * DEG_TO_RAD
            val speed = 0.055f + (index % 4) * 0.022f
            val travel = side * speed * localT * 1.9f
            val arc = -side * (0.020f + (index % 3) * 0.010f) * localT
            val gravity = side * 0.145f * localT * localT
            val crumbCenter = mouth + Offset(cos(angle) * travel, arc + sin(angle) * travel * 0.55f + gravity)
            val crumbRadius = side * (0.016f - (index % 3) * 0.002f) * (1f - localT * 0.45f)
            drawCrumb3D(center = crumbCenter, radius = crumbRadius, alpha = alpha)
        }
        drawChewSparkles(
            center = mouth + Offset(0f, -side * 0.015f),
            radius = side * (0.055f + localT * 0.075f),
            alpha = (FULL - localT) * 0.85f
        )
        drawSoftGlow(
            center = mouth,
            radius = side * 0.16f,
            alpha = (FULL - localT) * 0.26f
        )
    }
    drawRisingHearts(
        t = t,
        phase = phase,
        count = 4,
        baseY = height * 0.66f,
        spread = 0.26f
    )
}

private fun DrawScope.drawSoapBubbles3D(t: Float, phase: Float, originY: Float, count: Int) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    for (index in 0 until count) {
        val delay = index * 0.035f
        val local = ((t - delay) / (FULL - delay)).coerceIn(0f, FULL)
        if (local <= 0f) continue
        val lane = (index * 0.173f) % 0.78f + 0.11f
        val drift = sineWave(phase + t, offset = index * 0.19f, cycles = 2f) * side * 0.035f
        val x = (width * lane + drift).coerceIn(side * 0.04f, width - side * 0.04f)
        val y = originY - local * height * 0.52f
        val depth = 0.42f + (index % 4) * 0.19f
        val radius = side * (0.016f + (index % 3) * 0.009f + local * 0.010f) * depth
        drawSoapBubble3D(
            center = Offset(x, y),
            radius = radius,
            alpha = ((FULL - local * 0.72f) * (0.55f + depth * 0.45f)).coerceIn(0.1f, FULL),
            drift = sineWave(phase, offset = index * 0.23f, cycles = 2f)
        )
    }
}

private fun DrawScope.drawShowerSplash3D(palette: ZakiRoomPalette, t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val headX = width * 0.815f
    val headY = height * 0.20f
    for (index in 0 until 8) {
        val local = (t * 1.35f - index * 0.032f).coerceIn(0f, FULL)
        if (local <= 0f) continue
        val depth = 0.5f + (index % 3) * 0.24f
        val dropX =
            headX + (index - 3.5f) * side * 0.026f +
                sineWave(t, offset = index * 0.11f, cycles = 2f) * side * 0.012f
        val dropY = headY + local * height * 0.64f
        drawShowerDrop3D(
            x = dropX,
            y = dropY,
            radius = side * 0.011f * depth,
            alpha = ((FULL - local) * 0.92f).coerceIn(0f, 0.92f),
            depth = depth
        )
    }
    val rippleRadius = side * (0.05f + 0.21f * t)
    drawOval(
        color = palette.water.copy(alpha = (FULL - t) * 0.24f),
        topLeft = Offset(width * 0.52f - rippleRadius * 1.2f, height * 0.82f - rippleRadius * 0.30f),
        size = Size(rippleRadius * 2.4f, rippleRadius * 0.60f)
    )
    drawShowerRipple3D(
        center = Offset(width * 0.52f, height * 0.82f),
        radius = rippleRadius,
        alpha = ((FULL - t) * 0.80f).coerceIn(0f, 0.80f)
    )
    drawShowerRipple3D(
        center = Offset(width * 0.52f, height * 0.82f),
        radius = rippleRadius * 0.62f,
        alpha = ((FULL - t) * 0.55f).coerceIn(0f, 0.55f)
    )
    for (index in 0 until 6) {
        val angle = (-0.9f + index * 0.36f) * TAU / 4f
        val splashRadius = side * t * 0.21f
        val depth = 0.55f + (index % 3) * 0.22f
        drawShowerDrop3D(
            x = width * 0.52f + cos(angle) * splashRadius,
            y = height * 0.80f + sin(angle) * splashRadius * 0.55f,
            radius = side * 0.008f * depth,
            alpha = ((FULL - t) * 0.8f).coerceIn(0f, 0.8f),
            depth = depth
        )
    }
}

private fun DrawScope.drawTreat(center: Offset, radius: Float, isCookie: Boolean) {
    if (isCookie) {
        drawCircle(color = ZakiCrumbLight, radius = radius, center = center)
        drawCircle(
            color = ZakiCrumbDark,
            radius = radius * 0.78f,
            center = center,
            style = Stroke(
                width =
                radius * 0.16f
            )
        )
        drawCircle(
            color = ZakiCrumbDark,
            radius = radius * 0.14f,
            center =
            center + Offset(-radius * 0.32f, -radius * 0.24f)
        )
        drawCircle(
            color = ZakiCrumbDark,
            radius = radius * 0.14f,
            center =
            center + Offset(radius * 0.30f, -radius * 0.10f)
        )
        drawCircle(
            color = ZakiCrumbDark,
            radius = radius * 0.14f,
            center =
            center + Offset(-radius * 0.06f, radius * 0.34f)
        )
        drawCircle(
            color = ZakiCreamLight.copy(alpha = 0.55f),
            radius = radius * 0.18f,
            center = center + Offset(-radius * 0.38f, -radius * 0.42f)
        )
    } else {
        drawCircle(color = ZakiHeartPink, radius = radius, center = center)
        drawCircle(
            color = ZakiBlush.copy(alpha = 0.8f),
            radius = radius * 0.34f,
            center = center + Offset(-radius * 0.28f, -radius * 0.30f)
        )
        val leaf = Offset(center.x + radius * 0.38f, center.y - radius * 0.92f)
        drawOval(
            color = ZakiLeaf,
            topLeft = Offset(leaf.x - radius * 0.4f, leaf.y - radius * 0.15f),
            size = Size(
                radius * 0.8f,
                radius * 0.34f
            )
        )
    }
}

private fun DrawScope.drawBedroomSleepZzz(t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    for (index in 0 until 3) {
        val local = (t * 1.30f - index * 0.20f).coerceIn(0f, FULL)
        if (local <= 0f) continue
        val center = Offset(
            x = width * 0.66f + local * width * 0.10f + index * side * 0.028f,
            y = height * 0.36f - local * height * 0.22f - index * side * 0.035f
        )
        drawZLetter(
            center = center,
            glyphSize = side * (0.052f + index * 0.018f + local * 0.018f),
            color = ZakiZzzGold,
            alpha = ((FULL - local) * 0.95f).coerceIn(0f, 1f)
        )
    }
    val glowAlpha = 0.20f * (FULL - t)
    drawSoftGlow(center = Offset(width * 0.5f, height * 0.54f), radius = side * 0.36f, alpha = glowAlpha)
}

private fun DrawScope.drawBedroomTwinkles(t: Float, phase: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val positions = listOf(
        Offset(0.20f, 0.28f),
        Offset(0.32f, 0.42f),
        Offset(0.72f, 0.26f),
        Offset(0.84f, 0.38f),
        Offset(0.16f, 0.52f),
        Offset(0.78f, 0.56f)
    )
    positions.forEachIndexed { index, position ->
        val pulse = (0.6f + 0.4f * sineWave(phase + t, offset = index * 0.17f, cycles = 2f))
        drawSparkle(
            center = Offset(width * position.x, height * position.y),
            radius = side * 0.022f * pulse * (FULL - t * 0.5f)
        )
    }
}

private fun DrawScope.drawInteractionEffect(effect: ZakiRoomEffect, t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val center = Offset(width * 0.5f, height * 0.50f)
    val faded = (FULL - t).coerceIn(0f, FULL)
    when (effect) {
        ZakiRoomEffect.POKE -> {
            for (index in 0 until 8) {
                val angle = index * TAU / 8f
                val distance = side * (0.12f + t * 0.28f)
                val position = center + Offset(cos(angle), sin(angle)) * distance
                drawSparkle(center = position, radius = side * 0.030f * (1f - t * 0.5f))
            }
            drawCircle(
                color = ZakiSparkleCream.copy(alpha = faded * 0.5f),
                radius = side * (0.10f + t * 0.22f),
                center = center,
                style = Stroke(width = side * 0.012f)
            )
        }
        ZakiRoomEffect.TICKLE -> {
            for (index in 0 until 4) {
                val dir = if (index % 2 == 0) -1f else 1f
                val x =
                    width * (0.5f + dir * (0.20f + index * 0.025f)) +
                        sineWave(t, offset = index * 0.25f, cycles = 3f) * side * 0.04f
                val y = height * 0.66f - t * height * 0.26f - index * side * 0.025f
                drawHeart(
                    center = Offset(x, y),
                    radius = side * 0.036f * (1f - t * 0.35f),
                    color = if (index % 2 == 0) ZakiHeartPink.copy(alpha = faded) else ZakiBlush.copy(alpha = faded)
                )
                drawSparkle(
                    center = Offset(width - x, y - side * 0.05f),
                    radius = side * 0.020f * faded
                )
            }
        }
        ZakiRoomEffect.PET -> {
            drawSoftGlow(center = center, radius = side * 0.30f, alpha = faded * 0.25f)
            for (index in 0 until 5) {
                val x = width * (0.28f + index * 0.11f) + sineWave(t, offset = index * 0.2f, cycles = 2f) * side * 0.03f
                val y = height * 0.62f - t * height * 0.32f - (index % 2) * side * 0.04f
                drawHeart(
                    center = Offset(x, y),
                    radius = side * 0.038f * (1f - t * 0.3f),
                    color = if (index % 2 == 0) ZakiHeartPink.copy(alpha = faded) else ZakiBlush.copy(alpha = faded)
                )
            }
        }
        ZakiRoomEffect.NONE, ZakiRoomEffect.FEED, ZakiRoomEffect.PLAY, ZakiRoomEffect.REST -> Unit
    }
}

private fun DrawScope.drawRisingHearts(t: Float, phase: Float, count: Int, baseY: Float, spread: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    for (index in 0 until count) {
        val lane = HALF + ((index - (count - 1) / 2f) * spread / count.coerceAtLeast(1)) +
            sineWave(phase + t, offset = index * 0.22f, cycles = 2f) * 0.03f
        val x = width * lane
        val y = baseY - t * height * 0.28f - (index % 2) * side * 0.03f
        val alpha = ((FULL - t) * 0.9f).coerceIn(0f, 0.9f)
        drawHeart(
            center = Offset(x, y),
            radius = side * 0.034f * (1f - t * 0.3f),
            color = if (index % 2 == 0) ZakiHeartPink.copy(alpha = alpha) else ZakiBlush.copy(alpha = alpha)
        )
    }
}

private fun DrawScope.drawSoftGlow(center: Offset, radius: Float, alpha: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(ZakiGold.copy(alpha = alpha.coerceIn(0f, 1f)), ZakiGold.copy(alpha = 0f)),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.mascotMouth(): Offset = Offset(size.width * HALF, size.height * 0.71f)

private fun quadraticPoint(start: Offset, control: Offset, end: Offset, t: Float): Offset {
    val u = FULL - t
    return start * (u * u) + control * (2f * u * t) + end * (t * t)
}
