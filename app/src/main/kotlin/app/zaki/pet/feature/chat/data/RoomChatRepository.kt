package app.zaki.pet.feature.chat.data

import app.zaki.pet.feature.ai.AiChatRequest
import app.zaki.pet.feature.ai.AiGateway
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.ai.AiPolicy
import app.zaki.pet.feature.chat.domain.ChatFallbackReason
import app.zaki.pet.feature.chat.domain.ChatLimits
import app.zaki.pet.feature.chat.domain.ChatMessage
import app.zaki.pet.feature.chat.domain.ChatRepository
import app.zaki.pet.feature.chat.domain.ChatRole
import app.zaki.pet.feature.chat.domain.ChatSendCommand
import app.zaki.pet.feature.chat.domain.ChatSendResult
import app.zaki.pet.feature.chat.domain.ChatSource
import app.zaki.pet.feature.chat.domain.ClassicChatResponder
import app.zaki.pet.feature.game.domain.GameClock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomChatRepository @Inject constructor(
    private val chatDao: ChatDao,
    private val aiGateway: AiGateway,
    private val aiPolicy: AiPolicy,
    private val classicChatResponder: ClassicChatResponder,
    private val clock: GameClock
) : ChatRepository {

    private var classicTurn = 0

    override val messages: Flow<List<ChatMessage>> = chatDao.observeMessages().map { entities ->
        entities.map(ChatMessageEntity::toDomain)
    }

    override suspend fun sendMessage(command: ChatSendCommand): ChatSendResult {
        val text = command.text.trim().take(ChatLimits.MAX_MESSAGE_LENGTH)
        val language = aiPolicy.language()
        val userTime = clock.nowMillis()
        val userId = chatDao.insertMessage(
            ChatMessageEntity(
                role = ChatRole.USER.name,
                text = text,
                createdAtMillis = userTime,
                source = ChatSource.USER.name,
                provider = null,
                reported = false
            )
        )

        val smartReply = if (aiPolicy.smartAiActive()) {
            requestSmartReply(command = command, text = text, language = language)
        } else {
            SmartAttempt.Fallback(ChatFallbackReason.DISABLED)
        }

        val source: ChatSource
        val replyText: String
        val provider: String?
        val fallbackReason: ChatFallbackReason?
        when (smartReply) {
            is SmartAttempt.Reply -> {
                source = ChatSource.SMART_AI
                replyText = smartReply.text
                provider = smartReply.provider
                fallbackReason = null
            }
            is SmartAttempt.Fallback -> {
                source = ChatSource.CLASSIC_MODE
                provider = null
                fallbackReason = smartReply.reason
                replyText = classicReply(
                    text = text,
                    command = command,
                    language = language
                )
            }
        }

        val replyTime = clock.nowMillis().coerceAtLeast(userTime)
        val replyId = chatDao.insertMessage(
            ChatMessageEntity(
                role = ChatRole.ZAKI.name,
                text = replyText,
                createdAtMillis = replyTime,
                source = source.name,
                provider = provider,
                reported = false
            )
        )
        return ChatSendResult(
            userMessageId = userId,
            reply = ChatMessage(
                id = replyId,
                role = ChatRole.ZAKI,
                text = replyText,
                createdAtMillis = replyTime,
                source = source,
                provider = provider,
                reported = false
            ),
            source = source,
            fallbackReason = fallbackReason
        )
    }

    private suspend fun requestSmartReply(command: ChatSendCommand, text: String, language: AiLanguage): SmartAttempt {
        val today = clock.todayEpochDay()
        val usage = chatDao.getUsage(today)?.smartChatCount ?: 0
        val capped = usage >= ChatLimits.SMART_REPLIES_PER_DAY
        val response = if (capped) {
            null
        } else {
            aiGateway.chat(
                AiChatRequest(
                    message = text,
                    language = language,
                    stage = command.stage,
                    personality = command.personality
                )
            )
        }
        val reply = response?.reply?.trim().orEmpty()
        val provider = response?.provider?.trim()?.takeIf { value -> value.isNotEmpty() }
        return when {
            capped -> SmartAttempt.Fallback(ChatFallbackReason.DAILY_CAP)
            reply.isEmpty() -> SmartAttempt.Fallback(ChatFallbackReason.UNAVAILABLE)
            else -> {
                chatDao.upsertUsage(
                    AiDailyUsageEntity(epochDay = today, smartChatCount = usage + 1)
                )
                SmartAttempt.Reply(text = reply, provider = provider)
            }
        }
    }

    private fun classicReply(text: String, command: ChatSendCommand, language: AiLanguage): String {
        val turn = classicTurn
        classicTurn += 1
        return classicChatResponder.reply(
            text = text,
            language = language,
            stage = command.stage,
            personality = command.personality,
            turnIndex = turn
        )
    }

    override suspend fun reportMessage(messageId: Long) {
        chatDao.markReported(messageId)
    }

    override suspend fun clearHistory() {
        chatDao.clearMessages()
    }

    override suspend fun remainingSmartRepliesToday(): Int {
        val usage = chatDao.getUsage(clock.todayEpochDay())?.smartChatCount ?: 0
        return (ChatLimits.SMART_REPLIES_PER_DAY - usage).coerceAtLeast(0)
    }

    private sealed interface SmartAttempt {
        data class Reply(val text: String, val provider: String?) : SmartAttempt

        data class Fallback(val reason: ChatFallbackReason) : SmartAttempt
    }
}
