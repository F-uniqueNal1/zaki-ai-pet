package app.zaki.pet.feature.trophies

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.designsystem.theme.extendedColors
import app.zaki.pet.feature.game.domain.Achievement
import app.zaki.pet.feature.game.presentation.GameViewModel
import app.zaki.pet.feature.game.presentation.achievementDescriptionRes
import app.zaki.pet.feature.game.presentation.achievementNameRes

@Composable
fun TrophiesScreen(viewModel: GameViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val achievements = Achievement.entries
    val unlockedCount = achievements.count { achievement -> uiState.hasAchievement(achievement) }
    Column(modifier = Modifier.fillMaxSize()) {
        ZakiScreenHeader(
            title = stringResource(R.string.trophies_title),
            onBack = onBack,
            backContentDescription = stringResource(R.string.cd_navigate_back)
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
                verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
            ) {
                Text(
                    text = stringResource(R.string.trophies_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        R.string.trophies_progress,
                        unlockedCount,
                        achievements.size
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                achievements.forEach { achievement ->
                    TrophyRow(
                        achievement = achievement,
                        unlocked = uiState.hasAchievement(achievement)
                    )
                }
                Spacer(modifier = Modifier.height(ZakiSpacing.lg))
            }
        }
    }
}

@Composable
private fun TrophyRow(achievement: Achievement, unlocked: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = MaterialTheme.extendedColors
    val statusDescription = stringResource(
        if (unlocked) R.string.cd_trophy_unlocked else R.string.cd_trophy_locked
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (unlocked) {
            colorScheme.surfaceContainerLow
        } else {
            colorScheme.surfaceContainer
        }
    ) {
        Row(
            modifier = Modifier.padding(ZakiSpacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (unlocked) {
                            extendedColors.star.copy(alpha = 0.32f)
                        } else {
                            colorScheme.surfaceContainerHigh
                        }
                    )
                    .semantics { contentDescription = statusDescription },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Filled.Star else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (unlocked) {
                        colorScheme.onSurface
                    } else {
                        colorScheme.onSurfaceVariant
                    }
                )
            }
            Spacer(modifier = Modifier.width(ZakiSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(achievementNameRes(achievement)),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) colorScheme.onSurface else colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(achievementDescriptionRes(achievement)),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(ZakiSpacing.xs))
                Text(
                    text = stringResource(
                        if (unlocked) R.string.trophies_unlocked else R.string.trophies_locked
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) extendedColors.success else colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
