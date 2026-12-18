package app.zaki.pet.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.zaki.pet.core.designsystem.theme.ZakiLeaf
import app.zaki.pet.core.designsystem.theme.ZakiRoomPalette
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.designsystem.theme.extendedColors

@Composable
fun ZakiRoomStage(
    roomStyle: ZakiRoomStyle,
    stage: ZakiMascotStage,
    outfit: ZakiMascotOutfit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    performance: ZakiMascotPerformance = ZakiMascotPerformance.CALM,
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val roomPalettes = MaterialTheme.extendedColors.roomPalettes
    val palette = roomPalettes[roomStyle]
        ?: roomPalettes.getValue(ZakiRoomStyle.COZY_DUNE)
    val decoration = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.extendedColors.star

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.gradientStart, palette.gradientEnd)
                )
            )
            .semantics { this.contentDescription = contentDescription }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoomDecor(
                roomStyle = roomStyle,
                palette = palette,
                decoration = decoration,
                accent = accent
            )
        }
        ZakiMascot(
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxHeight(0.86f)
                .aspectRatio(1f),
            animated = animated,
            showHalo = false,
            stage = stage,
            outfit = outfit,
            performance = performance
        )
        overlay()
    }
}

private fun DrawScope.drawRoomDecor(
    roomStyle: ZakiRoomStyle,
    palette: ZakiRoomPalette,
    decoration: Color,
    accent: Color
) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    when (roomStyle) {
        ZakiRoomStyle.COZY_DUNE -> drawCozyDune(width, height, side, decoration, accent)
        ZakiRoomStyle.OASIS_GARDEN -> drawOasisGarden(width, height, side, decoration, accent)
        ZakiRoomStyle.STARLIGHT_DEN -> drawStarlightDen(width, height, side, palette, decoration, accent)
        ZakiRoomStyle.MOON_PALACE -> drawMoonPalace(width, height, side, palette, decoration, accent)
    }
}

private fun DrawScope.drawCozyDune(width: Float, height: Float, side: Float, decoration: Color, accent: Color) {
    drawCircle(
        color = accent.copy(alpha = 0.40f),
        radius = side * 0.14f,
        center = Offset(width * 0.84f, height * 0.16f)
    )
    drawOval(
        color = decoration.copy(alpha = 0.07f),
        topLeft = Offset(width * 0.15f, height * 0.72f),
        size = Size(width * 0.85f, height * 0.42f)
    )
    drawOval(
        color = decoration.copy(alpha = 0.05f),
        topLeft = Offset(width * 0.55f, height * 0.80f),
        size = Size(width * 0.65f, height * 0.35f)
    )
}

private fun DrawScope.drawOasisGarden(width: Float, height: Float, side: Float, decoration: Color, accent: Color) {
    drawCircle(
        color = accent.copy(alpha = 0.45f),
        radius = side * 0.11f,
        center = Offset(width * 0.15f, height * 0.15f)
    )
    drawOval(
        color = ZakiLeaf.copy(alpha = 0.35f),
        topLeft = Offset(width * 0.72f, height * 0.02f),
        size = Size(width * 0.30f, height * 0.10f)
    )
    drawOval(
        color = ZakiLeaf.copy(alpha = 0.28f),
        topLeft = Offset(width * 0.66f, height * 0.12f),
        size = Size(width * 0.34f, height * 0.09f)
    )
    drawOval(
        color = decoration.copy(alpha = 0.08f),
        topLeft = Offset(-width * 0.10f, height * 0.70f),
        size = Size(width * 0.75f, height * 0.45f)
    )
    drawOval(
        color = decoration.copy(alpha = 0.07f),
        topLeft = Offset(width * 0.45f, height * 0.76f),
        size = Size(width * 0.75f, height * 0.40f)
    )
}

private fun DrawScope.drawStarlightDen(
    width: Float,
    height: Float,
    side: Float,
    palette: ZakiRoomPalette,
    decoration: Color,
    accent: Color
) {
    drawCircle(
        color = accent.copy(alpha = 0.82f),
        radius = side * 0.09f,
        center = Offset(width * 0.15f, height * 0.17f)
    )
    drawCircle(
        color = palette.gradientStart,
        radius = side * 0.075f,
        center = Offset(width * 0.18f, height * 0.14f)
    )
    val starPositions = listOf(
        Offset(0.78f, 0.14f),
        Offset(0.88f, 0.28f),
        Offset(0.70f, 0.30f),
        Offset(0.24f, 0.08f),
        Offset(0.52f, 0.12f)
    )
    starPositions.forEachIndexed { index, position ->
        drawCircle(
            color = accent.copy(alpha = 0.85f - (index % 3) * 0.18f),
            radius = side * if (index % 2 == 0) 0.014f else 0.010f,
            center = Offset(width * position.x, height * position.y)
        )
    }
    drawOval(
        color = decoration.copy(alpha = 0.08f),
        topLeft = Offset(width * 0.10f, height * 0.76f),
        size = Size(width * 0.80f, height * 0.36f)
    )
}

private fun DrawScope.drawMoonPalace(
    width: Float,
    height: Float,
    side: Float,
    palette: ZakiRoomPalette,
    decoration: Color,
    accent: Color
) {
    drawCircle(
        color = accent.copy(alpha = 0.55f),
        radius = side * 0.13f,
        center = Offset(width * 0.82f, height * 0.16f)
    )
    drawCircle(
        color = palette.gradientStart,
        radius = side * 0.11f,
        center = Offset(width * 0.79f, height * 0.13f)
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.30f),
        topLeft = Offset(width * 0.06f, height * 0.30f),
        size = Size(width * 0.035f, height * 0.70f),
        cornerRadius = CornerRadius(side * 0.02f, side * 0.02f)
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.30f),
        topLeft = Offset(width * 0.905f, height * 0.30f),
        size = Size(width * 0.035f, height * 0.70f),
        cornerRadius = CornerRadius(side * 0.02f, side * 0.02f)
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.22f),
        topLeft = Offset(width * 0.02f, height * 0.24f),
        size = Size(width * 0.96f, height * 0.07f),
        cornerRadius = CornerRadius(side * 0.035f, side * 0.035f)
    )
    drawOval(
        color = decoration.copy(alpha = 0.07f),
        topLeft = Offset(width * 0.12f, height * 0.78f),
        size = Size(width * 0.76f, height * 0.34f)
    )
}
