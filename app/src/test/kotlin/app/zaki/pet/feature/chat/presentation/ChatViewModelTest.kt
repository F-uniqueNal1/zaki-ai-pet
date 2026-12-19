package app.zaki.pet.feature.chat.presentation

import androidx.lifecycle.viewModelScope
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.chat.domain.ChatFallbackReason
import app.zaki.pet.feature.chat.domain.ChatLimits
import app.zaki.pet.feature.chat.domain.ChatMessage
import app.zaki.pet.feature.chat.domain.ChatRepository
import app.zaki.pet.feature.chat.domain.ChatRole
import app.zaki.pet.feature.chat.domain.ChatSendCommand
import app.zaki.pet.feature.chat.domain.ChatSendResult
import app.zaki.pet.feature.chat.domain.ChatSource
import app.zaki.pet.feature.game.domain.CareAction
import app.zaki.pet.feature.game.domain.CareBlockReason
import app.zaki.pet.feature.game.domain.CareOutcome
import app.zaki.pet.feature.game.domain.DailyRewardOutcome
import app.zaki.pet.feature.game.domain.EquipOutcome
import app.zaki.pet.feature.game.domain.GameRepository
import app.zaki.pet.feature.game.domain.GameSnapshot
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.PurchaseItemOutcome
import app.zaki.pet.feature.game.domain.TokenAward
import app.zaki.pet.feature.game.domain.TokenPackCreditOutcome
import app.zaki.pet.feature.game.domain.TokenSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var chatRepository: FakeChatRepository
    private lateinit var gameRepository: FakeGameRepository
    private lateinit var viewModel: ChatViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        chatRepository = FakeChatRepository()
        gameRepository = FakeGameRepository()
        viewModel = ChatViewModel(chatRepository, gameRepository)
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateLoadsRemainingSmartQuota() = runTest(dispatcher) {
        chatRepository.remaining = 7
        viewModel.refreshSmartQuota()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSending)
        assertTrue(state.messages.isEmpty())
        assertNull(state.lastReplySource)
        assertNull(state.lastFallbackReason)
        assertNull(state.speechEvent)
        assertEquals(7, state.remainingSmartReplies)
    }

    @Test
    fun quotaErrorFallsBackToDailyLimit() = runTest(dispatcher) {
        chatRepository.remainingError = true
        viewModel.refreshSmartQuota()
        advanceUntilIdle()

        assertEquals(ChatLimits.SMART_REPLIES_PER_DAY, viewModel.uiState.value.remainingSmartReplies)
    }

    @Test
    fun sendMessageStoresReplyAwardsChatTokenAndEmitsSpeechEvent() = runTest(dispatcher) {
        chatRepository.remaining = 5
        advanceUntilIdle()

        viewModel.sendMessage("  hello  ", GrowthStage.KID, PetPersonality.SERIOUS)
        advanceUntilIdle()

        val command = chatRepository.lastCommand
        assertNotNull(command)
        requireNotNull(command)
        assertEquals("hello", command.text)
        assertEquals(GrowthStage.KID, command.stage)
        assertEquals(PetPersonality.SERIOUS, command.personality)
        assertEquals(1, gameRepository.earnCalls)
        assertEquals(TokenSource.CHAT, gameRepository.lastEarnSource)
        assertEquals(ChatLimits.CHAT_TOKENS_PER_MESSAGE, gameRepository.lastEarnAmount)

        val state = viewModel.uiState.value
        assertFalse(state.isSending)
        assertEquals(ChatSource.SMART_AI, state.lastReplySource)
        assertNull(state.lastFallbackReason)
        assertEquals(5, state.remainingSmartReplies)
        assertEquals(2, state.messages.size)
        assertEquals(ChatRole.USER, state.messages[0].role)
        assertEquals("hello", state.messages[0].text)
        assertEquals(ChatRole.ZAKI, state.messages[1].role)
        assertEquals("Reply to hello", state.messages[1].text)
        val event = state.speechEvent
        assertNotNull(event)
        requireNotNull(event)
        assertEquals(state.messages[1].id, event.id)
        assertEquals("Reply to hello", event.text)
        assertEquals(ChatSource.SMART_AI, event.source)
    }

    @Test
    fun blankMessageIsIgnoredAndLongMessageIsTruncated() = runTest(dispatcher) {
        advanceUntilIdle()

        viewModel.sendMessage("   ", GrowthStage.BABY, PetPersonality.FUNNY)
        advanceUntilIdle()
        assertEquals(0, chatRepository.sendCalls)
        assertEquals(0, gameRepository.earnCalls)

        val longText = "a".repeat(ChatLimits.MAX_MESSAGE_LENGTH + 50)
        viewModel.sendMessage(longText, GrowthStage.TEEN, PetPersonality.SERIOUS)
        advanceUntilIdle()

        val command = chatRepository.lastCommand
        assertNotNull(command)
        requireNotNull(command)
        assertEquals(ChatLimits.MAX_MESSAGE_LENGTH, command.text.length)
        assertEquals(1, chatRepository.sendCalls)
    }

    @Test
    fun secondSendWhileInFlightIsIgnored() = runTest(dispatcher) {
        advanceUntilIdle()
        val gate = CompletableDeferred<Unit>()
        chatRepository.sendGate = gate

        viewModel.sendMessage("first", GrowthStage.KID, PetPersonality.FUNNY)
        runCurrent()
        assertTrue(viewModel.uiState.value.isSending)

        viewModel.sendMessage("second", GrowthStage.KID, PetPersonality.FUNNY)
        advanceUntilIdle()
        assertEquals(1, chatRepository.sendCalls)

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, chatRepository.sendCalls)
        assertEquals("first", chatRepository.lastCommand?.text)
        assertFalse(viewModel.uiState.value.isSending)
        assertNotNull(viewModel.uiState.value.speechEvent)
    }

    @Test
    fun classicModeSourceAndReasonAreExposed() = runTest(dispatcher) {
        advanceUntilIdle()
        chatRepository.replySource = ChatSource.CLASSIC_MODE
        chatRepository.fallbackReason = ChatFallbackReason.UNAVAILABLE

        viewModel.sendMessage("hi", GrowthStage.ADULT, PetPersonality.FUNNY)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(ChatSource.CLASSIC_MODE, state.lastReplySource)
        assertEquals(ChatFallbackReason.UNAVAILABLE, state.lastFallbackReason)
        val event = state.speechEvent
        assertNotNull(event)
        requireNotNull(event)
        assertEquals(ChatSource.CLASSIC_MODE, event.source)
        assertEquals(1, gameRepository.earnCalls)
        assertFalse(state.isSending)
    }

    @Test
    fun tokenRewardFailureDoesNotBlockReply() = runTest(dispatcher) {
        advanceUntilIdle()
        gameRepository.earnError = IllegalStateException("reward failed")

        viewModel.sendMessage("hi", GrowthStage.KID, PetPersonality.FUNNY)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.speechEvent)
        assertEquals(ChatSource.SMART_AI, state.lastReplySource)
        assertFalse(state.isSending)
        assertEquals(1, gameRepository.earnCalls)
    }

    @Test
    fun sendFailureStopsSendingStateSilently() = runTest(dispatcher) {
        advanceUntilIdle()
        chatRepository.sendError = IllegalStateException("send failed")

        viewModel.sendMessage("hi", GrowthStage.KID, PetPersonality.FUNNY)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSending)
        assertNull(state.speechEvent)
        assertTrue(state.messages.isEmpty())
        assertEquals(0, gameRepository.earnCalls)
    }

    @Test
    fun speechEventIsConsumedOnlyForMatchingId() = runTest(dispatcher) {
        advanceUntilIdle()
        viewModel.sendMessage("hi", GrowthStage.KID, PetPersonality.FUNNY)
        advanceUntilIdle()
        val event = requireNotNull(viewModel.uiState.value.speechEvent)

        viewModel.onSpeechConsumed(event.id + 1)
        runCurrent()
        assertNotNull(viewModel.uiState.value.speechEvent)

        viewModel.onSpeechConsumed(event.id)
        runCurrent()
        assertNull(viewModel.uiState.value.speechEvent)
    }

    @Test
    fun reportAndClearConversationDelegateAndResetState() = runTest(dispatcher) {
        advanceUntilIdle()
        viewModel.sendMessage("hi", GrowthStage.KID, PetPersonality.FUNNY)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.messages.isEmpty())

        viewModel.reportMessage(42)
        advanceUntilIdle()
        assertEquals(listOf(42L), chatRepository.reportedIds)

        viewModel.clearConversation()
        advanceUntilIdle()

        assertEquals(1, chatRepository.clearCalls)
        val state = viewModel.uiState.value
        assertTrue(state.messages.isEmpty())
        assertNull(state.speechEvent)
        assertNull(state.lastReplySource)
        assertNull(state.lastFallbackReason)
        assertFalse(state.isSending)
    }

    private class FakeChatRepository : ChatRepository {
        private val messageState = MutableStateFlow<List<ChatMessage>>(emptyList())
        override val messages: Flow<List<ChatMessage>> = messageState

        var sendCalls = 0
        var lastCommand: ChatSendCommand? = null
        var sendGate: CompletableDeferred<Unit>? = null
        var sendError: Exception? = null
        var remaining = 20
        var remainingError = false
        var replySource = ChatSource.SMART_AI
        var fallbackReason: ChatFallbackReason? = null
        var nextId = 1L
        val reportedIds = mutableListOf<Long>()
        var clearCalls = 0

        override suspend fun sendMessage(command: ChatSendCommand): ChatSendResult {
            sendCalls += 1
            lastCommand = command
            sendGate?.await()
            sendError?.let { error -> throw error }
            val replyId = nextId + 1
            nextId += 2
            val user = ChatMessage(
                id = replyId - 1,
                role = ChatRole.USER,
                text = command.text,
                createdAtMillis = 1_000L,
                source = ChatSource.USER
            )
            val reply = ChatMessage(
                id = replyId,
                role = ChatRole.ZAKI,
                text = "Reply to ${command.text}",
                createdAtMillis = 2_000L,
                source = replySource,
                provider = if (replySource == ChatSource.SMART_AI) "worker" else null
            )
            messageState.value = messageState.value + user + reply
            return ChatSendResult(
                userMessageId = user.id,
                reply = reply,
                source = replySource,
                fallbackReason = fallbackReason
            )
        }

        override suspend fun reportMessage(messageId: Long) {
            reportedIds += messageId
        }

        override suspend fun clearHistory() {
            clearCalls += 1
            messageState.value = emptyList()
        }

        override suspend fun remainingSmartRepliesToday(): Int {
            if (remainingError) error("quota failed")
            return remaining
        }
    }

    private class FakeGameRepository : GameRepository {
        override val gameState: Flow<GameSnapshot> = emptyFlow()

        var earnCalls = 0
        var lastEarnSource: TokenSource? = null
        var lastEarnAmount: Int? = null
        var earnError: Exception? = null
        var earnOutcome: TokenAward = TokenAward.Granted(tokens = 1, capped = false)

        override suspend fun applyCare(action: CareAction, foodId: String?): CareOutcome =
            CareOutcome.Blocked(action = action, reason = CareBlockReason.TOO_FULL)

        override suspend fun claimDailyReward(todayEpochDay: Long): DailyRewardOutcome =
            DailyRewardOutcome.AlreadyClaimed(streak = 1)

        override suspend fun purchaseItem(itemId: String): PurchaseItemOutcome =
            PurchaseItemOutcome.ItemNotFound(itemId)

        override suspend fun equipOutfit(itemId: String?): EquipOutcome = EquipOutcome.ItemNotFound(itemId.orEmpty())

        override suspend fun equipRoomTheme(itemId: String): EquipOutcome = EquipOutcome.ItemNotFound(itemId)

        override suspend fun creditTokenPack(packId: String): TokenPackCreditOutcome =
            TokenPackCreditOutcome.PackNotFound(packId)

        override suspend fun earnTokens(source: TokenSource, requestedAmount: Int): TokenAward {
            earnCalls += 1
            lastEarnSource = source
            lastEarnAmount = requestedAmount
            earnError?.let { error -> throw error }
            return earnOutcome
        }
    }
}
