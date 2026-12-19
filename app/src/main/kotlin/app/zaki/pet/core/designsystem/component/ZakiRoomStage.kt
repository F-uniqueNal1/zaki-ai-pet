package app.zaki.pet.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.designsystem.theme.extendedColors

private const val ROOM_AMBIENT_DURATION_MILLIS = 7_000
private const val ROOM_EFFECT_DURATION_MILLIS = 1_500
private const val STATIC_AMBIENT_PHASE = 0.35f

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
    onMascotInteraction: (ZakiMascotInteraction) -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {}
) {
    val roomPalettes = MaterialTheme.extendedColors.roomPalettes
    val palette = roomPalettes[roomStyle] ?: roomPalettes.getValue(ZakiRoomStyle.LIVING_ROOM)
    val decoration = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.extendedColors.star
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
            val phase = ambientState?.value ?: STATIC_AMBIENT_PHASE
            drawZakiRoomBackdrop(
                roomStyle = roomStyle,
                palette = palette,
                decoration = decoration,
                accent = accent,
                phase = phase
            )
            drawZakiRoomFurniture(
                roomStyle = roomStyle,
                palette = palette,
                decoration = decoration,
                accent = accent,
                phase = phase
            )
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
            onInteraction = onMascotInteraction
        )
        Canvas(modifier = Modifier.matchParentSize()) {
            val phase = ambientState?.value ?: STATIC_AMBIENT_PHASE
            drawZakiRoomForeground(
                roomStyle = roomStyle,
                palette = palette,
                accent = accent,
                phase = phase
            )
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
        overlay()
    }
}
