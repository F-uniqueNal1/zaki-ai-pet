package app.zaki.pet.feature.play

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiIcons
import app.zaki.pet.core.designsystem.component.ZakiMascot
import app.zaki.pet.core.designsystem.component.ZakiMascotOutfit
import app.zaki.pet.core.designsystem.component.ZakiMascotPerformance
import app.zaki.pet.core.designsystem.component.ZakiPrimaryButton
import app.zaki.pet.core.designsystem.component.ZakiProgressBar
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader
import app.zaki.pet.core.designsystem.component.ZakiSecondaryButton
import app.zaki.pet.core.designsystem.component.ZakiTokenPill
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.designsystem.theme.extendedColors
import app.zaki.pet.core.feedback.ZakiHapticCue
import app.zaki.pet.core.feedback.ZakiSoundEffect
import app.zaki.pet.core.feedback.rememberZakiFeedback
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.presentation.GameViewModel
import app.zaki.pet.feature.game.presentation.MiniGameRewardResult
import app.zaki.pet.feature.game.presentation.MiniGameRewardStatus
import app.zaki.pet.feature.game.presentation.itemNameRes
import app.zaki.pet.feature.game.presentation.toMascotOutfit
import app.zaki.pet.feature.game.presentation.toMascotStage
import app.zaki.pet.feature.play.domain.DashConfig
import app.zaki.pet.feature.play.domain.DashFinishReason
import app.zaki.pet.feature.play.domain.DashLane
import app.zaki.pet.feature.play.domain.DashPhase
import app.zaki.pet.feature.play.domain.TreatDashEngine
import app.zaki.pet.feature.play.domain.TreatDashState
import app.zaki.pet.feature.play.domain.TreatKind
import kotlin.math.abs
import kotlin.math.ceil
import kotlinx.coroutines.isActive

private val MascotSize = 112.dp
private val FinishMascotSize = 96.dp
private val LegendDotSize = 12.dp
private val HudIconSize = 18.dp
private const val NANOS_PER_MILLI = 1_000_000L
private const val SECONDS_PER_MILLIS = 1000.0
private const val DASH_SWIPE_SLOP_FACTOR = 2f
private const val HUD_BACKGROUND_ALPHA = 0.92f

