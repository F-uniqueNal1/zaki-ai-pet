package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import app.zaki.pet.core.designsystem.theme.ZakiGold
import app.zaki.pet.core.designsystem.theme.ZakiHeartPink
import app.zaki.pet.core.designsystem.theme.ZakiLeaf
import app.zaki.pet.core.designsystem.theme.ZakiRoomMetal
import app.zaki.pet.core.designsystem.theme.ZakiRoomPalette
import app.zaki.pet.core.designsystem.theme.ZakiRoomShadow

internal fun DrawScope.drawKitchenFurniture(palette: ZakiRoomPalette, accent: Color) {
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    val counterTop = height * 0.58f
    val floorTop = height * 0.84f
    drawKitchenUpperCabinets(
        palette = palette,
        upperLeft = width * 0.05f,
        upperTop = height * 0.08f,
        upperWidth = side * 0.30f,
        upperHeight = side * 0.18f,
        side = side
    )
    drawKitchenSpiceShelf(
        palette = palette,
        shelfLeft = width * 0.69f,
        shelfTop = height * 0.22f,
        shelfWidth = side * 0.27f,
        side = side
    )
    val fridgeLeft = width * 0.03f
    val fridgeTop = height * 0.33f
    drawKitchenFridge(
        palette = palette,
        accent = accent,
        fridgeLeft = fridgeLeft,
        fridgeTop = fridgeTop,
        fridgeWidth = side * 0.16f,
        fridgeHeight = floorTop - fridgeTop,
        side = side
    )
    drawKitchenCounter(
        palette = palette,
        counterLeft = width * 0.20f,
        counterTop = counterTop,
        counterWidth = width * 0.50f,
        floorTop = floorTop,
        side = side
    )
    drawKitchenPot(palette = palette, width = width, height = height, side = side)
}

private fun DrawScope.drawKitchenUpperCabinets(
    palette: ZakiRoomPalette,
    upperLeft: Float,
    upperTop: Float,
    upperWidth: Float,
    upperHeight: Float,
    side: Float
) {
    drawRoundRect(
        color = palette.furniture,
        topLeft = Offset(upperLeft, upperTop),
        size = Size(upperWidth, upperHeight),
        cornerRadius = CornerRadius(side * 0.018f, side * 0.018f)
    )
    drawLine(
        color = palette.shade.copy(alpha = 0.5f),
        start = Offset(upperLeft + upperWidth / 2f, upperTop + side * 0.01f),
        end = Offset(upperLeft + upperWidth / 2f, upperTop + upperHeight - side * 0.01f),
        strokeWidth = 1.4f
    )
    drawCircle(
        palette.accent,
        radius = side * 0.012f,
        center = Offset(upperLeft + upperWidth * 0.44f, upperTop + upperHeight * 0.72f)
    )
    drawCircle(
        palette.accent,
        radius = side * 0.012f,
        center = Offset(upperLeft + upperWidth * 0.56f, upperTop + upperHeight * 0.72f)
    )
    drawRect(
        color = palette.shade.copy(alpha = 0.22f),
        topLeft = Offset(upperLeft, upperTop + upperHeight),
        size = Size(upperWidth, side * 0.018f)
    )
}

private fun DrawScope.drawKitchenSpiceShelf(
    palette: ZakiRoomPalette,
    shelfLeft: Float,
    shelfTop: Float,
    shelfWidth: Float,
    side: Float
) {
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(shelfLeft, shelfTop),
        size = Size(shelfWidth, side * 0.028f),
        cornerRadius = CornerRadius(side * 0.012f, side * 0.012f)
    )
    val jarColors = listOf(ZakiGold, palette.accent, ZakiLeaf, palette.water)
    jarColors.forEachIndexed { index, jarColor ->
        val jarLeft = shelfLeft + shelfWidth * (0.10f + index * 0.22f)
        val jarHeight = side * (0.065f + (index % 2) * 0.018f)
        drawRoundRect(
            color = jarColor,
            topLeft = Offset(jarLeft, shelfTop - jarHeight),
            size = Size(shelfWidth * 0.15f, jarHeight),
            cornerRadius = CornerRadius(side * 0.014f, side * 0.014f)
        )
        drawRoundRect(
            color = palette.trim,
            topLeft = Offset(jarLeft - 1f, shelfTop - jarHeight - side * 0.012f),
            size = Size(shelfWidth * 0.15f + 2f, side * 0.016f),
            cornerRadius = CornerRadius(side * 0.006f, side * 0.006f)
        )
    }
}

