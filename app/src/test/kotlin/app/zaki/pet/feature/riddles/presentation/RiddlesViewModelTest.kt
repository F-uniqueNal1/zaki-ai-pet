package app.zaki.pet.feature.riddles.presentation

import androidx.lifecycle.viewModelScope
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.ai.AiPolicy
import app.zaki.pet.feature.game.domain.Achievement
import app.zaki.pet.feature.game.domain.CareAction
import app.zaki.pet.feature.game.domain.CareBlockReason
import app.zaki.pet.feature.game.domain.CareOutcome
import app.zaki.pet.feature.game.domain.DailyRewardOutcome
import app.zaki.pet.feature.game.domain.EquipOutcome
import app.zaki.pet.feature.game.domain.GameRepository
import app.zaki.pet.feature.game.domain.GameSnapshot
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.Pet
import app.zaki.pet.feature.game.domain.PurchaseItemOutcome
import app.zaki.pet.feature.game.domain.ShopCatalog
import app.zaki.pet.feature.game.domain.TokenAward
import app.zaki.pet.feature.game.domain.TokenPackCreditOutcome
import app.zaki.pet.feature.game.domain.TokenSource
import app.zaki.pet.feature.riddles.domain.OfflineRiddleLibrary
import app.zaki.pet.feature.riddles.domain.RiddleCategory
import app.zaki.pet.feature.riddles.domain.RiddleProvider
import app.zaki.pet.feature.riddles.domain.RiddleQuestion
import app.zaki.pet.feature.riddles.domain.RiddleRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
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
class RiddlesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var policy: FakeAiPolicy
    private lateinit var repository: FakeGameRepository
    private lateinit var provider: FakeRiddleProvider
    private val viewModels = mutableListOf<RiddlesViewModel>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        policy = FakeAiPolicy()
        repository = FakeGameRepository()
        provider = FakeRiddleProvider()
    }

    @After
    fun tearDown() {
        viewModels.forEach { viewModel -> viewModel.viewModelScope.cancel() }
        viewModels.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun initialLoadUsesPolicyLanguageAndStartsAtQuestionOne() {
        policy.language = AiLanguage.AR
        val viewModel = createViewModel()

        assertTrue(viewModel.uiState.value.isLoading)
        runTasks()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(AiLanguage.AR, state.language)
        assertEquals(RiddleCategory.RIDDLE, state.category)
        assertEquals(1, state.questionNumber)
        assertEquals(0, state.correctCount)
        assertEquals(0, state.totalAnswered)
        assertNotNull(state.question)
        assertEquals(RiddleCategory.RIDDLE, state.question?.category)

        val request = provider.requests.single()
        assertEquals(RiddleCategory.RIDDLE, request.category)
        assertEquals(AiLanguage.AR, request.language)
        assertEquals(GrowthStage.KID, request.stage)
        assertEquals(PetPersonality.FUNNY, request.personality)
        assertTrue(request.excludeIds.isEmpty())
    }

    @Test
    fun correctAnswerAwardsRiddleTokensAndUnlocksAchievement() {
        val viewModel = createViewModel()
        runTasks()
        val question = requireNotNull(viewModel.uiState.value.question)
        repository.earnOutcome = TokenAward.Granted(tokens = 8, capped = false)
        repository.unlockOutcome = true

        viewModel.selectAnswer(question.correctIndex)
        runTasks()

        val state = viewModel.uiState.value
        assertTrue(state.answered)
        assertTrue(state.isCorrect)
        assertEquals(question.correctIndex, state.selectedIndex)
        assertEquals(question.correctIndex, state.correctIndex)
        assertEquals(RiddleRewardStatus.GRANTED, state.rewardStatus)
        assertEquals(8, state.rewardTokens)
        assertEquals(Achievement.RIDDLE_SOLVER, state.unlockedAchievement)
        assertEquals(1, state.correctCount)
        assertEquals(1, state.totalAnswered)
        assertEquals(TokenSource.RIDDLE, repository.lastEarnSource)
        assertEquals(8, repository.lastEarnAmount)
        assertEquals(Achievement.RIDDLE_SOLVER, repository.lastUnlocked)
    }

    @Test
    fun wrongAnswerRevealsCorrectIndexWithoutReward() {
        val viewModel = createViewModel()
        runTasks()
        val question = requireNotNull(viewModel.uiState.value.question)
        val wrongIndex = (question.correctIndex + 1) % RiddleQuestion.OPTION_COUNT

        viewModel.selectAnswer(wrongIndex)
        runTasks()

        val state = viewModel.uiState.value
        assertTrue(state.answered)
        assertFalse(state.isCorrect)
        assertEquals(wrongIndex, state.selectedIndex)
        assertEquals(question.correctIndex, state.correctIndex)
        assertNull(state.rewardStatus)
        assertEquals(0, state.rewardTokens)
        assertNull(state.unlockedAchievement)
        assertEquals(0, state.correctCount)
        assertEquals(1, state.totalAnswered)
        assertNull(repository.lastEarnSource)
        assertNull(repository.lastUnlocked)

        viewModel.selectAnswer(question.correctIndex)
        runTasks()
        assertEquals(wrongIndex, viewModel.uiState.value.selectedIndex)
        assertEquals(1, viewModel.uiState.value.totalAnswered)
        assertNull(repository.lastEarnSource)
    }

    @Test
    fun rewardOutcomesMapToPartialCapAndBalanceStatuses() {
        val cases = listOf(
            TokenAward.Granted(tokens = 4, capped = true) to Pair(RiddleRewardStatus.PARTIAL, 4),
            TokenAward.CapReached(TokenSource.RIDDLE) to Pair(RiddleRewardStatus.DAILY_CAP, 0),
            TokenAward.BalanceLimitReached to Pair(RiddleRewardStatus.BALANCE_LIMIT, 0)
        )
        cases.forEach { (award, expected) ->
            repository.earnOutcome = award
            val viewModel = createViewModel()
            runTasks()
            val question = requireNotNull(viewModel.uiState.value.question)

            viewModel.selectAnswer(question.correctIndex)
            runTasks()

            val state = viewModel.uiState.value
            assertEquals(expected.first, state.rewardStatus)
            assertEquals(expected.second, state.rewardTokens)
        }
    }

    @Test
    fun nextQuestionExcludesSeenQuestionsAndAdvancesNumber() {
        val viewModel = createViewModel()
        runTasks()
        val firstId = requireNotNull(viewModel.uiState.value.question).id

        viewModel.nextQuestion()
        assertTrue(viewModel.uiState.value.isLoading)
        runTasks()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.questionNumber)
        assertNotNull(state.question)
        assertFalse(firstId == state.question?.id)
        assertTrue(firstId in provider.requests.last().excludeIds)
        assertFalse(state.answered)
    }

    @Test
    fun selectCategoryLoadsTriviaAndUnlocksTriviaAchievement() {
        val viewModel = createViewModel()
        runTasks()
        val requestCount = provider.requests.size

        viewModel.selectCategory(RiddleCategory.RIDDLE)
        runTasks()
        assertEquals(requestCount, provider.requests.size)

        viewModel.selectCategory(RiddleCategory.TRIVIA)
        runTasks()
        val question = requireNotNull(viewModel.uiState.value.question)
        assertEquals(RiddleCategory.TRIVIA, viewModel.uiState.value.category)
        assertEquals(RiddleCategory.TRIVIA, question.category)
        assertEquals(RiddleCategory.TRIVIA, provider.requests.last().category)

        repository.earnOutcome = TokenAward.Granted(tokens = 10, capped = false)
        repository.unlockOutcome = true
        viewModel.selectAnswer(question.correctIndex)
        runTasks()

        val state = viewModel.uiState.value
        assertEquals(Achievement.TRIVIA_MASTER, state.unlockedAchievement)
        assertEquals(10, repository.lastEarnAmount)
        assertEquals(TokenSource.RIDDLE, repository.lastEarnSource)
    }

    @Test
    fun updateContextReloadsFreshQuestionAndCarriesContextIntoNextQuestions() {
        val viewModel = createViewModel()
        runTasks()
        assertEquals(1, provider.requests.size)

        viewModel.updateContext(stage = GrowthStage.TEEN, personality = PetPersonality.SERIOUS)
        runTasks()
        val reloaded = provider.requests.last()
        assertEquals(GrowthStage.TEEN, reloaded.stage)
        assertEquals(PetPersonality.SERIOUS, reloaded.personality)
        assertEquals(1, viewModel.uiState.value.questionNumber)

        val countAfterReload = provider.requests.size
        viewModel.updateContext(stage = GrowthStage.TEEN, personality = PetPersonality.SERIOUS)
        runTasks()
        assertEquals(countAfterReload, provider.requests.size)

        val question = requireNotNull(viewModel.uiState.value.question)
        viewModel.selectAnswer(question.correctIndex)
        runTasks()
        viewModel.updateContext(stage = GrowthStage.ADULT, personality = PetPersonality.FUNNY)
        runTasks()
        assertEquals(countAfterReload, provider.requests.size)

        viewModel.nextQuestion()
        runTasks()
        val nextRequest = provider.requests.last()
        assertEquals(GrowthStage.ADULT, nextRequest.stage)
        assertEquals(PetPersonality.FUNNY, nextRequest.personality)
    }

    private fun createViewModel(): RiddlesViewModel {
        val viewModel = RiddlesViewModel(
            riddleProvider = provider,
            gameRepository = repository,
            aiPolicy = policy
        )
        viewModels += viewModel
        return viewModel
    }

    private fun runTasks() {
        dispatcher.scheduler.runCurrent()
    }

    private class FakeAiPolicy(var active: Boolean = true, var language: AiLanguage = AiLanguage.EN) : AiPolicy {
        override suspend fun smartAiActive(): Boolean = active

        override suspend fun language(): AiLanguage = language
    }

    private class FakeRiddleProvider : RiddleProvider {
        val requests = mutableListOf<RiddleRequest>()
        var overrideQuestion: RiddleQuestion? = null

        override suspend fun nextQuestion(request: RiddleRequest): RiddleQuestion {
            requests += request
            return overrideQuestion
                ?: OfflineRiddleLibrary.select(category = request.category, excludeIds = request.excludeIds)
        }
    }

    private class FakeGameRepository : GameRepository {
        override val gameState: Flow<GameSnapshot> = MutableStateFlow(
            GameSnapshot(
                pet = Pet.initial(nowMillis = 0L),
                tokens = 0,
                ownedItemIds = ShopCatalog.defaultOwnedIds,
                lastDailyClaimEpochDay = null,
                dailyStreak = 0
            )
        )
        var earnOutcome: TokenAward = TokenAward.Granted(tokens = 8, capped = false)
        var unlockOutcome: Boolean = false
        var lastEarnSource: TokenSource? = null
        var lastEarnAmount: Int? = null
        var lastUnlocked: Achievement? = null

        override suspend fun applyCare(action: CareAction, foodId: String?): CareOutcome =
            CareOutcome.Blocked(action = action, reason = CareBlockReason.TOO_FULL)

        override suspend fun claimDailyReward(todayEpochDay: Long): DailyRewardOutcome =
            DailyRewardOutcome.AlreadyClaimed(streak = 0)

        override suspend fun purchaseItem(itemId: String): PurchaseItemOutcome =
            PurchaseItemOutcome.ItemNotFound(itemId)

        override suspend fun equipOutfit(itemId: String?): EquipOutcome = EquipOutcome.ItemNotFound(itemId.orEmpty())

        override suspend fun equipRoomTheme(itemId: String): EquipOutcome = EquipOutcome.ItemNotFound(itemId)

        override suspend fun creditTokenPack(packId: String): TokenPackCreditOutcome =
            TokenPackCreditOutcome.PackNotFound(packId)

        override suspend fun earnTokens(source: TokenSource, requestedAmount: Int): TokenAward {
            lastEarnSource = source
            lastEarnAmount = requestedAmount
            return earnOutcome
        }

        override suspend fun unlockAchievement(achievement: Achievement): Boolean {
            lastUnlocked = achievement
            return unlockOutcome
        }
    }
}
