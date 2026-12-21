package app.zaki.pet.feature.riddles.presentation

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiMascot
import app.zaki.pet.core.designsystem.component.ZakiMascotOutfit
import app.zaki.pet.core.designsystem.component.ZakiMascotPerformance
import app.zaki.pet.core.designsystem.component.ZakiPrimaryButton
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader
import app.zaki.pet.core.designsystem.component.ZakiTokenPill
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.designsystem.theme.extendedColors
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.presentation.GameViewModel
import app.zaki.pet.feature.game.presentation.achievementNameRes
import app.zaki.pet.feature.game.presentation.toMascotOutfit
import app.zaki.pet.feature.game.presentation.toMascotStage
import app.zaki.pet.feature.riddles.domain.RiddleCategory
import app.zaki.pet.feature.riddles.domain.RiddleQuestion

private val MascotSize = 88.dp

@Composable
fun RiddlesScreen(
    viewModel: RiddlesViewModel,
    gameViewModel: GameViewModel,
    personality: PetPersonality,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val gameState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val question = state.question
    LaunchedEffect(gameState.stage, personality) {
        viewModel.updateContext(stage = gameState.stage, personality = personality)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ZakiScreenHeader(
            title = stringResource(R.string.riddles_title),
            onBack = onBack,
            backContentDescription = stringResource(R.string.cd_navigate_back),
            trailingContent = { ZakiTokenPill(tokens = gameState.tokens) }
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
                CategoryTabs(selected = state.category, onSelect = viewModel::selectCategory)
                if (state.isLoading || question == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    QuestionHeader(
                        state = state,
                        question = question,
                        stage = gameState.stage.toMascotStage(),
                        outfit = gameState.activeOutfitId.toMascotOutfit()
                    )
                    AnswerOptions(
                        question = question,
                        language = state.language,
                        state = state,
                        onSelect = viewModel::selectAnswer
                    )
                    if (state.answered) {
                        AnswerFeedback(state = state)
                        ZakiPrimaryButton(
                            text = stringResource(R.string.riddles_next),
                            onClick = viewModel::nextQuestion,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(ZakiSpacing.lg))
            }
        }
    }
}

@Composable
private fun CategoryTabs(selected: RiddleCategory, onSelect: (RiddleCategory) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
    ) {
        RiddleCategory.entries.forEach { category ->
            val isSelected = category == selected
            val labelRes = if (category == RiddleCategory.RIDDLE) {
                R.string.riddles_category_riddle
            } else {
                R.string.riddles_category_trivia
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { onSelect(category) }
                    ),
                shape = MaterialTheme.shapes.large,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                contentColor = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            ) {
                Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = ZakiSpacing.sm)
                )
            }
        }
    }
}

@Composable
private fun QuestionHeader(
    state: RiddleUiState,
    question: RiddleQuestion,
    stage: app.zaki.pet.core.designsystem.component.ZakiMascotStage,
    outfit: ZakiMascotOutfit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZakiMascot(
                    contentDescription = stringResource(R.string.cd_riddles_mascot),
                    modifier = Modifier.size(MascotSize),
                    stage = stage,
                    outfit = outfit,
                    performance = when {
                        !state.answered -> ZakiMascotPerformance.THINK
                        state.isCorrect -> ZakiMascotPerformance.CHEER
                        else -> ZakiMascotPerformance.CALM
                    }
                )
                Spacer(modifier = Modifier.width(ZakiSpacing.sm))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.riddles_question_counter, state.questionNumber),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (question.isAiGenerated) {
                            Spacer(modifier = Modifier.width(ZakiSpacing.xs))
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.riddles_ai_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = ZakiSpacing.xs, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(ZakiSpacing.xs))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = MaterialTheme.extendedColors.coin,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(ZakiSpacing.xs))
                        Text(
                            text = stringResource(R.string.riddles_reward_hint, question.rewardTokens),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Text(
                text = question.prompt.resolve(state.language),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AnswerOptions(
    question: RiddleQuestion,
    language: app.zaki.pet.feature.ai.AiLanguage,
    state: RiddleUiState,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
    ) {
        question.options.forEachIndexed { index, option ->
            val isCorrectOption = state.answered && index == state.correctIndex
            val isWrongPick = state.answered && index == state.selectedIndex && index != state.correctIndex
            val container = when {
                isCorrectOption -> MaterialTheme.colorScheme.secondaryContainer
                isWrongPick -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            }
            val content = when {
                isCorrectOption -> MaterialTheme.colorScheme.onSecondaryContainer
                isWrongPick -> MaterialTheme.colorScheme.onErrorContainer
                else -> MaterialTheme.colorScheme.onSurface
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = state.selectedIndex == index,
                        enabled = !state.answered,
                        role = Role.RadioButton,
                        onClick = { onSelect(index) }
                    ),
                shape = MaterialTheme.shapes.large,
                color = container,
                contentColor = content
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option.resolve(language),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    if (isCorrectOption) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = stringResource(R.string.riddles_correct_badge),
                            tint = MaterialTheme.extendedColors.success
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnswerFeedback(state: RiddleUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (state.isCorrect) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.errorContainer
        }
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.md),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
        ) {
            if (state.isCorrect) {
                Text(
                    text = rewardText(state),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                state.unlockedAchievement?.let { achievement ->
                    Text(
                        text = stringResource(
                            R.string.riddles_unlocked_trophy,
                            stringResource(achievementNameRes(achievement))
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.riddles_wrong_answer),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun rewardText(state: RiddleUiState): String {
    val status = state.rewardStatus
    return when {
        status == null -> stringResource(R.string.riddles_correct_plain)
        status == RiddleRewardStatus.GRANTED || status == RiddleRewardStatus.PARTIAL -> {
            if (status == RiddleRewardStatus.PARTIAL) {
                stringResource(R.string.riddles_reward_capped, state.rewardTokens)
            } else {
                stringResource(R.string.riddles_reward_correct, state.rewardTokens)
            }
        }
        status == RiddleRewardStatus.DAILY_CAP -> stringResource(R.string.riddles_daily_cap)
        else -> stringResource(R.string.riddles_balance_full)
    }
}
