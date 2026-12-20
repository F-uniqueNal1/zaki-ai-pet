package app.zaki.pet.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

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

enum class ZakiMascotInteraction {
    POKE,
    TICKLE,
    PET
}

private enum class MascotReaction {
    NONE,
    SURPRISED,
    GIGGLY,
    HAPPY
}

internal enum class MascotMood {
    CALM,
    HAPPY,
    GIGGLY,
    SURPRISED,
    THINKING,
    WIGGLY,
    CHEERFUL
}

internal data class MascotSparkle(val x: Float, val y: Float, val radius: Float)

internal val cheerSparkles = listOf(
    MascotSparkle(x = 15f, y = 30f, radius = 3.2f),
    MascotSparkle(x = 93f, y = 27f, radius = 3.6f),
    MascotSparkle(x = 8f, y = 58f, radius = 2.6f),
    MascotSparkle(x = 99f, y = 56f, radius = 2.8f),
    MascotSparkle(x = 54f, y = 7f, radius = 3.4f)
)

private const val DESIGN_SIZE = 108f
private const val CAMERA_DISTANCE_DP = 12f
private const val MAX_BOUNCE_DP = 9f
private const val TICKLE_TRAVEL_PX = 36f
private const val TAP_TRAVEL_PX = 22f
private const val LONG_PRESS_MILLIS = 520L
private const val GAZE_RESET_DELAY_MILLIS = 1_500L
private const val REACTION_HOLD_MILLIS = 1_350L
private const val BODY_TILT_DEGREES = 2.6f
private const val HEAD_TILT_DEGREES = 6.5f
private const val MAX_ROTATION_X = 8f
private const val MAX_ROTATION_Y = 12f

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
    val earTwitch: State<Float>,
    val earPerk: Float
)

private data class MascotEyes(val gaze: Offset, val blink: Float)

private data class MascotEars(val perk: Float, val twitch: Float)

private data class MascotScene(
    val stage: ZakiMascotStage,
    val outfit: ZakiMascotOutfit,
    val mood: MascotMood,
    val mouthOpen: Float,
    val eyes: MascotEyes,
    val ears: MascotEars,
    val reaction: MascotReaction,
    val showHalo: Boolean,
    val haloColor: Color,
    val tilt: Offset,
    val shadowLift: Float
)

@Composable
fun ZakiMascot(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    showHalo: Boolean = true,
    stage: ZakiMascotStage = ZakiMascotStage.BABY,
    outfit: ZakiMascotOutfit = ZakiMascotOutfit.NONE,
    performance: ZakiMascotPerformance = ZakiMascotPerformance.CALM,
    speaking: Boolean = false,
    mouthOpenOverride: Float? = null,
    onInteraction: (ZakiMascotInteraction) -> Unit = {}
) {
    val motion = rememberMascotMotionOrNull(animated = animated, performance = performance)
    val speechMotion = rememberSpeechMotionOrNull(animated = animated, speaking = speaking)
    var reaction by remember { mutableStateOf(MascotReaction.NONE) }
    var reactionId by remember { mutableIntStateOf(0) }
    val squashX = remember { Animatable(1f) }
    val squashY = remember { Animatable(1f) }
    val earTwitch = remember { Animatable(0f) }
    var gazeTarget by remember { mutableStateOf(Offset.Zero) }
    var gazeReleaseTick by remember { mutableIntStateOf(0) }
    val gaze by animateOffsetAsState(
        targetValue = gazeTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "zaki-gaze"
    )
    val density = LocalDensity.current
    val cameraDistancePx = with(density) { CAMERA_DISTANCE_DP.dp.toPx() }
    val maxBouncePx = with(density) { MAX_BOUNCE_DP.dp.toPx() }
    val currentOnInteraction by rememberUpdatedState(onInteraction)
    val triggerInteraction: (ZakiMascotInteraction) -> Unit = { interaction ->
        reaction = interaction.toMascotReaction()
        reactionId += 1
        currentOnInteraction(interaction)
    }
    MascotReactionAnimations(
        reactionId = reactionId,
        reaction = reaction,
        squashX = squashX,
        squashY = squashY,
        earTwitch = earTwitch,
        onReactionFinished = { reaction = MascotReaction.NONE }
    )
    MascotGazeRelease(
        releaseTick = gazeReleaseTick,
        onReset = { gazeTarget = Offset.Zero }
    )
    val mood = resolveMascotMood(performance = performance, reaction = reaction)
    val mouthOpen = mouthOpenOverride?.coerceIn(0f, 1f)
        ?: resolveMouthOpen(mood = mood, speech = speechMotion?.value ?: 0f)
    val scene = MascotScene(
        stage = stage,
        outfit = outfit,
        mood = mood,
        mouthOpen = mouthOpen,
        eyes = MascotEyes(gaze = gaze, blink = motion?.blink?.value ?: 0f),
        ears = MascotEars(
            perk = motion?.earPerk ?: 0f,
            twitch = maxOf(motion?.earTwitch?.value ?: 0f, earTwitch.value)
        ),
        reaction = reaction,
        showHalo = showHalo,
        haloColor = MaterialTheme.colorScheme.primaryContainer,
        tilt = gaze,
        shadowLift = ((motion?.bounce?.value ?: 0f) / maxBouncePx).coerceIn(0f, 1f)
    )
    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .mascotTransform(
                motion = motion,
                squashX = squashX,
                squashY = squashY,
                tilt = gaze,
                cameraDistancePx = cameraDistancePx
            )
            .mascotTouchInputs(
                animated = animated,
                onGaze = { position, canvasSize -> gazeTarget = normalizedGaze(position, canvasSize) },
                onGazeRelease = { gazeReleaseTick += 1 },
                onInteraction = triggerInteraction
            )
            .mascotSemantics(contentDescription)
    ) {
        val side = minOf(size.width, size.height)
        val offsetX = (size.width - side) / 2f
        val offsetY = (size.height - side) / 2f
        withTransform({
            translate(offsetX, offsetY)
            scale(scaleX = side / DESIGN_SIZE, scaleY = side / DESIGN_SIZE, pivot = Offset.Zero)
        }) {
            drawMascotScene(scene)
        }
    }
}

