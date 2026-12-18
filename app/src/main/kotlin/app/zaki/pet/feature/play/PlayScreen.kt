package app.zaki.pet.feature.play

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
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
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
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
import app.zaki.pet.core.designsystem.theme.ZakiExtendedColors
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
import app.zaki.pet.feature.play.domain.FallingTreat
import app.zaki.pet.feature.play.domain.FallingTreatsEngine
import app.zaki.pet.feature.play.domain.FallingTreatsFinishReason
import app.zaki.pet.feature.play.domain.FallingTreatsPhase
import app.zaki.pet.feature.play.domain.FallingTreatsState
import app.zaki.pet.feature.play.domain.TreatKind
import app.zaki.pet.feature.play.domain.TreatsConfig
import kotlin.math.ceil
import kotlinx.coroutines.isActive

private val MascotSize = 112.dp
private val FinishMascotSize = 96.dp
private val LegendDotSize = 12.dp
private val HudIconSize = 18.dp
private const val NANOS_PER_MILLI = 1_000_000L
private const val BASKET_HEIGHT_FRACTION = 0.085f

@Composable
fun PlayScreen(
    viewModel: GameViewModel,
    soundEffectsEnabled: Boolean,
    hapticsEnabled: Boolean,
    onTellStory: () -> Unit,
    onTellJoke: () -> Unit,
    isPaused: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reward by viewModel.miniGameReward.collectAsStateWithLifecycle()
    val feedback = rememberZakiFeedback(soundEffectsEnabled, hapticsEnabled)
    val config = remember(uiState.stage) { TreatsConfig.forStage(uiState.stage) }
    val engine = remember(config) { FallingTreatsEngine(config) }
    var roundState by remember(engine) { mutableStateOf(engine.state) }

    LaunchedEffect(engine, roundState.phase, roundState.roundId, isPaused) {
        if (isPaused || roundState.phase != FallingTreatsPhase.PLAYING) return@LaunchedEffect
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
            if (after.missedCount > before.missedCount) {
                feedback.sound(ZakiSoundEffect.MISS)
                feedback.haptic(ZakiHapticCue.MISS)
            }
            roundState = after
            if (after.phase == FallingTreatsPhase.FINISHED) {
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
    val moveBasket: (Float) -> Unit = { normalizedX ->
        engine.moveBasket(normalizedX)
        roundState = engine.state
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
                FallingTreatsArena(
                    state = roundState,
                    config = config,
                    stage = uiState.stage,
                    outfit = uiState.activeOutfitId.toMascotOutfit(),
                    reward = reward,
                    onMoveBasket = moveBasket,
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
            }
        }
    }
}

@Composable
private fun FallingTreatsArena(
    state: FallingTreatsState,
    config: TreatsConfig,
    stage: GrowthStage,
    outfit: ZakiMascotOutfit,
    reward: MiniGameRewardResult?,
    onMoveBasket: (Float) -> Unit,
    onStartRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    val arenaDescription = stringResource(R.string.cd_play_arena)
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(colorScheme.surfaceContainerLow)
            .semantics { contentDescription = arenaDescription }
            .pointerInput(onMoveBasket) {
                awaitEachGesture {
                    val width = size.width
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (width > 0) onMoveBasket(down.position.x / width.toFloat())
                    drag(pointerId = down.id) { change ->
                        change.consume()
                        if (width > 0) onMoveBasket(change.position.x / width.toFloat())
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawArenaBackdrop(colorScheme = colorScheme, extendedColors = extendedColors)
            drawBasket(
                state = state,
                config = config,
                colorScheme = colorScheme,
                extendedColors = extendedColors
            )
            val radius = size.minDimension * 0.055f
            state.treats.forEach { treat ->
                drawFallingTreat(
                    treat = treat,
                    center = Offset(treat.x * size.width, treat.y * size.height),
                    radius = radius,
                    extendedColors = extendedColors,
                    colorScheme = colorScheme
                )
            }
        }
        if (state.phase == FallingTreatsPhase.PLAYING) {
            FallingTreatsHud(
                state = state,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(ZakiSpacing.sm)
            )
        }
        when (state.phase) {
            FallingTreatsPhase.READY -> ReadyOverlay(
                config = config,
                stage = stage,
                outfit = outfit,
                onStartRound = onStartRound,
                modifier = Modifier.matchParentSize()
            )
            FallingTreatsPhase.FINISHED -> FinishedOverlay(
                state = state,
                reward = reward,
                stage = stage,
                outfit = outfit,
                onStartRound = onStartRound,
                modifier = Modifier.matchParentSize()
            )
            FallingTreatsPhase.PLAYING -> Unit
        }
    }
}

@Composable
private fun ReadyOverlay(
    config: TreatsConfig,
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
private fun FallingTreatsHud(state: FallingTreatsState, modifier: Modifier = Modifier) {
    val secondsLeft = ceil(state.timeRemainingMillis / 1000.0).toInt().coerceAtLeast(0)
    val scoreDescription = stringResource(R.string.cd_play_score, state.score)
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
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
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
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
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
        ZakiProgressBar(
            progress = state.timeFraction,
            color = MaterialTheme.extendedColors.energy,
            modifier = Modifier
                .fillMaxWidth()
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

@Composable
private fun FinishedOverlay(
    state: FallingTreatsState,
    reward: MiniGameRewardResult?,
    stage: GrowthStage,
    outfit: ZakiMascotOutfit,
    onStartRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleRes = if (state.finishReason == FallingTreatsFinishReason.OUT_OF_LIVES) {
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

@Suppress("MagicNumber")
private fun DrawScope.drawArenaBackdrop(colorScheme: ColorScheme, extendedColors: ZakiExtendedColors) {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                colorScheme.primaryContainer.copy(alpha = 0.45f),
                colorScheme.surfaceContainerLow
            )
        )
    )
    drawCircle(
        color = extendedColors.star.copy(alpha = 0.35f),
        radius = size.minDimension * 0.11f,
        center = Offset(size.width * 0.83f, size.height * 0.18f)
    )
    drawOval(
        color = colorScheme.onSurface.copy(alpha = 0.05f),
        topLeft = Offset(size.width * 0.08f, size.height * 0.72f),
        size = Size(size.width * 0.84f, size.height * 0.34f)
    )
    drawOval(
        color = colorScheme.onSurface.copy(alpha = 0.04f),
        topLeft = Offset(-size.width * 0.10f, size.height * 0.80f),
        size = Size(size.width * 0.65f, size.height * 0.30f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawBasket(
    state: FallingTreatsState,
    config: TreatsConfig,
    colorScheme: ColorScheme,
    extendedColors: ZakiExtendedColors
) {
    val centerX = state.basketX * size.width
    val width = (config.basketWidthFraction * size.width).coerceAtMost(size.width * 0.9f)
    val top = FallingTreatsEngine.BASKET_TOP_Y * size.height
    val height = (size.height * BASKET_HEIGHT_FRACTION).coerceAtLeast(size.minDimension * 0.055f)
    val halfTop = width / 2f
    val halfBottom = width * 0.40f
    val body = Path().apply {
        moveTo(centerX - halfTop, top)
        lineTo(centerX + halfTop, top)
        lineTo(centerX + halfBottom, top + height)
        lineTo(centerX - halfBottom, top + height)
        close()
    }
    drawPath(path = body, color = colorScheme.primary)
    val weaveColor = colorScheme.onPrimary.copy(alpha = 0.30f)
    val stroke = (height * 0.06f).coerceAtLeast(1.5f)
    drawLine(
        color = weaveColor,
        start = Offset(centerX - halfTop * 0.5f, top + height * 0.12f),
        end = Offset(centerX - halfBottom * 0.5f, top + height * 0.94f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = weaveColor,
        start = Offset(centerX + halfTop * 0.5f, top + height * 0.12f),
        end = Offset(centerX + halfBottom * 0.5f, top + height * 0.94f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = weaveColor,
        start = Offset(centerX, top + height * 0.12f),
        end = Offset(centerX, top + height * 0.94f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = extendedColors.coin,
        topLeft = Offset(centerX - halfTop * 1.04f, top - height * 0.10f),
        size = Size(halfTop * 2.08f, height * 0.24f),
        cornerRadius = CornerRadius(height * 0.12f, height * 0.12f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawFallingTreat(
    treat: FallingTreat,
    center: Offset,
    radius: Float,
    extendedColors: ZakiExtendedColors,
    colorScheme: ColorScheme
) {
    if (center.y < -radius * 1.5f || center.y > size.height + radius * 1.5f) return
    when (treat.kind) {
        TreatKind.BERRY -> drawBerry(center, radius, extendedColors, colorScheme)
        TreatKind.CRICKET -> drawCricket(center, radius, extendedColors, colorScheme)
        TreatKind.FIG -> drawFig(center, radius, extendedColors, colorScheme)
        TreatKind.POMEGRANATE -> drawPomegranate(center, radius, extendedColors, colorScheme)
    }
}

@Suppress("MagicNumber")
private fun DrawScope.drawBerry(
    center: Offset,
    radius: Float,
    extendedColors: ZakiExtendedColors,
    colorScheme: ColorScheme
) {
    val berryColor = extendedColors.treatBerry
    drawCircle(berryColor, radius * 0.62f, Offset(center.x - radius * 0.42f, center.y - radius * 0.12f))
    drawCircle(berryColor, radius * 0.62f, Offset(center.x + radius * 0.42f, center.y - radius * 0.12f))
    drawCircle(berryColor, radius * 0.72f, Offset(center.x, center.y + radius * 0.22f))
    drawOval(
        color = extendedColors.success,
        topLeft = Offset(center.x - radius * 0.38f, center.y - radius * 0.95f),
        size = Size(radius * 0.76f, radius * 0.34f)
    )
    drawCircle(
        color = colorScheme.surface.copy(alpha = 0.55f),
        radius = radius * 0.16f,
        center = Offset(center.x - radius * 0.28f, center.y - radius * 0.12f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawCricket(
    center: Offset,
    radius: Float,
    extendedColors: ZakiExtendedColors,
    colorScheme: ColorScheme
) {
    val cricketColor = extendedColors.treatCricket
    val detail = colorScheme.onSurface
    val stroke = (radius * 0.14f).coerceAtLeast(1.5f)
    drawLine(
        color = detail,
        start = Offset(center.x - radius * 0.28f, center.y - radius * 0.85f),
        end = Offset(center.x - radius * 0.72f, center.y - radius * 1.28f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = detail,
        start = Offset(center.x + radius * 0.28f, center.y - radius * 0.85f),
        end = Offset(center.x + radius * 0.72f, center.y - radius * 1.28f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = detail,
        start = Offset(center.x - radius * 0.50f, center.y + radius * 0.10f),
        end = Offset(center.x - radius * 0.95f, center.y + radius * 0.42f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = detail,
        start = Offset(center.x + radius * 0.50f, center.y + radius * 0.10f),
        end = Offset(center.x + radius * 0.95f, center.y + radius * 0.42f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawOval(
        color = cricketColor,
        topLeft = Offset(center.x - radius * 0.56f, center.y - radius * 0.40f),
        size = Size(radius * 1.12f, radius * 1.48f)
    )
    drawCircle(
        color = cricketColor,
        radius = radius * 0.48f,
        center = Offset(center.x, center.y - radius * 0.62f)
    )
    drawCircle(colorScheme.surface, radius * 0.17f, Offset(center.x - radius * 0.20f, center.y - radius * 0.72f))
    drawCircle(colorScheme.surface, radius * 0.17f, Offset(center.x + radius * 0.20f, center.y - radius * 0.72f))
    drawCircle(detail, radius * 0.08f, Offset(center.x - radius * 0.20f, center.y - radius * 0.72f))
    drawCircle(detail, radius * 0.08f, Offset(center.x + radius * 0.20f, center.y - radius * 0.72f))
    drawLine(
        color = colorScheme.onSurface.copy(alpha = 0.35f),
        start = Offset(center.x, center.y - radius * 0.15f),
        end = Offset(center.x, center.y + radius * 0.85f),
        strokeWidth = stroke * 0.7f,
        cap = StrokeCap.Round
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawFig(
    center: Offset,
    radius: Float,
    extendedColors: ZakiExtendedColors,
    colorScheme: ColorScheme
) {
    val figColor = extendedColors.treatFig
    drawOval(
        color = figColor,
        topLeft = Offset(center.x - radius * 0.62f, center.y - radius * 0.52f),
        size = Size(radius * 1.24f, radius * 1.44f)
    )
    drawCircle(
        color = figColor,
        radius = radius * 0.36f,
        center = Offset(center.x, center.y - radius * 0.58f)
    )
    drawLine(
        color = extendedColors.success,
        start = Offset(center.x, center.y - radius * 0.86f),
        end = Offset(center.x + radius * 0.28f, center.y - radius * 1.22f),
        strokeWidth = (radius * 0.16f).coerceAtLeast(1.5f),
        cap = StrokeCap.Round
    )
    drawOval(
        color = colorScheme.surface.copy(alpha = 0.35f),
        topLeft = Offset(center.x - radius * 0.34f, center.y - radius * 0.12f),
        size = Size(radius * 0.26f, radius * 0.72f)
    )
    drawCircle(
        color = colorScheme.onSurface.copy(alpha = 0.25f),
        radius = radius * 0.10f,
        center = Offset(center.x + radius * 0.18f, center.y + radius * 0.36f)
    )
}

@Suppress("MagicNumber")
private fun DrawScope.drawPomegranate(
    center: Offset,
    radius: Float,
    extendedColors: ZakiExtendedColors,
    colorScheme: ColorScheme
) {
    val pomegranateColor = extendedColors.treatPomegranate
    val bodyRadius = radius * 0.86f
    val crown = Path().apply {
        moveTo(center.x - radius * 0.34f, center.y - radius * 0.66f)
        lineTo(center.x - radius * 0.42f, center.y - radius * 1.14f)
        lineTo(center.x - radius * 0.08f, center.y - radius * 0.86f)
        lineTo(center.x + radius * 0.06f, center.y - radius * 1.18f)
        lineTo(center.x + radius * 0.20f, center.y - radius * 0.84f)
        lineTo(center.x + radius * 0.44f, center.y - radius * 1.08f)
        lineTo(center.x + radius * 0.34f, center.y - radius * 0.62f)
        close()
    }
    drawCircle(color = pomegranateColor, radius = bodyRadius, center = Offset(center.x, center.y + radius * 0.10f))
    drawPath(path = crown, color = pomegranateColor)
    val seedColor = colorScheme.surface.copy(alpha = 0.55f)
    drawCircle(seedColor, radius * 0.15f, Offset(center.x - radius * 0.26f, center.y - radius * 0.10f))
    drawCircle(seedColor, radius * 0.15f, Offset(center.x + radius * 0.08f, center.y - radius * 0.24f))
    drawCircle(seedColor, radius * 0.15f, Offset(center.x + radius * 0.30f, center.y + radius * 0.14f))
    drawCircle(seedColor, radius * 0.15f, Offset(center.x - radius * 0.10f, center.y + radius * 0.32f))
    drawOval(
        color = colorScheme.surface.copy(alpha = 0.28f),
        topLeft = Offset(center.x - radius * 0.52f, center.y - radius * 0.24f),
        size = Size(radius * 0.22f, radius * 0.48f)
    )
}
