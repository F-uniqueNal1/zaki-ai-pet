package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import app.zaki.pet.core.designsystem.theme.ZakiRoomPalette
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import kotlin.math.pow

private const val FLOOR_LINE_COUNT = 7
private const val FLOOR_LANE_COUNT = 6
private const val PERSPECTIVE_POWER = 1.65f

internal fun DrawScope.drawZakiRoomPerspectiveFloor(
    roomStyle: ZakiRoomStyle,
    palette: ZakiRoomPalette,
    phase: Float,
    parallax: Float
) {
    val width = size.width
    val height = size.height
    val horizonFraction = when (roomStyle) {
        ZakiRoomStyle.LIVING_ROOM -> 0.74f
        ZakiRoomStyle.KITCHEN -> 0.84f
        ZakiRoomStyle.BATHROOM -> 0.78f
        ZakiRoomStyle.BEDROOM -> 0.78f
    }
    val horizonY = height * horizonFraction
    val vanishingX = width * (0.5f + parallax * 0.035f)
    val floorHeight = (height - horizonY).coerceAtLeast(1f)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.floor.copy(alpha = 0.18f),
                palette.floor.copy(alpha = 0.04f),
                palette.floor.copy(alpha = 0.20f)
            ),
            startY = horizonY,
            endY = height
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(width, floorHeight)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                palette.glow.copy(alpha = 0.20f),
                palette.glow.copy(alpha = 0f)
            ),
            center = Offset(vanishingX, horizonY),
            radius = width * 0.34f
        ),
        radius = width * 0.34f,
        center = Offset(vanishingX, horizonY)
    )
    for (index in 0..FLOOR_LANE_COUNT) {
        val bottomX = width * index / FLOOR_LANE_COUNT
        drawLine(
            color = palette.shade.copy(alpha = 0.12f + 0.06f * (index % 2)),
            start = Offset(vanishingX, horizonY),
            end = Offset(bottomX, height),
            strokeWidth = 1.1f + 1.4f * (index % 2)
        )
    }
    for (index in 0 until FLOOR_LINE_COUNT) {
        val depth = ((index + phase) / FLOOR_LINE_COUNT) % 1f
        val y = horizonY + floorHeight * depth.pow(PERSPECTIVE_POWER)
        val inset = width * 0.5f * (1f - depth)
        drawLine(
            color = palette.shade.copy(alpha = 0.10f + 0.16f * depth),
            start = Offset(inset * 0.18f, y),
            end = Offset(width - inset * 0.18f, y),
            strokeWidth = 0.8f + 1.8f * depth,
            cap = StrokeCap.Round
        )
    }
    drawLine(
        color = palette.trim.copy(alpha = 0.32f),
        start = Offset(0f, horizonY),
        end = Offset(width, horizonY),
        strokeWidth = 2f
    )
}
