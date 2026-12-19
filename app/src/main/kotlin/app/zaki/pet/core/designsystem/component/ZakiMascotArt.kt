package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import app.zaki.pet.core.designsystem.theme.ZakiBlush
import app.zaki.pet.core.designsystem.theme.ZakiCreamLight
import app.zaki.pet.core.designsystem.theme.ZakiCreamMid
import app.zaki.pet.core.designsystem.theme.ZakiCreamShade
import app.zaki.pet.core.designsystem.theme.ZakiEarInnerLight
import app.zaki.pet.core.designsystem.theme.ZakiEarInnerShade
import app.zaki.pet.core.designsystem.theme.ZakiEyeAmber
import app.zaki.pet.core.designsystem.theme.ZakiEyeAmberLight
import app.zaki.pet.core.designsystem.theme.ZakiEyeDark
import app.zaki.pet.core.designsystem.theme.ZakiEyeWhite
import app.zaki.pet.core.designsystem.theme.ZakiFurDeep
import app.zaki.pet.core.designsystem.theme.ZakiFurLight
import app.zaki.pet.core.designsystem.theme.ZakiFurMid
import app.zaki.pet.core.designsystem.theme.ZakiFurOutline
import app.zaki.pet.core.designsystem.theme.ZakiFurShade
import app.zaki.pet.core.designsystem.theme.ZakiGold
import app.zaki.pet.core.designsystem.theme.ZakiGroundShadow
import app.zaki.pet.core.designsystem.theme.ZakiHeartPink
import app.zaki.pet.core.designsystem.theme.ZakiLeaf
import app.zaki.pet.core.designsystem.theme.ZakiLeafShade
import app.zaki.pet.core.designsystem.theme.ZakiMidnight
import app.zaki.pet.core.designsystem.theme.ZakiMouthInterior
import app.zaki.pet.core.designsystem.theme.ZakiNoseDark
import app.zaki.pet.core.designsystem.theme.ZakiNoseLight
import app.zaki.pet.core.designsystem.theme.ZakiPlum
import app.zaki.pet.core.designsystem.theme.ZakiSparkleCream
import app.zaki.pet.core.designsystem.theme.ZakiTeal
import app.zaki.pet.core.designsystem.theme.ZakiTealShade
import app.zaki.pet.core.designsystem.theme.ZakiTongue

internal fun DrawScope.drawMascotHalo(haloColor: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                haloColor.copy(alpha = 0.78f),
                ZakiSparkleCream.copy(alpha = 0.32f),
                haloColor.copy(alpha = 0f)
            ),
            center = Offset(54f, 56f),
            radius = 52f
        ),
        radius = 52f,
        center = Offset(54f, 56f)
    )
}

internal fun DrawScope.drawGroundShadow() {
    drawOval(
        color = ZakiGroundShadow.copy(alpha = 0.18f),
        topLeft = Offset(26f, 100f),
        size = Size(56f, 8f)
    )
}

