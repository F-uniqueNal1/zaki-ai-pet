package app.zaki.pet.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlin.math.abs
import kotlinx.coroutines.delay

private const val REACTION_HOLD_MILLIS = 1_350L
private const val MAX_SWING_DEGREES = 22f
private const val SQUASH_DURATION_MILLIS = 90
private const val JUMP_RISE_MILLIS = 170
private const val DIZZY_SPIN_MILLIS = 900
private const val DIZZY_SPIN_RADIANS = 12.566371f
private const val SWING_IMPULSE_DEAD_ZONE = 0.05f
private const val SWING_BASE_STRENGTH = 0.7f
private const val SWING_ANGLE_BASE = 0.55f
private const val SWING_ANGLE_RANGE = 0.45f
private const val SWING_SHIFT_BASE = 0.45f
private const val SWING_SHIFT_RANGE = 0.55f
private const val EAR_TWITCH_TARGET = 1.5f
private const val EAR_RELAX_TARGET = 1f
private const val SQUASH_SPRING_DAMPING = 0.42f
private const val JUMP_SPRING_DAMPING = 0.45f
private const val SWING_ANGLE_DAMPING = 0.28f
private const val SWING_SHIFT_DAMPING = 0.32f

internal enum class MascotReaction {
    NONE,
    SURPRISED,
    GIGGLY,
    HAPPY,
    DIZZY,
    JUMP,
    EAR_TWITCH,
    SWING
}

internal class MascotReactionState {
    val squashX = Animatable(1f)
    val squashY = Animatable(1f)
    val earTwitch = Animatable(0f)
    val jumpLift = Animatable(0f)
    val swingAngle = Animatable(0f)
    val swingShift = Animatable(0f)
    val dizzySpin = Animatable(0f)
}

private data class SquashSpec(val x: Float, val y: Float)

internal fun ZakiMascotInteraction.toMascotReaction(): MascotReaction = when (this) {
    ZakiMascotInteraction.POKE -> MascotReaction.SURPRISED
    ZakiMascotInteraction.HEAD_TAP -> MascotReaction.DIZZY
    ZakiMascotInteraction.TICKLE, ZakiMascotInteraction.BELLY_RUB -> MascotReaction.GIGGLY
    ZakiMascotInteraction.PET -> MascotReaction.HAPPY
    ZakiMascotInteraction.FOOT_TAP -> MascotReaction.JUMP
    ZakiMascotInteraction.EAR_TAP -> MascotReaction.EAR_TWITCH
    ZakiMascotInteraction.SWING -> MascotReaction.SWING
}

private val MascotReaction.squashSpec: SquashSpec?
    get() = when (this) {
        MascotReaction.SURPRISED -> SquashSpec(x = 1.16f, y = 0.84f)
        MascotReaction.GIGGLY -> SquashSpec(x = 0.92f, y = 1.09f)
        MascotReaction.HAPPY -> SquashSpec(x = 1.08f, y = 0.92f)
        MascotReaction.DIZZY -> SquashSpec(x = 1.06f, y = 0.94f)
        MascotReaction.JUMP -> SquashSpec(x = 0.88f, y = 1.14f)
        MascotReaction.SWING -> SquashSpec(x = 0.86f, y = 1.12f)
        MascotReaction.EAR_TWITCH, MascotReaction.NONE -> null
    }

@Composable
internal fun MascotReactionAnimations(
    reactionId: Int,
    reaction: MascotReaction,
    state: MascotReactionState,
    swingImpulse: Float,
    jumpDistancePx: Float,
    maxSwingShiftPx: Float,
    onReactionFinished: () -> Unit
) {
    MascotSquashAnimation(reactionId = reactionId, reaction = reaction, state = state)
    MascotEarTwitchAnimation(reactionId = reactionId, reaction = reaction, state = state)
    MascotJumpAnimation(reactionId = reactionId, reaction = reaction, state = state, jumpDistancePx = jumpDistancePx)
    MascotSwingAnimation(
        reactionId = reactionId,
        reaction = reaction,
        state = state,
        swingImpulse = swingImpulse,
        maxSwingShiftPx = maxSwingShiftPx
    )
    MascotDizzyAnimation(reactionId = reactionId, reaction = reaction, state = state)
    MascotReactionHold(reactionId = reactionId, onReactionFinished = onReactionFinished)
}

@Composable
private fun MascotSquashAnimation(reactionId: Int, reaction: MascotReaction, state: MascotReactionState) {
    LaunchedEffect(reactionId) {
        if (reactionId == 0) return@LaunchedEffect
        val squash = reaction.squashSpec
        if (squash != null) {
            animateSquash(
                squashX = state.squashX,
                squashY = state.squashY,
                squashXTarget = squash.x,
                squashYTarget = squash.y
            )
        }
    }
}

