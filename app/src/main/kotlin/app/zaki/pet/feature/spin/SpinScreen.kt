package app.zaki.pet.feature.spin

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiPrimaryButton
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader
import app.zaki.pet.core.designsystem.component.ZakiTokenPill
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.designsystem.theme.extendedColors
import app.zaki.pet.core.feedback.ZakiHapticCue
import app.zaki.pet.core.feedback.ZakiSoundEffect
import app.zaki.pet.core.feedback.rememberZakiFeedback
import app.zaki.pet.feature.game.domain.DailyRewardRules
import app.zaki.pet.feature.game.domain.SpinWheelRules
import app.zaki.pet.feature.game.presentation.GameViewModel
import app.zaki.pet.feature.game.presentation.SpinRewardUi
import app.zaki.pet.feature.game.presentation.gameMessageText
import kotlin.math.cos
import kotlin.math.sin

private const val WHEEL_SIZE_DP = 248f
private const val SEGMENT_COUNT = 8
private const val FULL_CIRCLE_DEGREES = 360f
private const val SEGMENT_SWEEP = FULL_CIRCLE_DEGREES / SEGMENT_COUNT
private const val START_ANGLE = -90f
private const val SPIN_TURNS = 4
private const val STREAK_DAYS = 7
private const val SPIN_ANIMATION_MILLIS = 1_400

@Composable
fun SpinScreen(viewModel: GameViewModel, soundEffectsEnabled: Boolean, hapticsEnabled: Boolean, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spinReward by viewModel.spinReward.collectAsStateWithLifecycle()
    val feedback = rememberZakiFeedback(soundEffectsEnabled, hapticsEnabled)
    val snackbarHostState = remember { SnackbarHostState() }
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    val messageEvent = uiState.message
    val messageText = messageEvent?.let { event -> gameMessageText(event.message) }
    LaunchedEffect(messageEvent?.id) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(message = messageText, withDismissAction = true)
        }
    }
    LaunchedEffect(spinReward?.id) {
        val reward = spinReward ?: return@LaunchedEffect
        val targetRotation = targetRotationFor(current = rotation.value, segmentIndex = reward.segmentIndex)
        rotation.animateTo(
            targetValue = targetRotation,
            animationSpec = tween(durationMillis = SPIN_ANIMATION_MILLIS, easing = FastOutSlowInEasing)
        )
        isSpinning = false
        feedback.sound(ZakiSoundEffect.REWARD)
        feedback.haptic(ZakiHapticCue.SUCCESS)
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZakiScreenHeader(
                title = stringResource(R.string.spin_title),
                onBack = onBack,
                backContentDescription = stringResource(R.string.cd_navigate_back),
                trailingContent = { ZakiTokenPill(tokens = uiState.tokens) }
            )
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = ZakiSpacing.lg, vertical = ZakiSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(ZakiSpacing.md)
                ) {
                    SpinWheelCard(
                        rotation = rotation.value,
                        spinReward = spinReward,
                        spinAvailable = uiState.spinAvailable,
                        isSpinning = isSpinning,
                        onSpin = {
                            if (!isSpinning && uiState.spinAvailable) {
                                isSpinning = true
                                feedback.sound(ZakiSoundEffect.OPEN)
                                feedback.haptic(ZakiHapticCue.TAP)
                                viewModel.spinWheel()
                            }
                        }
                    )
                    StreakCard(
                        day = uiState.dailyReward.day,
                        streak = uiState.dailyReward.streak,
                        alreadyClaimed = uiState.dailyReward.alreadyClaimed,
                        onClaim = {
                            feedback.sound(ZakiSoundEffect.REWARD)
                            feedback.haptic(ZakiHapticCue.SUCCESS)
                            viewModel.claimDailyReward()
                        }
                    )
                    Spacer(modifier = Modifier.height(ZakiSpacing.lg))
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(ZakiSpacing.md)
        )
    }
}

private fun targetRotationFor(current: Float, segmentIndex: Int): Float {
    val base = kotlin.math.ceil(current / FULL_CIRCLE_DEGREES) * FULL_CIRCLE_DEGREES
    val centerOffset = segmentIndex * SEGMENT_SWEEP + SEGMENT_SWEEP / 2f
    val targetModulo = ((FULL_CIRCLE_DEGREES - centerOffset) % FULL_CIRCLE_DEGREES + FULL_CIRCLE_DEGREES) %
        FULL_CIRCLE_DEGREES
    return base + SPIN_TURNS * FULL_CIRCLE_DEGREES + targetModulo
}

