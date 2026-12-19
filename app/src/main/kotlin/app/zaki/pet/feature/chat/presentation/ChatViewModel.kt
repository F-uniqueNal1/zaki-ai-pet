package app.zaki.pet.feature.chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.chat.domain.ChatFallbackReason
import app.zaki.pet.feature.chat.domain.ChatLimits
import app.zaki.pet.feature.chat.domain.ChatMessage
import app.zaki.pet.feature.chat.domain.ChatRepository
import app.zaki.pet.feature.chat.domain.ChatSendCommand
import app.zaki.pet.feature.chat.domain.ChatSource
import app.zaki.pet.feature.game.domain.GameRepository
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.TokenSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatSpeechEvent(val id: Long, val text: String, val source: ChatSource)

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isSending: Boolean = false,
    val lastReplySource: ChatSource? = null,
    val lastFallbackReason: ChatFallbackReason? = null,
    val speechEvent: ChatSpeechEvent? = null,
    val remainingSmartReplies: Int = ChatLimits.SMART_REPLIES_PER_DAY
)

private data class ChatLocalState(
    val isSending: Boolean = false,
    val lastReplySource: ChatSource? = null,
    val lastFallbackReason: ChatFallbackReason? = null,
    val speechEvent: ChatSpeechEvent? = null,
    val remainingSmartReplies: Int = ChatLimits.SMART_REPLIES_PER_DAY
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val localState = MutableStateFlow(ChatLocalState())

    val uiState: StateFlow<ChatUiState> = combine(chatRepository.messages, localState) { messages, local ->
        ChatUiState(
            messages = messages,
            isSending = local.isSending,
            lastReplySource = local.lastReplySource,
            lastFallbackReason = local.lastFallbackReason,
            speechEvent = local.speechEvent,
            remainingSmartReplies = local.remainingSmartReplies
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ChatUiState()
    )

    init {
        refreshSmartQuota()
    }

    fun sendMessage(text: String, stage: GrowthStage, personality: PetPersonality) {
        val trimmed = text.trim().take(ChatLimits.MAX_MESSAGE_LENGTH)
        if (trimmed.isEmpty() || localState.value.isSending) return
        localState.update { state -> state.copy(isSending = true, lastFallbackReason = null) }
        viewModelScope.launch {
            try {
                val result = chatRepository.sendMessage(
                    ChatSendCommand(text = trimmed, stage = stage, personality = personality)
                )
                try {
                    gameRepository.earnTokens(TokenSource.CHAT, ChatLimits.CHAT_TOKENS_PER_MESSAGE)
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    // Chat reward is best-effort; the reply still stands.
                }
                val remaining = remainingSmartQuota()
                localState.update { state ->
                    state.copy(
                        isSending = false,
                        lastReplySource = result.source,
                        lastFallbackReason = result.fallbackReason,
                        speechEvent = ChatSpeechEvent(
                            id = result.reply.id,
                            text = result.reply.text,
                            source = result.source
                        ),
                        remainingSmartReplies = remaining
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                localState.update { state -> state.copy(isSending = false) }
            }
        }
    }

    fun reportMessage(messageId: Long) {
        launchSafely { chatRepository.reportMessage(messageId) }
    }

    fun clearConversation() {
        launchSafely {
            chatRepository.clearHistory()
            localState.update { state ->
                state.copy(
                    lastReplySource = null,
                    lastFallbackReason = null,
                    speechEvent = null
                )
            }
        }
    }

    fun onSpeechConsumed(eventId: Long) {
        localState.update { state ->
            if (state.speechEvent?.id == eventId) state.copy(speechEvent = null) else state
        }
    }

    fun refreshSmartQuota() {
        launchSafely {
            val remaining = remainingSmartQuota()
            localState.update { state -> state.copy(remainingSmartReplies = remaining) }
        }
    }

    private suspend fun remainingSmartQuota(): Int = try {
        chatRepository.remainingSmartRepliesToday()
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        ChatLimits.SMART_REPLIES_PER_DAY
    }

    private fun launchSafely(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // Silent failure keeps the chat screen calm and pop-up free.
            }
        }
    }
}
