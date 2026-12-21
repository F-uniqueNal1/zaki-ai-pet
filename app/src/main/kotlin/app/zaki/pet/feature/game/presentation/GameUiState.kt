package app.zaki.pet.feature.game.presentation

import app.zaki.pet.feature.game.domain.Achievement
import app.zaki.pet.feature.game.domain.BillingMode
import app.zaki.pet.feature.game.domain.CareAction
import app.zaki.pet.feature.game.domain.CareBlockReason
import app.zaki.pet.feature.game.domain.DailyRewardRules
import app.zaki.pet.feature.game.domain.DailySpecial
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.Pet
import app.zaki.pet.feature.game.domain.ShopCatalog

data class DailyRewardUiState(val alreadyClaimed: Boolean, val day: Int, val tokens: Int, val streak: Int) {
    companion object {
        fun initial(): DailyRewardUiState {
            val reward = DailyRewardRules.rewardForStreak(1)
            return DailyRewardUiState(
                alreadyClaimed = false,
                day = reward.day,
                tokens = reward.tokens,
                streak = 1
            )
        }
    }
}

data class SpinRewardUi(val id: Long, val segmentIndex: Int, val tokens: Int)

enum class PurchaseBlockReason {
    ALREADY_OWNED,
    STAGE_LOCKED,
    INSUFFICIENT_TOKENS,
    ITEM_NOT_FOUND
}

enum class EquipBlockReason {
    NOT_OWNED,
    WRONG_CATEGORY,
    ITEM_NOT_FOUND
}

enum class PackPurchaseFailure {
    CANCELLED,
    PENDING,
    UNAVAILABLE,
    PRODUCT_NOT_FOUND,
    STORE_ERROR,
    TIMEOUT,
    BALANCE_FULL
}

sealed interface GameMessage {
    data class CareApplied(val action: CareAction, val xpGained: Int, val grewUpTo: GrowthStage?, val foodId: String?) :
        GameMessage

    data class CareBlocked(val action: CareAction, val reason: CareBlockReason) : GameMessage

    data class DailyClaimed(val tokens: Int, val day: Int) : GameMessage

    data class DailyAlreadyClaimed(val streak: Int) : GameMessage

    data class ItemPurchased(val itemId: String, val price: Int) : GameMessage

    data class ItemPurchaseBlocked(val itemId: String, val reason: PurchaseBlockReason, val shortfall: Int) :
        GameMessage

    data class ItemEquipped(val itemId: String?) : GameMessage

    data class EquipBlocked(val itemId: String, val reason: EquipBlockReason) : GameMessage

    data class PackPurchased(val packId: String, val tokens: Int, val preview: Boolean) : GameMessage

    data class PackPurchaseFailed(val failure: PackPurchaseFailure) : GameMessage

    data class SpinClaimed(val tokens: Int) : GameMessage

    data object SpinUnavailable : GameMessage

    data class AchievementUnlocked(val achievement: Achievement) : GameMessage
}

data class GameMessageEvent(val id: Long, val message: GameMessage)

enum class MiniGameRewardStatus {
    GRANTED,
    PARTIAL,
    DAILY_CAP,
    BALANCE_LIMIT,
    INVALID
}

data class MiniGameRewardResult(val requestedTokens: Int, val grantedTokens: Int, val status: MiniGameRewardStatus)

data class GameUiState(
    val isLoading: Boolean = true,
    val pet: Pet = Pet.initial(nowMillis = 0L),
    val stage: GrowthStage = GrowthStage.BABY,
    val xpProgress: Float = 0f,
    val nextStage: GrowthStage? = GrowthStage.KID,
    val xpRemainingInStage: Int? = GrowthStage.KID.minXp,
    val tokens: Int = 0,
    val ownedItemIds: Set<String> = ShopCatalog.defaultOwnedIds,
    val ownedFoodIds: List<String> = listOf(ShopCatalog.DEFAULT_FOOD_ID),
    val selectedFoodId: String = ShopCatalog.DEFAULT_FOOD_ID,
    val activeOutfitId: String? = null,
    val activeRoomThemeId: String = ShopCatalog.DEFAULT_ROOM_ID,
    val dailyReward: DailyRewardUiState = DailyRewardUiState.initial(),
    val dailySpecial: DailySpecial? = null,
    val spinAvailable: Boolean = true,
    val unlockedAchievementIds: Set<String> = emptySet(),
    val billingMode: BillingMode = BillingMode.PREVIEW,
    val message: GameMessageEvent? = null,
    val isPurchasing: Boolean = false
) {
    val ownsSelectedFood: Boolean
        get() = selectedFoodId in ownedItemIds

    fun owns(itemId: String): Boolean = itemId in ownedItemIds

    fun hasAchievement(achievement: Achievement): Boolean = achievement.id in unlockedAchievementIds
}
