package app.zaki.pet.feature.game.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.zaki.pet.feature.game.domain.Achievement
import app.zaki.pet.feature.game.domain.BillingFailure
import app.zaki.pet.feature.game.domain.BillingGateway
import app.zaki.pet.feature.game.domain.BillingMode
import app.zaki.pet.feature.game.domain.CareAction
import app.zaki.pet.feature.game.domain.CareOutcome
import app.zaki.pet.feature.game.domain.DailyRewardOutcome
import app.zaki.pet.feature.game.domain.DailyRewardRules
import app.zaki.pet.feature.game.domain.DailySpecialRules
import app.zaki.pet.feature.game.domain.EquipOutcome
import app.zaki.pet.feature.game.domain.GameClock
import app.zaki.pet.feature.game.domain.GameRepository
import app.zaki.pet.feature.game.domain.PetRules
import app.zaki.pet.feature.game.domain.PurchaseItemOutcome
import app.zaki.pet.feature.game.domain.PurchaseOutcome
import app.zaki.pet.feature.game.domain.ShopCatalog
import app.zaki.pet.feature.game.domain.SpinOutcome
import app.zaki.pet.feature.game.domain.SpinWheelRules
import app.zaki.pet.feature.game.domain.TokenAward
import app.zaki.pet.feature.game.domain.TokenPack
import app.zaki.pet.feature.game.domain.TokenPackCreditOutcome
import app.zaki.pet.feature.game.domain.TokenSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val PROJECTION_TICK_MILLIS = 60_000L

