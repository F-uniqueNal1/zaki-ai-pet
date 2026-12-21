package app.zaki.pet.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.zaki.pet.core.designsystem.theme.ZakiRoomPalette
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.designsystem.theme.extendedColors

private const val ROOM_AMBIENT_DURATION_MILLIS = 7_000
private const val ROOM_EFFECT_DURATION_MILLIS = 1_500
private const val STATIC_AMBIENT_PHASE = 0.35f
private const val COMPANION_BASE_SIZE_DP = 84f
private const val NIGHT_OVERLAY_ALPHA = 0.36f
private const val NIGHT_STAR_COUNT = 7

@Composable
fun ZakiRoomStage(
    roomStyle: ZakiRoomStyle,
    stage: ZakiMascotStage,
    outfit: ZakiMascotOutfit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    performance: ZakiMascotPerformance = ZakiMascotPerformance.CALM,
    speaking: Boolean = false,
    effect: ZakiRoomEffect = ZakiRoomEffect.NONE,
    effectId: Long = 0L,
    nightMode: Boolean = false,
    companionContentDescription: String? = null,
    onMascotInteraction: (ZakiMascotInteraction) -> Unit = {},
    onCompanionTap: () -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val roomPalettes = MaterialTheme.extendedColors.roomPalettes
    val palette = roomPalettes[roomStyle] ?: roomPalettes.getValue(ZakiRoomStyle.LIVING_ROOM)
    val decoration = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.extendedColors.star
    var parallaxTarget by remember { mutableStateOf(0f) }
    val parallax by animateFloatAsState(
        targetValue = parallaxTarget,
        animationSpec = spring(),
        label = "zaki-room-parallax"
    )
    val ambientState: State<Float>? = if (animated) {
        val transition = rememberInfiniteTransition(label = "zaki-room-ambient")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = ROOM_AMBIENT_DURATION_MILLIS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "zaki-room-phase"
        )
    } else {
        null
    }
    val effectProgress = remember { Animatable(1f) }
    LaunchedEffect(effectId, effect, animated) {
        if (!animated || effectId == 0L || effect == ZakiRoomEffect.NONE) {
            effectProgress.snapTo(1f)
        } else {
            effectProgress.snapTo(0f)
            effectProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = ROOM_EFFECT_DURATION_MILLIS, easing = LinearEasing)
            )
        }
    }
    val mouthOpenOverride = if (effect == ZakiRoomEffect.FEED && animated) {
        feedMouthOpen(effectProgress.value)
    } else {
        null
    }

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.gradientStart, palette.gradientEnd)
                )
            )
            .roomParallaxTracker(onParallax = { value -> parallaxTarget = value })
            .semantics { this.contentDescription = contentDescription }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val phase = ambientState?.value ?: STATIC_AMBIENT_PHASE
            val layerShift = parallax * size.width
            withTransform({ translate(left = -layerShift * 0.012f, top = 0f) }) {
                drawZakiRoomBackdrop(
                    roomStyle = roomStyle,
                    palette = palette,
                    decoration = decoration,
                    accent = accent,
                    phase = phase
                )
            }
            drawZakiRoomPerspectiveFloor(
                roomStyle = roomStyle,
                palette = palette,
                phase = phase,
                parallax = parallax
            )
            withTransform({ translate(left = -layerShift * 0.020f, top = 0f) }) {
                drawZakiRoomFurniture(
                    roomStyle = roomStyle,
                    palette = palette,
                    decoration = decoration,
                    accent = accent,
                    phase = phase
                )
            }
        }
        ZakiMascot(
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxHeight(0.84f)
                .aspectRatio(1f),
            animated = animated,
            showHalo = false,
            stage = stage,
            outfit = outfit,
            performance = performance,
            speaking = speaking,
            mouthOpenOverride = mouthOpenOverride,
            onInteraction = onMascotInteraction
        )
        Canvas(modifier = Modifier.matchParentSize()) {
            val phase = ambientState?.value ?: STATIC_AMBIENT_PHASE
            val layerShift = parallax * size.width
            withTransform({ translate(left = layerShift * 0.028f, top = 0f) }) {
                drawZakiRoomForeground(
                    roomStyle = roomStyle,
                    palette = palette,
                    accent = accent,
                    phase = phase
                )
            }
            if (effect != ZakiRoomEffect.NONE) {
                drawZakiRoomEffect(
                    roomStyle = roomStyle,
                    palette = palette,
                    effect = effect,
                    progress = effectProgress.value,
                    phase = phase
                )
            }
        }
        if (nightMode) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawNightOverlay(palette = palette)
            }
        }
        ZakiCompanion(
            stage = stage,
            contentDescription = companionContentDescription,
            animated = animated,
            interactive = companionContentDescription != null,
            onTap = onCompanionTap,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(ZakiSpacing.xs)
                .size(COMPANION_BASE_SIZE_DP.dp * companionSizeFraction(stage))
        )
        overlay()
    }
}

private fun Modifier.roomParallaxTracker(onParallax: (Float) -> Unit): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.lastOrNull() ?: continue
            if (size.width > 0) {
                val normalized = ((change.position.x / size.width) * 2f - 1f).coerceIn(-1f, 1f)
                onParallax(normalized)
            }
            if (event.type == PointerEventType.Release) {
                onParallax(0f)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNightOverlay(palette: ZakiRoomPalette) {
    drawRect(color = palette.shade.copy(alpha = NIGHT_OVERLAY_ALPHA))
    val width = size.width
    val height = size.height
    val side = minOf(width, height)
    for (index in 0 until NIGHT_STAR_COUNT) {
        val x = width * ((index * 37 % 89) / 89f)
        val y = height * (0.08f + ((index * 23 % 41) / 41f) * 0.34f)
        drawCircle(
            color = palette.glow.copy(alpha = 0.55f + (index % 3) * 0.12f),
            radius = side * (0.007f + (index % 2) * 0.004f),
            center = androidx.compose.ui.geometry.Offset(x, y)
        )
    }
    drawCircle(
        color = palette.glow.copy(alpha = 0.55f),
        radius = side * 0.055f,
        center = androidx.compose.ui.geometry.Offset(width * 0.84f, height * 0.14f)
    )
}
