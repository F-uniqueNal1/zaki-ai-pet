package app.zaki.pet.core.designsystem.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.zaki.pet.core.designsystem.theme.ZakiBlush
import app.zaki.pet.core.designsystem.theme.ZakiBrown
import app.zaki.pet.core.designsystem.theme.ZakiCream
import app.zaki.pet.core.designsystem.theme.ZakiGold
import app.zaki.pet.core.designsystem.theme.ZakiLeaf
import app.zaki.pet.core.designsystem.theme.ZakiMidnight
import app.zaki.pet.core.designsystem.theme.ZakiOrange
import app.zaki.pet.core.designsystem.theme.ZakiPlum
import app.zaki.pet.core.designsystem.theme.ZakiTeal

enum class ZakiMascotStage {
    BABY,
    KID,
    TEEN,
    ADULT
}

enum class ZakiMascotOutfit {
    NONE,
    SCARF,
    VEST,
    CAPE,
    ROBE
}

enum class ZakiMascotPerformance {
    CALM,
    BOUNCE,
    GIGGLE,
    CHEER,
    THINK,
    WIGGLE
}

private data class MascotMotionSpec(
    val bounceDp: Float,
    val swayDegrees: Float,
    val earPerk: Float,
    val bounceMillis: Int,
    val swayMillis: Int,
    val blinkMillis: Int
)

private class MascotMotion(
    val breath: State<Float>,
    val blink: State<Float>,
    val bounce: State<Float>,
    val sway: State<Float>,
    val earPerk: Float
)

private data class MascotSparkle(val x: Float, val y: Float, val radius: Float)

private val cheerSparkles = listOf(
    MascotSparkle(x = 15f, y = 30f, radius = 3.2f),
    MascotSparkle(x = 93f, y = 27f, radius = 3.6f),
    MascotSparkle(x = 8f, y = 58f, radius = 2.6f),
    MascotSparkle(x = 99f, y = 56f, radius = 2.8f),
    MascotSparkle(x = 54f, y = 7f, radius = 3.4f)
)

@Composable
fun ZakiMascot(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    showHalo: Boolean = true,
    stage: ZakiMascotStage = ZakiMascotStage.BABY,
    outfit: ZakiMascotOutfit = ZakiMascotOutfit.NONE,
    performance: ZakiMascotPerformance = ZakiMascotPerformance.CALM
) {
    val motion = if (animated) {
        key(performance) { rememberMascotMotion(performance) }
    } else {
        null
    }
    val haloColor = MaterialTheme.colorScheme.primaryContainer
    val semanticsModifier = if (contentDescription == null) {
        Modifier
    } else {
        Modifier.semantics { this.contentDescription = contentDescription }
    }

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                val breath = motion?.breath?.value ?: 1f
                scaleX = 1f + (breath - 1f) * 0.4f
                scaleY = breath
                translationY = -(motion?.bounce?.value ?: 0f)
                rotationZ = motion?.sway?.value ?: 0f
                transformOrigin = TransformOrigin(0.5f, 0.9f)
            }
            .then(semanticsModifier)
    ) {
        val blink = motion?.blink?.value ?: 0f
        val earPerk = motion?.earPerk ?: 0f
        val side = minOf(size.width, size.height)
        val offsetX = (size.width - side) / 2f
        val offsetY = (size.height - side) / 2f
        withTransform({
            translate(offsetX, offsetY)
            scale(scaleX = side / 108f, scaleY = side / 108f, pivot = Offset.Zero)
        }) {
            if (showHalo) {
                drawCircle(
                    color = haloColor.copy(alpha = 0.55f),
                    radius = 50f,
                    center = Offset(54f, 54f)
                )
            }

            drawEars(stage = stage, earPerk = earPerk)
            drawFace()
            if (stage == ZakiMascotStage.TEEN || stage == ZakiMascotStage.ADULT) {
                drawCheekFluff()
            }
            drawMuzzleAndEyes(blink = blink)
            drawOutfit(outfit = outfit)
            if (performance == ZakiMascotPerformance.CHEER) {
                drawCheerSparkles()
            }
        }
    }
}

@Composable
private fun rememberMascotMotion(performance: ZakiMascotPerformance): MascotMotion {
    val spec = motionSpecFor(performance)
    val bouncePx = with(LocalDensity.current) { spec.bounceDp.dp.toPx() }
    val transition = rememberInfiniteTransition(label = "zaki-motion-$performance")
    val breath = transition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3200
                0.985f at 0
                1.015f at 1600
                0.985f at 3200
            }
        ),
        label = "zaki-breath"
    )
    val blink = transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = spec.blinkMillis
                val holdUntil = spec.blinkMillis - 600
                0f at 0
                0f at holdUntil
                1f at holdUntil + 120
                1f at holdUntil + 220
                0f at spec.blinkMillis
            }
        ),
        label = "zaki-blink"
    )
    val bounce = transition.animateFloat(
        initialValue = 0f,
        targetValue = bouncePx,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = spec.bounceMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zaki-bounce"
    )
    val sway = transition.animateFloat(
        initialValue = 0f,
        targetValue = spec.swayDegrees,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = spec.swayMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zaki-sway"
    )
    return MascotMotion(
        breath = breath,
        blink = blink,
        bounce = bounce,
        sway = sway,
        earPerk = spec.earPerk
    )
}

