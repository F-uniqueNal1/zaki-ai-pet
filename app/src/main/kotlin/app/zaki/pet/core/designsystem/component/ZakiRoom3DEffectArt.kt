package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import app.zaki.pet.core.designsystem.theme.ZakiBerry
import app.zaki.pet.core.designsystem.theme.ZakiBlush
import app.zaki.pet.core.designsystem.theme.ZakiBubbleShade
import app.zaki.pet.core.designsystem.theme.ZakiBubbleWhite
import app.zaki.pet.core.designsystem.theme.ZakiCreamLight
import app.zaki.pet.core.designsystem.theme.ZakiCrumbDark
import app.zaki.pet.core.designsystem.theme.ZakiCrumbLight
import app.zaki.pet.core.designsystem.theme.ZakiGold
import app.zaki.pet.core.designsystem.theme.ZakiHeartPink
import app.zaki.pet.core.designsystem.theme.ZakiLeaf
import app.zaki.pet.core.designsystem.theme.ZakiRoomPalette
import app.zaki.pet.core.designsystem.theme.ZakiRoomShadow
import app.zaki.pet.core.designsystem.theme.ZakiSparkleCream
import app.zaki.pet.core.designsystem.theme.ZakiWaterDeep
import app.zaki.pet.core.designsystem.theme.ZakiWaterDrop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun feedMouthOpen(progress: Float): Float {
    val t = progress.coerceIn(0f, 1f)
    return when {
        t < 0.42f -> 0.12f + (t / 0.42f) * 0.86f
        t < 0.68f -> 0.98f
        t < 0.86f -> 0.50f + 0.30f * sin(((t - 0.68f) / 0.18f) * PI).toFloat()
        else -> ((1f - t) / 0.14f * 0.34f).coerceIn(0f, 0.34f)
    }
}

internal fun DrawScope.drawFeedingFood3D(center: Offset, radius: Float, rotation: Float, palette: ZakiRoomPalette) {
    drawOval(
        color = ZakiRoomShadow.copy(alpha = 0.24f),
        topLeft = Offset(center.x - radius * 0.75f, center.y + radius * 0.55f),
        size = Size(radius * 1.5f, radius * 0.46f)
    )
    withTransform({ rotate(degrees = rotation, pivot = center) }) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ZakiBlush,
                    ZakiBerry,
                    palette.accent.copy(alpha = 0.92f)
                ),
                center = center + Offset(-radius * 0.34f, -radius * 0.38f),
                radius = radius * 1.35f
            ),
            radius = radius,
            center = center
        )
        drawOval(
            color = ZakiRoomShadow.copy(alpha = 0.24f),
            topLeft = Offset(center.x - radius * 0.62f, center.y + radius * 0.18f),
            size = Size(radius * 1.24f, radius * 0.62f)
        )
        drawCircle(
            color = ZakiCreamLight.copy(alpha = 0.62f),
            radius = radius * 0.22f,
            center = center + Offset(-radius * 0.36f, -radius * 0.40f)
        )
        drawArc(
            color = ZakiGold.copy(alpha = 0.72f),
            startAngle = 200f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.92f, center.y - radius * 0.92f),
            size = Size(radius * 1.84f, radius * 1.84f),
            style = Stroke(width = radius * 0.11f, cap = StrokeCap.Round)
        )
        val leaf = Path().apply {
            moveTo(center.x + radius * 0.18f, center.y - radius * 0.78f)
            quadraticTo(
                center.x + radius * 0.86f,
                center.y - radius * 1.12f,
                center.x + radius * 1.02f,
                center.y - radius * 0.52f
            )
            quadraticTo(
                center.x + radius * 0.52f,
                center.y - radius * 0.42f,
                center.x + radius * 0.18f,
                center.y - radius * 0.78f
            )
            close()
        }
        drawPath(leaf, ZakiLeaf)
        drawLine(
            color = ZakiLeaf.copy(alpha = 0.65f),
            start = Offset(center.x + radius * 0.32f, center.y - radius * 0.72f),
            end = Offset(center.x + radius * 0.78f, center.y - radius * 0.58f),
            strokeWidth = radius * 0.08f,
            cap = StrokeCap.Round
        )
    }
}