private fun DrawScope.drawKitchenFridge(
    palette: ZakiRoomPalette,
    accent: Color,
    fridgeLeft: Float,
    fridgeTop: Float,
    fridgeWidth: Float,
    fridgeHeight: Float,
    side: Float
) {
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(ZakiRoomMetal, palette.trim),
            startY = fridgeTop,
            endY = fridgeTop + fridgeHeight
        ),
        topLeft = Offset(fridgeLeft, fridgeTop),
        size = Size(fridgeWidth, fridgeHeight),
        cornerRadius = CornerRadius(side * 0.03f, side * 0.03f)
    )
    drawLine(
        color = palette.shade.copy(alpha = 0.3f),
        start = Offset(fridgeLeft + side * 0.01f, fridgeTop + fridgeHeight * 0.34f),
        end = Offset(fridgeLeft + fridgeWidth - side * 0.01f, fridgeTop + fridgeHeight * 0.34f),
        strokeWidth = 1.6f
    )
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(fridgeLeft + fridgeWidth - side * 0.035f, fridgeTop + fridgeHeight * 0.10f),
        size = Size(side * 0.018f, fridgeHeight * 0.16f),
        cornerRadius = CornerRadius(side * 0.009f, side * 0.009f)
    )
    drawRoundRect(
        color = palette.wood,
        topLeft = Offset(fridgeLeft + fridgeWidth - side * 0.035f, fridgeTop + fridgeHeight * 0.42f),
        size = Size(side * 0.018f, fridgeHeight * 0.22f),
        cornerRadius = CornerRadius(side * 0.009f, side * 0.009f)
    )
    drawCircle(
        color = ZakiHeartPink,
        radius = side * 0.018f,
        center = Offset(fridgeLeft + fridgeWidth * 0.36f, fridgeTop + fridgeHeight * 0.16f)
    )
    drawCircle(
        color = accent,
        radius = side * 0.014f,
        center = Offset(fridgeLeft + fridgeWidth * 0.62f, fridgeTop + fridgeHeight * 0.26f)
    )
    drawCircle(
        color = ZakiLeaf,
        radius = side * 0.014f,
        center = Offset(fridgeLeft + fridgeWidth * 0.32f, fridgeTop + fridgeHeight * 0.56f)
    )
}

private fun DrawScope.drawKitchenCounter(
    palette: ZakiRoomPalette,
    counterLeft: Float,
    counterTop: Float,
    counterWidth: Float,
    floorTop: Float,
    side: Float
) {
    drawRect(
        color = palette.trim,
        topLeft = Offset(counterLeft, counterTop),
        size = Size(counterWidth, side * 0.05f)
    )
    drawRect(
        color = palette.shade.copy(alpha = 0.25f),
        topLeft = Offset(counterLeft, counterTop + side * 0.05f),
        size = Size(counterWidth, side * 0.02f)
    )
    drawRect(
        color = palette.furniture,
        topLeft = Offset(counterLeft, counterTop + side * 0.07f),
        size = Size(counterWidth, floorTop - counterTop - side * 0.07f)
    )
    for (index in 1..3) {
        val lineX = counterLeft + counterWidth * index / 4f
        drawLine(
            color = palette.shade.copy(alpha = 0.35f),
            start = Offset(lineX, counterTop + side * 0.08f),
            end = Offset(lineX, floorTop - side * 0.015f),
            strokeWidth = 1.4f
        )
    }
    for (index in 0..3) {
        val knobX = counterLeft + counterWidth * (index + 0.5f) / 4f
        drawCircle(palette.accent, radius = side * 0.012f, center = Offset(knobX, counterTop + side * 0.11f))
    }
}

