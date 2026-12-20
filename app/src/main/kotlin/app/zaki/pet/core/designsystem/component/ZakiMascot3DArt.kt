package app.zaki.pet.core.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import app.zaki.pet.core.designsystem.theme.ZakiCreamLight
import app.zaki.pet.core.designsystem.theme.ZakiFurDeep
import app.zaki.pet.core.designsystem.theme.ZakiFurLight
import app.zaki.pet.core.designsystem.theme.ZakiGroundShadow
import app.zaki.pet.core.designsystem.theme.ZakiSparkleCream
import kotlin.math.abs

internal fun DrawScope.drawGroundShadow3D(tiltX: Float, lift: Float, mood: MascotMood) {
    val shadowCenterX = 54f - tiltX * 8f
    val shadowWidth = 56f + abs(tiltX) * 7f + lift * 7f
    val shadowHeight = 8f + lift * 2f
    val alpha = (0.22f - lift * 0.06f).coerceIn(0.08f, 0.24f)
    val warmAlpha = if (mood == MascotMood.CHEERFUL) 0.10f else 0.04f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                ZakiGroundShadow.copy(alpha = alpha),
                ZakiGroundShadow.copy(alpha = warmAlpha),
                ZakiGroundShadow.copy(alpha = 0f)
            ),
            center = Offset(shadowCenterX, 102f),
            radius = shadowWidth * 0.62f
        ),
        topLeft = Offset(shadowCenterX - shadowWidth / 2f, 101f - shadowHeight / 2f),
        size = Size(shadowWidth, shadowHeight)
    )
}

internal fun DrawScope.drawNeckAmbientOcclusion() {
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(
                ZakiFurDeep.copy(alpha = 0.36f),
                ZakiFurDeep.copy(alpha = 0.12f),
                ZakiFurDeep.copy(alpha = 0f)
            ),
            startY = 82f,
            endY = 97f
        ),
        topLeft = Offset(31f, 82f),
        size = Size(46f, 15f)
    )
}

internal fun DrawScope.drawHeadRimLight() {
    drawArc(
        color = ZakiCreamLight.copy(alpha = 0.48f),
        startAngle = 198f,
        sweepAngle = 78f,
        useCenter = false,
        topLeft = Offset(27f, 37f),
        size = Size(54f, 48f),
        style = Stroke(width = 2.6f, cap = StrokeCap.Round)
    )
    drawArc(
        color = ZakiFurLight.copy(alpha = 0.62f),
        startAngle = 286f,
        sweepAngle = 52f,
        useCenter = false,
        topLeft = Offset(29f, 39f),
        size = Size(50f, 44f),
        style = Stroke(width = 1.8f, cap = StrokeCap.Round)
    )
    val cheekHighlight = Path().apply {
        moveTo(30f, 66f)
        quadraticTo(27f, 61f, 31f, 58f)
        quadraticTo(34f, 61f, 33f, 65f)
        close()
    }
    drawPath(cheekHighlight, ZakiSparkleCream.copy(alpha = 0.35f))
}
