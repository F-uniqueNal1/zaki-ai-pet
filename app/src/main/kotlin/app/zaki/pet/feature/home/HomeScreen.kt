package app.zaki.pet.feature.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.component.NeedMeter
import app.zaki.pet.core.designsystem.component.ZakiBadge
import app.zaki.pet.core.designsystem.component.ZakiIcons
import app.zaki.pet.core.designsystem.component.ZakiMascot
import app.zaki.pet.core.designsystem.component.ZakiPrimaryButton
import app.zaki.pet.core.designsystem.component.ZakiSecondaryButton
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.designsystem.theme.extendedColors
import app.zaki.pet.core.i18n.greetingForHour
import java.time.LocalTime

@Composable
fun HomeScreen(onChatClick: () -> Unit, onPlayClick: () -> Unit, onSettingsClick: () -> Unit) {
    val greetingRes = remember { greetingForHour(LocalTime.now().hour) }
    val extendedColors = MaterialTheme.extendedColors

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
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer
                                )
                            )
                        )
                        .padding(ZakiSpacing.md)
                ) {
                    ZakiMascot(
                        contentDescription = stringResource(R.string.home_mascot_desc),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(250.dp),
                        showHalo = false
                    )
                    ZakiBadge(
                        text = stringResource(R.string.home_stage_baby),
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                }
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
                            value = 0.78f,
                            color = extendedColors.hunger
                        )
                        NeedMeter(
                            label = stringResource(R.string.need_happiness),
                            value = 0.92f,
                            color = extendedColors.happiness
                        )
                        NeedMeter(
                            label = stringResource(R.string.need_energy),
                            value = 0.64f,
                            color = extendedColors.energy
                        )
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.padding(ZakiSpacing.lg),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(extendedColors.star.copy(alpha = 0.28f)),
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
                                text = stringResource(R.string.home_growth_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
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
}
