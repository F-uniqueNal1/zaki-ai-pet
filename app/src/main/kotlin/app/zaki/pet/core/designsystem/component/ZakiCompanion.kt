package app.zaki.pet.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import app.zaki.pet.core.designsystem.theme.extendedColors
import kotlinx.coroutines.delay

private const val COMPANION_DESIGN_SIZE = 64f
private const val COMPANION_HOLD_MILLIS = 950L
private const val TAU = 6.2831855f
private const val HALF = 0.5f

internal enum class CompanionGrowth {
    BABY,
    KID,
    TEEN,
    ADULT
}

internal fun ZakiMascotStage.toCompanionGrowth(): CompanionGrowth = when (this) {
    ZakiMascotStage.BABY -> CompanionGrowth.BABY
    ZakiMascotStage.KID -> CompanionGrowth.KID
    ZakiMascotStage.TEEN -> CompanionGrowth.TEEN
    ZakiMascotStage.ADULT -> CompanionGrowth.ADULT
}

internal fun companionSizeFraction(stage: ZakiMascotStage): Float = when (stage) {
    ZakiMascotStage.BABY -> 0.72f
    ZakiMascotStage.KID -> 0.82f
    ZakiMascotStage.TEEN -> 0.92f
    ZakiMascotStage.ADULT -> 1f
}

private data class CompanionVisual(
    val primary: Color,
    val secondary: Color,
    val cheek: Color,
    val star: Color,
    val eye: Color,
    val eyeHighlight: Color
)

/**
 * Tiny animated pet companion that sits next to Zaki in every room. It reacts when tapped
 * and its size/features evolve through the four [ZakiMascotStage] growth stages.
 */
@Composable
fun ZakiCompanion(
    stage: ZakiMascotStage,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    interactive: Boolean = true,
    onTap: () -> Unit = {}
) {
    val growth = stage.toCompanionGrowth()
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    val visual = CompanionVisual(
        primary = colorScheme.primary,
        secondary = colorScheme.secondaryContainer,
        cheek = extendedColors.happiness,
        star = extendedColors.star,
        eye = colorScheme.onSurface,
        eyeHighlight = colorScheme.onPrimary
    )
    val bounce = remember { Animatable(1f) }
    var tapCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(tapCount) {
        if (tapCount == 0) return@LaunchedEffect
        bounce.snapTo(0.86f)
        bounce.animateTo(
            targetValue = 1.08f,
            animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
        )
        bounce.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessLow)
        )
        delay(COMPANION_HOLD_MILLIS)
        tapCount -= 1
    }
    val hoverPhase = if (animated) {
        val transition = rememberInfiniteTransition(label = "zaki-companion-hover")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "zaki-companion-hover-phase"
        ).value
    } else {
        0f
    }
    val scale = companionSizeFraction(stage)
    val tapAction: () -> Unit = {
        tapCount += 1
        onTap()
    }
    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale * bounce.value
                scaleY = scale * bounce.value
            }
            .companionTapInput(enabled = interactive, onTap = tapAction)
            .companionSemantics(contentDescription = contentDescription, onClick = tapAction)
    ) {
        val side = minOf(size.width, size.height)
        val offsetX = (size.width - side) / 2f
        val offsetY = (size.height - side) / 2f
        val scaleFactor = side / COMPANION_DESIGN_SIZE
        drawCompanion(
            growth = growth,
            visual = visual,
            hover = hoverPhase,
            excited = tapCount > 0,
            offsetX = offsetX,
            offsetY = offsetY,
            scaleFactor = scaleFactor
        )
    }
}

private fun Modifier.companionTapInput(enabled: Boolean, onTap: () -> Unit): Modifier = if (enabled) {
    pointerInput(Unit) {
        detectTapGestures { onTap() }
    }
} else {
    this
}

private fun Modifier.companionSemantics(contentDescription: String?, onClick: () -> Unit): Modifier =
    if (contentDescription == null) {
        this
    } else {
        semantics {
            this.contentDescription = contentDescription
            role = Role.Button
            this.onClick(label = null) {
                onClick()
                true
            }
        }
    }

