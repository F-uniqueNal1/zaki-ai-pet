package app.zaki.pet.feature.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.drawBasketballHoop
import app.zaki.pet.core.designsystem.component.drawBasketballShot
import app.zaki.pet.core.designsystem.component.drawBubble
import app.zaki.pet.core.designsystem.component.drawDrumPad
import app.zaki.pet.core.designsystem.component.drawLampIcon
import app.zaki.pet.core.designsystem.component.drawShowerIcon
import app.zaki.pet.core.designsystem.component.drawSleepZzz
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.designsystem.theme.extendedColors

private const val BUBBLE_COUNT = 5
private const val BUBBLE_HIT_RADIUS = 0.16f
private const val BUBBLE_POP_MILLIS = 420L
private const val SHOT_MILLIS = 520
private const val DRUM_COUNT = 3
private const val DRUM_HIT_MILLIS = 180L

internal data class RoomTap(val x: Float, val y: Float)

internal fun nearestBubbleIndex(tap: RoomTap, bubblePositions: List<RoomTap>): Int? {
    val hitRadius = BUBBLE_HIT_RADIUS
    var bestIndex: Int? = null
    var bestDistance = Float.MAX_VALUE
    bubblePositions.forEachIndexed { index, bubble ->
        val dx = bubble.x - tap.x
        val dy = bubble.y - tap.y
        val distance = kotlin.math.sqrt(dx * dx + dy * dy)
        if (distance <= hitRadius && distance < bestDistance) {
            bestDistance = distance
            bestIndex = index
        }
    }
    return bestIndex
}

@Composable
internal fun RoomInteractiveOverlay(
    roomStyle: ZakiRoomStyle,
    nightMode: Boolean,
    bpmScore: Int,
    drumHits: Int,
    bubblesPopped: Int,
    onHoopScore: () -> Unit,
    onDrumHit: (Int) -> Unit,
    onTossTreat: () -> Unit,
    onShowerToggle: () -> Unit,
    onBubblePop: () -> Unit,
    onLampToggle: () -> Unit,
    onNap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        when (roomStyle) {
            ZakiRoomStyle.LIVING_ROOM -> LivingRoomPlay(
                score = bpmScore,
                onHoopScore = onHoopScore,
                drumHits = drumHits,
                onDrumHit = onDrumHit
            )
            ZakiRoomStyle.KITCHEN -> KitchenPlay(onTossTreat = onTossTreat)
            ZakiRoomStyle.BATHROOM -> BathroomPlay(
                bubblesPopped = bubblesPopped,
                onShowerToggle = onShowerToggle,
                onBubblePop = onBubblePop
            )
            ZakiRoomStyle.BEDROOM -> BedroomPlay(
                nightMode = nightMode,
                onLampToggle = onLampToggle,
                onNap = onNap
            )
        }
    }
}

@Composable
private fun LivingRoomPlay(score: Int, onHoopScore: () -> Unit, drumHits: Int, onDrumHit: (Int) -> Unit) {
    val shotProgress = remember { Animatable(0f) }
    var shotId by remember { mutableIntStateOf(0) }
    val hoopDescription = stringResource(R.string.cd_room_hoop)
    val hoopScoreDescription = stringResource(R.string.room_hoop_score, score)
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    LaunchedEffect(shotId) {
        if (shotId == 0) return@LaunchedEffect
        shotProgress.snapTo(0f)
        shotProgress.animateTo(1f, animationSpec = tween(durationMillis = SHOT_MILLIS, easing = FastOutSlowInEasing))
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(ZakiSpacing.md)
                .size(96.dp)
                .clip(MaterialTheme.shapes.large)
                .semantics {
                    contentDescription = hoopDescription
                    role = Role.Button
                }
                .clickable {
                    shotId += 1
                    onHoopScore()
                },
            shape = MaterialTheme.shapes.large,
            color = colorScheme.surface.copy(alpha = 0.86f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawBasketballHoop(
                    color = colorScheme.onSurface,
                    accent = colorScheme.primary,
                    star = extendedColors.star
                )
                if (shotId > 0) {
                    drawBasketballShot(
                        progress = shotProgress.value,
                        accent = colorScheme.primary,
                        star = extendedColors.star,
                        highlight = colorScheme.onPrimary
                    )
                }
            }
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 108.dp, end = ZakiSpacing.md)
                .semantics { contentDescription = hoopScoreDescription },
            shape = CircleShape,
            color = colorScheme.surface.copy(alpha = 0.86f)
        ) {
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = ZakiSpacing.sm, vertical = ZakiSpacing.xs)
            )
        }
        DrumKit(
            hits = drumHits,
            onDrumHit = onDrumHit,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = ZakiSpacing.md, bottom = 48.dp)
        )
    }
}

