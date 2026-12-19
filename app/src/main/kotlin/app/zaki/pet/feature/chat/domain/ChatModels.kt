package app.zaki.pet.feature.chat.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage
import kotlinx.coroutines.flow.Flow

enum class ChatRole {
    USER,
    ZAKI
}

enum class ChatSource {
    USER,
    SMART_AI,
    CLASSIC_MODE
}

enum class ChatFallbackReason {
    DISABLED,
    DAILY_CAP,
    UNAVAILABLE
}

data class ChatMessage(
    val id: Long,
    val role: ChatRole,
    val text: String,
    val createdAtMillis: Long,
    val source: ChatSource,
    val provider: String? = null,
    val reported: Boolean = false
)

data class ChatSendCommand(val text: String, val stage: GrowthStage, val personality: PetPersonality)

data class ChatSendResult(
    val userMessageId: Long,
    val reply: ChatMessage,
    val source: ChatSource,
    val fallbackReason: ChatFallbackReason?
)

object ChatLimits {
    const val MAX_MESSAGE_LENGTH = 600
    const val SMART_REPLIES_PER_DAY = 20
    const val CHAT_TOKENS_PER_MESSAGE = 1
}

interface ChatRepository {
    val messages: Flow<List<ChatMessage>>

    suspend fun sendMessage(command: ChatSendCommand): ChatSendResult

    suspend fun reportMessage(messageId: Long)

    suspend fun clearHistory()

    suspend fun remainingSmartRepliesToday(): Int
}
