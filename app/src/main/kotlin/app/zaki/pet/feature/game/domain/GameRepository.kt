package app.zaki.pet.feature.game.domain

import kotlinx.coroutines.flow.Flow

data class GameSnapshot(
    val pet: Pet,
    val tokens: Int,
    val ownedItemIds: Set<String>,
    val lastDailyClaimEpochDay: Long?,
    val dailyStreak: Int,
    val lastSpinEpochDay: Long? = null,
    val unlockedAchievementIds: Set<String> = emptySet()
) {
    val stage: GrowthStage
        get() = pet.stage

    val ownedFoods: List<FoodItem>
        get() = ShopCatalog.foods.filter { food -> owns(food.id) }

    val activeOutfit: OutfitItem?
        get() = ShopCatalog.outfits.firstOrNull { outfit -> outfit.id == pet.activeOutfitId }

    val activeRoom: RoomThemeItem
        get() = ShopCatalog.roomById(pet.activeRoomThemeId)
            ?: ShopCatalog.rooms.first { room -> room.id == ShopCatalog.DEFAULT_ROOM_ID }

    fun owns(itemId: String): Boolean = itemId in ownedItemIds

    fun hasAchievement(achievement: Achievement): Boolean = achievement.id in unlockedAchievementIds
}

sealed interface PurchaseItemOutcome {
    data class Purchased(val item: ShopItem, val remainingTokens: Int, val pricePaid: Int = item.price) :
        PurchaseItemOutcome
    data class AlreadyOwned(val itemId: String) : PurchaseItemOutcome
    data class StageLocked(val itemId: String, val requiredStage: GrowthStage) : PurchaseItemOutcome
    data class InsufficientTokens(val itemId: String, val shortfall: Int) : PurchaseItemOutcome
    data class ItemNotFound(val itemId: String) : PurchaseItemOutcome
}

sealed interface EquipOutcome {
    data class Equipped(val itemId: String?) : EquipOutcome
    data class NotOwned(val itemId: String) : EquipOutcome
    data class WrongCategory(val itemId: String) : EquipOutcome
    data class ItemNotFound(val itemId: String) : EquipOutcome
}

sealed interface TokenPackCreditOutcome {
    data class Granted(val pack: TokenPack, val balance: Int) : TokenPackCreditOutcome
    data class PackNotFound(val packId: String) : TokenPackCreditOutcome
    data class BalanceLimitReached(val maxTokens: Int) : TokenPackCreditOutcome
}

interface GameRepository {
    val gameState: Flow<GameSnapshot>

    suspend fun applyCare(action: CareAction, foodId: String? = null): CareOutcome

    suspend fun claimDailyReward(todayEpochDay: Long): DailyRewardOutcome

    suspend fun purchaseItem(itemId: String): PurchaseItemOutcome

    suspend fun equipOutfit(itemId: String?): EquipOutcome

    suspend fun equipRoomTheme(itemId: String): EquipOutcome

    suspend fun creditTokenPack(packId: String): TokenPackCreditOutcome

    suspend fun earnTokens(source: TokenSource, requestedAmount: Int): TokenAward

    suspend fun spinWheel(todayEpochDay: Long): SpinOutcome = SpinOutcome.AlreadySpun(
        nextSpinEpochDay = todayEpochDay + 1
    )

    suspend fun unlockAchievement(achievement: Achievement): Boolean = false
}
