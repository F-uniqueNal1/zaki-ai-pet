package app.zaki.pet.feature.chat

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.zaki.pet.R
import app.zaki.pet.core.data.settings.UserSettings
import app.zaki.pet.core.designsystem.component.ZakiBadge
import app.zaki.pet.core.designsystem.component.ZakiIcons
import app.zaki.pet.core.designsystem.component.ZakiMascotInteraction
import app.zaki.pet.core.designsystem.component.ZakiMascotOutfit
import app.zaki.pet.core.designsystem.component.ZakiMascotPerformance
import app.zaki.pet.core.designsystem.component.ZakiRoomEffect
import app.zaki.pet.core.designsystem.component.ZakiRoomStage
import app.zaki.pet.core.designsystem.component.ZakiScreenHeader
import app.zaki.pet.core.designsystem.theme.ZakiRoomStyle
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.core.feedback.ZakiHapticCue
import app.zaki.pet.core.feedback.ZakiSoundEffect
import app.zaki.pet.core.feedback.rememberZakiFeedback
import app.zaki.pet.core.feedback.toFeedback
import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.ai.AiSettingsDialog
import app.zaki.pet.feature.chat.domain.ChatLimits
import app.zaki.pet.feature.chat.domain.ChatMessage
import app.zaki.pet.feature.chat.domain.ChatRole
import app.zaki.pet.feature.chat.domain.ChatSource
import app.zaki.pet.feature.chat.presentation.ChatUiState
import app.zaki.pet.feature.chat.presentation.ChatViewModel
import app.zaki.pet.feature.chat.voice.DeviceZakiVoicePlayer
import app.zaki.pet.feature.chat.voice.VoiceSpeakRequest
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.TokenSource
import app.zaki.pet.feature.game.presentation.stageLabelRes
import app.zaki.pet.feature.game.presentation.toMascotStage
import app.zaki.pet.feature.parental.presentation.ParentalGateDialog

private const val MAX_SPEECH_RESULTS = 1
private const val SPEECH_TAG_ENGLISH = "en-US"
private const val SPEECH_TAG_ARABIC = "ar-SA"
private const val ARABIC_LANGUAGE_CODE = "ar"
private val ChatMascotHeight = 156.dp

fun speechLanguageTag(language: AiLanguage): String = when (language) {
    AiLanguage.EN -> SPEECH_TAG_ENGLISH
    AiLanguage.AR -> SPEECH_TAG_ARABIC
}

@Stable
private class ChatSpeechController(
    context: Context,
    private val language: AiLanguage,
    private val onTranscript: (String) -> Unit
) {
    private val appContext = context.applicationContext

    var isListening by mutableStateOf(false)
        private set
    var noticeRes by mutableStateOf<Int?>(null)
        private set

    fun onResult(resultCode: Int, data: Intent?) {
        isListening = false
        if (resultCode != Activity.RESULT_OK) return
        val transcript = data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()
        if (transcript.isEmpty()) {
            noticeRes = R.string.chat_voice_unavailable
        } else {
            onTranscript(transcript)
            noticeRes = null
        }
    }

    fun toggle(): Intent? {
        if (isListening) {
            isListening = false
            noticeRes = null
            return null
        }
        val intent = buildLaunchIntent()
        if (intent == null) {
            noticeRes = R.string.chat_voice_unavailable
        } else {
            isListening = true
            noticeRes = null
        }
        return intent
    }

    fun markLaunchFailed() {
        isListening = false
        noticeRes = R.string.chat_voice_unavailable
    }

    fun showNotice(@StringRes resId: Int) {
        noticeRes = resId
    }

    fun clearNotice() {
        noticeRes = null
    }

    private fun buildLaunchIntent(): Intent? {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLanguageTag(language))
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, MAX_SPEECH_RESULTS)
        }
        return intent.takeIf { candidate -> candidate.resolveActivity(appContext.packageManager) != null }
    }
}