@Composable
private fun rememberMascotMotionOrNull(animated: Boolean, performance: ZakiMascotPerformance): MascotMotion? =
    if (animated) {
        key(performance) { rememberMascotMotion(performance) }
    } else {
        null
    }

@Composable
private fun rememberSpeechMotionOrNull(animated: Boolean, speaking: Boolean): State<Float>? =
    if (animated && speaking) {
        rememberSpeechMouthMotion()
    } else {
        null
    }

@Composable
private fun MascotReactionAnimations(
    reactionId: Int,
    reaction: MascotReaction,
    squashX: Animatable<Float, *>,
    squashY: Animatable<Float, *>,
    earTwitch: Animatable<Float, *>,
    onReactionFinished: () -> Unit
) {
    LaunchedEffect(reactionId) {
        if (reactionId == 0) return@LaunchedEffect
        when (reaction) {
            MascotReaction.SURPRISED -> animateSquash(squashX, squashY, squashXTarget = 1.16f, squashYTarget = 0.84f)
            MascotReaction.GIGGLY -> animateSquash(squashX, squashY, squashXTarget = 0.92f, squashYTarget = 1.09f)
            MascotReaction.HAPPY -> animateSquash(squashX, squashY, squashXTarget = 1.08f, squashYTarget = 0.92f)
            MascotReaction.NONE -> Unit
        }
        delay(REACTION_HOLD_MILLIS)
        onReactionFinished()
    }
    LaunchedEffect(reactionId) {
        if (reactionId == 0) return@LaunchedEffect
        earTwitch.snapTo(1f)
        earTwitch.animateTo(0f, animationSpec = spring(stiffness = Spring.StiffnessLow))
    }
}

@Composable
private fun MascotGazeRelease(releaseTick: Int, onReset: () -> Unit) {
    LaunchedEffect(releaseTick) {
        if (releaseTick == 0) return@LaunchedEffect
        delay(GAZE_RESET_DELAY_MILLIS)
        onReset()
    }
}

private fun Modifier.mascotTransform(
    motion: MascotMotion?,
    squashX: Animatable<Float, *>,
    squashY: Animatable<Float, *>,
    tilt: Offset,
    cameraDistancePx: Float
): Modifier = graphicsLayer {
    val breath = motion?.breath?.value ?: 1f
    scaleX = (1f + (breath - 1f) * 0.4f) * squashX.value
    scaleY = breath * squashY.value
    translationY = -(motion?.bounce?.value ?: 0f)
    rotationZ = motion?.sway?.value ?: 0f
    rotationX = -tilt.y * MAX_ROTATION_X
    rotationY = tilt.x * MAX_ROTATION_Y
    cameraDistance = cameraDistancePx
    transformOrigin = TransformOrigin(0.5f, 0.9f)
}