@Composable
private fun DrumKit(hits: Int, onDrumHit: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.xs),
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(DRUM_COUNT) { index ->
            val description = stringResource(R.string.cd_room_drum, index + 1)
            val hitProgress = remember { Animatable(0f) }
            var lastHits by remember { mutableIntStateOf(0) }
            val padColor = when (index) {
                0 -> extendedColors.star
                1 -> extendedColors.happiness
                else -> colorScheme.secondary
            }
            LaunchedEffect(hits) {
                if (hits > lastHits) {
                    lastHits = hits
                    hitProgress.snapTo(1f)
                    hitProgress.animateTo(0f, animationSpec = tween(durationMillis = DRUM_HIT_MILLIS.toInt()))
                }
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .graphicsLayer {
                        val pulse = 1f + hitProgress.value * 0.16f
                        scaleX = pulse
                        scaleY = pulse
                    }
                    .clip(CircleShape)
                    .background(padColor.copy(alpha = 0.85f))
                    .semantics {
                        contentDescription = description
                        role = Role.Button
                    }
                    .clickable { onDrumHit(index) },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawDrumPad(
                        accent = colorScheme.onSurface.copy(alpha = 0.28f),
                        highlight = colorScheme.onPrimary,
                        hit = hitProgress.value
                    )
                }
            }
        }
    }
}