internal fun DrawScope.drawEars(stage: ZakiMascotStage, earPerk: Float, twitch: Float) {
    val perk = earPerk.coerceIn(0f, 1f)
    val baseTipY = when (stage) {
        ZakiMascotStage.BABY -> 26f
        ZakiMascotStage.KID -> 20f
        ZakiMascotStage.TEEN -> 14f
        ZakiMascotStage.ADULT -> 8f
    }
    val earTipY = baseTipY - 5f * perk
    val innerTipY = earTipY + 10f
    val leftTwitchX = -3.5f * twitch
    val leftTwitchY = -2.5f * twitch
    val rightTwitchX = 3f * twitch
    val rightTwitchY = -1.5f * twitch
    val leftOuterTipX = 22f - 2f * perk + leftTwitchX
    val rightOuterTipX = 86f + 2f * perk + rightTwitchX
    val leftInnerTipX = 27f - 1.2f * perk + leftTwitchX * 0.7f
    val rightInnerTipX = 81f + 1.2f * perk + rightTwitchX * 0.7f

    val leftEar = Path().apply {
        moveTo(28f, 56f)
        lineTo(leftOuterTipX, earTipY + leftTwitchY)
        lineTo(46f, 38f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(80f, 56f)
        lineTo(rightOuterTipX, earTipY + rightTwitchY)
        lineTo(62f, 38f)
        close()
    }
    drawPath(
        path = leftEar,
        brush = Brush.linearGradient(
            colors = listOf(ZakiFurLight, ZakiFurMid, ZakiFurShade),
            start = Offset(32f, 34f),
            end = Offset(20f, 62f)
        )
    )
    drawPath(
        path = rightEar,
        brush = Brush.linearGradient(
            colors = listOf(ZakiFurLight, ZakiFurMid, ZakiFurShade),
            start = Offset(70f, 34f),
            end = Offset(88f, 62f)
        )
    )
    drawPath(leftEar, ZakiFurOutline, style = Stroke(width = 1.4f, join = StrokeJoin.Round))
    drawPath(rightEar, ZakiFurOutline, style = Stroke(width = 1.4f, join = StrokeJoin.Round))

    drawInnerEars(
        leftInnerTipX = leftInnerTipX,
        innerTipY = innerTipY,
        leftTwitchY = leftTwitchY,
        rightInnerTipX = rightInnerTipX,
        rightTwitchY = rightTwitchY
    )
}

private fun DrawScope.drawInnerEars(
    leftInnerTipX: Float,
    innerTipY: Float,
    leftTwitchY: Float,
    rightInnerTipX: Float,
    rightTwitchY: Float
) {
    val leftInnerEar = Path().apply {
        moveTo(31f, 48f)
        lineTo(leftInnerTipX, innerTipY + leftTwitchY)
        lineTo(42f, 41f)
        close()
    }
    val rightInnerEar = Path().apply {
        moveTo(77f, 48f)
        lineTo(rightInnerTipX, innerTipY + rightTwitchY)
        lineTo(66f, 41f)
        close()
    }
    drawPath(
        path = leftInnerEar,
        brush = Brush.linearGradient(
            colors = listOf(ZakiEarInnerLight, ZakiEarInnerShade),
            start = Offset(38f, 42f),
            end = Offset(25f, 58f)
        )
    )
    drawPath(
        path = rightInnerEar,
        brush = Brush.linearGradient(
            colors = listOf(ZakiEarInnerLight, ZakiEarInnerShade),
            start = Offset(70f, 42f),
            end = Offset(83f, 58f)
        )
    )
    drawCircle(
        color = ZakiFurLight.copy(alpha = 0.42f),
        radius = 3.2f,
        center = Offset(33f, 42f)
    )
    drawCircle(
        color = ZakiFurLight.copy(alpha = 0.42f),
        radius = 3.2f,
        center = Offset(75f, 42f)
    )
}

internal fun DrawScope.drawBody(stage: ZakiMascotStage) {
    val shoulderY = when (stage) {
        ZakiMascotStage.BABY -> 88f
        ZakiMascotStage.KID -> 86f
        ZakiMascotStage.TEEN -> 84f
        ZakiMascotStage.ADULT -> 82f
    }
    val body = Path().apply {
        moveTo(34f, shoulderY)
        cubicTo(20f, shoulderY + 8f, 22f, 104f, 26f, 106f)
        lineTo(82f, 106f)
        cubicTo(86f, 104f, 88f, shoulderY + 8f, 74f, shoulderY)
        close()
    }
    drawPath(
        path = body,
        brush = Brush.linearGradient(
            colors = listOf(ZakiFurMid, ZakiFurShade, ZakiFurDeep),
            start = Offset(40f, shoulderY),
            end = Offset(70f, 108f)
        )
    )
    drawPath(body, ZakiFurOutline, style = Stroke(width = 1.4f, join = StrokeJoin.Round))
    val chest = Path().apply {
        moveTo(44f, shoulderY + 4f)
        quadraticTo(54f, shoulderY + 2f, 64f, shoulderY + 4f)
        quadraticTo(67f, 99f, 54f, 106f)
        quadraticTo(41f, 99f, 44f, shoulderY + 4f)
        close()
    }
    drawPath(
        path = chest,
        brush = Brush.verticalGradient(
            colors = listOf(ZakiCreamLight, ZakiCreamMid, ZakiCreamShade),
            startY = shoulderY + 2f,
            endY = 106f
        )
    )
    drawPath(chest, ZakiFurOutline.copy(alpha = 0.35f), style = Stroke(width = 0.8f))

    val paw = Path().apply {
        moveTo(27f, 101f)
        quadraticTo(31f, 96f, 36f, 101f)
        lineTo(36f, 106f)
        lineTo(27f, 106f)
        close()
    }
    drawPath(paw, ZakiCreamShade)
    drawPath(paw, ZakiFurOutline.copy(alpha = 0.45f), style = Stroke(width = 0.8f))
}

internal fun DrawScope.drawHead(stage: ZakiMascotStage) {
    val head = Path().apply {
        moveTo(54f, 35f)
        cubicTo(72f, 35f, 84f, 47f, 84f, 63f)
        cubicTo(84f, 80f, 72f, 91f, 54f, 91f)
        cubicTo(36f, 91f, 24f, 80f, 24f, 63f)
        cubicTo(24f, 47f, 36f, 35f, 54f, 35f)
        close()
    }
    drawPath(
        path = head,
        brush = Brush.radialGradient(
            colors = listOf(ZakiFurLight, ZakiFurMid, ZakiFurShade),
            center = Offset(43f, 46f),
            radius = 58f
        )
    )
    clipPath(head) {
        drawOval(
            color = ZakiFurDeep.copy(alpha = 0.28f),
            topLeft = Offset(48f, 65f),
            size = Size(46f, 36f)
        )
        drawCircle(
            color = ZakiCreamLight.copy(alpha = 0.26f),
            radius = 17f,
            center = Offset(39f, 47f)
        )
        drawOval(
            color = ZakiFurLight.copy(alpha = 0.36f),
            topLeft = Offset(31f, 39f),
            size = Size(26f, 9f)
        )
        if (stage == ZakiMascotStage.ADULT) {
            val tuft = Path().apply {
                moveTo(46f, 36f)
                quadraticTo(50f, 29f, 55f, 35f)
                quadraticTo(60f, 30f, 63f, 37f)
                close()
            }
            drawPath(
                path = tuft,
                brush = Brush.verticalGradient(listOf(ZakiFurLight, ZakiFurMid), startY = 29f, endY = 38f)
            )
        }
    }
    drawPath(head, ZakiFurOutline, style = Stroke(width = 1.6f, join = StrokeJoin.Round))
    drawArc(
        color = ZakiCreamLight.copy(alpha = 0.5f),
        startAngle = 205f,
        sweepAngle = 80f,
        useCenter = false,
        topLeft = Offset(29f, 40f),
        size = Size(18f, 15f),
        style = Stroke(width = 2f, cap = StrokeCap.Round)
    )
}

internal fun DrawScope.drawCheekFluff() {
    val leftFluff = Path().apply {
        moveTo(30f, 70f)
        lineTo(15f, 76f)
        lineTo(29f, 79f)
        lineTo(20f, 86f)
        lineTo(34f, 85f)
        close()
    }
    val rightFluff = Path().apply {
        moveTo(78f, 70f)
        lineTo(93f, 76f)
        lineTo(79f, 79f)
        lineTo(88f, 86f)
        lineTo(74f, 85f)
        close()
    }
    drawPath(
        leftFluff,
        Brush.linearGradient(
            colors = listOf(ZakiCreamLight, ZakiCreamShade),
            start = Offset(24f, 70f),
            end = Offset(24f, 88f)
        )
    )
    drawPath(
        rightFluff,
        Brush.linearGradient(
            colors = listOf(ZakiCreamLight, ZakiCreamShade),
            start = Offset(84f, 70f),
            end = Offset(84f, 88f)
        )
    )
    drawPath(leftFluff, ZakiFurOutline.copy(alpha = 0.4f), style = Stroke(width = 0.8f))
    drawPath(rightFluff, ZakiFurOutline.copy(alpha = 0.4f), style = Stroke(width = 0.8f))
}

internal fun DrawScope.drawMuzzle() {
    val muzzle = Path().apply {
        moveTo(54f, 59f)
        cubicTo(65f, 59f, 72f, 66f, 72f, 76f)
        cubicTo(72f, 86f, 64f, 92f, 54f, 92f)
        cubicTo(44f, 92f, 36f, 86f, 36f, 76f)
        cubicTo(36f, 66f, 43f, 59f, 54f, 59f)
        close()
    }
    drawPath(
        path = muzzle,
        brush = Brush.linearGradient(
            colors = listOf(ZakiCreamLight, ZakiCreamMid, ZakiCreamShade),
            start = Offset(44f, 59f),
            end = Offset(65f, 93f)
        )
    )
    clipPath(muzzle) {
        drawOval(
            color = ZakiCreamShade.copy(alpha = 0.55f),
            topLeft = Offset(40f, 82f),
            size = Size(28f, 14f)
        )
        drawCircle(
            color = ZakiCreamLight.copy(alpha = 0.8f),
            radius = 8f,
            center = Offset(48f, 66f)
        )
    }
    drawPath(muzzle, ZakiFurOutline.copy(alpha = 0.35f), style = Stroke(width = 0.9f))

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(ZakiBlush.copy(alpha = 0.85f), ZakiHeartPink.copy(alpha = 0.15f)),
            center = Offset(43f, 73f),
            radius = 5.2f
        ),
        topLeft = Offset(37f, 70f),
        size = Size(11f, 6.4f)
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(ZakiBlush.copy(alpha = 0.85f), ZakiHeartPink.copy(alpha = 0.15f)),
            center = Offset(65f, 73f),
            radius = 5.2f
        ),
        topLeft = Offset(60f, 70f),
        size = Size(11f, 6.4f)
    )
}