internal fun DrawScope.drawCrumb3D(center: Offset, radius: Float, alpha: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                ZakiCrumbLight.copy(alpha = alpha),
                ZakiCrumbDark.copy(alpha = alpha * 0.9f)
            ),
            center = center + Offset(-radius * 0.32f, -radius * 0.32f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = ZakiCreamLight.copy(alpha = alpha * 0.62f),
        radius = radius * 0.22f,
        center = center + Offset(-radius * 0.34f, -radius * 0.36f)
    )
}

internal fun DrawScope.drawSoapBubble3D(center: Offset, radius: Float, alpha: Float, drift: Float) {
    val stretched = 1f + drift * 0.16f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                ZakiBubbleWhite.copy(alpha = alpha * 0.82f),
                ZakiBubbleShade.copy(alpha = alpha * 0.42f),
                ZakiWaterDeep.copy(alpha = alpha * 0.20f)
            ),
            center = center + Offset(-radius * 0.28f, -radius * 0.34f),
            radius = radius * 1.3f
        ),
        topLeft = Offset(center.x - radius * stretched, center.y - radius),
        size = Size(radius * 2f * stretched, radius * 2f)
    )
    drawArc(
        color = ZakiBubbleWhite.copy(alpha = alpha * 0.9f),
        startAngle = 196f,
        sweepAngle = 96f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.78f),
        size = Size(radius * 1.56f, radius * 1.56f),
        style = Stroke(width = (radius * 0.10f).coerceAtLeast(0.8f), cap = StrokeCap.Round)
    )
    drawCircle(
        color = ZakiCreamLight.copy(alpha = alpha * 0.78f),
        radius = radius * 0.20f,
        center = center + Offset(-radius * 0.36f, -radius * 0.42f)
    )
    drawCircle(
        color = ZakiWaterDrop.copy(alpha = alpha * 0.28f),
        radius = radius * 0.12f,
        center = center + Offset(radius * 0.38f, radius * 0.34f)
    )
}

internal fun DrawScope.drawShowerDrop3D(x: Float, y: Float, radius: Float, alpha: Float, depth: Float) {
    val stretched = radius * (0.8f + depth * 0.9f)
    drawLine(
        color = ZakiWaterDrop.copy(alpha = alpha * 0.9f),
        start = Offset(x, y - stretched * 3.2f),
        end = Offset(x, y),
        strokeWidth = stretched * 0.9f,
        cap = StrokeCap.Round
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                ZakiCreamLight.copy(alpha = alpha * 0.82f),
                ZakiWaterDrop.copy(alpha = alpha * 0.7f),
                ZakiWaterDeep.copy(alpha = alpha * 0.8f)
            ),
            center = Offset(x - stretched * 0.2f, y - stretched * 0.2f),
            radius = stretched * 1.2f
        ),
        radius = stretched,
        center = Offset(x, y)
    )
    drawCircle(
        color = ZakiCreamLight.copy(alpha = alpha * 0.68f),
        radius = stretched * 0.22f,
        center = Offset(x - stretched * 0.28f, y - stretched * 0.30f)
    )
}

internal fun DrawScope.drawShowerRipple3D(center: Offset, radius: Float, alpha: Float) {
    drawOval(
        color = ZakiWaterDeep.copy(alpha = alpha * 0.55f),
        topLeft = Offset(center.x - radius, center.y - radius * 0.26f),
        size = Size(radius * 2f, radius * 0.52f),
        style = Stroke(width = (radius * 0.10f).coerceAtLeast(1f))
    )
    drawOval(
        color = ZakiCreamLight.copy(alpha = alpha * 0.35f),
        topLeft = Offset(center.x - radius * 0.7f, center.y - radius * 0.18f),
        size = Size(radius * 1.4f, radius * 0.36f),
        style = Stroke(width = (radius * 0.06f).coerceAtLeast(0.8f))
    )
}

internal fun DrawScope.drawChewSparkles(center: Offset, radius: Float, alpha: Float) {
    for (index in 0 until 5) {
        val angle = index * PI.toFloat() * 0.4f
        drawCircle(
            color = if (index % 2 == 0) {
                ZakiSparkleCream.copy(alpha = alpha)
            } else {
                ZakiHeartPink.copy(alpha = alpha * 0.8f)
            },
            radius = radius * (0.12f + index * 0.018f),
            center = center + Offset(cos(angle) * radius, sin(angle) * radius * 0.7f)
        )
    }
}