@Composable
fun ChatScreen(
    settings: UserSettings,
    stage: GrowthStage,
    roomStyle: ZakiRoomStyle,
    outfit: ZakiMascotOutfit,
    viewModel: ChatViewModel,
    onSmartAiEnabledChange: (Boolean) -> Unit,
    onVoiceEffectsEnabledChange: (Boolean) -> Unit,
    onReplySpeechEnabledChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val feedback = rememberZakiFeedback(settings.soundEffectsEnabled, settings.hapticsEnabled)
    val aiLanguage = resolveAiLanguage(settings.language, configuration)

    var draft by rememberSaveable { mutableStateOf("") }
    var showGate by remember { mutableStateOf(false) }
    var showAiSettings by remember { mutableStateOf(false) }
    var mascotSpeaking by remember { mutableStateOf(false) }
    var roomEffect by remember { mutableStateOf(ZakiRoomEffect.NONE) }
    var roomEffectId by remember { mutableLongStateOf(0L) }
    val listState = rememberLazyListState()

    val voicePlayer = remember {
        DeviceZakiVoicePlayer(
            context = context,
            onSpeakingChanged = { speaking -> mascotSpeaking = speaking }
        )
    }
    DisposableEffect(voicePlayer) {
        onDispose { voicePlayer.release() }
    }
    val speech = remember(aiLanguage) {
        ChatSpeechController(
            context = context,
            language = aiLanguage,
            onTranscript = { transcript -> draft = transcript.take(ChatLimits.MAX_MESSAGE_LENGTH) }
        )
    }
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        speech.onResult(result.resultCode, result.data)
    }

    val onMicClick: () -> Unit = {
        feedback.haptic(ZakiHapticCue.TAP)
        val intent = speech.toggle()
        if (intent != null) {
            runCatching { speechLauncher.launch(intent) }.onFailure { speech.markLaunchFailed() }
        }
    }
    val send: (String?) -> Unit = { rawText ->
        val message = (rawText ?: draft).trim().take(ChatLimits.MAX_MESSAGE_LENGTH)
        if (message.isNotEmpty() && !uiState.isSending) {
            feedback.haptic(ZakiHapticCue.TAP)
            speech.clearNotice()
            viewModel.sendMessage(text = message, stage = stage, personality = settings.personality)
            if (rawText == null) draft = ""
        }
    }

    val speechEvent = uiState.speechEvent
    LaunchedEffect(speechEvent?.id) {
        val event = speechEvent ?: return@LaunchedEffect
        feedback.sound(ZakiSoundEffect.OPEN)
        feedback.haptic(ZakiHapticCue.SUCCESS)
        if (settings.replySpeechEnabled) {
            voicePlayer.speak(
                VoiceSpeakRequest(
                    utteranceId = "chat_${event.id}",
                    text = event.text,
                    language = aiLanguage,
                    stage = stage,
                    personality = settings.personality,
                    isClassicMode = event.source == ChatSource.CLASSIC_MODE,
                    funEffectsEnabled = settings.voiceEffectsEnabled
                )
            )
        }
        viewModel.onSpeechConsumed(event.id)
    }
    LaunchedEffect(uiState.messages.size, uiState.isSending) {
        val total = listState.layoutInfo.totalItemsCount
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ZakiScreenHeader(
            title = stringResource(R.string.chat_title),
            trailingContent = {
                IconButton(onClick = { showGate = true }) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.chat_cd_ai_settings),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
        ChatConversation(
            settings = settings,
            stage = stage,
            roomStyle = roomStyle,
            outfit = outfit,
            uiState = uiState,
            draft = draft,
            isListening = speech.isListening,
            noticeRes = speech.noticeRes,
            speaking = mascotSpeaking,
            effect = roomEffect,
            effectId = roomEffectId,
            listState = listState,
            modifier = Modifier.weight(1f),
            onDraftChange = { value ->
                draft = value.take(ChatLimits.MAX_MESSAGE_LENGTH)
                speech.clearNotice()
            },
            onSend = { send(null) },
            onSuggestion = { prompt -> send(prompt) },
            onMicClick = onMicClick,
            onReport = { message ->
                feedback.haptic(ZakiHapticCue.TAP)
                viewModel.reportMessage(message.id)
                speech.showNotice(R.string.chat_report_thanks)
            },
            onMascotInteraction = { interaction ->
                val plan = interaction.toFeedback()
                roomEffect = plan.effect
                roomEffectId += 1
                feedback.sound(plan.sound)
                feedback.haptic(plan.haptic)
            }
        )
    }

    if (showGate) {
        ParentalGateDialog(
            onSuccess = {
                showGate = false
                showAiSettings = true
                viewModel.refreshSmartQuota()
            },
            onDismiss = { showGate = false }
        )
    }

    if (showAiSettings) {
        AiSettingsDialog(
            settings = settings,
            remainingSmartReplies = uiState.remainingSmartReplies,
            onSmartAiEnabledChange = onSmartAiEnabledChange,
            onVoiceEffectsEnabledChange = onVoiceEffectsEnabledChange,
            onReplySpeechEnabledChange = onReplySpeechEnabledChange,
            onClearConversation = viewModel::clearConversation,
            onDismiss = {
                showAiSettings = false
                viewModel.refreshSmartQuota()
            }
        )
    }
}