@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val billingGateway: BillingGateway,
    private val clock: GameClock
) : ViewModel() {

    private val selectedFoodId = MutableStateFlow(ShopCatalog.DEFAULT_FOOD_ID)
    private val message = MutableStateFlow<GameMessageEvent?>(null)
    private val isPurchasing = MutableStateFlow(false)
    private val _miniGameReward = MutableStateFlow<MiniGameRewardResult?>(null)
    private val _spinReward = MutableStateFlow<SpinRewardUi?>(null)
    private var rewardJob: Job? = null
    private var nextMessageId = 0L
    private var nextSpinId = 0L

    val miniGameReward: StateFlow<MiniGameRewardResult?> = _miniGameReward.asStateFlow()

    val spinReward: StateFlow<SpinRewardUi?> = _spinReward.asStateFlow()

    private val ticker: Flow<Long> = flow {
        while (currentCoroutineContext().isActive) {
            emit(clock.nowMillis())
            delay(PROJECTION_TICK_MILLIS)
        }
    }

    val uiState: StateFlow<GameUiState> = combine(
        gameRepository.gameState,
        selectedFoodId,
        message,
        isPurchasing,
        ticker
    ) { snapshot, selectedFood, currentMessage, purchasing, now ->
        val projectedPet = PetRules.projectNeeds(pet = snapshot.pet, nowMillis = now)
        val stage = projectedPet.stage
        val dailyPreview = DailyRewardRules.preview(
            lastClaimEpochDay = snapshot.lastDailyClaimEpochDay,
            previousStreak = snapshot.dailyStreak,
            todayEpochDay = clock.todayEpochDay()
        )
        val today = clock.todayEpochDay()
        val effectiveFoodId = selectedFood.takeIf { id -> id in snapshot.ownedItemIds }
            ?: ShopCatalog.DEFAULT_FOOD_ID
        GameUiState(
            isLoading = false,
            pet = projectedPet,
            stage = stage,
            xpProgress = stage.progressWithinStage(projectedPet.xp),
            nextStage = stage.next,
            xpRemainingInStage = stage.xpRemainingInStage(projectedPet.xp),
            tokens = snapshot.tokens,
            ownedItemIds = snapshot.ownedItemIds,
            ownedFoodIds = snapshot.ownedFoods.map { food -> food.id },
            selectedFoodId = effectiveFoodId,
            activeOutfitId = projectedPet.activeOutfitId,
            activeRoomThemeId = projectedPet.activeRoomThemeId,
            dailyReward = DailyRewardUiState(
                alreadyClaimed = dailyPreview.alreadyClaimed,
                day = dailyPreview.reward.day,
                tokens = dailyPreview.reward.tokens,
                streak = dailyPreview.nextStreak
            ),
            dailySpecial = DailySpecialRules.specialFor(today),
            spinAvailable = SpinWheelRules.canSpin(snapshot.lastSpinEpochDay, today),
            unlockedAchievementIds = snapshot.unlockedAchievementIds,
            billingMode = billingGateway.mode,
            message = currentMessage,
            isPurchasing = purchasing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = GameUiState()
    )

    fun selectFood(foodId: String) {
        selectedFoodId.value = foodId
    }

    fun clearMessage() {
        message.value = null
    }

    fun awardMiniGameTokens(requestedAmount: Int) {
        rewardJob?.cancel()
        rewardJob = viewModelScope.launch {
            val result = when (val award = gameRepository.earnTokens(TokenSource.MINI_GAME, requestedAmount)) {
                is TokenAward.Granted -> MiniGameRewardResult(
                    requestedTokens = requestedAmount,
                    grantedTokens = award.tokens,
                    status = if (award.capped) MiniGameRewardStatus.PARTIAL else MiniGameRewardStatus.GRANTED
                )
                is TokenAward.CapReached -> MiniGameRewardResult(
                    requestedTokens = requestedAmount,
                    grantedTokens = 0,
                    status = MiniGameRewardStatus.DAILY_CAP
                )
                TokenAward.BalanceLimitReached -> MiniGameRewardResult(
                    requestedTokens = requestedAmount,
                    grantedTokens = 0,
                    status = MiniGameRewardStatus.BALANCE_LIMIT
                )
                TokenAward.InvalidAmount -> MiniGameRewardResult(
                    requestedTokens = requestedAmount,
                    grantedTokens = 0,
                    status = MiniGameRewardStatus.INVALID
                )
            }
            _miniGameReward.value = result
        }
    }

    fun clearMiniGameReward() {
        rewardJob?.cancel()
        rewardJob = null
        _miniGameReward.value = null
    }

    fun spinWheel() {
        viewModelScope.launch {
            when (val outcome = gameRepository.spinWheel(clock.todayEpochDay())) {
                is SpinOutcome.Granted -> {
                    nextSpinId += 1
                    _spinReward.value = SpinRewardUi(
                        id = nextSpinId,
                        segmentIndex = outcome.segmentIndex,
                        tokens = outcome.tokens
                    )
                    postMessage(GameMessage.SpinClaimed(tokens = outcome.tokens))
                }
                is SpinOutcome.AlreadySpun -> postMessage(GameMessage.SpinUnavailable)
                SpinOutcome.BalanceLimitReached -> postMessage(
                    GameMessage.PackPurchaseFailed(PackPurchaseFailure.BALANCE_FULL)
                )
                SpinOutcome.InvalidSegment -> Unit
            }
        }
    }

    fun unlockAchievement(achievement: Achievement) {
        viewModelScope.launch {
            if (gameRepository.unlockAchievement(achievement)) {
                postMessage(GameMessage.AchievementUnlocked(achievement))
            }
        }
    }

    fun feedZaki() {
        viewModelScope.launch {
            handleCareOutcome(gameRepository.applyCare(CareAction.FEED, selectedFoodId.value))
        }
    }

    fun playWithZaki() {
        viewModelScope.launch {
            handleCareOutcome(gameRepository.applyCare(CareAction.PLAY))
        }
    }

    fun restZaki() {
        viewModelScope.launch {
            handleCareOutcome(gameRepository.applyCare(CareAction.REST))
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            when (val outcome = gameRepository.claimDailyReward(clock.todayEpochDay())) {
                is DailyRewardOutcome.Claimed -> postMessage(
                    GameMessage.DailyClaimed(tokens = outcome.reward.tokens, day = outcome.reward.day)
                )
                is DailyRewardOutcome.AlreadyClaimed -> postMessage(
                    GameMessage.DailyAlreadyClaimed(streak = outcome.streak)
                )
            }
        }
    }

    fun purchaseItem(itemId: String) {
        viewModelScope.launch {
            when (val outcome = gameRepository.purchaseItem(itemId)) {
                is PurchaseItemOutcome.Purchased -> postMessage(
                    GameMessage.ItemPurchased(itemId = outcome.item.id, price = outcome.pricePaid)
                )
                is PurchaseItemOutcome.AlreadyOwned -> postMessage(
                    GameMessage.ItemPurchaseBlocked(
                        itemId = outcome.itemId,
                        reason = PurchaseBlockReason.ALREADY_OWNED,
                        shortfall = 0
                    )
                )
                is PurchaseItemOutcome.StageLocked -> postMessage(
                    GameMessage.ItemPurchaseBlocked(
                        itemId = outcome.itemId,
                        reason = PurchaseBlockReason.STAGE_LOCKED,
                        shortfall = 0
                    )
                )
                is PurchaseItemOutcome.InsufficientTokens -> postMessage(
                    GameMessage.ItemPurchaseBlocked(
                        itemId = outcome.itemId,
                        reason = PurchaseBlockReason.INSUFFICIENT_TOKENS,
                        shortfall = outcome.shortfall
                    )
                )
                is PurchaseItemOutcome.ItemNotFound -> postMessage(
                    GameMessage.ItemPurchaseBlocked(
                        itemId = outcome.itemId,
                        reason = PurchaseBlockReason.ITEM_NOT_FOUND,
                        shortfall = 0
                    )
                )
            }
        }
    }

    fun equipOutfit(itemId: String?) {
        viewModelScope.launch {
            handleEquipOutcome(gameRepository.equipOutfit(itemId))
        }
    }

    fun equipRoomTheme(itemId: String) {
        viewModelScope.launch {
            handleEquipOutcome(gameRepository.equipRoomTheme(itemId))
        }
    }

    fun purchaseTokenPack(packId: String) {
        if (isPurchasing.value) return
        val pack = ShopCatalog.tokenPackById(packId)
        if (pack == null) {
            postMessage(GameMessage.PackPurchaseFailed(PackPurchaseFailure.UNAVAILABLE))
        } else {
            launchPackPurchase(pack)
        }
    }

    private fun launchPackPurchase(pack: TokenPack) {
        viewModelScope.launch {
            isPurchasing.value = true
            try {
                when (val outcome = billingGateway.purchase(pack)) {
                    is PurchaseOutcome.Success -> handlePackCredit(gameRepository.creditTokenPack(pack.id))
                    PurchaseOutcome.Cancelled -> postMessage(
                        GameMessage.PackPurchaseFailed(PackPurchaseFailure.CANCELLED)
                    )
                    PurchaseOutcome.Pending -> postMessage(
                        GameMessage.PackPurchaseFailed(PackPurchaseFailure.PENDING)
                    )
                    is PurchaseOutcome.Unavailable -> postMessage(
                        GameMessage.PackPurchaseFailed(outcome.failure.toPackFailure())
                    )
                }
            } finally {
                isPurchasing.value = false
            }
        }
    }

    private fun postMessage(newMessage: GameMessage) {
        nextMessageId += 1
        message.value = GameMessageEvent(id = nextMessageId, message = newMessage)
    }

    private fun handleCareOutcome(outcome: CareOutcome) {
        when (outcome) {
            is CareOutcome.Applied -> postMessage(
                GameMessage.CareApplied(
                    action = outcome.action,
                    xpGained = outcome.xpGained,
                    grewUpTo = outcome.stageAfter.takeIf { outcome.grewUp },
                    foodId = outcome.foodId
                )
            )
            is CareOutcome.Blocked -> postMessage(
                GameMessage.CareBlocked(action = outcome.action, reason = outcome.reason)
            )
        }
    }

    private fun handleEquipOutcome(outcome: EquipOutcome) {
        when (outcome) {
            is EquipOutcome.Equipped -> postMessage(GameMessage.ItemEquipped(itemId = outcome.itemId))
            is EquipOutcome.NotOwned -> postMessage(
                GameMessage.EquipBlocked(itemId = outcome.itemId, reason = EquipBlockReason.NOT_OWNED)
            )
            is EquipOutcome.WrongCategory -> postMessage(
                GameMessage.EquipBlocked(itemId = outcome.itemId, reason = EquipBlockReason.WRONG_CATEGORY)
            )
            is EquipOutcome.ItemNotFound -> postMessage(
                GameMessage.EquipBlocked(itemId = outcome.itemId, reason = EquipBlockReason.ITEM_NOT_FOUND)
            )
        }
    }

    private fun handlePackCredit(outcome: TokenPackCreditOutcome) {
        when (outcome) {
            is TokenPackCreditOutcome.Granted -> postMessage(
                GameMessage.PackPurchased(
                    packId = outcome.pack.id,
                    tokens = outcome.pack.tokens,
                    preview = billingGateway.mode == BillingMode.PREVIEW
                )
            )
            is TokenPackCreditOutcome.PackNotFound -> postMessage(
                GameMessage.PackPurchaseFailed(PackPurchaseFailure.UNAVAILABLE)
            )
            is TokenPackCreditOutcome.BalanceLimitReached -> postMessage(
                GameMessage.PackPurchaseFailed(PackPurchaseFailure.BALANCE_FULL)
            )
        }
    }
}

private fun BillingFailure.toPackFailure(): PackPurchaseFailure = when (this) {
    BillingFailure.NOT_AVAILABLE -> PackPurchaseFailure.UNAVAILABLE
    BillingFailure.PRODUCT_NOT_FOUND -> PackPurchaseFailure.PRODUCT_NOT_FOUND
    BillingFailure.STORE_ERROR -> PackPurchaseFailure.STORE_ERROR
    BillingFailure.TIMEOUT -> PackPurchaseFailure.TIMEOUT
}
