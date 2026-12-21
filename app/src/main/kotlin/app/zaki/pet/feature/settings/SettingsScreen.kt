package app.zaki.pet.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import app.zaki.pet.BuildConfig
import app.zaki.pet.R
import app.zaki.pet.core.data.settings.ThemePreference
import app.zaki.pet.core.data.settings.UserSettings
import app.zaki.pet.core.designsystem.component.ZakiMascot
import app.zaki.pet.core.designsystem.component.ZakiPrimaryButton
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader
import app.zaki.pet.core.designsystem.component.ZakiSecondaryButton
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.app.AiWorkerUrlStatus
import app.zaki.pet.feature.app.AiWorkerUrlUiState

private val StatusIndicatorSize = 18.dp
private val StatusIndicatorStroke = 2.dp

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onSoundEffectsChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onPersonalityChange: (PetPersonality) -> Unit,
    aiWorkerUrlState: AiWorkerUrlUiState,
    onSaveAiWorkerUrl: (String) -> Unit,
    onTestAiWorkerUrl: (String) -> Unit,
    onResetAiWorkerUrl: () -> Unit,
    onAiWorkerUrlEdited: () -> Unit,
    onPrivacyClick: () -> Unit,
    onBack: () -> Unit
) {
    var workerUrl by rememberSaveable(settings.customAiWorkerUrl) {
        mutableStateOf(settings.customAiWorkerUrl.orEmpty())
    }
    val isTestingWorker = aiWorkerUrlState.status == AiWorkerUrlStatus.TESTING
    Column(modifier = Modifier.fillMaxSize()) {
        ZakiScreenHeader(
            title = stringResource(R.string.settings_title),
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
                    .padding(horizontal = ZakiSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(ZakiSpacing.lg)
            ) {
                Spacer(modifier = Modifier.height(ZakiSpacing.sm))

                SettingsSection(title = stringResource(R.string.settings_language_title)) {
                    Column(modifier = Modifier.selectableGroup()) {
                        AppLanguage.entries.forEach { language ->
                            SettingsRadioRow(
                                label = stringResource(language.labelRes()),
                                selected = settings.language == language,
                                onSelect = { onLanguageChange(language) }
                            )
                        }
                    }
                }

                SettingsSection(title = stringResource(R.string.settings_appearance_title)) {
                    Column(modifier = Modifier.selectableGroup()) {
                        ThemePreference.entries.forEach { theme ->
                            SettingsRadioRow(
                                label = stringResource(theme.labelRes()),
                                selected = settings.theme == theme,
                                onSelect = { onThemeChange(theme) }
                            )
                        }
                    }
                }

                SettingsSection(title = stringResource(R.string.settings_sound_title)) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.sound_effects_title),
                        description = stringResource(R.string.sound_effects_body),
                        checked = settings.soundEffectsEnabled,
                        onCheckedChange = onSoundEffectsChange
                    )
                    SettingsSwitchRow(
                        title = stringResource(R.string.haptics_title),
                        description = stringResource(R.string.haptics_body),
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onHapticsChange
                    )
                }

                SettingsSection(title = stringResource(R.string.settings_personality_title)) {
                    Column(modifier = Modifier.selectableGroup()) {
                        SettingsRadioRow(
                            label = stringResource(R.string.personality_funny_title),
                            description = stringResource(R.string.personality_funny_body),
                            selected = settings.personality == PetPersonality.FUNNY,
                            onSelect = { onPersonalityChange(PetPersonality.FUNNY) }
                        )
                        SettingsRadioRow(
                            label = stringResource(R.string.personality_serious_title),
                            description = stringResource(R.string.personality_serious_body),
                            selected = settings.personality == PetPersonality.SERIOUS,
                            onSelect = { onPersonalityChange(PetPersonality.SERIOUS) }
                        )
                    }
                }

                SettingsSection(title = stringResource(R.string.settings_ai_title)) {
                    Text(
                        text = stringResource(R.string.settings_ai_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm)
                    )
                }

                SettingsSection(title = stringResource(R.string.settings_ai_worker_title)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_ai_worker_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = settings.customAiWorkerUrl?.let { url ->
                                stringResource(R.string.settings_ai_worker_current_custom, url)
                            } ?: stringResource(R.string.settings_ai_worker_current_default),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (settings.customAiWorkerUrl != null) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        OutlinedTextField(
                            value = workerUrl,
                            onValueChange = { value ->
                                workerUrl = value
                                if (aiWorkerUrlState.status != AiWorkerUrlStatus.IDLE) {
                                    onAiWorkerUrlEdited()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isTestingWorker,
                            label = {
                                Text(text = stringResource(R.string.settings_ai_worker_label))
                            },
                            placeholder = {
                                Text(text = stringResource(R.string.settings_ai_worker_placeholder))
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Done
                            ),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                textDirection = TextDirection.Ltr
                            )
                        )
                        AiWorkerStatusMessage(state = aiWorkerUrlState)
                        ZakiSecondaryButton(
                            text = stringResource(R.string.settings_ai_worker_save),
                            onClick = { onSaveAiWorkerUrl(workerUrl) },
                            enabled = !isTestingWorker,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ZakiPrimaryButton(
                            text = stringResource(R.string.settings_ai_worker_test),
                            onClick = { onTestAiWorkerUrl(workerUrl) },
                            enabled = !isTestingWorker,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ZakiSecondaryButton(
                            text = stringResource(R.string.settings_ai_worker_reset),
                            onClick = onResetAiWorkerUrl,
                            enabled = !isTestingWorker && settings.customAiWorkerUrl != null,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                SettingsSection(title = stringResource(R.string.settings_about_title)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ZakiMascot(
                            contentDescription = null,
                            modifier = Modifier.size(72.dp),
                            animated = false
                        )
                        Spacer(modifier = Modifier.width(ZakiSpacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.app_tagline),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(ZakiSpacing.xs))
                            Text(
                                text = stringResource(
                                    R.string.settings_about_body,
                                    BuildConfig.VERSION_NAME
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button, onClick = onPrivacyClick)
                            .padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_privacy_title),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.settings_privacy_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.settings_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(ZakiSpacing.lg))
            }
        }
    }
}

@Composable
private fun AiWorkerStatusMessage(state: AiWorkerUrlUiState) {
    val message = aiWorkerStatusText(state) ?: return
    val messageColor = aiWorkerStatusColor(state.status)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
    ) {
        if (state.status == AiWorkerUrlStatus.TESTING) {
            CircularProgressIndicator(
                modifier = Modifier.size(StatusIndicatorSize),
                color = messageColor,
                strokeWidth = StatusIndicatorStroke
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = messageColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun aiWorkerStatusText(state: AiWorkerUrlUiState): String? = when (state.status) {
    AiWorkerUrlStatus.IDLE -> null
    AiWorkerUrlStatus.SAVED -> stringResource(R.string.settings_ai_worker_saved)
    AiWorkerUrlStatus.RESET -> stringResource(R.string.settings_ai_worker_reset_done)
    AiWorkerUrlStatus.INVALID -> stringResource(R.string.settings_ai_worker_invalid)
    AiWorkerUrlStatus.TESTING -> stringResource(R.string.settings_ai_worker_testing)
    AiWorkerUrlStatus.SUCCESS -> aiWorkerSuccessText(state)
    AiWorkerUrlStatus.FAILURE -> stringResource(R.string.settings_ai_worker_test_failed)
}

@Composable
private fun aiWorkerSuccessText(state: AiWorkerUrlUiState): String =
    if (state.provider.isNotBlank() && state.model.isNotBlank()) {
        stringResource(R.string.settings_ai_worker_test_ok_details, state.provider, state.model)
    } else {
        stringResource(R.string.settings_ai_worker_test_ok)
    }

@Composable
private fun aiWorkerStatusColor(status: AiWorkerUrlStatus) = when (status) {
    AiWorkerUrlStatus.INVALID, AiWorkerUrlStatus.FAILURE -> MaterialTheme.colorScheme.error
    AiWorkerUrlStatus.TESTING -> MaterialTheme.colorScheme.onSurfaceVariant
    else -> MaterialTheme.colorScheme.primary
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = ZakiSpacing.sm),
                content = content
            )
        }
    }
}

@Composable
private fun SettingsRadioRow(label: String, selected: Boolean, onSelect: () -> Unit, description: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onSelect
            )
            .padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null
        )
        Spacer(modifier = Modifier.width(ZakiSpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm),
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

@StringRes
private fun AppLanguage.labelRes(): Int = when (this) {
    AppLanguage.SYSTEM -> R.string.language_system
    AppLanguage.ENGLISH -> R.string.language_english
    AppLanguage.ARABIC -> R.string.language_arabic
}

@StringRes
private fun ThemePreference.labelRes(): Int = when (this) {
    ThemePreference.SYSTEM -> R.string.theme_system
    ThemePreference.LIGHT -> R.string.theme_light
    ThemePreference.DARK -> R.string.theme_dark
}