private fun Modifier.mascotSemantics(contentDescription: String?): Modifier = if (contentDescription == null) {
    this
} else {
    semantics { this.contentDescription = contentDescription }
}

private fun Modifier.mascotTouchInputs(
    animated: Boolean,
    onGaze: (Offset, IntSize) -> Unit,
    onGazeRelease: () -> Unit,
    onInteraction: (ZakiMascotInteraction) -> Unit
): Modifier = if (animated) {
    this
        .mascotGazeTracker(onGaze = onGaze, onGazeRelease = onGazeRelease)
        .mascotPressDetector(onInteraction = onInteraction)
} else {
    this
}

private fun Modifier.mascotGazeTracker(onGaze: (Offset, IntSize) -> Unit, onGazeRelease: () -> Unit): Modifier =
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.lastOrNull() ?: continue
                onGaze(change.position, size)
                if (event.type == PointerEventType.Release) {
                    onGazeRelease()
                }
            }
        }
    }

private fun Modifier.mascotPressDetector(onInteraction: (ZakiMascotInteraction) -> Unit): Modifier =
    pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var travel = 0f
            var lastPosition = down.position
            var lastUptime = down.uptimeMillis
            var tickled = false
            var tracking = true
            while (tracking) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id }
                if (change != null && change.pressed) {
                    lastUptime = change.uptimeMillis
                    travel += (change.position - lastPosition).getDistance()
                    lastPosition = change.position
                    if (!tickled && travel > TICKLE_TRAVEL_PX) {
                        tickled = true
                        onInteraction(ZakiMascotInteraction.TICKLE)
                    }
                } else {
                    tracking = false
                }
            }
            if (!tickled) {
                val heldLong = lastUptime - down.uptimeMillis >= LONG_PRESS_MILLIS
                onInteraction(resolveTapInteraction(heldLong = heldLong, travel = travel))
            }
        }
    }

private fun resolveTapInteraction(heldLong: Boolean, travel: Float): ZakiMascotInteraction = when {
    heldLong && travel <= TAP_TRAVEL_PX -> ZakiMascotInteraction.PET
    travel <= TAP_TRAVEL_PX -> ZakiMascotInteraction.POKE
    else -> ZakiMascotInteraction.PET
}

private fun ZakiMascotInteraction.toMascotReaction(): MascotReaction = when (this) {
    ZakiMascotInteraction.POKE -> MascotReaction.SURPRISED
    ZakiMascotInteraction.TICKLE -> MascotReaction.GIGGLY
    ZakiMascotInteraction.PET -> MascotReaction.HAPPY
}

private fun DrawScope.drawMascotScene(scene: MascotScene) {
    if (scene.showHalo) {
        drawMascotHalo(haloColor = scene.haloColor)
    }
    drawGroundShadow3D(
        tiltX = scene.tilt.x,
        lift = scene.shadowLift,
        mood = scene.mood
    )
    val bodyTilt = scene.tilt.x * BODY_TILT_DEGREES
    val headTilt = scene.tilt.x * HEAD_TILT_DEGREES
    withTransform({ rotate(degrees = bodyTilt, pivot = Offset(54f, 92f)) }) {
        drawBody(stage = scene.stage)
    }
    drawNeckAmbientOcclusion()
    withTransform({ rotate(degrees = headTilt, pivot = Offset(54f, 84f)) }) {
        drawEars(stage = scene.stage, earPerk = scene.ears.perk, twitch = scene.ears.twitch)
        drawHead(stage = scene.stage)
        drawHeadRimLight()
        drawCheekFluffIfNeeded(stage = scene.stage)
        drawMuzzle()
        drawEyes(gaze = scene.eyes.gaze, blink = scene.eyes.blink, mood = scene.mood)
        drawEyebrows(mood = scene.mood)
        drawNoseAndMouth(mood = scene.mood, mouthOpen = scene.mouthOpen)
    }
    withTransform({ rotate(degrees = bodyTilt, pivot = Offset(54f, 92f)) }) {
        drawOutfit(outfit = scene.outfit)
    }
    drawMoodEffects(mood = scene.mood, reaction = scene.reaction)
}

private fun DrawScope.drawCheekFluffIfNeeded(stage: ZakiMascotStage) {
    if (stage != ZakiMascotStage.BABY) {
        drawCheekFluff()
    }
}

