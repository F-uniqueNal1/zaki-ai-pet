package app.zaki.pet.feature.game.presentation

import androidx.lifecycle.viewModelScope
import app.zaki.pet.feature.game.domain.Achievement
import app.zaki.pet.feature.game.domain.BillingFailure
import app.zaki.pet.feature.game.domain.BillingGateway
import app.zaki.pet.feature.game.domain.BillingMode
import app.zaki.pet.feature.game.domain.CareAction
import app.zaki.pet.feature.game.domain.CareBlockReason
import app.zaki.pet.feature.game.domain.CareOutcome
import app.zaki.pet.feature.game.domain.DailyReward
import app.zaki.pet.feature.game.domain.DailyRewardOutcome
import app.zaki.pet.feature.game.domain.DailySpecialRules
import app.zaki.pet.feature.game.domain.EquipOutcome
import app.zaki.pet.feature.game.domain.GameClock
import app.zaki.pet.feature.game.domain.GameRepository
import app.zaki.pet.feature.game.domain.GameSnapshot
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.Pet
import app.zaki.pet.feature.game.domain.PurchaseItemOutcome
import app.zaki.pet.feature.game.domain.PurchaseOutcome
import app.zaki.pet.feature.game.domain.ShopCatalog
import app.zaki.pet.feature.game.domain.SpinOutcome
import app.zaki.pet.feature.game.domain.TokenAward
import app.zaki.pet.feature.game.domain.TokenPack
import app.zaki.pet.feature.game.domain.TokenPackCreditOutcome
import app.zaki.pet.feature.game.domain.TokenSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private const val NOW = 10_000_000L
private const val HOUR_MILLIS = 3_600_000L
private const val TODAY = 20_000L
private const val PROGRESS_TOLERANCE = 0.0001f

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeGameRepository
    private lateinit var billing: FakeBillingGateway
    private lateinit var clock: FakeClock
    private lateinit var viewModel: GameViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeGameRepository()
        billing = FakeBillingGateway()
        clock = FakeClock()
        viewModel = GameViewModel(
            gameRepository = repository,
            billingGateway = billing,
            clock = clock
        )
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateProjectsNeedsStageAndBillingMode() {
        repository.state.value = snapshot(pet = basePet(xp = 180), tokens = 140)
        clock.currentMillis = NOW + 2 * HOUR_MILLIS
        billing.mode = BillingMode.PLAY_BILLING

        runViewModelTasks()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(60, state.pet.hunger)
        assertEquals(73, state.pet.happiness)
        assertEquals(64, state.pet.energy)
        assertEquals(NOW + 2 * HOUR_MILLIS, state.pet.lastUpdatedAtMillis)
        assertEquals(GrowthStage.KID, state.stage)
        assertEquals(GrowthStage.TEEN, state.nextStage)
        assertEquals(170, state.xpRemainingInStage)
        assertEquals(60f / 230f, state.xpProgress, PROGRESS_TOLERANCE)
        assertEquals(140, state.tokens)
        assertEquals(BillingMode.PLAY_BILLING, state.billingMode)
        assertEquals(ShopCatalog.DEFAULT_FOOD_ID, state.selectedFoodId)
        assertEquals(listOf(ShopCatalog.DEFAULT_FOOD_ID), state.ownedFoodIds)
        assertEquals(ShopCatalog.DEFAULT_ROOM_ID, state.activeRoomThemeId)
        assertEquals(
            DailyRewardUiState(alreadyClaimed = false, day = 1, tokens = 20, streak = 1),
            state.dailyReward
        )
        assertEquals(DailySpecialRules.specialFor(TODAY), state.dailySpecial)
        assertTrue(state.spinAvailable)
        assertTrue(state.unlockedAchievementIds.isEmpty())
        assertNull(state.message)
        assertFalse(state.isPurchasing)
    }

    @Test
    fun selectedFoodFallsBackToDefaultWhenNotOwned() {
        val owned = ShopCatalog.defaultOwnedIds + ShopCatalog.FOOD_CRICKET_ID
        repository.state.value = snapshot(ownedItemIds = owned)
        runViewModelTasks()

        viewModel.selectFood(ShopCatalog.FOOD_CRICKET_ID)
        runViewModelTasks()
        assertEquals(ShopCatalog.FOOD_CRICKET_ID, viewModel.uiState.value.selectedFoodId)
        assertEquals(
            listOf(ShopCatalog.DEFAULT_FOOD_ID, ShopCatalog.FOOD_CRICKET_ID),
            viewModel.uiState.value.ownedFoodIds
        )

        viewModel.selectFood(ShopCatalog.FOOD_FIG_ID)
        runViewModelTasks()
        assertEquals(ShopCatalog.DEFAULT_FOOD_ID, viewModel.uiState.value.selectedFoodId)
    }

    @Test
    fun careActionsDispatchAndPostMessagesWithFreshIds() {
        repository.state.value = snapshot()
        runViewModelTasks()

        repository.careOutcome = CareOutcome.Applied(
            action = CareAction.FEED,
            pet = carePet(xp = 6),
            foodId = ShopCatalog.DEFAULT_FOOD_ID,
            xpGained = 6,
            stageBefore = GrowthStage.BABY,
            stageAfter = GrowthStage.BABY
        )
        viewModel.feedZaki()
        runViewModelTasks()
        assertEquals(CareAction.FEED, repository.lastCareAction)
        assertEquals(ShopCatalog.DEFAULT_FOOD_ID, repository.lastFoodId)
        val first = requireNotNull(viewModel.uiState.value.message)
        assertEquals(
            GameMessage.CareApplied(
                action = CareAction.FEED,
                xpGained = 6,
                grewUpTo = null,
                foodId = ShopCatalog.DEFAULT_FOOD_ID
            ),
            first.message
        )

        repository.careOutcome = CareOutcome.Blocked(CareAction.PLAY, CareBlockReason.TOO_TIRED)
        viewModel.playWithZaki()
        runViewModelTasks()
        assertEquals(CareAction.PLAY, repository.lastCareAction)
        assertNull(repository.lastFoodId)
        val second = requireNotNull(viewModel.uiState.value.message)
        assertTrue(second.id > first.id)
        assertEquals(
            GameMessage.CareBlocked(CareAction.PLAY, CareBlockReason.TOO_TIRED),
            second.message
        )

        repository.careOutcome = CareOutcome.Applied(
            action = CareAction.REST,
            pet = carePet(xp = 121),
            foodId = null,
            xpGained = 5,
            stageBefore = GrowthStage.BABY,
            stageAfter = GrowthStage.KID
        )
        viewModel.restZaki()
        runViewModelTasks()
        assertEquals(CareAction.REST, repository.lastCareAction)
        val third = requireNotNull(viewModel.uiState.value.message)
        assertTrue(third.id > second.id)
        assertEquals(
            GameMessage.CareApplied(
                action = CareAction.REST,
                xpGained = 5,
                grewUpTo = GrowthStage.KID,
                foodId = null
            ),
            third.message
        )

        viewModel.clearMessage()
        runViewModelTasks()
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun dailyRewardOutcomesPostClaimedAndAlreadyClaimedMessages() {
        runViewModelTasks()
        clock.currentEpochDay = 250
        repository.claimOutcome = DailyRewardOutcome.Claimed(
            reward = DailyReward(day = 4, tokens = 35),
            streak = 4
        )

        viewModel.claimDailyReward()
        runViewModelTasks()
        assertEquals(250L, repository.lastClaimToday)
        assertEquals(
            GameMessage.DailyClaimed(tokens = 35, day = 4),
            viewModel.uiState.value.message?.message
        )

        repository.claimOutcome = DailyRewardOutcome.AlreadyClaimed(streak = 4)
        viewModel.claimDailyReward()
        runViewModelTasks()
        assertEquals(
            GameMessage.DailyAlreadyClaimed(streak = 4),
            viewModel.uiState.value.message?.message
        )
    }

    @Test
    fun purchaseItemMapsEveryOutcomeToMessage() {
        runViewModelTasks()
        val cape = requireNotNull(ShopCatalog.outfitById(ShopCatalog.OUTFIT_CAPE_ID))
        val cases = listOf(
            Triple(
                PurchaseItemOutcome.Purchased(item = cape, remainingTokens = 20),
                cape.id,
                GameMessage.ItemPurchased(itemId = cape.id, price = cape.price)
            ),
            Triple(
                PurchaseItemOutcome.AlreadyOwned(itemId = cape.id),
                cape.id,
                GameMessage.ItemPurchaseBlocked(
                    cape.id,
                    PurchaseBlockReason.ALREADY_OWNED,
                    shortfall = 0
                )
            ),
            Triple(
                PurchaseItemOutcome.StageLocked(
                    itemId = cape.id,
                    requiredStage = GrowthStage.TEEN
                ),
                cape.id,
                GameMessage.ItemPurchaseBlocked(
                    cape.id,
                    PurchaseBlockReason.STAGE_LOCKED,
                    shortfall = 0
                )
            ),
            Triple(
                PurchaseItemOutcome.InsufficientTokens(itemId = cape.id, shortfall = 70),
                cape.id,
                GameMessage.ItemPurchaseBlocked(
                    cape.id,
                    PurchaseBlockReason.INSUFFICIENT_TOKENS,
                    shortfall = 70
                )
            ),
            Triple(
                PurchaseItemOutcome.ItemNotFound(itemId = "missing"),
                "missing",
                GameMessage.ItemPurchaseBlocked(
                    "missing",
                    PurchaseBlockReason.ITEM_NOT_FOUND,
                    shortfall = 0
                )
            )
        )

        cases.forEach { (outcome, itemId, expected) ->
            repository.purchaseOutcome = outcome
            viewModel.purchaseItem(itemId)
            runViewModelTasks()
            assertEquals(itemId, repository.lastPurchasedItemId)
            assertEquals(expected, viewModel.uiState.value.message?.message)
        }
    }

    @Test
    fun equipOutcomesMapToMessages() {
        runViewModelTasks()
        val scarfId = ShopCatalog.OUTFIT_SCARF_ID
        val outfitCases = listOf(
            Triple(
                EquipOutcome.Equipped(itemId = scarfId),
                scarfId,
                GameMessage.ItemEquipped(itemId = scarfId)
            ),
            Triple(
                EquipOutcome.Equipped(itemId = null),
                null,
                GameMessage.ItemEquipped(itemId = null)
            ),
            Triple(
                EquipOutcome.NotOwned(itemId = scarfId),
                scarfId,
                GameMessage.EquipBlocked(scarfId, EquipBlockReason.NOT_OWNED)
            ),
            Triple(
                EquipOutcome.WrongCategory(itemId = scarfId),
                scarfId,
                GameMessage.EquipBlocked(scarfId, EquipBlockReason.WRONG_CATEGORY)
            ),
            Triple(
                EquipOutcome.ItemNotFound(itemId = "missing"),
                "missing",
                GameMessage.EquipBlocked("missing", EquipBlockReason.ITEM_NOT_FOUND)
            )
        )

        outfitCases.forEach { (outcome, itemId, expected) ->
            repository.equipOutcome = outcome
            viewModel.equipOutfit(itemId)
            runViewModelTasks()
            assertEquals(itemId, repository.lastEquippedOutfitId)
            assertEquals(expected, viewModel.uiState.value.message?.message)
        }

        val oasisId = ShopCatalog.ROOM_OASIS_ID
        repository.equipOutcome = EquipOutcome.Equipped(itemId = oasisId)
        viewModel.equipRoomTheme(oasisId)
        runViewModelTasks()
        assertEquals(oasisId, repository.lastEquippedRoomId)
        assertEquals(GameMessage.ItemEquipped(oasisId), viewModel.uiState.value.message?.message)

        repository.equipOutcome = EquipOutcome.WrongCategory(itemId = scarfId)
        viewModel.equipRoomTheme(scarfId)
        runViewModelTasks()
        assertEquals(
            GameMessage.EquipBlocked(scarfId, EquipBlockReason.WRONG_CATEGORY),
            viewModel.uiState.value.message?.message
        )
    }

    @Test
    fun previewTokenPackPurchaseCreditsTokensAndFlagsPreview() {
        runViewModelTasks()
        val pack = requireNotNull(ShopCatalog.tokenPackById(ShopCatalog.PACK_POUCH_ID))
        billing.mode = BillingMode.PREVIEW
        billing.outcome = PurchaseOutcome.Success(pack)
        repository.creditOutcome = TokenPackCreditOutcome.Granted(pack = pack, balance = 140)

        viewModel.purchaseTokenPack(pack.id)
        runViewModelTasks()

        assertEquals(pack, billing.lastPack)
        assertEquals(pack.id, repository.lastCreditedPackId)
        assertEquals(
            GameMessage.PackPurchased(packId = pack.id, tokens = pack.tokens, preview = true),
            viewModel.uiState.value.message?.message
        )
        assertFalse(viewModel.uiState.value.isPurchasing)

        billing.mode = BillingMode.PLAY_BILLING
        viewModel.purchaseTokenPack(pack.id)
        runViewModelTasks()
        assertEquals(
            GameMessage.PackPurchased(packId = pack.id, tokens = pack.tokens, preview = false),
            viewModel.uiState.value.message?.message
        )
    }

    @Test
    fun tokenPackFailuresMapToMessages() {
        runViewModelTasks()
        val pack = requireNotNull(ShopCatalog.tokenPackById(ShopCatalog.PACK_CHEST_ID))
        val gatewayFailures = listOf(
            PurchaseOutcome.Cancelled to packFailed(PackPurchaseFailure.CANCELLED),
            PurchaseOutcome.Pending to packFailed(PackPurchaseFailure.PENDING),
            PurchaseOutcome.Unavailable(BillingFailure.NOT_AVAILABLE) to
                packFailed(PackPurchaseFailure.UNAVAILABLE),
            PurchaseOutcome.Unavailable(BillingFailure.PRODUCT_NOT_FOUND) to
                packFailed(PackPurchaseFailure.PRODUCT_NOT_FOUND),
            PurchaseOutcome.Unavailable(BillingFailure.STORE_ERROR) to
                packFailed(PackPurchaseFailure.STORE_ERROR),
            PurchaseOutcome.Unavailable(BillingFailure.TIMEOUT) to
                packFailed(PackPurchaseFailure.TIMEOUT)
        )

        gatewayFailures.forEach { (outcome, expected) ->
            billing.outcome = outcome
            viewModel.purchaseTokenPack(pack.id)
            runViewModelTasks()
            assertEquals(expected, viewModel.uiState.value.message?.message)
            assertFalse(viewModel.uiState.value.isPurchasing)
        }

        billing.outcome = PurchaseOutcome.Success(pack)
        repository.creditOutcome = TokenPackCreditOutcome.PackNotFound(packId = pack.id)
        viewModel.purchaseTokenPack(pack.id)
        runViewModelTasks()
        assertEquals(
            packFailed(PackPurchaseFailure.UNAVAILABLE),
            viewModel.uiState.value.message?.message
        )

        repository.creditOutcome = TokenPackCreditOutcome.BalanceLimitReached(
            maxTokens = 999_999
        )
        viewModel.purchaseTokenPack(pack.id)
        runViewModelTasks()
        assertEquals(
            packFailed(PackPurchaseFailure.BALANCE_FULL),
            viewModel.uiState.value.message?.message
        )

        billing.lastPack = null
        viewModel.purchaseTokenPack("unknown_pack")
        runViewModelTasks()
        assertNull(billing.lastPack)
        assertEquals(
            packFailed(PackPurchaseFailure.UNAVAILABLE),
            viewModel.uiState.value.message?.message
        )
    }

    @Test
    fun tokenPackPurchasesIgnoreTapsWhileOneIsInFlight() {
        runViewModelTasks()
        val pouch = requireNotNull(ShopCatalog.tokenPackById(ShopCatalog.PACK_POUCH_ID))
        val chest = requireNotNull(ShopCatalog.tokenPackById(ShopCatalog.PACK_CHEST_ID))
        val deferred = CompletableDeferred<PurchaseOutcome>()
        billing.pendingOutcome = deferred
        repository.creditOutcome = TokenPackCreditOutcome.Granted(pack = pouch, balance = 40)

        viewModel.purchaseTokenPack(pouch.id)
        runViewModelTasks()
        assertTrue(viewModel.uiState.value.isPurchasing)
        assertEquals(pouch, billing.lastPack)

        viewModel.purchaseTokenPack(chest.id)
        runViewModelTasks()
        assertEquals(listOf(pouch.id), billing.packIds)

        deferred.complete(PurchaseOutcome.Success(pouch))
        runViewModelTasks()
        assertFalse(viewModel.uiState.value.isPurchasing)
        assertEquals(pouch.id, repository.lastCreditedPackId)
        assertEquals(
            GameMessage.PackPurchased(packId = pouch.id, tokens = pouch.tokens, preview = true),
            viewModel.uiState.value.message?.message
        )
    }

    @Test
    fun miniGameRewardMapsEveryTokenAwardOutcome() {
        runViewModelTasks()
        val cases = listOf(
            TokenAward.Granted(tokens = 12, capped = false) to
                MiniGameRewardResult(requestedTokens = 12, grantedTokens = 12, status = MiniGameRewardStatus.GRANTED),
            TokenAward.Granted(tokens = 8, capped = true) to
                MiniGameRewardResult(requestedTokens = 12, grantedTokens = 8, status = MiniGameRewardStatus.PARTIAL),
            TokenAward.CapReached(TokenSource.MINI_GAME) to
                MiniGameRewardResult(requestedTokens = 12, grantedTokens = 0, status = MiniGameRewardStatus.DAILY_CAP),
            TokenAward.BalanceLimitReached to
                MiniGameRewardResult(
                    requestedTokens = 12,
                    grantedTokens = 0,
                    status = MiniGameRewardStatus.BALANCE_LIMIT
                ),
            TokenAward.InvalidAmount to
                MiniGameRewardResult(requestedTokens = 12, grantedTokens = 0, status = MiniGameRewardStatus.INVALID)
        )

        cases.forEach { (outcome, expected) ->
            repository.earnOutcome = outcome
            viewModel.awardMiniGameTokens(12)
            runViewModelTasks()
            assertEquals(TokenSource.MINI_GAME, repository.lastEarnSource)
            assertEquals(12, repository.lastEarnAmount)
            assertEquals(expected, viewModel.miniGameReward.value)
        }
    }

    @Test
    fun clearMiniGameRewardCancelsPendingAwardAndResetsState() {
        runViewModelTasks()
        val deferred = CompletableDeferred<TokenAward>()
        repository.earnDeferred = deferred
        viewModel.awardMiniGameTokens(9)
        runViewModelTasks()
        assertNull(viewModel.miniGameReward.value)

        viewModel.clearMiniGameReward()
        deferred.complete(TokenAward.Granted(tokens = 9, capped = false))
        runViewModelTasks()
        assertNull(viewModel.miniGameReward.value)

        repository.earnDeferred = null
        repository.earnOutcome = TokenAward.Granted(tokens = 4, capped = true)
        viewModel.awardMiniGameTokens(9)
        runViewModelTasks()
        assertEquals(
            MiniGameRewardResult(requestedTokens = 9, grantedTokens = 4, status = MiniGameRewardStatus.PARTIAL),
            viewModel.miniGameReward.value
        )
        viewModel.clearMiniGameReward()
        assertNull(viewModel.miniGameReward.value)
    }

    @Test
    fun spinWheelOutcomesUpdateRewardAndPostMessages() {
        runViewModelTasks()
        repository.spinOutcome = SpinOutcome.Granted(segmentIndex = 2, tokens = 15, balance = 115)

        viewModel.spinWheel()
        runViewModelTasks()

        assertEquals(TODAY, repository.lastSpinToday)
        assertEquals(15, viewModel.spinReward.value?.tokens)
        assertEquals(2, viewModel.spinReward.value?.segmentIndex)
        assertEquals(1L, viewModel.spinReward.value?.id)
        assertEquals(GameMessage.SpinClaimed(tokens = 15), viewModel.uiState.value.message?.message)

        repository.spinOutcome = SpinOutcome.Granted(segmentIndex = 0, tokens = 5, balance = 120)
        viewModel.spinWheel()
        runViewModelTasks()
        assertEquals(2L, viewModel.spinReward.value?.id)
        assertEquals(5, viewModel.spinReward.value?.tokens)

        repository.spinOutcome = SpinOutcome.AlreadySpun(nextSpinEpochDay = TODAY + 1)
        viewModel.spinWheel()
        runViewModelTasks()
        assertEquals(GameMessage.SpinUnavailable, viewModel.uiState.value.message?.message)

        repository.spinOutcome = SpinOutcome.BalanceLimitReached
        viewModel.spinWheel()
        runViewModelTasks()
        assertEquals(
            GameMessage.PackPurchaseFailed(PackPurchaseFailure.BALANCE_FULL),
            viewModel.uiState.value.message?.message
        )

        val rewardBeforeInvalid = viewModel.spinReward.value
        repository.spinOutcome = SpinOutcome.InvalidSegment
        viewModel.spinWheel()
        runViewModelTasks()
        assertEquals(rewardBeforeInvalid, viewModel.spinReward.value)
    }

    @Test
    fun spinAvailabilityAndDailySpecialReflectSnapshotAndClock() {
        clock.currentEpochDay = 321
        repository.state.value =
            snapshot(lastSpinEpochDay = 321, unlockedAchievementIds = setOf(Achievement.SPIN_WINNER.id))
        runViewModelTasks()

        val state = viewModel.uiState.value
        assertFalse(state.spinAvailable)
        assertEquals(DailySpecialRules.specialFor(321), state.dailySpecial)
        assertTrue(state.hasAchievement(Achievement.SPIN_WINNER))
        assertFalse(state.hasAchievement(Achievement.RIDDLE_SOLVER))

        repository.state.value = snapshot(lastSpinEpochDay = 320)
        runViewModelTasks()
        assertTrue(viewModel.uiState.value.spinAvailable)
    }

    @Test
    fun unlockAchievementPostsMessageOnlyWhenNewlyUnlocked() {
        runViewModelTasks()
        repository.unlockOutcome = true

        viewModel.unlockAchievement(Achievement.PHOTO_STAR)
        runViewModelTasks()
        assertEquals(Achievement.PHOTO_STAR, repository.lastUnlocked)
        assertEquals(
            GameMessage.AchievementUnlocked(Achievement.PHOTO_STAR),
            viewModel.uiState.value.message?.message
        )

        viewModel.clearMessage()
        runViewModelTasks()
        repository.unlockOutcome = false
        viewModel.unlockAchievement(Achievement.PHOTO_STAR)
        runViewModelTasks()
        assertNull(viewModel.uiState.value.message)
    }

    private fun runViewModelTasks() {
        dispatcher.scheduler.runCurrent()
    }

    private fun basePet(xp: Int = 0): Pet = Pet(
        xp = xp,
        hunger = 80,
        happiness = 85,
        energy = 80,
        activeOutfitId = null,
        activeRoomThemeId = ShopCatalog.DEFAULT_ROOM_ID,
        lastUpdatedAtMillis = NOW
    )

    private fun carePet(xp: Int): Pet = basePet(xp = xp).copy(
        hunger = 50,
        happiness = 50,
        energy = 50
    )

    private fun snapshot(
        pet: Pet = basePet(),
        tokens: Int = 100,
        ownedItemIds: Set<String> = ShopCatalog.defaultOwnedIds,
        lastDailyClaimEpochDay: Long? = null,
        dailyStreak: Int = 0,
        lastSpinEpochDay: Long? = null,
        unlockedAchievementIds: Set<String> = emptySet()
    ): GameSnapshot = GameSnapshot(
        pet = pet,
        tokens = tokens,
        ownedItemIds = ownedItemIds,
        lastDailyClaimEpochDay = lastDailyClaimEpochDay,
        dailyStreak = dailyStreak,
        lastSpinEpochDay = lastSpinEpochDay,
        unlockedAchievementIds = unlockedAchievementIds
    )

    private class FakeGameRepository : GameRepository {
        val state = MutableStateFlow(
            GameSnapshot(
                pet = Pet(
                    xp = 0,
                    hunger = 80,
                    happiness = 85,
                    energy = 80,
                    activeOutfitId = null,
                    activeRoomThemeId = ShopCatalog.DEFAULT_ROOM_ID,
                    lastUpdatedAtMillis = NOW
                ),
                tokens = 0,
                ownedItemIds = ShopCatalog.defaultOwnedIds,
                lastDailyClaimEpochDay = null,
                dailyStreak = 0
            )
        )

        override val gameState: Flow<GameSnapshot> = state

        var lastCareAction: CareAction? = null
        var lastFoodId: String? = null
        var careOutcome: CareOutcome = CareOutcome.Blocked(CareAction.FEED, CareBlockReason.TOO_FULL)
        var lastClaimToday: Long? = null
        var claimOutcome: DailyRewardOutcome = DailyRewardOutcome.AlreadyClaimed(streak = 1)
        var lastPurchasedItemId: String? = null
        var purchaseOutcome: PurchaseItemOutcome = PurchaseItemOutcome.ItemNotFound("missing")
        var lastEquippedOutfitId: String? = null
        var lastEquippedRoomId: String? = null
        var equipOutcome: EquipOutcome = EquipOutcome.ItemNotFound("missing")
        var lastCreditedPackId: String? = null
        var creditOutcome: TokenPackCreditOutcome = TokenPackCreditOutcome.PackNotFound("missing")
        var lastEarnSource: TokenSource? = null
        var lastEarnAmount: Int? = null
        var earnOutcome: TokenAward = TokenAward.InvalidAmount
        var earnDeferred: CompletableDeferred<TokenAward>? = null
        var lastSpinToday: Long? = null
        var spinOutcome: SpinOutcome = SpinOutcome.AlreadySpun(nextSpinEpochDay = TODAY + 1)
        var lastUnlocked: Achievement? = null
        var unlockOutcome: Boolean = false

        override suspend fun applyCare(action: CareAction, foodId: String?): CareOutcome {
            lastCareAction = action
            lastFoodId = foodId
            return careOutcome
        }

        override suspend fun claimDailyReward(todayEpochDay: Long): DailyRewardOutcome {
            lastClaimToday = todayEpochDay
            return claimOutcome
        }

        override suspend fun purchaseItem(itemId: String): PurchaseItemOutcome {
            lastPurchasedItemId = itemId
            return purchaseOutcome
        }

        override suspend fun equipOutfit(itemId: String?): EquipOutcome {
            lastEquippedOutfitId = itemId
            return equipOutcome
        }

        override suspend fun equipRoomTheme(itemId: String): EquipOutcome {
            lastEquippedRoomId = itemId
            return equipOutcome
        }

        override suspend fun creditTokenPack(packId: String): TokenPackCreditOutcome {
            lastCreditedPackId = packId
            return creditOutcome
        }

        override suspend fun earnTokens(source: TokenSource, requestedAmount: Int): TokenAward {
            lastEarnSource = source
            lastEarnAmount = requestedAmount
            val pending = earnDeferred
            return pending?.await() ?: earnOutcome
        }

        override suspend fun spinWheel(todayEpochDay: Long): SpinOutcome {
            lastSpinToday = todayEpochDay
            return spinOutcome
        }

        override suspend fun unlockAchievement(achievement: Achievement): Boolean {
            lastUnlocked = achievement
            return unlockOutcome
        }
    }

    private class FakeBillingGateway : BillingGateway {
        override var mode: BillingMode = BillingMode.PREVIEW
        var outcome: PurchaseOutcome = PurchaseOutcome.Cancelled
        var pendingOutcome: CompletableDeferred<PurchaseOutcome>? = null
        var lastPack: TokenPack? = null
        val packIds = mutableListOf<String>()

        override suspend fun purchase(pack: TokenPack): PurchaseOutcome {
            lastPack = pack
            packIds += pack.id
            val pending = pendingOutcome
            return pending?.await() ?: outcome
        }
    }

    private class FakeClock(var currentMillis: Long = NOW, var currentEpochDay: Long = TODAY) : GameClock {
        override fun nowMillis(): Long = currentMillis

        override fun todayEpochDay(): Long = currentEpochDay
    }
}

private fun packFailed(failure: PackPurchaseFailure): GameMessage = GameMessage.PackPurchaseFailed(failure)