@Composable
private fun ChatConversation(
    settings: UserSettings,
    stage: GrowthStage,
    roomStyle: ZakiRoomStyle,
    outfit: ZakiMascotOutfit,
    uiState: ChatUiState,
    draft: String,
    isListening: Boolean,
    @StringRes noticeRes: Int?,
    speaking: Boolean,
    effect: ZakiRoomEffect,
    effectId: Long,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onSuggestion: (String) -> Unit,
    onMicClick: () -> Unit,
    onReport: (ChatMessage) -> Unit,
    onMascotInteraction: (ZakiMascotInteraction) -> Unit
) {
    val performance = mascotPerformanceFor(
        isListening = isListening,
        isSending = uiState.isSending,
        lastReplySource = uiState.lastReplySource
    )
    val modeChipRes = if (settings.smartAiActive) R.string.chat_ai_chip else R.string.chat_classic_chip
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            ZakiRoomStage(
                roomStyle = roomStyle,
                stage = stage.toMascotStage(),
                outfit = outfit,
                performance = performance,
                contentDescription = stringResource(R.string.chat_mascot_desc),
                speaking = speaking,
                effect = effect,
                effectId = effectId,
                onMascotInteraction = onMascotInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ZakiSpacing.lg)
                    .height(ChatMascotHeight)
            ) {
                ZakiBadge(
                    text = stringResource(stageLabelRes(stage)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(ZakiSpacing.md)
                )
                ZakiBadge(
                    text = stringResource(modeChipRes),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(ZakiSpacing.md)
                )
            }
            ChatMessageList(
                uiState = uiState,
                listState = listState,
                modifier = Modifier.weight(1f),
                onSuggestion = onSuggestion,
                onReport = onReport
            )
            ChatComposer(
                draft = draft,
                onDraftChange = onDraftChange,
                onSend = onSend,
                onMicClick = onMicClick,
                isListening = isListening,
                isSending = uiState.isSending,
                noticeRes = noticeRes
            )
        }
    }
}

private fun mascotPerformanceFor(
    isListening: Boolean,
    isSending: Boolean,
    lastReplySource: ChatSource?
): ZakiMascotPerformance = when {
    isListening -> ZakiMascotPerformance.GIGGLE
    isSending -> ZakiMascotPerformance.THINK
    lastReplySource == ChatSource.CLASSIC_MODE -> ZakiMascotPerformance.GIGGLE
    lastReplySource == ChatSource.SMART_AI -> ZakiMascotPerformance.CHEER
    else -> ZakiMascotPerformance.CALM
}

private fun resolveAiLanguage(language: AppLanguage, configuration: Configuration): AiLanguage {
    val systemIsArabic = !configuration.locales.isEmpty &&
        configuration.locales[0].language == ARABIC_LANGUAGE_CODE
    return when (language) {
        AppLanguage.ARABIC -> AiLanguage.AR
        AppLanguage.ENGLISH -> AiLanguage.EN
        AppLanguage.SYSTEM -> if (systemIsArabic) AiLanguage.AR else AiLanguage.EN
    }
}