private fun DrawScope.drawCompanion(
    growth: CompanionGrowth,
    visual: CompanionVisual,
    hover: Float,
    excited: Boolean,
    offsetX: Float,
    offsetY: Float,
    scaleFactor: Float
) {
    val centerX = offsetX + 32f * scaleFactor
    val bob = hover * 2.4f * scaleFactor
    val baseY = offsetY + (24f - bob) * scaleFactor
    val bodyRadius = (
        when (growth) {
            CompanionGrowth.BABY -> 13f
            CompanionGrowth.KID -> 15f
            CompanionGrowth.TEEN -> 16.5f
            CompanionGrowth.ADULT -> 18f
        }
        ) * scaleFactor
    val ringColor = visual.primary.copy(alpha = 0.22f)
    drawCircle(
        color = ringColor,
        radius = bodyRadius * 1.55f,
        center = Offset(centerX, baseY),
        style = Stroke(width = 1.4f * scaleFactor)
    )
    drawGroundEllipse(
        center = Offset(centerX, offsetY + 53f * scaleFactor),
        width = bodyRadius * 2.1f,
        alpha = 0.22f,
        color = visual.eye
    )
    drawCompanionEars(growth, visual, centerX, baseY, bodyRadius, scaleFactor)
    drawCircle(color = visual.primary, radius = bodyRadius, center = Offset(centerX, baseY))
    drawCircle(
        color = visual.secondary,
        radius = bodyRadius * 0.62f,
        center = Offset(centerX, baseY + bodyRadius * 0.28f)
    )
    drawCompanionFace(growth, visual, centerX, baseY, bodyRadius, scaleFactor, excited)
    drawCompanionEvolutionMarks(growth, visual, centerX, baseY, bodyRadius, scaleFactor)
    if (excited) {
        drawCompanionHeart(visual, centerX, baseY - bodyRadius * 2.05f, 4.4f * scaleFactor)
    }
}

private fun DrawScope.drawGroundEllipse(center: Offset, width: Float, alpha: Float, color: Color) {
    drawOval(
        color = color.copy(alpha = alpha),
        topLeft = Offset(center.x - width / 2f, center.y - width * 0.16f),
        size = Size(width, width * 0.32f)
    )
}

private fun DrawScope.drawCompanionEars(
    growth: CompanionGrowth,
    visual: CompanionVisual,
    centerX: Float,
    baseY: Float,
    radius: Float,
    scaleFactor: Float
) {
    val earCount = when (growth) {
        CompanionGrowth.BABY -> 1
        else -> 2
    }
    val earTipY = baseY - radius * 1.85f
    if (earCount == 1) {
        val centerEar = Path().apply {
            moveTo(centerX - radius * 0.32f, baseY - radius * 0.86f)
            lineTo(centerX, earTipY)
            lineTo(centerX + radius * 0.32f, baseY - radius * 0.86f)
            close()
        }
        drawPath(centerEar, visual.primary)
        drawCircle(color = visual.star, radius = 2.2f * scaleFactor, center = Offset(centerX, earTipY))
        return
    }
    val spread = radius * 0.74f
    listOf(-1f, 1f).forEach { direction ->
        val ear = Path().apply {
            moveTo(centerX + direction * spread * 0.42f, baseY - radius * 0.82f)
            lineTo(centerX + direction * spread * 1.04f, earTipY + radius * 0.2f)
            lineTo(centerX + direction * spread * 1.10f, baseY - radius * 0.52f)
            close()
        }
        drawPath(ear, visual.primary)
    }
}