internal fun DrawScope.drawEyes(gaze: Offset, blink: Float, mood: MascotMood) {
    val surprised = mood == MascotMood.SURPRISED
    val squint = when (mood) {
        MascotMood.GIGGLY -> 0.5f
        MascotMood.HAPPY -> 0.18f
        MascotMood.CHEERFUL -> 0.2f
        else -> 0f
    }
    val eyeWidth = if (surprised) 10.6f else 9.2f
    val baseHeight = if (surprised) 11.4f else 9.6f
    val eyeHeight = (baseHeight * (1f - 0.92f * blink) * (1f - squint)).coerceAtLeast(1.4f)
    val centers = listOf(Offset(43f, 63.5f), Offset(65f, 63.5f))
    centers.forEach { center ->
        val rect = Rect(
            left = center.x - eyeWidth / 2f,
            top = center.y - eyeHeight / 2f,
            right = center.x + eyeWidth / 2f,
            bottom = center.y + eyeHeight / 2f
        )
        if (eyeHeight > 2.6f) {
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(ZakiEyeWhite, ZakiCreamMid),
                    startY = rect.top,
                    endY = rect.bottom
                ),
                topLeft = rect.topLeft,
                size = Size(eyeWidth, eyeHeight)
            )
            val eyePath = Path().apply { addOval(rect) }
            clipPath(eyePath) {
                drawEyesPupil(center = center, gaze = gaze, eyeHeight = eyeHeight, eyeWidth = eyeWidth)
            }
            drawOval(
                color = ZakiFurOutline.copy(alpha = 0.75f),
                topLeft = rect.topLeft,
                size = Size(eyeWidth, eyeHeight),
                style = Stroke(width = 1.05f)
            )
            drawOval(
                color = ZakiEyeDark.copy(alpha = 0.25f),
                topLeft = Offset(rect.left, rect.top),
                size = Size(eyeWidth, 1.6f)
            )
        } else {
            val lash = Path().apply {
                moveTo(center.x - eyeWidth / 2f, center.y + 0.5f)
                quadraticTo(center.x, center.y + 3f, center.x + eyeWidth / 2f, center.y + 0.5f)
            }
            drawPath(lash, ZakiEyeDark, style = Stroke(width = 2f, cap = StrokeCap.Round))
        }
    }
    if (blink > 0.75f) {
        centers.forEach { center ->
            val lash = Path().apply {
                moveTo(center.x - 4.8f, center.y + 0.8f)
                quadraticTo(center.x, center.y + 3.2f, center.x + 4.8f, center.y + 0.8f)
            }
            drawPath(lash, ZakiEyeDark, style = Stroke(width = 1.9f, cap = StrokeCap.Round))
        }
    }
}

