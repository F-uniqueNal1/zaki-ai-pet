package app.zaki.pet.feature.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.zaki.pet.R
import app.zaki.pet.core.data.settings.UserSettings
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.feature.chat.domain.ChatLimits

/** First-run disclosure. Both choices record acceptance; Smart AI only turns on if chosen. */
@Composable
fun AiDisclosureDialog(onEnableSmartAi: () -> Unit, onUseClassicMode: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        icon = {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null
            )
        },
        title = {
            Text(
                text = stringResource(R.string.ai_disclosure_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Text(
                text = stringResource(R.string.ai_disclosure_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = onEnableSmartAi) {
                Text(text = stringResource(R.string.ai_disclosure_enable))
            }
        },
        dismissButton = {
            TextButton(onClick = onUseClassicMode) {
                Text(text = stringResource(R.string.ai_disclosure_classic))
            }
        }
    )
}

@Composable
fun AiSettingsDialog(
    settings: UserSettings,
    remainingSmartReplies: Int,
    onSmartAiEnabledChange: (Boolean) -> Unit,
    onVoiceEffectsEnabledChange: (Boolean) -> Unit,
    onReplySpeechEnabledChange: (Boolean) -> Unit,
    onClearConversation: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null
            )
        },
        title = {
            Text(
                text = stringResource(R.string.chat_ai_settings_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
            ) {
                Text(
                    text = stringResource(R.string.chat_ai_settings_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AiToggleRow(
                    title = stringResource(R.string.chat_ai_settings_smart_title),
                    description = stringResource(R.string.chat_ai_settings_smart_body),
                    checked = settings.smartAiEnabled,
                    onCheckedChange = onSmartAiEnabledChange
                )
                AiToggleRow(
                    title = stringResource(R.string.chat_ai_settings_voice_effects_title),
                    description = stringResource(R.string.chat_ai_settings_voice_effects_body),
                    checked = settings.voiceEffectsEnabled,
                    onCheckedChange = onVoiceEffectsEnabledChange
                )
                AiToggleRow(
                    title = stringResource(R.string.chat_ai_settings_speech_title),
                    description = stringResource(R.string.chat_ai_settings_speech_body),
                    checked = settings.replySpeechEnabled,
                    onCheckedChange = onReplySpeechEnabledChange
                )
                Text(
                    text = stringResource(
                        R.string.chat_ai_quota,
                        remainingSmartReplies,
                        ChatLimits.SMART_REPLIES_PER_DAY
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = {
                        onClearConversation()
                        onDismiss()
                    }
                ) {
                    Text(text = stringResource(R.string.chat_clear_history))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.chat_ai_settings_close))
            }
        }
    )
}

@Composable
private fun AiToggleRow(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(vertical = ZakiSpacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(ZakiSpacing.sm))
        Switch(
            checked = checked,
            onCheckedChange = null
        )
    }
}