private fun motionSpecFor(performance: ZakiMascotPerformance): MascotMotionSpec = when (performance) {
    ZakiMascotPerformance.CALM -> MascotMotionSpec(0f, 0f, 0f, 600, 900, 5600)
    ZakiMascotPerformance.BOUNCE -> MascotMotionSpec(9f, 2f, 0.85f, 300, 600, 4400)
    ZakiMascotPerformance.GIGGLE -> MascotMotionSpec(4f, 5f, 0.6f, 210, 220, 4300)
    ZakiMascotPerformance.CHEER -> MascotMotionSpec(7f, 0f, 1f, 320, 700, 5000)
    ZakiMascotPerformance.THINK -> MascotMotionSpec(1.5f, -3f, 1f, 900, 1400, 6000)
    ZakiMascotPerformance.WIGGLE -> MascotMotionSpec(3f, 7f, 0.5f, 260, 150, 4400)
}

private fun DrawScope.drawEars(stage: ZakiMascotStage, earPerk: Float) {
    val perk = earPerk.coerceIn(0f, 1f)
    val baseTipY = when (stage) {
        ZakiMascotStage.BABY -> 26f
        ZakiMascotStage.KID -> 20f
        ZakiMascotStage.TEEN -> 14f
        ZakiMascotStage.ADULT -> 8f
    }
    val earTipY = baseTipY - 5f * perk
    val innerTipY = earTipY + 10f
    val leftOuterTipX = 22f - 2f * perk
    val rightOuterTipX = 86f + 2f * perk
    val leftInnerTipX = 27f - 1.2f * perk
    val rightInnerTipX = 81f + 1.2f * perk
    val leftEar = Path().apply {
        moveTo(28f, 54f)
        lineTo(leftOuterTipX, earTipY)
        lineTo(46f, 38f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(80f, 54f)
        lineTo(rightOuterTipX, earTipY)
        lineTo(62f, 38f)
        close()
    }
    drawPath(leftEar, ZakiOrange)
    drawPath(rightEar, ZakiOrange)

    val leftInnerEar = Path().apply {
        moveTo(31f, 46f)
        lineTo(leftInnerTipX, innerTipY)
        lineTo(42f, 38f)
        close()
    }
    val rightInnerEar = Path().apply {
        moveTo(77f, 46f)
        lineTo(rightInnerTipX, innerTipY)
        lineTo(66f, 38f)
        close()
    }
    drawPath(leftInnerEar, ZakiCream)
    drawPath(rightInnerEar, ZakiCream)
}

private fun DrawScope.drawCheerSparkles() {
    cheerSparkles.forEach { sparkle ->
        drawSparkle(center = Offset(sparkle.x, sparkle.y), radius = sparkle.radius)
    }
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float) {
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
}

private fun DrawScope.drawFace() {
    val head = Path().apply {
        moveTo(54f, 36f)
        cubicTo(72f, 36f, 83f, 48f, 83f, 64f)
        cubicTo(83f, 80f, 71f, 92f, 54f, 92f)
        cubicTo(37f, 92f, 25f, 80f, 25f, 64f)
        cubicTo(25f, 48f, 36f, 36f, 54f, 36f)
        close()
    }
    drawPath(head, ZakiOrange)
}

private fun DrawScope.drawCheekFluff() {
    val leftFluff = Path().apply {
        moveTo(31f, 72f)
        lineTo(17f, 77f)
        lineTo(30f, 80f)
        lineTo(21f, 86f)
        lineTo(34f, 85f)
        close()
    }
    val rightFluff = Path().apply {
        moveTo(77f, 72f)
        lineTo(91f, 77f)
        lineTo(78f, 80f)
        lineTo(87f, 86f)
        lineTo(74f, 85f)
        close()
    }
    drawPath(leftFluff, ZakiCream)
    drawPath(rightFluff, ZakiCream)
}

private fun DrawScope.drawMuzzleAndEyes(blink: Float) {
    val muzzle = Path().apply {
        moveTo(54f, 60f)
        cubicTo(64f, 60f, 71f, 67f, 71f, 76f)
        cubicTo(71f, 85f, 63f, 91f, 54f, 91f)
        cubicTo(45f, 91f, 37f, 85f, 37f, 76f)
        cubicTo(37f, 67f, 44f, 60f, 54f, 60f)
        close()
    }
    drawPath(muzzle, ZakiCream)

    drawCircle(ZakiBlush, radius = 3f, center = Offset(42f, 72f))
    drawCircle(ZakiBlush, radius = 3f, center = Offset(66f, 72f))

    val eyeHeight = 8f * (1f - 0.9f * blink)
    drawOval(
        color = ZakiBrown,
        topLeft = Offset(39f, 62f - eyeHeight / 2f),
        size = Size(8f, eyeHeight)
    )
    drawOval(
        color = ZakiBrown,
        topLeft = Offset(61f, 62f - eyeHeight / 2f),
        size = Size(8f, eyeHeight)
    )
    if (blink < 0.4f) {
        drawCircle(
            color = Color.White,
            radius = 1.3f,
            center = Offset(44.3f, 60.7f)
        )
        drawCircle(
            color = Color.White,
            radius = 1.3f,
            center = Offset(66.3f, 60.7f)
        )
    }

    val nose = Path().apply {
        moveTo(50f, 72f)
        quadraticTo(54f, 69.5f, 58f, 72f)
        quadraticTo(58f, 76.5f, 54f, 78f)
        quadraticTo(50f, 76.5f, 50f, 72f)
        close()
    }
    drawPath(nose, ZakiBrown)

    val smile = Path().apply {
        moveTo(54f, 78f)
        lineTo(54f, 81f)
        moveTo(54f, 81f)
        quadraticTo(50f, 85f, 46f, 82f)
        moveTo(54f, 81f)
        quadraticTo(58f, 85f, 62f, 82f)
    }
    drawPath(
        path = smile,
        color = ZakiBrown,
        style = Stroke(width = 2f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawOutfit(outfit: ZakiMascotOutfit) {
    when (outfit) {
        ZakiMascotOutfit.NONE -> Unit
        ZakiMascotOutfit.SCARF -> drawScarf()
        ZakiMascotOutfit.VEST -> drawVest()
        ZakiMascotOutfit.CAPE -> drawCape()
        ZakiMascotOutfit.ROBE -> drawRobe()
    }
}

private fun DrawScope.drawScarf() {
    drawRoundRect(
        color = ZakiTeal,
        topLeft = Offset(64f, 88f),
        size = Size(13f, 18f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = ZakiTeal,
        topLeft = Offset(24f, 84f),
        size = Size(60f, 13f),
        cornerRadius = CornerRadius(6.5f, 6.5f)
    )
    drawRoundRect(
        color = ZakiCream,
        topLeft = Offset(28f, 88f),
        size = Size(52f, 2.6f),
        cornerRadius = CornerRadius(1.3f, 1.3f)
    )
    drawRoundRect(
        color = ZakiCream,
        topLeft = Offset(63f, 98f),
        size = Size(10f, 2.6f),
        cornerRadius = CornerRadius(1.3f, 1.3f)
    )
}

private fun DrawScope.drawVest() {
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
    drawPath(leftPanel, ZakiLeaf)
    drawPath(rightPanel, ZakiLeaf)
    drawLine(
        color = ZakiCream,
        start = Offset(45f, 93f),
        end = Offset(48f, 105f),
        strokeWidth = 1.8f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = ZakiCream,
        start = Offset(63f, 93f),
        end = Offset(60f, 105f),
        strokeWidth = 1.8f,
        cap = StrokeCap.Round
    )
    drawCircle(ZakiGold, radius = 2.2f, center = Offset(37f, 99f))
    drawCircle(ZakiGold, radius = 2.2f, center = Offset(71f, 99f))
}

private fun DrawScope.drawCape() {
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
    drawPath(leftCape, ZakiMidnight)
    drawPath(rightCape, ZakiMidnight)
    drawRoundRect(
        color = ZakiMidnight,
        topLeft = Offset(32f, 85f),
        size = Size(44f, 12f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawCircle(ZakiGold, radius = 2.4f, center = Offset(44f, 91f))
    drawCircle(ZakiGold, radius = 2.4f, center = Offset(64f, 91f))
    drawCircle(ZakiGold, radius = 1.6f, center = Offset(20f, 100f))
    drawCircle(ZakiGold, radius = 1.6f, center = Offset(88f, 100f))
}

private fun DrawScope.drawRobe() {
    val robe = Path().apply {
        moveTo(28f, 88f)
        lineTo(80f, 88f)
        quadraticTo(88f, 94f, 90f, 106f)
        lineTo(18f, 106f)
        quadraticTo(20f, 94f, 28f, 88f)
        close()
    }
    drawPath(robe, ZakiPlum)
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
    drawRoundRect(
        color = ZakiGold,
        topLeft = Offset(21f, 103f),
        size = Size(66f, 2.6f),
        cornerRadius = CornerRadius(1.3f, 1.3f)
    )
}