internal fun DrawScope.drawEyesPupil(center: Offset, gaze: Offset, eyeHeight: Float, eyeWidth: Float) {
    val maxShiftX = eyeWidth * 0.18f
    val maxShiftY = maxOf(0f, eyeHeight * 0.5f - eyeWidth * 0.42f)
    val shift = Offset(gaze.x * maxShiftX, gaze.y * maxShiftY)
    val irisCenter = center + shift
    val irisRadius = minOf(eyeWidth, eyeHeight) * 0.46f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(ZakiEyeAmberLight, ZakiEyeAmber, ZakiEyeDark),
            center = irisCenter,
            radius = irisRadius * 1.15f
        ),
        radius = irisRadius,
        center = irisCenter
    )
    drawCircle(
        color = ZakiEyeDark,
        radius = irisRadius * 0.52f,
        center = irisCenter + Offset(shift.x * 0.18f, shift.y * 0.18f)
    )
    drawCircle(
        color = ZakiEyeWhite,
        radius = irisRadius * 0.3f,
        center = irisCenter + Offset(-irisRadius * 0.45f, -irisRadius * 0.5f)
    )
    drawCircle(
        color = ZakiCreamLight.copy(alpha = 0.7f),
        radius = irisRadius * 0.14f,
        center = irisCenter + Offset(irisRadius * 0.38f, irisRadius * 0.32f)
    )
}