@Composable
private fun SpinWheelCard(
    rotation: Float,
    spinReward: SpinRewardUi?,
    spinAvailable: Boolean,
    isSpinning: Boolean,
    onSpin: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    val wheelDescription = stringResource(R.string.cd_spin_wheel)
    val textMeasurer = rememberTextMeasurer()
    val segmentColors = listOf(
        colorScheme.primary,
        colorScheme.secondary,
        colorScheme.tertiary,
        extendedColors.star,
        colorScheme.primaryContainer,
        extendedColors.happiness,
        colorScheme.secondaryContainer,
        extendedColors.energy
    )
    val labelColors = listOf(
        colorScheme.onPrimary,
        colorScheme.onSecondary,
        colorScheme.onTertiary,
        extendedColors.onCoin,
        colorScheme.onPrimaryContainer,
        colorScheme.onSurface,
        colorScheme.onSecondaryContainer,
        colorScheme.onSurface
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            Text(
                text = stringResource(R.string.spin_wheel_heading),
                style = MaterialTheme.typography.titleLarge,
                color = colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.spin_wheel_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier.size(WHEEL_SIZE_DP.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { contentDescription = wheelDescription }
                ) {
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val arcSize = Size(size.minDimension, size.minDimension)
                    val topLeft = Offset(center.x - radius, center.y - radius)
                    rotate(degrees = rotation, pivot = center) {
                        SpinWheelRules.segments.forEachIndexed { index, segment ->
                            val start = START_ANGLE + index * SEGMENT_SWEEP
                            drawArc(
                                color = segmentColors[index % segmentColors.size],
                                startAngle = start,
                                sweepAngle = SEGMENT_SWEEP,
                                useCenter = true,
                                topLeft = topLeft,
                                size = arcSize
                            )
                            val midAngle = Math.toRadians((start + SEGMENT_SWEEP / 2f).toDouble())
                            val labelCenter = center + Offset(
                                cos(midAngle).toFloat() * radius * 0.64f,
                                sin(midAngle).toFloat() * radius * 0.64f
                            )
                            val label = segment.tokens.toString()
                            val style = TextStyle(
                                color = labelColors[index % labelColors.size],
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            val layout = textMeasurer.measure(text = label, style = style)
                            drawText(
                                textLayoutResult = layout,
                                topLeft = Offset(
                                    labelCenter.x - layout.size.width / 2f,
                                    labelCenter.y - layout.size.height / 2f
                                )
                            )
                        }
                    }
                    drawCircle(
                        color = colorScheme.surface,
                        radius = radius * 0.10f,
                        center = center
                    )
                    drawCircle(
                        color = colorScheme.onSurface,
                        radius = radius,
                        center = center,
                        style = Stroke(width = radius * 0.05f)
                    )
                    val pointer = Path().apply {
                        moveTo(center.x, center.y - radius * 1.06f)
                        lineTo(center.x - radius * 0.10f, center.y - radius * 0.80f)
                        lineTo(center.x + radius * 0.10f, center.y - radius * 0.80f)
                        close()
                    }
                    drawPath(pointer, colorScheme.primary)
                }
            }
            if (spinReward != null) {
                Text(
                    text = stringResource(R.string.spin_result, spinReward.tokens),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
            if (!spinAvailable) {
                Text(
                    text = stringResource(R.string.spin_claimed_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.spin_come_back),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            ZakiPrimaryButton(
                text = if (isSpinning) {
                    stringResource(R.string.spin_spinning)
                } else {
                    stringResource(R.string.spin_button)
                },
                onClick = onSpin,
                enabled = spinAvailable && !isSpinning,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StreakCard(day: Int, streak: Int, alreadyClaimed: Boolean, onClaim: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    val currentDay = day.coerceIn(1, STREAK_DAYS)
    val claimedThrough = if (alreadyClaimed) currentDay else currentDay - 1
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            Text(
                text = stringResource(R.string.streak_title),
                style = MaterialTheme.typography.titleLarge,
                color = colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.streak_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
            ) {
                for (index in 1..STREAK_DAYS) {
                    val reward = DailyRewardRules.rewardForStreak(index)
                    val claimed = index <= claimedThrough
                    val isToday = index == currentDay && !alreadyClaimed
                    val stampDescription = stringResource(R.string.streak_stamp_cd, index, reward.tokens)
                    val container = when {
                        claimed -> extendedColors.success.copy(alpha = 0.24f)
                        isToday -> colorScheme.primaryContainer
                        else -> colorScheme.surfaceContainerHigh
                    }
                    val content = when {
                        claimed -> extendedColors.success
                        isToday -> colorScheme.onPrimaryContainer
                        else -> colorScheme.onSurfaceVariant
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = stampDescription },
                        shape = MaterialTheme.shapes.small,
                        color = container,
                        contentColor = content
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = ZakiSpacing.xs),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = index.toString(),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = reward.tokens.toString(),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
            Text(
                text = stringResource(R.string.streak_current, streak),
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.onSurfaceVariant
            )
            ZakiPrimaryButton(
                text = if (alreadyClaimed) {
                    stringResource(R.string.home_daily_claimed)
                } else {
                    stringResource(R.string.home_daily_claim)
                },
                onClick = onClaim,
                enabled = !alreadyClaimed,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