private fun DrawScope.drawMoodEffects(mood: MascotMood, reaction: MascotReaction) {
    if (mood == MascotMood.CHEERFUL) {
        drawCheerSparkles()
    }
    if (reaction == MascotReaction.HAPPY || reaction == MascotReaction.GIGGLY) {
        drawPetHearts()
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
                durationMillis = 3_200
                0.985f at 0
                1.015f at 1_600
                0.985f at 3_200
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
    val earTwitch = transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 5_600
                0f at 0
                0f at 4_500
                1f at 4_580
                0f at 4_700
                0.8f at 4_820
                0f at 4_960
                0f at 5_600
            }
        ),
        label = "zaki-ear-twitch"
    )
    return MascotMotion(
        breath = breath,
        blink = blink,
        bounce = bounce,
        sway = sway,
        earTwitch = earTwitch,
        earPerk = spec.earPerk
    )
}

@Composable
private fun rememberSpeechMouthMotion(): State<Float> {
    val transition = rememberInfiniteTransition(label = "zaki-speech-mouth")
    return transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 460
                0.1f at 0
                0.85f at 90
                0.25f at 180
                0.75f at 270
                0.2f at 360
                0.55f at 420
                0.1f at 460
            }
        ),
        label = "zaki-lip-sync"
    )
}

private suspend fun animateSquash(
    squashX: Animatable<Float, *>,
    squashY: Animatable<Float, *>,
    squashXTarget: Float,
    squashYTarget: Float
) {
    squashX.animateTo(squashXTarget, animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing))
    squashY.animateTo(squashYTarget, animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing))
    squashX.animateTo(1f, animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessLow))
    squashY.animateTo(1f, animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessLow))
}

private fun normalizedGaze(position: Offset, size: IntSize): Offset {
    if (size.width <= 0 || size.height <= 0) return Offset.Zero
    val x = ((position.x / size.width) * 2f - 1f).coerceIn(-1f, 1f)
    val y = ((position.y / size.height) * 2f - 1f).coerceIn(-1f, 1f)
    return Offset(x, y)
}

private fun resolveMascotMood(performance: ZakiMascotPerformance, reaction: MascotReaction): MascotMood =
    when (reaction) {
        MascotReaction.SURPRISED -> MascotMood.SURPRISED
        MascotReaction.GIGGLY -> MascotMood.GIGGLY
        MascotReaction.HAPPY -> MascotMood.HAPPY
        MascotReaction.NONE -> when (performance) {
            ZakiMascotPerformance.CALM -> MascotMood.CALM
            ZakiMascotPerformance.BOUNCE -> MascotMood.HAPPY
            ZakiMascotPerformance.GIGGLE -> MascotMood.GIGGLY
            ZakiMascotPerformance.CHEER -> MascotMood.CHEERFUL
            ZakiMascotPerformance.THINK -> MascotMood.THINKING
            ZakiMascotPerformance.WIGGLE -> MascotMood.WIGGLY
        }
    }

private fun resolveMouthOpen(mood: MascotMood, speech: Float): Float = when {
    speech > 0.02f -> speech
    mood == MascotMood.SURPRISED -> 0.64f
    mood == MascotMood.GIGGLY -> 0.62f
    mood == MascotMood.CHEERFUL -> 0.5f
    mood == MascotMood.HAPPY -> 0.34f
    mood == MascotMood.WIGGLY -> 0.22f
    else -> 0f
}

private fun motionSpecFor(performance: ZakiMascotPerformance): MascotMotionSpec = when (performance) {
    ZakiMascotPerformance.CALM -> MascotMotionSpec(0f, 0f, 0f, 600, 900, 5_600)
    ZakiMascotPerformance.BOUNCE -> MascotMotionSpec(9f, 2f, 0.85f, 300, 600, 4_400)
    ZakiMascotPerformance.GIGGLE -> MascotMotionSpec(4f, 5f, 0.6f, 210, 220, 4_300)
    ZakiMascotPerformance.CHEER -> MascotMotionSpec(7f, 0f, 1f, 320, 700, 5_000)
    ZakiMascotPerformance.THINK -> MascotMotionSpec(1.5f, -3f, 1f, 900, 1_400, 6_000)
    ZakiMascotPerformance.WIGGLE -> MascotMotionSpec(3f, 7f, 0.5f, 260, 150, 4_400)
}