private data class EyebrowShape(val lift: Float, val tilt: Float)

internal fun DrawScope.drawEyebrows(mood: MascotMood) {
    val shape = eyebrowShape(mood)
    val lift = shape.lift
    val tilt = shape.tilt
    val leftLift = if (mood == MascotMood.WIGGLY) lift + 1.8f else lift
    val rightLift = if (mood == MascotMood.THINKING) lift - 0.3f else lift
    val leftBrow = Path().apply {
        moveTo(37f, 55.5f - leftLift + tilt * 0.4f)
        quadraticTo(43f, 52.6f - leftLift - tilt, 49.5f, 55f - leftLift + tilt * 0.6f)
    }
    val rightBrow = Path().apply {
        moveTo(58.5f, 55f - rightLift - tilt * 0.6f)
        quadraticTo(65f, 52.6f - rightLift + tilt, 71f, 55.5f - rightLift - tilt * 0.4f)
    }
    val stroke = Stroke(width = 2.1f, cap = StrokeCap.Round)
    drawPath(leftBrow, ZakiFurOutline, style = stroke)
    drawPath(rightBrow, ZakiFurOutline, style = stroke)
}

private fun eyebrowShape(mood: MascotMood): EyebrowShape = when (mood) {
    MascotMood.SURPRISED -> EyebrowShape(lift = 2.8f, tilt = -1.2f)
    MascotMood.GIGGLY -> EyebrowShape(lift = 1.5f, tilt = 0f)
    MascotMood.CHEERFUL -> EyebrowShape(lift = 1.6f, tilt = 0f)
    MascotMood.HAPPY -> EyebrowShape(lift = 1.1f, tilt = 0f)
    MascotMood.WIGGLY -> EyebrowShape(lift = 1.2f, tilt = -0.8f)
    MascotMood.THINKING -> EyebrowShape(lift = 0.5f, tilt = 1.6f)
    MascotMood.CALM -> EyebrowShape(lift = 0.5f, tilt = 0f)
}