@Composable
fun PlayScreen(
    viewModel: GameViewModel,
    soundEffectsEnabled: Boolean,
    hapticsEnabled: Boolean,
    onTellStory: () -> Unit,
    onTellJoke: () -> Unit,
    onRiddlesClick: () -> Unit,
    onSpinClick: () -> Unit,
    onPhotoBoothClick: () -> Unit,
    onTrophiesClick: () -> Unit,
    isPaused: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reward by viewModel.miniGameReward.collectAsStateWithLifecycle()
    val feedback = rememberZakiFeedback(soundEffectsEnabled, hapticsEnabled)
    val config = remember(uiState.stage) { DashConfig.forStage(uiState.stage) }
    val engine = remember(config) { TreatDashEngine(config) }
    var roundState by remember(engine) { mutableStateOf(engine.state) }

    LaunchedEffect(engine, roundState.phase, roundState.roundId, isPaused) {
        if (isPaused || roundState.phase != DashPhase.PLAYING) return@LaunchedEffect
        var lastFrameNanos = withFrameNanos { it }
        while (isActive) {
            val frameNanos = withFrameNanos { it }
            val deltaMillis = ((frameNanos - lastFrameNanos) / NANOS_PER_MILLI).coerceAtLeast(0L)
            lastFrameNanos = frameNanos
            val before = engine.state
            engine.update(deltaMillis)
            val after = engine.state
            if (after.caughtCount > before.caughtCount) {
                feedback.sound(ZakiSoundEffect.CATCH)
                feedback.haptic(ZakiHapticCue.CATCH)
            }
            if (after.missedTreats > before.missedTreats || after.obstaclesHit > before.obstaclesHit) {
                feedback.sound(ZakiSoundEffect.MISS)
                feedback.haptic(ZakiHapticCue.MISS)
            }
            roundState = after
            if (after.phase == DashPhase.FINISHED) {
                feedback.sound(ZakiSoundEffect.REWARD)
                feedback.haptic(ZakiHapticCue.SUCCESS)
                viewModel.awardMiniGameTokens(after.score)
                break
            }
        }
    }

    val startRound: () -> Unit = {
        feedback.haptic(ZakiHapticCue.TAP)
        feedback.sound(ZakiSoundEffect.OPEN)
        viewModel.clearMiniGameReward()
        engine.start()
        roundState = engine.state
    }
    val moveLane: (Int) -> Unit = { direction ->
        engine.moveLane(direction)
        roundState = engine.state
        feedback.haptic(ZakiHapticCue.TAP)
    }
    val setLane: (DashLane) -> Unit = { lane ->
        engine.setLane(lane)
        roundState = engine.state
    }
    val jump: () -> Unit = {
        if (!engine.state.isJumping) {
            engine.jump()
            roundState = engine.state
            feedback.haptic(ZakiHapticCue.TAP)
        }
    }
    val duck: () -> Unit = {
        if (!engine.state.isDucking) {
            engine.duck()
            roundState = engine.state
            feedback.haptic(ZakiHapticCue.TAP)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            ZakiScreenHeader(
                title = stringResource(R.string.play_title),
                trailingContent = { ZakiTokenPill(tokens = uiState.tokens) }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = ZakiSpacing.lg)
                    .padding(bottom = ZakiSpacing.md),
                verticalArrangement = Arrangement.spacedBy(ZakiSpacing.md)
            ) {
                TreatDashArena(
                    state = roundState,
                    stage = uiState.stage,
                    outfit = uiState.activeOutfitId.toMascotOutfit(),
                    reward = reward,
                    onMoveLane = moveLane,
                    onSetLane = setLane,
                    onJump = jump,
                    onDuck = duck,
                    onStartRound = startRound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
                ) {
                    ZakiSecondaryButton(
                        text = stringResource(R.string.home_tell_story),
                        onClick = onTellStory,
                        leadingIcon = ZakiIcons.Story,
                        modifier = Modifier.weight(1f)
                    )
                    ZakiSecondaryButton(
                        text = stringResource(R.string.home_tell_joke),
                        onClick = onTellJoke,
                        leadingIcon = ZakiIcons.Joke,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
                ) {
                    ZakiSecondaryButton(
                        text = stringResource(R.string.play_riddles),
                        onClick = onRiddlesClick,
                        modifier = Modifier.weight(1f)
                    )
                    ZakiSecondaryButton(
                        text = stringResource(R.string.play_spin),
                        onClick = onSpinClick,
                        leadingIcon = Icons.Filled.Star,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
                ) {
                    ZakiSecondaryButton(
                        text = stringResource(R.string.home_photo_booth),
                        onClick = onPhotoBoothClick,
                        modifier = Modifier.weight(1f)
                    )
                    ZakiSecondaryButton(
                        text = stringResource(R.string.home_trophies),
                        onClick = onTrophiesClick,
                        leadingIcon = Icons.Filled.Star,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TreatDashArena(
    state: TreatDashState,
    stage: GrowthStage,
    outfit: ZakiMascotOutfit,
    reward: MiniGameRewardResult?,
    onMoveLane: (Int) -> Unit,
    onSetLane: (DashLane) -> Unit,
    onJump: () -> Unit,
    onDuck: () -> Unit,
    onStartRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    val arenaDescription = stringResource(R.string.cd_play_arena)
    val moveLeftLabel = stringResource(R.string.cd_play_move_left)
    val moveRightLabel = stringResource(R.string.cd_play_move_right)
    val jumpLabel = stringResource(R.string.cd_play_jump)
    val duckLabel = stringResource(R.string.cd_play_duck)
    val currentMoveLane by rememberUpdatedState(onMoveLane)
    val currentSetLane by rememberUpdatedState(onSetLane)
    val currentJump by rememberUpdatedState(onJump)
    val currentDuck by rememberUpdatedState(onDuck)
    val laneFraction by animateFloatAsState(
        targetValue = state.lane.centerFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "zaki-dash-lane"
    )
    val worldPhase = state.elapsedMillis / 1000f * state.config.approachSpeedPerSecond * state.speedMultiplier
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(colorScheme.surfaceContainerLow)
            .semantics {
                contentDescription = arenaDescription
                customActions = listOf(
                    CustomAccessibilityAction(moveLeftLabel) {
                        currentMoveLane(-1)
                        true
                    },
                    CustomAccessibilityAction(moveRightLabel) {
                        currentMoveLane(1)
                        true
                    },
                    CustomAccessibilityAction(jumpLabel) {
                        currentJump()
                        true
                    },
                    CustomAccessibilityAction(duckLabel) {
                        currentDuck()
                        true
                    }
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val start = down.position
                    var current = start
                    var tracking = true
                    while (tracking) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            if (change != null) current = change.position
                            tracking = false
                        } else {
                            current = change.position
                            change.consume()
                        }
                    }
                    handleDashGesture(
                        dx = current.x - start.x,
                        dy = current.y - start.y,
                        startX = start.x,
                        width = size.width,
                        touchSlop = viewConfiguration.touchSlop,
                        onMoveLane = currentMoveLane,
                        onSetLane = currentSetLane,
                        onJump = currentJump,
                        onDuck = currentDuck
                    )
                }
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawDashBackdrop(
                colorScheme = colorScheme,
                extendedColors = extendedColors,
                worldPhase = worldPhase,
                laneFraction = laneFraction
            )
            val farEntities = state.entities.filter { entity -> entity.z >= DASH_NEAR_ENTITY_Z }
            val nearEntities = state.entities.filter { entity -> entity.z < DASH_NEAR_ENTITY_Z }
            farEntities.sortedByDescending { entity -> entity.z }.forEach { entity ->
                drawDashEntity(
                    entity = entity,
                    elapsedMillis = state.elapsedMillis,
                    extendedColors = extendedColors,
                    colorScheme = colorScheme
                )
            }
            drawDashPlayer(
                state = state,
                laneFraction = laneFraction,
                stage = stage.toMascotStage(),
                outfit = outfit,
                colorScheme = colorScheme,
                extendedColors = extendedColors
            )
            nearEntities.sortedByDescending { entity -> entity.z }.forEach { entity ->
                drawDashEntity(
                    entity = entity,
                    elapsedMillis = state.elapsedMillis,
                    extendedColors = extendedColors,
                    colorScheme = colorScheme
                )
            }
        }
        if (state.phase == DashPhase.PLAYING) {
            DashHud(
                state = state,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(ZakiSpacing.sm)
            )
        }
        when (state.phase) {
            DashPhase.READY -> DashReadyOverlay(
                config = state.config,
                stage = stage,
                outfit = outfit,
                onStartRound = onStartRound,
                modifier = Modifier.matchParentSize()
            )
            DashPhase.FINISHED -> DashFinishedOverlay(
                state = state,
                reward = reward,
                stage = stage,
                outfit = outfit,
                onStartRound = onStartRound,
                modifier = Modifier.matchParentSize()
            )
            DashPhase.PLAYING -> Unit
        }
    }
}

private const val DASH_NEAR_ENTITY_Z = 0.08f

@Suppress("LongParameterList")
private fun handleDashGesture(
    dx: Float,
    dy: Float,
    startX: Float,
    width: Int,
    touchSlop: Float,
    onMoveLane: (Int) -> Unit,
    onSetLane: (DashLane) -> Unit,
    onJump: () -> Unit,
    onDuck: () -> Unit
) {
    val threshold = touchSlop * DASH_SWIPE_SLOP_FACTOR
    if (abs(dx) >= threshold || abs(dy) >= threshold) {
        if (abs(dx) >= abs(dy)) {
            if (dx > 0f) onMoveLane(1) else onMoveLane(-1)
        } else if (dy < 0f) {
            onJump()
        } else {
            onDuck()
        }
    } else if (width > 0) {
        val laneIndex = (startX / width.toFloat() * DashLane.LANE_COUNT).toInt()
        onSetLane(DashLane.fromIndex(laneIndex))
    }
}

@Composable
private fun DashReadyOverlay(
    config: DashConfig,
    stage: GrowthStage,
    outfit: ZakiMascotOutfit,
    onStartRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(ZakiSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            ZakiMascot(
                contentDescription = stringResource(R.string.play_mascot_desc),
                modifier = Modifier.size(MascotSize),
                stage = stage.toMascotStage(),
                outfit = outfit,
                performance = ZakiMascotPerformance.GIGGLE
            )
            Text(
                text = stringResource(R.string.play_treats_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.play_ready_instructions),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.extendedColors.happiness,
                    modifier = Modifier.size(HudIconSize)
                )
                Spacer(modifier = Modifier.width(ZakiSpacing.xs))
                Text(
                    text = pluralStringResource(
                        R.plurals.play_lives_left,
                        config.maxLives,
                        config.maxLives
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = stringResource(R.string.play_legend_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
            ) {
                config.treats.forEach { kind ->
                    TreatLegendRow(kind = kind)
                }
            }
            ZakiPrimaryButton(
                text = stringResource(R.string.play_start),
                onClick = onStartRound,
                leadingIcon = Icons.Filled.PlayArrow,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TreatLegendRow(kind: TreatKind) {
    val name = stringResource(itemNameRes(kind.foodId))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(LegendDotSize)
                .clip(CircleShape)
                .background(treatColor(kind))
        )
        Spacer(modifier = Modifier.width(ZakiSpacing.sm))
        Text(
            text = pluralStringResource(
                R.plurals.play_legend_item,
                kind.tokenValue,
                name,
                kind.tokenValue
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun treatColor(kind: TreatKind): Color {
    val extendedColors = MaterialTheme.extendedColors
    return when (kind) {
        TreatKind.BERRY -> extendedColors.treatBerry
        TreatKind.CRICKET -> extendedColors.treatCricket
        TreatKind.FIG -> extendedColors.treatFig
        TreatKind.POMEGRANATE -> extendedColors.treatPomegranate
    }
}

@Composable
private fun DashHud(state: TreatDashState, modifier: Modifier = Modifier) {
    val secondsLeft = ceil(state.timeRemainingMillis / SECONDS_PER_MILLIS).toInt().coerceAtLeast(0)
    val scoreDescription = stringResource(R.string.cd_play_score, state.score)
    val comboDescription = stringResource(R.string.cd_play_combo, state.combo, state.comboMultiplier)
    val livesDescription = pluralStringResource(R.plurals.play_lives_left, state.lives, state.lives)
    val timeDescription = pluralStringResource(R.plurals.play_time_left, secondsLeft, secondsLeft)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = scoreDescription
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = HUD_BACKGROUND_ALPHA)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = ZakiSpacing.sm, vertical = ZakiSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MaterialTheme.extendedColors.coin,
                        modifier = Modifier.size(HudIconSize)
                    )
                    Spacer(modifier = Modifier.width(ZakiSpacing.xs))
                    Text(
                        text = stringResource(R.string.play_hud_score),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(ZakiSpacing.xs))
                    Text(
                        text = state.score.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = livesDescription
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = HUD_BACKGROUND_ALPHA)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = ZakiSpacing.sm, vertical = ZakiSpacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(state.lives) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.extendedColors.happiness,
                            modifier = Modifier.size(HudIconSize)
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = comboDescription
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = HUD_BACKGROUND_ALPHA)
            ) {
                Text(
                    text = stringResource(R.string.play_hud_combo, state.combo),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = ZakiSpacing.sm, vertical = ZakiSpacing.xs)
                )
            }
            ZakiProgressBar(
                progress = state.timeFraction,
                color = MaterialTheme.extendedColors.energy,
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        contentDescription = timeDescription
                        progressBarRangeInfo = ProgressBarRangeInfo(
                            current = state.timeFraction,
                            range = 0f..1f
                        )
                    }
            )
        }
    }
}

@Composable
private fun DashFinishedOverlay(
    state: TreatDashState,
    reward: MiniGameRewardResult?,
    stage: GrowthStage,
    outfit: ZakiMascotOutfit,
    onStartRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleRes = if (state.finishReason == DashFinishReason.OUT_OF_LIVES) {
        R.string.play_result_lives_title
    } else {
        R.string.play_result_time_title
    }
    val rewardText = when {
        state.score <= 0 -> stringResource(R.string.play_result_zero)
        reward == null -> stringResource(R.string.play_reward_pending)
        reward.status == MiniGameRewardStatus.GRANTED -> pluralStringResource(
            R.plurals.play_result_reward,
            reward.grantedTokens,
            reward.grantedTokens
        )
        reward.status == MiniGameRewardStatus.PARTIAL -> pluralStringResource(
            R.plurals.play_result_capped,
            reward.grantedTokens,
            reward.grantedTokens
        )
        reward.status == MiniGameRewardStatus.DAILY_CAP -> stringResource(R.string.play_result_daily_cap)
        reward.status == MiniGameRewardStatus.BALANCE_LIMIT -> stringResource(R.string.play_result_balance_full)
        else -> stringResource(R.string.play_result_zero)
    }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(ZakiSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            ZakiMascot(
                contentDescription = stringResource(R.string.play_mascot_desc),
                modifier = Modifier.size(FinishMascotSize),
                stage = stage.toMascotStage(),
                outfit = outfit,
                performance = if (state.caughtCount > 0) {
                    ZakiMascotPerformance.CHEER
                } else {
                    ZakiMascotPerformance.CALM
                }
            )
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = pluralStringResource(
                    R.plurals.play_result_caught,
                    state.caughtCount,
                    state.caughtCount
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.play_result_best_combo, state.bestCombo),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = rewardText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            ZakiPrimaryButton(
                text = stringResource(R.string.play_play_again),
                onClick = onStartRound,
                leadingIcon = Icons.Filled.Refresh,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
