package app.zaki.pet.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.NeedMeter
import app.zaki.pet.core.designsystem.component.ZakiBadge
import app.zaki.pet.core.designsystem.component.ZakiIcons
import app.zaki.pet.core.designsystem.component.ZakiPrimaryButton
import app.zaki.pet.core.designsystem.component.ZakiProgressBar
import app.zaki.pet.core.designsystem.component.ZakiRoomEffect
import app.zaki.pet.core.designsystem.component.ZakiRoomStage
import app.zaki.pet.core.designsystem.component.ZakiSecondaryButton
import app.zaki.pet.core.designsystem.component.ZakiTokenPill
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.designsystem.theme.extendedColors
import app.zaki.pet.core.feedback.ZakiHapticCue
import app.zaki.pet.core.feedback.ZakiSoundEffect
import app.zaki.pet.core.feedback.rememberZakiFeedback
import app.zaki.pet.core.feedback.toFeedback
import app.zaki.pet.core.i18n.greetingForHour
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.Achievement
import app.zaki.pet.feature.game.domain.CareAction
import app.zaki.pet.feature.game.presentation.GameMessage
import app.zaki.pet.feature.game.presentation.GameUiState
import app.zaki.pet.feature.game.presentation.GameViewModel
import app.zaki.pet.feature.game.presentation.gameMessageText
import app.zaki.pet.feature.game.presentation.itemNameRes
import app.zaki.pet.feature.game.presentation.stageLabelRes
import app.zaki.pet.feature.game.presentation.toMascotOutfit
import app.zaki.pet.feature.game.presentation.toMascotStage
import app.zaki.pet.feature.game.presentation.toRoomStyle
import java.time.LocalTime
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val PERCENT_MAX = 100f