internal fun DrawScope.drawNoseAndMouth(mood: MascotMood, mouthOpen: Float) {
    val nose = Path().apply {
        moveTo(49.5f, 71f)
        quadraticTo(54f, 68.3f, 58.5f, 71f)
        quadraticTo(58.5f, 76.4f, 54f, 78.6f)
        quadraticTo(49.5f, 76.4f, 49.5f, 71f)
        close()
    }
    drawPath(
        path = nose,
        brush = Brush.verticalGradient(
            colors = listOf(ZakiNoseLight, ZakiNoseDark),
            startY = 69f,
            endY = 79f
        )
    )
    drawOval(
        color = ZakiCreamLight.copy(alpha = 0.55f),
        topLeft = Offset(51.5f, 70.4f),
        size = Size(2.4f, 1.3f)
    )
    drawLine(
        color = ZakiNoseDark,
        start = Offset(54f, 78.6f),
        end = Offset(54f, 80.4f),
        strokeWidth = 1.3f,
        cap = StrokeCap.Round
    )
    val open = mouthOpen.coerceIn(0f, 1f)
    if (open > 0.06f) {
        drawOpenMouth(open = open, mood = mood)
    } else {
        drawSmile(mood = mood)
    }
}

internal fun DrawScope.drawOpenMouth(open: Float, mood: MascotMood) {
    val width = (9.5f + open * 3.4f) * if (mood == MascotMood.GIGGLY) 1.06f else 1f
    val height = 2.6f + open * 7.2f
    val mouthRect = Rect(
        left = 54f - width / 2f,
        top = 80.6f,
        right = 54f + width / 2f,
        bottom = 80.6f + height
    )
    val mouthPath = Path().apply { addOval(mouthRect) }
    drawPath(
        path = mouthPath,
        brush = Brush.verticalGradient(
            colors = listOf(ZakiMouthInterior, ZakiMouthInterior.copy(alpha = 0.9f)),
            startY = mouthRect.top,
            endY = mouthRect.bottom
        )
    )
    clipPath(mouthPath) {
        drawOval(
            color = ZakiTongue,
            topLeft = Offset(54f - width * 0.32f, mouthRect.bottom - height * 0.48f),
            size = Size(width * 0.64f, height * 0.62f)
        )
        drawOval(
            color = ZakiCreamLight.copy(alpha = 0.9f),
            topLeft = Offset(54f - width * 0.26f, mouthRect.top - 0.8f),
            size = Size(width * 0.52f, height * 0.25f)
        )
    }
    drawPath(mouthPath, ZakiNoseDark, style = Stroke(width = 1.25f))
    val smileLift = if (mood == MascotMood.SURPRISED) 0f else 1.5f
    if (smileLift > 0f) {
        val leftCorner = Path().apply {
            moveTo(mouthRect.left + 0.6f, mouthRect.top + height * 0.35f)
            quadraticTo(mouthRect.left - 1.4f, mouthRect.top, mouthRect.left - 0.2f, mouthRect.top - smileLift)
        }
        val rightCorner = Path().apply {
            moveTo(mouthRect.right - 0.6f, mouthRect.top + height * 0.35f)
            quadraticTo(mouthRect.right + 1.4f, mouthRect.top, mouthRect.right + 0.2f, mouthRect.top - smileLift)
        }
        drawPath(leftCorner, ZakiNoseDark, style = Stroke(width = 1.4f, cap = StrokeCap.Round))
        drawPath(rightCorner, ZakiNoseDark, style = Stroke(width = 1.4f, cap = StrokeCap.Round))
    }
}

internal fun DrawScope.drawSmile(mood: MascotMood) {
    val smileWidth = when (mood) {
        MascotMood.THINKING -> 5.5f
        MascotMood.HAPPY, MascotMood.CHEERFUL -> 9.5f
        else -> 8f
    }
    val smileDepth = when (mood) {
        MascotMood.HAPPY, MascotMood.CHEERFUL -> 4.6f
        MascotMood.THINKING -> 1.4f
        else -> 3.2f
    }
    val smile = Path().apply {
        moveTo(54f - smileWidth, 81.4f)
        quadraticTo(54f, 81.4f + smileDepth, 54f + smileWidth, 81.4f)
    }
    drawPath(smile, ZakiNoseDark, style = Stroke(width = 1.9f, cap = StrokeCap.Round))
    if (mood == MascotMood.THINKING) {
        drawLine(
            color = ZakiNoseDark.copy(alpha = 0.75f),
            start = Offset(58f, 85.6f),
            end = Offset(61.5f, 84.4f),
            strokeWidth = 1.4f,
            cap = StrokeCap.Round
        )
    }
}