private fun DrawScope.drawCompanionFace(
    growth: CompanionGrowth,
    visual: CompanionVisual,
    centerX: Float,
    baseY: Float,
    radius: Float,
    scaleFactor: Float,
    excited: Boolean
) {
    val eyeY = baseY - radius * 0.08f
    val eyeDx = radius * 0.38f
    val eyeRadius = if (excited) radius * 0.10f else radius * 0.16f
    listOf(-1f, 1f).forEach { direction ->
        val eyeCenter = Offset(centerX + direction * eyeDx, eyeY)
        if (excited) {
            drawArc(
                color = visual.eye,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(eyeCenter.x - eyeRadius, eyeCenter.y - eyeRadius),
                size = Size(eyeRadius * 2f, eyeRadius * 2f),
                style = Stroke(width = 1.4f * scaleFactor)
            )
        } else {
            drawCircle(color = visual.eye, radius = eyeRadius, center = eyeCenter)
            drawCircle(
                color = visual.eyeHighlight.copy(alpha = 0.9f),
                radius = eyeRadius * 0.36f,
                center = Offset(eyeCenter.x - eyeRadius * 0.26f, eyeCenter.y - eyeRadius * 0.3f)
            )
        }
        drawCircle(
            color = visual.cheek.copy(alpha = 0.7f),
            radius = radius * 0.14f,
            center = Offset(centerX + direction * radius * 0.66f, baseY + radius * 0.22f)
        )
    }
    val mouthWidth = radius * 0.36f
    drawArc(
        color = visual.eye.copy(alpha = 0.8f),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(centerX - mouthWidth / 2f, baseY + radius * 0.08f),
        size = Size(mouthWidth, mouthWidth * 0.7f),
        style = Stroke(width = 1.2f * scaleFactor)
    )
    if (growth == CompanionGrowth.BABY) {
        drawCircle(
            color = visual.star.copy(alpha = 0.9f),
            radius = radius * 0.11f,
            center = Offset(centerX - radius * 0.72f, baseY - radius * 0.5f)
        )
    }
}

private fun DrawScope.drawCompanionEvolutionMarks(
    growth: CompanionGrowth,
    visual: CompanionVisual,
    centerX: Float,
    baseY: Float,
    radius: Float,
    scaleFactor: Float
) {
    when (growth) {
        CompanionGrowth.BABY -> Unit
        CompanionGrowth.KID -> {
            val tuft = Path().apply {
                moveTo(centerX - radius * 0.3f, baseY - radius * 0.98f)
                lineTo(centerX, baseY - radius * 1.22f)
                lineTo(centerX + radius * 0.3f, baseY - radius * 0.98f)
                close()
            }
            drawPath(tuft, visual.star)
        }
        CompanionGrowth.TEEN -> {
            listOf(-1f, 1f).forEach { direction ->
                drawCircle(
                    color = visual.star.copy(alpha = 0.85f),
                    radius = radius * 0.16f,
                    center = Offset(centerX + direction * radius * 1.18f, baseY - radius * 0.2f)
                )
            }
        }
        CompanionGrowth.ADULT -> {
            val crownY = baseY - radius * 1.18f
            val crown = Path().apply {
                moveTo(centerX - radius * 0.46f, crownY + radius * 0.3f)
                lineTo(centerX - radius * 0.5f, crownY - radius * 0.2f)
                lineTo(centerX - radius * 0.18f, crownY + radius * 0.04f)
                lineTo(centerX, crownY - radius * 0.32f)
                lineTo(centerX + radius * 0.18f, crownY + radius * 0.04f)
                lineTo(centerX + radius * 0.5f, crownY - radius * 0.2f)
                lineTo(centerX + radius * 0.46f, crownY + radius * 0.3f)
                close()
            }
            drawPath(crown, visual.star)
            for (index in 0 until 4) {
                val angle = index * TAU / 4f + hoverOffset(index)
                drawCircle(
                    color = visual.star.copy(alpha = 0.75f),
                    radius = 1.6f * scaleFactor,
                    center = Offset(
                        centerX + kotlin.math.cos(angle) * radius * 1.5f,
                        baseY + kotlin.math.sin(angle) * radius * 0.9f
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawCompanionHeart(visual: CompanionVisual, centerX: Float, centerY: Float, size: Float) {
    val heart = Path().apply {
        moveTo(centerX, centerY + size)
        cubicTo(
            centerX - size * 1.5f,
            centerY,
            centerX - size * 0.6f,
            centerY - size,
            centerX,
            centerY - size * 0.1f
        )
        cubicTo(
            centerX + size * 0.6f,
            centerY - size,
            centerX + size * 1.5f,
            centerY,
            centerX,
            centerY + size
        )
        close()
    }
    drawPath(heart, visual.cheek)
}

private fun hoverOffset(index: Int): Float = index * 0.35f + HALF * TAU * 0.1f