@Composable
private fun MascotEarTwitchAnimation(reactionId: Int, reaction: MascotReaction, state: MascotReactionState) {
    LaunchedEffect(reactionId) {
        if (reactionId == 0) return@LaunchedEffect
        val target = if (reaction == MascotReaction.EAR_TWITCH) EAR_TWITCH_TARGET else EAR_RELAX_TARGET
        state.earTwitch.snapTo(target)
        state.earTwitch.animateTo(0f, animationSpec = spring(stiffness = Spring.StiffnessLow))
    }
}

@Composable
private fun MascotJumpAnimation(
    reactionId: Int,
    reaction: MascotReaction,
    state: MascotReactionState,
    jumpDistancePx: Float
) {
    LaunchedEffect(reactionId) {
        if (reactionId == 0) return@LaunchedEffect
        if (reaction == MascotReaction.JUMP) {
            state.jumpLift.snapTo(0f)
            state.jumpLift.animateTo(
                targetValue = jumpDistancePx,
                animationSpec = tween(durationMillis = JUMP_RISE_MILLIS, easing = FastOutSlowInEasing)
            )
            state.jumpLift.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = JUMP_SPRING_DAMPING, stiffness = Spring.StiffnessLow)
            )
        } else {
            state.jumpLift.snapTo(0f)
        }
    }
}

@Composable
private fun MascotSwingAnimation(
    reactionId: Int,
    reaction: MascotReaction,
    state: MascotReactionState,
    swingImpulse: Float,
    maxSwingShiftPx: Float
) {
    LaunchedEffect(reactionId) {
        if (reactionId == 0) return@LaunchedEffect
        if (reaction == MascotReaction.SWING) {
            val direction = if (swingImpulse < -SWING_IMPULSE_DEAD_ZONE) -1f else 1f
            val strength = swingImpulse.takeIf { impulse -> impulse != 0f } ?: SWING_BASE_STRENGTH
            val magnitude = abs(strength)
            val angleTarget = direction * MAX_SWING_DEGREES * (SWING_ANGLE_BASE + SWING_ANGLE_RANGE * magnitude)
            val shiftTarget = direction * maxSwingShiftPx * (SWING_SHIFT_BASE + SWING_SHIFT_RANGE * magnitude)
            state.swingAngle.snapTo(angleTarget)
            state.swingShift.snapTo(shiftTarget)
            state.swingAngle.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = SWING_ANGLE_DAMPING, stiffness = Spring.StiffnessLow)
            )
            state.swingShift.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = SWING_SHIFT_DAMPING, stiffness = Spring.StiffnessLow)
            )
        } else {
            state.swingAngle.snapTo(0f)
            state.swingShift.snapTo(0f)
        }
    }
}

@Composable
private fun MascotDizzyAnimation(reactionId: Int, reaction: MascotReaction, state: MascotReactionState) {
    LaunchedEffect(reactionId) {
        if (reactionId == 0) return@LaunchedEffect
        if (reaction == MascotReaction.DIZZY) {
            state.dizzySpin.snapTo(0f)
            state.dizzySpin.animateTo(
                targetValue = DIZZY_SPIN_RADIANS,
                animationSpec = tween(durationMillis = DIZZY_SPIN_MILLIS, easing = LinearEasing)
            )
        } else {
            state.dizzySpin.snapTo(0f)
        }
    }
}

@Composable
private fun MascotReactionHold(reactionId: Int, onReactionFinished: () -> Unit) {
    LaunchedEffect(reactionId) {
        if (reactionId == 0) return@LaunchedEffect
        delay(REACTION_HOLD_MILLIS)
        onReactionFinished()
    }
}

private suspend fun animateSquash(
    squashX: Animatable<Float, *>,
    squashY: Animatable<Float, *>,
    squashXTarget: Float,
    squashYTarget: Float
) {
    squashX.animateTo(
        squashXTarget,
        animationSpec = tween(durationMillis = SQUASH_DURATION_MILLIS, easing = FastOutSlowInEasing)
    )
    squashY.animateTo(
        squashYTarget,
        animationSpec = tween(durationMillis = SQUASH_DURATION_MILLIS, easing = FastOutSlowInEasing)
    )
    squashX.animateTo(1f, animationSpec = spring(dampingRatio = SQUASH_SPRING_DAMPING, stiffness = Spring.StiffnessLow))
    squashY.animateTo(1f, animationSpec = spring(dampingRatio = SQUASH_SPRING_DAMPING, stiffness = Spring.StiffnessLow))
}