internal fun DrawScope.drawPetHearts() {
    drawHeart(center = Offset(86f, 25f), radius = 4.4f, color = ZakiHeartPink)
    drawHeart(center = Offset(95f, 37f), radius = 2.8f, color = ZakiBlush)
    drawHeart(center = Offset(20f, 30f), radius = 3f, color = ZakiHeartPink.copy(alpha = 0.8f))
}

internal fun DrawScope.drawHeart(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + radius * 0.85f)
        cubicTo(
            center.x - radius * 1.35f,
            center.y,
            center.x - radius * 0.75f,
            center.y - radius * 1.2f,
            center.x,
            center.y - radius * 0.35f
        )
        cubicTo(
            center.x + radius * 0.75f,
            center.y - radius * 1.2f,
            center.x + radius * 1.35f,
            center.y,
            center.x,
            center.y + radius * 0.85f
        )
        close()
    }
    drawPath(path, color)
    drawCircle(
        color = ZakiCreamLight.copy(alpha = 0.55f),
        radius = radius * 0.18f,
        center = Offset(center.x - radius * 0.38f, center.y - radius * 0.35f)
    )
}

internal fun DrawScope.drawCheerSparkles() {
    cheerSparkles.forEach { sparkle ->
        drawSparkle(center = Offset(sparkle.x, sparkle.y), radius = sparkle.radius)
    }
}

internal fun DrawScope.drawSparkle(center: Offset, radius: Float) {
    val inner = radius * 0.36f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, ZakiGold)
    drawCircle(
        color = ZakiSparkleCream,
        radius = radius * 0.26f,
        center = center
    )
}

internal fun DrawScope.drawOutfit(outfit: ZakiMascotOutfit) {
    when (outfit) {
        ZakiMascotOutfit.NONE -> Unit
        ZakiMascotOutfit.SCARF -> drawScarf()
        ZakiMascotOutfit.VEST -> drawVest()
        ZakiMascotOutfit.CAPE -> drawCape()
        ZakiMascotOutfit.ROBE -> drawRobe()
    }
}

internal fun DrawScope.drawScarf() {
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(ZakiTeal, ZakiTealShade), startY = 88f, endY = 106f),
        topLeft = Offset(64f, 88f),
        size = Size(13f, 18f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(ZakiCreamLight, ZakiTeal),
            startY = 84f,
            endY = 97f
        ),
        topLeft = Offset(24f, 84f),
        size = Size(60f, 13f),
        cornerRadius = CornerRadius(6.5f, 6.5f)
    )
    drawRoundRect(
        color = ZakiCreamLight.copy(alpha = 0.88f),
        topLeft = Offset(28f, 88f),
        size = Size(52f, 2.6f),
        cornerRadius = CornerRadius(1.3f, 1.3f)
    )
    drawRoundRect(
        color = ZakiCreamLight.copy(alpha = 0.88f),
        topLeft = Offset(63f, 98f),
        size = Size(10f, 2.6f),
        cornerRadius = CornerRadius(1.3f, 1.3f)
    )
    drawRoundRect(
        color = ZakiFurOutline.copy(alpha = 0.35f),
        topLeft = Offset(24f, 84f),
        size = Size(60f, 13f),
        cornerRadius = CornerRadius(6.5f, 6.5f),
        style = Stroke(width = 0.8f)
    )
}

