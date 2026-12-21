package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import app.zaki.pet.core.designsystem.theme.ZakiBlush
import app.zaki.pet.core.designsystem.theme.ZakiGold
import app.zaki.pet.core.designsystem.theme.ZakiHeartPink
import app.zaki.pet.core.designsystem.theme.ZakiSparkleCream
import kotlin.math.cos
import kotlin.math.sin

private const val HALF = 0.5f
private const val FULL = 1f
private const val TAU = 6.2831855f

internal fun DrawScope.drawInteractionEffect(effect: ZakiRoomEffect, t: Float) {
    when (effect) {
        ZakiRoomEffect.POKE -> drawPokeInteraction(t = t)
        ZakiRoomEffect.TICKLE -> drawTickleInteraction(t = t)
        ZakiRoomEffect.PET -> drawPetInteraction(t = t)
        ZakiRoomEffect.DIZZY -> drawDizzyInteraction(t = t)
        ZakiRoomEffect.GIGGLE -> drawGiggleInteraction(t = t)
        ZakiRoomEffect.JUMP -> drawJumpInteraction(t = t)
        ZakiRoomEffect.EAR_TWITCH -> drawEarTwitchInteraction(t = t)
        ZakiRoomEffect.SWING -> drawSwingInteraction(t = t)
        ZakiRoomEffect.NONE, ZakiRoomEffect.FEED, ZakiRoomEffect.PLAY, ZakiRoomEffect.REST -> Unit
    }
}

private fun DrawScope.drawPokeInteraction(t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val center = Offset(width * HALF, height * HALF)
    val faded = (FULL - t).coerceIn(0f, FULL)
    for (index in 0 until 8) {
        val angle = index * TAU / 8f
        val distance = side * (0.12f + t * 0.28f)
        val position = center + Offset(cos(angle), sin(angle)) * distance
        drawSparkle(center = position, radius = side * 0.030f * (1f - t * HALF))
    }
    drawCircle(
        color = ZakiSparkleCream.copy(alpha = faded * HALF),
        radius = side * (0.10f + t * 0.22f),
        center = center,
        style = Stroke(width = side * 0.012f)
    )
}

private fun DrawScope.drawTickleInteraction(t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val faded = (FULL - t).coerceIn(0f, FULL)
    for (index in 0 until 4) {
        val dir = if (index % 2 == 0) -1f else 1f
        val x = width * (HALF + dir * (0.20f + index * 0.025f)) +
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

private fun DrawScope.drawPetInteraction(t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val center = Offset(width * HALF, height * HALF)
    val faded = (FULL - t).coerceIn(0f, FULL)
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

private fun DrawScope.drawDizzyInteraction(t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val faded = (FULL - t).coerceIn(0f, FULL)
    val head = Offset(width * HALF, height * 0.34f)
    for (index in 0 until 3) {
        val angle = index * TAU / 3f + t * 2.4f
        val star = head + Offset(cos(angle) * side * 0.13f, sin(angle) * side * 0.05f)
        drawSparkle(center = star, radius = side * 0.034f * (1f - t * 0.35f))
    }
    drawOval(
        color = ZakiGold.copy(alpha = faded * 0.6f),
        topLeft = Offset(head.x - side * 0.14f, head.y - side * 0.045f),
        size = Size(side * 0.28f, side * 0.09f),
        style = Stroke(width = side * 0.008f)
    )
}

private fun DrawScope.drawGiggleInteraction(t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val center = Offset(width * HALF, height * HALF)
    val faded = (FULL - t).coerceIn(0f, FULL)
    drawRisingHearts(t = t, phase = t * 2f, count = 4, baseY = height * 0.66f, spread = 0.30f)
    for (index in 0 until 3) {
        val angle = index * TAU / 3f + t * 3f
        drawSparkle(
            center = center + Offset(cos(angle) * side * 0.16f, sin(angle) * side * 0.10f),
            radius = side * 0.022f * faded
        )
    }
}

private fun DrawScope.drawJumpInteraction(t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val faded = (FULL - t).coerceIn(0f, FULL)
    for (index in 0 until 4) {
        val x = width * (0.34f + index * 0.11f)
        val lift = t * height * 0.26f
        drawLine(
            color = ZakiSparkleCream.copy(alpha = faded),
            start = Offset(x, height * 0.82f - lift),
            end = Offset(x, height * 0.72f - lift),
            strokeWidth = side * 0.012f
        )
        drawSparkle(
            center = Offset(x, height * 0.86f),
            radius = side * 0.03f * (1f - t * 0.4f)
        )
    }
}

private fun DrawScope.drawEarTwitchInteraction(t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val faded = (FULL - t).coerceIn(0f, FULL)
    for (direction in listOf(-1f, 1f)) {
        val ear = Offset(width * HALF + direction * side * 0.19f, height * 0.28f)
        for (index in 0 until 3) {
            drawArc(
                color = ZakiSparkleCream.copy(alpha = faded),
                startAngle = if (direction < 0f) 200f else 280f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(ear.x - side * (0.05f + index * 0.035f), ear.y - side * 0.06f),
                size = Size(side * (0.10f + index * 0.07f), side * (0.12f + index * 0.07f)),
                style = Stroke(width = side * 0.012f)
            )
        }
    }
}

private fun DrawScope.drawSwingInteraction(t: Float) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val center = Offset(width * HALF, height * HALF)
    val faded = (FULL - t).coerceIn(0f, FULL)
    for (direction in listOf(-1f, 1f)) {
        val baseX = width * HALF + direction * side * 0.20f
        for (index in 0 until 3) {
            val radius = side * (0.10f + index * 0.035f)
            drawArc(
                color = ZakiGold.copy(alpha = faded * (0.85f - index * 0.20f)),
                startAngle = if (direction < 0f) 140f else -40f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(baseX - radius, height * 0.44f - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = side * 0.010f)
            )
        }
    }
    for (index in 0 until 3) {
        val angle = index * TAU / 3f + t * 2.2f
        drawSparkle(
            center = center + Offset(cos(angle) * side * 0.22f, sin(angle) * side * 0.12f),
            radius = side * 0.024f * faded
        )
    }
}