@Composable
private fun ChatMessageList(
    uiState: ChatUiState,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    onSuggestion: (String) -> Unit,
    onReport: (ChatMessage) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            horizontal = ZakiSpacing.lg,
            vertical = ZakiSpacing.md
        ),
        verticalArrangement = Arrangement.spacedBy(ZakiSpacing.sm)
    ) {
        val messages = uiState.messages
        if (messages.isEmpty()) {
            item(key = "welcome") {
                WelcomeBubble()
            }
            item(key = "suggestions") {
                ChatSuggestions(
                    enabled = !uiState.isSending,
                    onSuggestion = onSuggestion
                )
            }
            item(key = "token_hint") {
                Text(
                    text = pluralStringResource(
                        R.plurals.chat_token_hint,
                        TokenSource.CHAT.dailyCap,
                        TokenSource.CHAT.dailyCap
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            items(items = messages, key = { message -> message.id }) { message ->
                ChatMessageBubble(
                    message = message,
                    onReport = { onReport(message) }
                )
            }
            if (uiState.isSending) {
                item(key = "thinking") {
                    ThinkingBubble()
                }
            }
        }
    }
}

@Composable
private fun WelcomeBubble() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Text(
            text = stringResource(R.string.chat_empty_greeting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(ZakiSpacing.md)
        )
    }
}

@Composable
private fun ChatSuggestions(enabled: Boolean, onSuggestion: (String) -> Unit) {
    val suggestions = listOf(
        stringResource(R.string.chat_suggestion_joke),
        stringResource(R.string.chat_suggestion_snack),
        stringResource(R.string.chat_suggestion_story)
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
    ) {
        suggestions.forEach { suggestion ->
            Surface(
                onClick = { onSuggestion(suggestion) },
                enabled = enabled,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Text(
                    text = suggestion,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm)
                )
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: ChatMessage, onReport: () -> Unit) {
    val isUser = message.role == ChatRole.USER
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 360.dp),
            shape = MaterialTheme.shapes.large,
            color = if (isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            contentColor = if (isUser) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
            ) {
                if (!isUser && message.source == ChatSource.CLASSIC_MODE) {
                    Text(
                        text = stringResource(R.string.chat_classic_reply_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        if (!isUser) {
            ChatReportAction(message = message, onReport = onReport)
        }
    }
}

@Composable
private fun ChatReportAction(message: ChatMessage, onReport: () -> Unit) {
    if (message.reported) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = ZakiSpacing.sm, top = ZakiSpacing.xs)
        ) {
            Icon(
                imageVector = ZakiIcons.Report,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(ZakiSpacing.xs))
            Text(
                text = stringResource(R.string.chat_reported),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        TextButton(
            onClick = onReport,
            contentPadding = PaddingValues(horizontal = ZakiSpacing.sm, vertical = 0.dp)
        ) {
            Icon(
                imageVector = ZakiIcons.Report,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(ZakiSpacing.xs))
            Text(
                text = stringResource(R.string.chat_report_response),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun ThinkingBubble() {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = ZakiSpacing.md, vertical = ZakiSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(ZakiSpacing.sm))
            Text(
                text = stringResource(R.string.chat_thinking),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChatComposer(
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicClick: () -> Unit,
    isListening: Boolean,
    isSending: Boolean,
    @StringRes noticeRes: Int?
) {
    val noticeText = when {
        isListening -> stringResource(R.string.chat_voice_listening)
        noticeRes != null -> stringResource(noticeRes)
        else -> null
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ZakiSpacing.lg, vertical = ZakiSpacing.sm)
        ) {
            if (noticeText != null) {
                Text(
                    text = noticeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = ZakiSpacing.xs)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(ZakiSpacing.xs)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(text = stringResource(R.string.chat_input_hint))
                    },
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(onSend = { onSend() })
                )
                IconButton(
                    onClick = onMicClick,
                    enabled = !isSending || isListening
                ) {
                    Icon(
                        imageVector = ZakiIcons.Mic,
                        contentDescription = stringResource(R.string.chat_cd_voice_input),
                        tint = if (isListening) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                IconButton(
                    onClick = onSend,
                    enabled = draft.isNotBlank() && !isSending
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.chat_cd_send),
                        tint = if (draft.isNotBlank() && !isSending) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    )
                }
            }
        }
    }
}