internal fun DrawScope.drawVest() {
    val leftPanel = Path().apply {
        moveTo(30f, 88f)
        lineTo(46f, 92f)
        lineTo(49f, 106f)
        lineTo(28f, 106f)
        close()
    }
    val rightPanel = Path().apply {
        moveTo(78f, 88f)
        lineTo(62f, 92f)
        lineTo(59f, 106f)
        lineTo(80f, 106f)
        close()
    }
    drawPath(leftPanel, Brush.verticalGradient(listOf(ZakiLeaf, ZakiLeafShade), startY = 88f, endY = 106f))
    drawPath(rightPanel, Brush.verticalGradient(listOf(ZakiLeaf, ZakiLeafShade), startY = 88f, endY = 106f))
    drawLine(
        color = ZakiCreamLight,
        start = Offset(45f, 93f),
        end = Offset(48f, 105f),
        strokeWidth = 1.8f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = ZakiCreamLight,
        start = Offset(63f, 93f),
        end = Offset(60f, 105f),
        strokeWidth = 1.8f,
        cap = StrokeCap.Round
    )
    drawCircle(ZakiGold, radius = 2.2f, center = Offset(37f, 99f))
    drawCircle(ZakiGold, radius = 2.2f, center = Offset(71f, 99f))
    drawCircle(ZakiCreamLight.copy(alpha = 0.6f), radius = 0.8f, center = Offset(36.4f, 98.3f))
    drawCircle(ZakiCreamLight.copy(alpha = 0.6f), radius = 0.8f, center = Offset(70.4f, 98.3f))
}

internal fun DrawScope.drawCape() {
    val leftCape = Path().apply {
        moveTo(32f, 84f)
        lineTo(14f, 99f)
        lineTo(22f, 106f)
        lineTo(42f, 96f)
        close()
    }
    val rightCape = Path().apply {
        moveTo(76f, 84f)
        lineTo(94f, 99f)
        lineTo(86f, 106f)
        lineTo(66f, 96f)
        close()
    }
    drawPath(leftCape, Brush.verticalGradient(listOf(ZakiPlum, ZakiMidnight), startY = 84f, endY = 106f))
    drawPath(rightCape, Brush.verticalGradient(listOf(ZakiPlum, ZakiMidnight), startY = 84f, endY = 106f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(ZakiMidnight, ZakiFurOutline), startY = 85f, endY = 97f),
        topLeft = Offset(32f, 85f),
        size = Size(44f, 12f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawCircle(ZakiGold, radius = 2.4f, center = Offset(44f, 91f))
    drawCircle(ZakiGold, radius = 2.4f, center = Offset(64f, 91f))
    drawCircle(ZakiCreamLight.copy(alpha = 0.6f), radius = 0.9f, center = Offset(43.3f, 90.2f))
    drawCircle(ZakiCreamLight.copy(alpha = 0.6f), radius = 0.9f, center = Offset(63.3f, 90.2f))
    drawCircle(ZakiGold, radius = 1.6f, center = Offset(20f, 100f))
    drawCircle(ZakiGold, radius = 1.6f, center = Offset(88f, 100f))
}

internal fun DrawScope.drawRobe() {
    val robe = Path().apply {
        moveTo(28f, 88f)
        lineTo(80f, 88f)
        quadraticTo(88f, 94f, 90f, 106f)
        lineTo(18f, 106f)
        quadraticTo(20f, 94f, 28f, 88f)
        close()
    }
    drawPath(
        path = robe,
        brush = Brush.verticalGradient(
            colors = listOf(ZakiPlum, ZakiMidnight),
            startY = 88f,
            endY = 106f
        )
    )
    drawPath(robe, ZakiGold.copy(alpha = 0.5f), style = Stroke(width = 0.8f))
    drawLine(
        color = ZakiGold,
        start = Offset(44f, 90f),
        end = Offset(54f, 99f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = ZakiGold,
        start = Offset(64f, 90f),
        end = Offset(54f, 99f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round
    )
    drawCircle(ZakiGold, radius = 2.4f, center = Offset(54f, 101f))
    drawCircle(ZakiCreamLight.copy(alpha = 0.7f), radius = 0.9f, center = Offset(53.3f, 100.2f))
    drawRoundRect(
        color = ZakiGold,
        topLeft = Offset(21f, 103f),
        size = Size(66f, 2.6f),
        cornerRadius = CornerRadius(1.3f, 1.3f)
    )
}
