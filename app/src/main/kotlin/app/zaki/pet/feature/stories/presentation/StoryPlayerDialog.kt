package app.zaki.pet.feature.stories.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiBadge
import app.zaki.pet.core.designsystem.component.ZakiMascotOutfit
import app.zaki.pet.core.designsystem.component.ZakiPrimaryButton
import app.zaki.pet.core.designsystem.component.ZakiRoomStage
import app.zaki.pet.core.designsystem.component.ZakiSecondaryButton
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.feedback.ZakiHapticCue
import app.zaki.pet.core.feedback.ZakiSoundEffect
import app.zaki.pet.core.feedback.rememberZakiFeedback
import app.zaki.pet.feature.game.presentation.stageLabelRes
import app.zaki.pet.feature.game.presentation.toMascotStage

private val StoryStageHeight = 230.dp

@Composable
fun StoryPlayerDialog(
    state: StoryPlayerUiState,
    roomStyle: ZakiRoomStyle,
    outfit: ZakiMascotOutfit,
    soundEffectsEnabled: Boolean,
    hapticsEnabled: Boolean,
    onClose: () -> Unit,
    onNextPage: () -> Unit,
    onReplay: () -> Unit,
    onNextStory: () -> Unit,
    onNextJoke: () -> Unit
) {
    val feedback = rememberZakiFeedback(soundEffectsEnabled, hapticsEnabled)
    val story = state.story
    val joke = state.joke
    val isStoryMode = state.mode == StoryPlayerMode.STORY
    val isLoading = state.isContentLoading()
    val contentId = story?.id ?: joke?.id
    val pageBody = if (story != null) storyPageText(story, state.pageIndex) else null
    val jokeBody = if (joke != null) jokeText(joke) else null

    LaunchedEffect(contentId) {
        if (contentId != null) {
            feedback.sound(ZakiSoundEffect.OPEN)
        }
    }
    LaunchedEffect(story?.id, state.pageIndex) {
        if (story != null && state.pageIndex > 0) {
            feedback.sound(ZakiSoundEffect.PAGE)
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = ZakiSpacing.lg, vertical = ZakiSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(ZakiSpacing.md)
                ) {
                    StoryPlayerHeader(
                        isStoryMode = isStoryMode,
                        onClose = {
                            feedback.haptic(ZakiHapticCue.TAP)
                            onClose()
                        }
                    )
                    ZakiRoomStage(
                        roomStyle = roomStyle,
                        stage = state.stage.toMascotStage(),
                        outfit = outfit,
                        performance = state.currentCue.toMascotPerformance(),
                        contentDescription = stringResource(
                            if (isStoryMode) R.string.cd_story_player_mascot else R.string.cd_joke_player_mascot
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(StoryStageHeight)
                    ) {
                        ZakiBadge(
                            text = stringResource(stageLabelRes(state.stage)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(ZakiSpacing.md)
                        )
                    }
                    NarratorBubble(
                        state = state,
                        isLoading = isLoading,
                        pageBody = pageBody,
                        jokeBody = jokeBody
                    )
                    if (state.pageCount > 1) {
                        PageDots(current = state.pageIndex, total = state.pageCount)
                    }
                    StoryPlayerActions(
                        isStoryMode = isStoryMode,
                        isLoading = isLoading,
                        canAct = contentId != null,
                        isLastPage = story == null || state.pageIndex >= story.pageCount - 1,
                        onReplay = {
                            feedback.haptic(ZakiHapticCue.TAP)
                            feedback.sound(ZakiSoundEffect.OPEN)
                            onReplay()
                        },
                        onNextPage = {
                            feedback.haptic(ZakiHapticCue.TAP)
                            onNextPage()
                        },
                        onNextStory = {
                            feedback.haptic(ZakiHapticCue.TAP)
                            onNextStory()
                        },
                        onNextJoke = {
                            feedback.haptic(ZakiHapticCue.TAP)
                            onNextJoke()
                        }
                    )
                }
            }
        }
    }
}

private fun StoryPlayerUiState.isContentLoading(): Boolean = when (mode) {
    StoryPlayerMode.STORY -> isLoading || story == null
    StoryPlayerMode.JOKE -> isLoading || joke == null
}

@Composable
private fun StoryPlayerHeader(isStoryMode: Boolean, onClose: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(
                if (isStoryMode) R.string.story_player_title_story else R.string.story_player_title_joke
            ),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_close_story_player),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NarratorBubble(state: StoryPlayerUiState, isLoading: Boolean, pageBody: String?, jokeBody: String?) {
    val isStoryMode = state.mode == StoryPlayerMode.STORY
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(ZakiSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
        ) {
            when {
                isLoading -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(ZakiSpacing.sm))
                        Text(
                            text = stringResource(
                                if (isStoryMode) R.string.story_loading_story else R.string.story_loading_joke
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                isStoryMode -> {
                    val story = state.story
                    if (story != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = storyTitleText(story),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = stringResource(
                                    R.string.story_page_indicator,
                                    state.pageIndex + 1,
                                    story.pageCount
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = pageBody ?: stringResource(R.string.story_fallback_page),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                else -> {
                    Text(
                        text = stringResource(R.string.story_joke_bubble_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = jokeBody ?: stringResource(R.string.joke_fallback_text),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun PageDots(current: Int, total: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.xs, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            val active = index == current
            Box(
                modifier = Modifier
                    .size(if (active) 10.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }
    }
}

@Composable
private fun StoryPlayerActions(
    isStoryMode: Boolean,
    isLoading: Boolean,
    canAct: Boolean,
    isLastPage: Boolean,
    onReplay: () -> Unit,
    onNextPage: () -> Unit,
    onNextStory: () -> Unit,
    onNextJoke: () -> Unit
) {
    val nextLabelRes = when {
        !isStoryMode -> R.string.joke_next
        isLastPage -> R.string.story_next_story
        else -> R.string.story_next_page
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
    ) {
        ZakiSecondaryButton(
            text = stringResource(R.string.story_replay),
            onClick = onReplay,
            enabled = canAct && !isLoading,
            leadingIcon = Icons.Filled.Refresh,
            modifier = Modifier.weight(1f)
        )
        ZakiPrimaryButton(
            text = stringResource(nextLabelRes),
            onClick = {
                when {
                    !isStoryMode -> onNextJoke()
                    isLastPage -> onNextStory()
                    else -> onNextPage()
                }
            },
            enabled = canAct && !isLoading,
            modifier = Modifier.weight(1f)
        )
    }
}