@Composable
fun HomeScreen(
    personality: PetPersonality,
    viewModel: GameViewModel,
    soundEffectsEnabled: Boolean,
    hapticsEnabled: Boolean,
    onChatClick: () -> Unit,
    onPlayClick: () -> Unit,
    onTellStory: () -> Unit,
    onTellJoke: () -> Unit,
    onSettingsClick: () -> Unit,
    onPhotoBoothClick: () -> Unit,
    onTrophiesClick: () -> Unit,
    onRiddlesClick: () -> Unit,
    onSpinClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val greetingRes = remember { greetingForHour(LocalTime.now().hour) }
    val extendedColors = MaterialTheme.extendedColors
    val snackbarHostState = remember { SnackbarHostState() }
    val feedback = rememberZakiFeedback(soundEffectsEnabled, hapticsEnabled)
    val scope = rememberCoroutineScope()
    val roomStyle = uiState.activeRoomThemeId.toRoomStyle()
    var roomEffect by remember { mutableStateOf(ZakiRoomEffect.NONE) }
    var roomEffectId by remember { mutableLongStateOf(0L) }
    var nightMode by remember { mutableStateOf(false) }
    var hoopScore by remember { mutableIntStateOf(0) }
    var drumHits by remember { mutableIntStateOf(0) }
    var bubblesPopped by remember { mutableIntStateOf(0) }
    val companionDescription = stringResource(R.string.cd_zaki_companion)
    val messageEvent = uiState.message
    val messageText = messageEvent?.let { event -> gameMessageText(event.message) }
    val triggerCareFeedback: (CareAction) -> Unit = { action ->
        val plan = homeCareFeedback(action = action, roomStyle = roomStyle)
        roomEffect = plan.effect
        roomEffectId += 1
        val effectId = roomEffectId
        feedback.sound(plan.sound)
        feedback.haptic(plan.haptic)
        val followUpSound = plan.followUpSound
        if (followUpSound != null) {
            scope.launch {
                delay(plan.followUpDelayMillis)
                if (effectId == roomEffectId) {
                    feedback.sound(followUpSound)
                }
            }
        }
    }
    LaunchedEffect(messageEvent?.id) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(message = messageText, withDismissAction = true)
        }
    }
    LaunchedEffect(messageEvent?.id) {
        when (val message = messageEvent?.message) {
            is GameMessage.CareApplied -> triggerCareFeedback(message.action)
            is GameMessage.CareBlocked -> {
                feedback.sound(ZakiSoundEffect.MISS)
                feedback.haptic(ZakiHapticCue.MISS)
            }
            is GameMessage.DailyClaimed -> {
                roomEffect = ZakiRoomEffect.PET
                roomEffectId += 1
                feedback.sound(ZakiSoundEffect.REWARD)
                feedback.haptic(ZakiHapticCue.SUCCESS)
            }
            is GameMessage.DailyAlreadyClaimed -> {
                feedback.sound(ZakiSoundEffect.MISS)
                feedback.haptic(ZakiHapticCue.MISS)
            }
            else -> Unit
        }
    }

    val stageLabel = stringResource(stageLabelRes(uiState.stage))
    val roomName = stringResource(itemNameRes(uiState.activeRoomThemeId))
    val subtitleRes = when (personality) {
        PetPersonality.FUNNY -> R.string.home_subtitle_funny
        PetPersonality.SERIOUS -> R.string.home_subtitle_serious
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = ZakiSpacing.lg, vertical = ZakiSpacing.md),
                verticalArrangement = Arrangement.spacedBy(ZakiSpacing.lg)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(greetingRes),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(ZakiSpacing.xs))
                            Text(
                                text = stringResource(subtitleRes),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ZakiTokenPill(tokens = uiState.tokens)
                            IconButton(onClick = onSettingsClick) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = stringResource(R.string.cd_open_settings),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    ZakiRoomStage(
                        roomStyle = roomStyle,
                        stage = uiState.stage.toMascotStage(),
                        outfit = uiState.activeOutfitId.toMascotOutfit(),
                        contentDescription = stringResource(
                            R.string.cd_home_pet_stage,
                            stageLabel,
                            roomName
                        ),
                        effect = roomEffect,
                        effectId = roomEffectId,
                        nightMode = nightMode,
                        companionContentDescription = companionDescription,
                        onMascotInteraction = { interaction ->
                            val plan = interaction.toFeedback()
                            roomEffect = plan.effect
                            roomEffectId += 1
                            feedback.sound(plan.sound)
                            feedback.haptic(plan.haptic)
                        },
                        onCompanionTap = {
                            roomEffect = ZakiRoomEffect.PET
                            roomEffectId += 1
                            feedback.sound(ZakiSoundEffect.PET)
                            feedback.haptic(ZakiHapticCue.PET)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    ) {
                        RoomInteractiveOverlay(
                            roomStyle = roomStyle,
                            nightMode = nightMode,
                            bpmScore = hoopScore,
                            drumHits = drumHits,
                            bubblesPopped = bubblesPopped,
                            onHoopScore = {
                                hoopScore += 1
                                roomEffect = ZakiRoomEffect.JUMP
                                roomEffectId += 1
                                feedback.sound(ZakiSoundEffect.PLAY)
                                feedback.haptic(ZakiHapticCue.TAP)
                                viewModel.unlockAchievement(Achievement.HOOP_SHOOTER)
                            },
                            onDrumHit = {
                                drumHits += 1
                                roomEffect = ZakiRoomEffect.GIGGLE
                                roomEffectId += 1
                                feedback.sound(ZakiSoundEffect.TICKLE)
                                feedback.haptic(ZakiHapticCue.TAP)
                                viewModel.unlockAchievement(Achievement.DRUM_PLAYER)
                            },
                            onTossTreat = viewModel::feedZaki,
                            onShowerToggle = { triggerCareFeedback(CareAction.PLAY) },
                            onBubblePop = {
                                bubblesPopped += 1
                                roomEffect = ZakiRoomEffect.GIGGLE
                                roomEffectId += 1
                                feedback.sound(ZakiSoundEffect.BUBBLE)
                                feedback.haptic(ZakiHapticCue.TAP)
                            },
                            onLampToggle = {
                                nightMode = !nightMode
                                feedback.sound(ZakiSoundEffect.NIGHT)
                                feedback.haptic(ZakiHapticCue.TAP)
                            },
                            onNap = {
                                nightMode = true
                                viewModel.restZaki()
                            },
                            modifier = Modifier.matchParentSize()
                        )
                        ZakiBadge(
                            text = stageLabel,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(ZakiSpacing.md)
                        )
                        ZakiBadge(
                            text = roomName,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(ZakiSpacing.md)
                        )
                    }
                }

                item {
                    GrowthCard(uiState = uiState, stageLabel = stageLabel)
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier.padding(ZakiSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.md)
                        ) {
                            Text(
                                text = stringResource(R.string.home_needs_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            NeedMeter(
                                label = stringResource(R.string.need_hunger),
                                value = uiState.pet.hunger / PERCENT_MAX,
                                color = extendedColors.hunger
                            )
                            NeedMeter(
                                label = stringResource(R.string.need_happiness),
                                value = uiState.pet.happiness / PERCENT_MAX,
                                color = extendedColors.happiness
                            )
                            NeedMeter(
                                label = stringResource(R.string.need_energy),
                                value = uiState.pet.energy / PERCENT_MAX,
                                color = extendedColors.energy
                            )
                        }
                    }
                }

                item {
                    CareCard(uiState = uiState, viewModel = viewModel)
                }

                item {
                    DailyGiftCard(uiState = uiState, onClaim = viewModel::claimDailyReward)
                }

                item {
                    StoryTimeCard(onTellStory = onTellStory, onTellJoke = onTellJoke)
                }

                item {
                    FeatureHubCard(
                        onPhotoBoothClick = onPhotoBoothClick,
                        onTrophiesClick = onTrophiesClick,
                        onRiddlesClick = onRiddlesClick,
                        onSpinClick = onSpinClick
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)) {
                        ZakiPrimaryButton(
                            text = stringResource(R.string.home_cta_chat),
                            onClick = onChatClick,
                            leadingIcon = ZakiIcons.Chat,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ZakiSecondaryButton(
                            text = stringResource(R.string.home_cta_play),
                            onClick = onPlayClick,
                            leadingIcon = Icons.Filled.PlayArrow,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(ZakiSpacing.md))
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

@Composable
private fun GrowthCard(uiState: GameUiState, stageLabel: String) {
    val nextStage = uiState.nextStage
    val nextStageLabel = nextStage?.let { stage -> stringResource(stageLabelRes(stage)) }
    val xpInStage = (uiState.pet.xp - uiState.stage.minXp).coerceAtLeast(0)
    val stageSpan = nextStage?.let { stage -> (stage.minXp - uiState.stage.minXp).coerceAtLeast(1) } ?: 1
    val progressDescription = stringResource(
        R.string.cd_growth_progress,
        (uiState.xpProgress * PERCENT_MAX).roundToInt()
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.extendedColors.star.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(ZakiSpacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_growth_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(ZakiSpacing.xs))
                    Text(
                        text = if (nextStage != null) {
                            stringResource(
                                R.string.home_growth_progress,
                                xpInStage,
                                stageSpan,
                                nextStageLabel.orEmpty()
                            )
                        } else {
                            stringResource(R.string.home_growth_max, stageLabel)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ZakiProgressBar(
                progress = uiState.xpProgress,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics {
                    contentDescription = progressDescription
                    progressBarRangeInfo = ProgressBarRangeInfo(uiState.xpProgress, 0f..1f)
                }
            )
            Text(
                text = stringResource(R.string.home_growth_xp_total, uiState.pet.xp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CareCard(uiState: GameUiState, viewModel: GameViewModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.md)
        ) {
            Text(
                text = stringResource(R.string.home_care_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.home_treat_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
            ) {
                uiState.ownedFoodIds.forEach { foodId ->
                    TreatChip(
                        label = stringResource(itemNameRes(foodId)),
                        selected = foodId == uiState.selectedFoodId,
                        onClick = { viewModel.selectFood(foodId) }
                    )
                }
            }
            ZakiPrimaryButton(
                text = stringResource(R.string.care_feed),
                onClick = viewModel::feedZaki,
                leadingIcon = Icons.Filled.Favorite,
                modifier = Modifier.fillMaxWidth()
            )
            ZakiSecondaryButton(
                text = stringResource(R.string.care_play),
                onClick = viewModel::playWithZaki,
                leadingIcon = Icons.Filled.PlayArrow,
                modifier = Modifier.fillMaxWidth()
            )
            ZakiSecondaryButton(
                text = stringResource(R.string.care_rest),
                onClick = viewModel::restZaki,
                leadingIcon = Icons.Filled.Refresh,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TreatChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = Modifier.selectable(
            selected = selected,
            role = Role.RadioButton,
            onClick = onClick
        ),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm)
        )
    }
}

@Composable
private fun StoryTimeCard(onTellStory: () -> Unit, onTellJoke: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ZakiIcons.Story,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(ZakiSpacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_story_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.home_story_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ZakiPrimaryButton(
                text = stringResource(R.string.home_tell_story),
                onClick = onTellStory,
                leadingIcon = ZakiIcons.Story,
                modifier = Modifier.fillMaxWidth()
            )
            ZakiSecondaryButton(
                text = stringResource(R.string.home_tell_joke),
                onClick = onTellJoke,
                leadingIcon = ZakiIcons.Joke,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DailyGiftCard(uiState: GameUiState, onClaim: () -> Unit) {
    val daily = uiState.dailyReward
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.extendedColors.coin.copy(alpha = 0.30f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(ZakiSpacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_daily_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = pluralStringResource(R.plurals.home_daily_body, daily.tokens, daily.day, daily.tokens),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.home_daily_streak, daily.streak),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ZakiPrimaryButton(
                text = if (daily.alreadyClaimed) {
                    stringResource(R.string.home_daily_claimed)
                } else {
                    stringResource(R.string.home_daily_claim)
                },
                onClick = onClaim,
                enabled = !daily.alreadyClaimed,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FeatureHubCard(
    onPhotoBoothClick: () -> Unit,
    onTrophiesClick: () -> Unit,
    onRiddlesClick: () -> Unit,
    onSpinClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
            ) {
                ZakiSecondaryButton(
                    text = stringResource(R.string.play_riddles),
                    onClick = onRiddlesClick,
                    leadingIcon = ZakiIcons.Story,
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
                    leadingIcon = Icons.Filled.Favorite,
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