@Composable
private fun KitchenPlay(onTossTreat: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    val tossDescription = stringResource(R.string.room_kitchen_toss)
    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(ZakiSpacing.md)
                .clip(MaterialTheme.shapes.large)
                .clickable(onClick = onTossTreat)
                .semantics {
                    contentDescription = tossDescription
                    role = Role.Button
                },
            shape = MaterialTheme.shapes.large,
            color = colorScheme.surface.copy(alpha = 0.88f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
            ) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    drawCircle(color = extendedColors.treatBerry, radius = size.minDimension / 2f)
                    drawCircle(
                        color = extendedColors.star,
                        radius = size.minDimension / 5f,
                        center = Offset(size.width * 0.35f, size.height * 0.32f)
                    )
                }
                Text(
                    text = stringResource(R.string.room_kitchen_toss),
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun BathroomPlay(bubblesPopped: Int, onShowerToggle: () -> Unit, onBubblePop: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val bubbleFieldDescription = stringResource(R.string.cd_room_bubbles)
    val bubblesPoppedDescription = stringResource(R.string.room_bubbles_popped, bubblesPopped)
    val showerDescription = stringResource(R.string.cd_room_shower)
    val bubblePositions = remember {
        listOf(
            RoomTap(0.28f, 0.24f),
            RoomTap(0.68f, 0.18f),
            RoomTap(0.46f, 0.46f),
            RoomTap(0.80f, 0.52f),
            RoomTap(0.22f, 0.68f)
        )
    }
    var poppedMask by remember { mutableIntStateOf(0) }
    var lastPop by remember { mutableIntStateOf(0) }
    val popAnim = remember { Animatable(1f) }
    val popBubble: (RoomTap?) -> Unit = { tap ->
        val active = bubblePositions.filterIndexed { index, _ -> poppedMask and (1 shl index) == 0 }
        if (active.isNotEmpty()) {
            val nearest = tap?.let { position -> nearestBubbleIndex(position, active) }
            val target = active[nearest ?: ((bubblesPopped + 1) % active.size)]
            val realIndex = bubblePositions.indexOf(target)
            poppedMask = poppedMask or (1 shl realIndex)
            if (poppedMask == (1 shl BUBBLE_COUNT) - 1) poppedMask = 0
            lastPop += 1
            onBubblePop()
        }
    }
    val currentPopBubble by rememberUpdatedState(popBubble)
    LaunchedEffect(lastPop) {
        if (lastPop == 0) return@LaunchedEffect
        popAnim.snapTo(0f)
        popAnim.animateTo(1f, animationSpec = tween(durationMillis = BUBBLE_POP_MILLIS.toInt()))
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = ZakiSpacing.md, top = 56.dp)
                .clip(MaterialTheme.shapes.large)
                .clickable(onClick = onShowerToggle)
                .semantics {
                    contentDescription = showerDescription
                    role = Role.Button
                },
            shape = MaterialTheme.shapes.large,
            color = colorScheme.surface.copy(alpha = 0.88f)
        ) {
            Canvas(modifier = Modifier.padding(ZakiSpacing.sm).size(36.dp)) {
                drawShowerIcon(color = colorScheme.primary)
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = ZakiSpacing.sm, bottom = 56.dp)
                .size(132.dp, 164.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (size.width > 0 && size.height > 0) {
                            currentPopBubble(
                                RoomTap(
                                    x = offset.x / size.width.toFloat(),
                                    y = offset.y / size.height.toFloat()
                                )
                            )
                        }
                    }
                }
                .semantics {
                    contentDescription = bubbleFieldDescription
                    role = Role.Button
                    onClick(label = null) {
                        currentPopBubble(null)
                        true
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                bubblePositions.forEachIndexed { index, position ->
                    if (poppedMask and (1 shl index) == 0) {
                        val center = Offset(position.x * size.width, position.y * size.height)
                        val radius = size.minDimension * (0.11f + (index % 3) * 0.02f)
                        drawBubble(
                            center = center,
                            radius = radius,
                            accent = colorScheme.primary,
                            highlight = colorScheme.surface
                        )
                    } else {
                        val center = Offset(position.x * size.width, position.y * size.height)
                        drawCircle(
                            color = colorScheme.primary.copy(alpha = 0.35f * (1f - popAnim.value)),
                            radius = size.minDimension * 0.11f * popAnim.value,
                            center = center
                        )
                    }
                }
            }
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 56.dp, end = ZakiSpacing.md)
                .semantics { contentDescription = bubblesPoppedDescription },
            shape = CircleShape,
            color = colorScheme.surface.copy(alpha = 0.86f)
        ) {
            Text(
                text = bubblesPopped.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = ZakiSpacing.sm, vertical = ZakiSpacing.xs)
            )
        }
    }
}

@Composable
private fun BedroomPlay(nightMode: Boolean, onLampToggle: () -> Unit, onNap: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    val lampDescription = stringResource(
        if (nightMode) R.string.room_lamp_turn_on else R.string.room_lamp_turn_off
    )
    val napDescription = stringResource(R.string.cd_room_nap)
    val zzzTransition = rememberInfiniteTransition(label = "zaki-zzz")
    val zzzPhase by zzzTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "zaki-zzz-phase"
    )
    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(ZakiSpacing.md)
                .size(52.dp)
                .clip(CircleShape)
                .clickable(onClick = onLampToggle)
                .semantics {
                    contentDescription = lampDescription
                    role = Role.Button
                },
            shape = CircleShape,
            color = colorScheme.surface.copy(alpha = 0.86f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLampIcon(lit = !nightMode, accent = extendedColors.star, line = colorScheme.onSurface)
            }
        }
        if (nightMode) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 68.dp, top = 16.dp)
                    .size(56.dp, 72.dp)
            ) {
                drawSleepZzz(
                    phase = zzzPhase,
                    accent = colorScheme.onSurface.copy(alpha = 0.8f),
                    star = extendedColors.star
                )
            }
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = ZakiSpacing.md, bottom = 56.dp)
                .clip(MaterialTheme.shapes.large)
                .clickable(onClick = onNap)
                .semantics {
                    contentDescription = napDescription
                    role = Role.Button
                },
            shape = MaterialTheme.shapes.large,
            color = colorScheme.surface.copy(alpha = 0.88f)
        ) {
            Text(
                text = stringResource(R.string.room_nap),
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm)
            )
        }
    }
}
