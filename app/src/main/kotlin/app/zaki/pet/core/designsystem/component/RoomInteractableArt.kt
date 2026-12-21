package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

private const val TAU = 6.2831855f

internal fun DrawScope.drawDrumPad(accent: Color, highlight: Color, hit: Float) {
    val radius = size.minDimension * 0.36f
    val center = Offset(size.width / 2f, size.height / 2f)
    drawCircle(color = highlight.copy(alpha = 0.22f), radius = radius, center = center)
    drawCircle(color = accent, radius = radius, center = center, style = Stroke(width = 2f))
    drawCircle(
        color = accent.copy(alpha = 0.35f + hit * 0.5f),
        radius = radius * (0.5f + hit * 0.4f),
        center = center
    )
}

internal fun DrawScope.drawBasketballHoop(color: Color, accent: Color, star: Color) {
    val width = size.width
    val height = size.height
    drawRoundRect(
        color = accent.copy(alpha = 0.9f),
        topLeft = Offset(width * 0.28f, height * 0.10f),
        size = Size(width * 0.44f, height * 0.38f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(width * 0.04f)
    )
    drawLine(
        color = color.copy(alpha = 0.85f),
        start = Offset(width * 0.20f, height * 0.48f),
        end = Offset(width * 0.80f, height * 0.48f),
        strokeWidth = 3.5f
    )
    drawOval(
        color = star,
        topLeft = Offset(width * 0.32f, height * 0.50f),
        size = Size(width * 0.36f, height * 0.12f),
        style = Stroke(width = 2.5f)
    )
    for (index in 0 until 3) {
        val x = width * (0.38f + index * 0.08f)
        drawLine(
            color = color.copy(alpha = 0.4f),
            start = Offset(x, height * 0.56f),
            end = Offset(x + (index - 1) * width * 0.03f, height * 0.72f),
            strokeWidth = 1.4f
        )
    }
    drawCircle(
        color = color.copy(alpha = 0.25f),
        radius = width * 0.05f,
        center = Offset(width * 0.78f, height * 0.18f)
    )
}

internal fun DrawScope.drawBasketballShot(progress: Float, accent: Color, star: Color, highlight: Color) {
    val width = size.width
    val height = size.height
    if (progress >= 1f) {
        for (index in 0 until 5) {
            val angle = index * TAU / 5f
            drawLine(
                color = star.copy(alpha = 0.8f),
                start = Offset(width * 0.5f + cos(angle) * width * 0.10f, height * 0.56f + sin(angle) * height * 0.04f),
                end = Offset(width * 0.5f + cos(angle) * width * 0.18f, height * 0.56f + sin(angle) * height * 0.08f),
                strokeWidth = 2f
            )
        }
        return
    }
    val start = Offset(width * 0.14f, height * 0.92f)
    val control = Offset(width * 0.20f, height * 0.10f)
    val end = Offset(width * 0.5f, height * 0.50f)
    val inv = 1f - progress
    val x = inv * inv * start.x + 2f * inv * progress * control.x + progress * progress * end.x
    val y = inv * inv * start.y + 2f * inv * progress * control.y + progress * progress * end.y
    drawCircle(color = accent, radius = width * 0.082f, center = Offset(x, y))
    drawLine(
        color = highlight.copy(alpha = 0.5f),
        start = Offset(x - width * 0.06f, y),
        end = Offset(x + width * 0.06f, y),
        strokeWidth = 1.4f
    )
    drawLine(
        color = highlight.copy(alpha = 0.5f),
        start = Offset(x, y - width * 0.06f),
        end = Offset(x, y + width * 0.06f),
        strokeWidth = 1.4f
    )
}

internal fun DrawScope.drawShowerIcon(color: Color) {
    val width = size.width
    val height = size.height
    drawLine(
        color = color,
        start = Offset(width * 0.20f, height * 0.10f),
        end = Offset(width * 0.20f, height * 0.32f),
        strokeWidth = width * 0.08f
    )
    drawLine(
        color = color,
        start = Offset(width * 0.20f, height * 0.30f),
        end = Offset(width * 0.62f, height * 0.30f),
        strokeWidth = width * 0.08f
    )
    drawArc(
        color = color,
        startAngle = 0f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(width * 0.42f, height * 0.32f),
        size = Size(width * 0.4f, height * 0.32f),
        style = Stroke(width = width * 0.08f)
    )
    for (index in 0 until 3) {
        val x = width * (0.48f + index * 0.14f)
        drawLine(
            color = color.copy(alpha = 0.7f),
            start = Offset(x, height * 0.68f),
            end = Offset(x - width * 0.04f, height * 0.88f),
            strokeWidth = width * 0.06f
        )
    }
}

internal fun DrawScope.drawBubble(center: Offset, radius: Float, accent: Color, highlight: Color) {
    drawCircle(color = accent.copy(alpha = 0.16f), radius = radius, center = center)
    drawCircle(
        color = accent.copy(alpha = 0.8f),
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.14f)
    )
    drawCircle(
        color = highlight.copy(alpha = 0.75f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.34f, center.y - radius * 0.36f)
    )
}

internal fun DrawScope.drawLampIcon(lit: Boolean, accent: Color, line: Color) {
    val width = size.width
    val height = size.height
    val center = Offset(width / 2f, height * 0.40f)
    if (lit) {
        drawCircle(color = accent, radius = width * 0.26f, center = center)
        for (index in 0 until 6) {
            val angle = index * TAU / 6f
            drawLine(
                color = accent,
                start = center + Offset(cos(angle), sin(angle)) * width * 0.33f,
                end = center + Offset(cos(angle), sin(angle)) * width * 0.42f,
                strokeWidth = width * 0.05f
            )
        }
    } else {
        drawCircle(
            color = line.copy(alpha = 0.5f),
            radius = width * 0.24f,
            center = center,
            style = Stroke(width = width * 0.06f)
        )
        drawCircle(color = accent.copy(alpha = 0.7f), radius = width * 0.12f, center = center)
    }
    drawRoundRect(
        color = line.copy(alpha = 0.8f),
        topLeft = Offset(width * 0.34f, height * 0.68f),
        size = Size(width * 0.32f, height * 0.12f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(width * 0.04f)
    )
}

internal fun DrawScope.drawSleepZzz(phase: Float, accent: Color, star: Color) {
    for (index in 0 until 3) {
        val local = (phase + index * 0.33f) % 1f
        val alpha = (1f - local) * 0.85f
        val scale = 0.55f + local * 0.55f
        val center = Offset(size.width * (0.28f + local * 0.34f), size.height * (0.78f - local * 0.62f))
        val z = Path().apply {
            val half = size.width * 0.18f * scale
            moveTo(center.x - half, center.y - half)
            lineTo(center.x + half, center.y - half)
            lineTo(center.x - half, center.y + half)
            lineTo(center.x + half, center.y + half)
        }
        drawPath(
            z,
            color = if (index == 1) star.copy(alpha = alpha) else accent.copy(alpha = alpha),
            style = Stroke(width = size.width * 0.05f)
        )
    }
    drawCircle(
        color = star.copy(alpha = 0.75f),
        radius = size.width * 0.07f,
        center = Offset(size.width * 0.78f, size.height * 0.22f)
    )
}
