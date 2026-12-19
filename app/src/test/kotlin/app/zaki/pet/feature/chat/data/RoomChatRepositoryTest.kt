package app.zaki.pet.feature.chat.data

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiChatRequest
import app.zaki.pet.feature.ai.AiChatResponse
import app.zaki.pet.feature.ai.AiGateway
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.ai.AiPolicy
import app.zaki.pet.feature.ai.AiStoryRequest
import app.zaki.pet.feature.ai.AiStoryResponse
import app.zaki.pet.feature.chat.domain.ChatFallbackReason
import app.zaki.pet.feature.chat.domain.ChatLimits
import app.zaki.pet.feature.chat.domain.ChatRepository
import app.zaki.pet.feature.chat.domain.ChatRole
import app.zaki.pet.feature.chat.domain.ChatSendCommand
import app.zaki.pet.feature.chat.domain.ChatSource
import app.zaki.pet.feature.chat.domain.ClassicChatResponder
import app.zaki.pet.feature.game.domain.GameClock
import app.zaki.pet.feature.game.domain.GrowthStage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomChatRepositoryTest {

    private val dao = FakeChatDao()
    private val gateway = FakeAiGateway()
    private val policy = FakeAiPolicy()
    private val clock = FakeClock()
    private val responder = ClassicChatResponder()
    private val repository = RoomChatRepository(
        chatDao = dao,
        aiGateway = gateway,
        aiPolicy = policy,
        classicChatResponder = responder,
        clock = clock
    )

    @Test
    fun smartReplyPersistsMessagesUsageAndRequestDetails() = runTest {
        gateway.chatResponse = AiChatResponse(reply = "  Hello friend  ", provider = "  groq ", model = "m")
        policy.language = AiLanguage.AR

        val result = repository.sendMessage(
            ChatSendCommand(text = "  hi  ", stage = GrowthStage.KID, personality = PetPersonality.SERIOUS)
        )

        assertEquals(ChatSource.SMART_AI, result.source)
        assertNull(result.fallbackReason)
        assertEquals("Hello friend", result.reply.text)
        assertEquals("groq", result.reply.provider)
        assertEquals(ChatSource.SMART_AI, result.reply.source)
        assertEquals(ChatRole.ZAKI, result.reply.role)
        assertEquals(
            AiChatRequest(
                message = "hi",
                language = AiLanguage.AR,
                stage = GrowthStage.KID,
                personality = PetPersonality.SERIOUS
            ),
            gateway.lastChatRequest
        )

        val stored = repository.messages.first()
        assertEquals(2, stored.size)
        assertEquals(result.userMessageId, stored[0].id)
        assertEquals(ChatRole.USER, stored[0].role)
        assertEquals("hi", stored[0].text)
        assertEquals(ChatSource.USER, stored[0].source)
        assertEquals(result.reply.id, stored[1].id)
        assertEquals(ChatRole.ZAKI, stored[1].role)
        assertEquals("Hello friend", stored[1].text)
        assertEquals("groq", stored[1].provider)
        assertEquals(1, dao.usageFor(clock.today))
        assertEquals(19, repository.remainingSmartRepliesToday())
    }

    @Test
    fun smartAiOffUsesClassicReplyWithoutCallingGateway() = runTest {
        policy.active = false
        gateway.chatResponse = AiChatResponse(reply = "should not be used", provider = "p", model = "m")

        val result = repository.sendMessage(
            ChatSendCommand(text = "hello", stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        )

        assertEquals(ChatSource.CLASSIC_MODE, result.source)
        assertEquals(ChatFallbackReason.DISABLED, result.fallbackReason)
        assertNull(result.reply.provider)
        assertEquals(
            responder.reply("hello", AiLanguage.EN, GrowthStage.KID, PetPersonality.FUNNY, turnIndex = 0),
            result.reply.text
        )
        assertEquals(0, gateway.chatCalls)
        assertNull(dao.usageFor(clock.today))
        assertEquals(ChatLimits.SMART_REPLIES_PER_DAY, repository.remainingSmartRepliesToday())
        assertEquals(2, repository.messages.first().size)
    }

    @Test
    fun gatewayUnavailableFallsBackSilentlyWithoutConsumingQuota() = runTest {
        gateway.chatResponse = null

        val result = repository.sendMessage(
            ChatSendCommand(text = "hi", stage = GrowthStage.BABY, personality = PetPersonality.SERIOUS)
        )

        assertEquals(ChatSource.CLASSIC_MODE, result.source)
        assertEquals(ChatFallbackReason.UNAVAILABLE, result.fallbackReason)
        assertTrue(result.reply.text.isNotBlank())
        assertEquals(1, gateway.chatCalls)
        assertNull(dao.usageFor(clock.today))
        assertEquals(ChatLimits.SMART_REPLIES_PER_DAY, repository.remainingSmartRepliesToday())
        assertEquals(ChatSource.CLASSIC_MODE, repository.messages.first().last().source)
    }

    @Test
    fun blankGatewayReplyFallsBackWithoutConsumingQuota() = runTest {
        gateway.chatResponse = AiChatResponse(reply = "   ", provider = "p", model = "m")

        val result = repository.sendMessage(
            ChatSendCommand(text = "hi", stage = GrowthStage.TEEN, personality = PetPersonality.FUNNY)
        )

        assertEquals(ChatSource.CLASSIC_MODE, result.source)
        assertEquals(ChatFallbackReason.UNAVAILABLE, result.fallbackReason)
        assertNull(dao.usageFor(clock.today))
        assertEquals(1, gateway.chatCalls)
    }

    @Test
    fun dailyCapFallsBackWithoutCallingGateway() = runTest {
        gateway.chatResponse = AiChatResponse(reply = "online reply", provider = "p", model = "m")
        dao.setUsage(clock.today, ChatLimits.SMART_REPLIES_PER_DAY)

        val result = repository.sendMessage(
            ChatSendCommand(text = "hi", stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        )

        assertEquals(ChatSource.CLASSIC_MODE, result.source)
        assertEquals(ChatFallbackReason.DAILY_CAP, result.fallbackReason)
        assertEquals(0, gateway.chatCalls)
        assertEquals(0, repository.remainingSmartRepliesToday())
        assertEquals(2, repository.messages.first().size)
    }

    @Test
    fun dailyCapStopsAtLimitAndResetsOnNextDay() = runTest {
        gateway.chatResponse = AiChatResponse(reply = "online reply", provider = "p", model = "m")
        dao.setUsage(clock.today, ChatLimits.SMART_REPLIES_PER_DAY - 1)

        val first = repository.sendMessage(
            ChatSendCommand(text = "first", stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        )
        val second = repository.sendMessage(
            ChatSendCommand(text = "second", stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        )

        assertEquals(ChatSource.SMART_AI, first.source)
        assertEquals(ChatSource.CLASSIC_MODE, second.source)
        assertEquals(ChatFallbackReason.DAILY_CAP, second.fallbackReason)
        assertEquals(1, gateway.chatCalls)
        assertEquals(ChatLimits.SMART_REPLIES_PER_DAY, dao.usageFor(clock.today))
        assertEquals(0, repository.remainingSmartRepliesToday())

        val nextDay = clock.today + 1
        clock.today = nextDay
        val third = repository.sendMessage(
            ChatSendCommand(text = "third", stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        )

        assertEquals(ChatSource.SMART_AI, third.source)
        assertEquals(2, gateway.chatCalls)
        assertEquals(1, dao.usageFor(nextDay))
        assertEquals(ChatLimits.SMART_REPLIES_PER_DAY - 1, repository.remainingSmartRepliesToday())
    }

    @Test
    fun reportMessageFlagsOnlyTheTargetedReply() = runTest {
        gateway.chatResponse = AiChatResponse(reply = "online reply", provider = "p", model = "m")
        val result = repository.sendMessage(
            ChatSendCommand(text = "hi", stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        )

        repository.reportMessage(result.reply.id)

        val stored = repository.messages.first()
        assertEquals(2, stored.size)
        assertFalse(stored[0].reported)
        assertTrue(stored[1].reported)
        assertEquals(true, dao.storedMessages().last().reported)
    }

    @Test
    fun clearHistoryRemovesMessagesButKeepsQuotaUsage() = runTest {
        gateway.chatResponse = AiChatResponse(reply = "online reply", provider = "p", model = "m")
        repository.sendMessage(
            ChatSendCommand(text = "hi", stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        )

        repository.clearHistory()

        assertTrue(repository.messages.first().isEmpty())
        assertTrue(dao.storedMessages().isEmpty())
        assertEquals(1, dao.usageFor(clock.today))
        assertEquals(19, repository.remainingSmartRepliesToday())
    }

    private class FakeChatDao : ChatDao {
        private val messages = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
        private val usageByDay = mutableMapOf<Long, Int>()
        private var nextId = 1L

        override fun observeMessages(): Flow<List<ChatMessageEntity>> = messages

        override suspend fun insertMessage(message: ChatMessageEntity): Long {
            val assignedId = if (message.id != 0L) message.id else nextId++
            messages.update { current -> current + message.copy(id = assignedId) }
            return assignedId
        }

        override suspend fun markReported(messageId: Long) {
            messages.update { current ->
                current.map { message ->
                    if (message.id == messageId) message.copy(reported = true) else message
                }
            }
        }

        override suspend fun clearMessages() {
            messages.value = emptyList()
        }

        override suspend fun getUsage(epochDay: Long): AiDailyUsageEntity? =
            usageByDay[epochDay]?.let { count -> AiDailyUsageEntity(epochDay = epochDay, smartChatCount = count) }

        override suspend fun upsertUsage(usage: AiDailyUsageEntity) {
            usageByDay[usage.epochDay] = usage.smartChatCount
        }

        fun usageFor(epochDay: Long): Int? = usageByDay[epochDay]

        fun setUsage(epochDay: Long, count: Int) {
            usageByDay[epochDay] = count
        }

        fun storedMessages(): List<ChatMessageEntity> = messages.value
    }

    private class FakeAiGateway : AiGateway {
        var chatResponse: AiChatResponse? = null
        var chatCalls = 0
        var lastChatRequest: AiChatRequest? = null
        var storyCalls = 0

        override suspend fun chat(request: AiChatRequest): AiChatResponse? {
            chatCalls += 1
            lastChatRequest = request
            return chatResponse
        }

        override suspend fun story(request: AiStoryRequest): AiStoryResponse? {
            storyCalls += 1
            return null
        }
    }

    private class FakeAiPolicy(var active: Boolean = true, var language: AiLanguage = AiLanguage.EN) : AiPolicy {
        override suspend fun smartAiActive(): Boolean = active

        override suspend fun language(): AiLanguage = language
    }

    private class FakeClock(var now: Long = 1_000L, var today: Long = 100L) : GameClock {
        override fun nowMillis(): Long = now

        override fun todayEpochDay(): Long = today
    }
}

@Suppress("unused")
private fun repositoryTypeCheck(repository: ChatRepository) = repository