private fun DrawScope.drawKitchenPot(palette: ZakiRoomPalette, width: Float, height: Float, side: Float) {
    val stoveLeft = width * 0.72f
    val stoveTop = height * 0.54f
    val stoveWidth = side * 0.25f
    val floorTop = height * 0.84f
    drawKitchenStove(
        palette = palette,
        stoveLeft = stoveLeft,
        stoveTop = stoveTop,
        stoveWidth = stoveWidth,
        floorTop = floorTop,
        side = side
    )
    drawKitchenPotBody(
        palette = palette,
        stoveLeft = stoveLeft,
        stoveTop = stoveTop,
        stoveWidth = stoveWidth,
        side = side
    )
}

private fun DrawScope.drawKitchenStove(
    palette: ZakiRoomPalette,
    stoveLeft: Float,
    stoveTop: Float,
    stoveWidth: Float,
    floorTop: Float,
    side: Float
) {
    drawRoundRect(
        color = palette.furniture.copy(alpha = 0.9f),
        topLeft = Offset(stoveLeft, stoveTop),
        size = Size(stoveWidth, floorTop - stoveTop),
        cornerRadius = CornerRadius(side * 0.022f, side * 0.022f)
    )
    drawRect(
        color = palette.trim,
        topLeft = Offset(stoveLeft, stoveTop),
        size = Size(stoveWidth, side * 0.032f)
    )
    drawRoundRect(
        color = ZakiRoomShadow.copy(alpha = 0.85f),
        topLeft = Offset(stoveLeft + stoveWidth * 0.12f, stoveTop + side * 0.08f),
        size = Size(stoveWidth * 0.76f, side * 0.17f),
        cornerRadius = CornerRadius(side * 0.02f, side * 0.02f)
    )
    drawRoundRect(
        color = palette.water.copy(alpha = 0.35f),
        topLeft = Offset(stoveLeft + stoveWidth * 0.18f, stoveTop + side * 0.10f),
        size = Size(stoveWidth * 0.64f, side * 0.06f),
        cornerRadius = CornerRadius(side * 0.015f, side * 0.015f)
    )
    drawCircle(
        palette.accent,
        radius = side * 0.014f,
        center = Offset(stoveLeft + stoveWidth * 0.2f, stoveTop + side * 0.045f)
    )
    drawCircle(
        palette.accent,
        radius = side * 0.014f,
        center = Offset(stoveLeft + stoveWidth * 0.38f, stoveTop + side * 0.045f)
    )
    drawCircle(
        palette.shade.copy(alpha = 0.4f),
        radius = side * 0.014f,
        center = Offset(stoveLeft + stoveWidth * 0.62f, stoveTop + side * 0.045f)
    )
}

private fun DrawScope.drawKitchenPotBody(
    palette: ZakiRoomPalette,
    stoveLeft: Float,
    stoveTop: Float,
    stoveWidth: Float,
    side: Float
) {
    val potLeft = stoveLeft + stoveWidth * 0.18f
    val potWidth = stoveWidth * 0.64f
    val potTop = stoveTop - side * 0.13f
    val potHeight = side * 0.14f
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(ZakiRoomMetal, palette.shade),
            startY = potTop,
            endY = potTop + potHeight
        ),
        topLeft = Offset(potLeft, potTop),
        size = Size(potWidth, potHeight),
        cornerRadius = CornerRadius(side * 0.035f, side * 0.035f)
    )
    drawLine(
        color = ZakiRoomMetal,
        start = Offset(potLeft - side * 0.035f, potTop + potHeight * 0.3f),
        end = Offset(potLeft, potTop + potHeight * 0.36f),
        strokeWidth = side * 0.024f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = ZakiRoomMetal,
        start = Offset(potLeft + potWidth, potTop + potHeight * 0.36f),
        end = Offset(potLeft + potWidth + side * 0.035f, potTop + potHeight * 0.3f),
        strokeWidth = side * 0.024f,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = palette.trim,
        topLeft = Offset(potLeft - side * 0.012f, potTop - side * 0.018f),
        size = Size(potWidth + side * 0.024f, side * 0.03f),
        cornerRadius = CornerRadius(side * 0.015f, side * 0.015f)
    )
    drawCircle(palette.shade, radius = side * 0.018f, center = Offset(potLeft + potWidth / 2f, potTop - side * 0.03f))
}
