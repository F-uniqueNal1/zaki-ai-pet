package app.zaki.pet.feature.game.data

import androidx.room.withTransaction
import app.zaki.pet.feature.game.domain.CareAction
import app.zaki.pet.feature.game.domain.CareBlockReason
import app.zaki.pet.feature.game.domain.CareOutcome
import app.zaki.pet.feature.game.domain.DailyRewardOutcome
import app.zaki.pet.feature.game.domain.DailyRewardRules
import app.zaki.pet.feature.game.domain.EquipOutcome
import app.zaki.pet.feature.game.domain.GameClock
import app.zaki.pet.feature.game.domain.GameRepository
import app.zaki.pet.feature.game.domain.GameSnapshot
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.Pet
import app.zaki.pet.feature.game.domain.PetRules
import app.zaki.pet.feature.game.domain.PurchaseItemOutcome
import app.zaki.pet.feature.game.domain.ShopCatalog
import app.zaki.pet.feature.game.domain.TokenAward
import app.zaki.pet.feature.game.domain.TokenPackCreditOutcome
import app.zaki.pet.feature.game.domain.TokenRewardRules
import app.zaki.pet.feature.game.domain.TokenSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart

private const val EARNINGS_RETENTION_DAYS = 7L

@Singleton
class RoomGameRepository @Inject constructor(
    private val database: GameDatabase,
    private val dao: GameDao,
    private val clock: GameClock
) : GameRepository {

    override val gameState: Flow<GameSnapshot> = combine(
        dao.observePet().onStart { ensureInitialPet() },
        dao.observeOwnedItems()
    ) { entity, ownedItems ->
        val pet = entity?.toDomain() ?: Pet.initial(nowMillis = clock.nowMillis())
        GameSnapshot(
            pet = pet,
            tokens = entity?.tokens ?: 0,
            ownedItemIds = ShopCatalog.defaultOwnedIds + ownedItems.map { item -> item.itemId },
            lastDailyClaimEpochDay = entity?.lastDailyClaimEpochDay,
            dailyStreak = entity?.dailyStreak ?: 0
        )
    }.distinctUntilChanged()

    override suspend fun applyCare(action: CareAction, foodId: String?): CareOutcome = database.withTransaction {
        val now = clock.nowMillis()
        val entity = currentEntity(now)
        val pet = entity.toDomain()
        val outcome = when (action) {
            CareAction.FEED -> feedPet(pet = pet, foodId = foodId, nowMillis = now)
            CareAction.PLAY -> PetRules.play(pet = pet, nowMillis = now)
            CareAction.REST -> PetRules.rest(pet = pet, nowMillis = now)
        }
        if (outcome is CareOutcome.Applied) {
            dao.upsertPet(entity.withPet(outcome.pet))
        }
        outcome
    }

    override suspend fun claimDailyReward(todayEpochDay: Long): DailyRewardOutcome = database.withTransaction {
        val entity = currentEntity(clock.nowMillis())
        val preview = DailyRewardRules.preview(
            lastClaimEpochDay = entity.lastDailyClaimEpochDay,
            previousStreak = entity.dailyStreak,
            todayEpochDay = todayEpochDay
        )
        if (preview.alreadyClaimed) {
            DailyRewardOutcome.AlreadyClaimed(streak = preview.nextStreak)
        } else {
            val newBalance = (entity.tokens + preview.reward.tokens)
                .coerceAtMost(TokenRewardRules.MAX_TOKEN_BALANCE)
            dao.upsertPet(
                entity.copy(
                    tokens = newBalance,
                    lastDailyClaimEpochDay = todayEpochDay,
                    dailyStreak = preview.nextStreak
                )
            )
            DailyRewardOutcome.Claimed(reward = preview.reward, streak = preview.nextStreak)
        }
    }

    override suspend fun purchaseItem(itemId: String): PurchaseItemOutcome = database.withTransaction {
        val item = ShopCatalog.itemById(itemId)
            ?: return@withTransaction PurchaseItemOutcome.ItemNotFound(itemId)
        val entity = currentEntity(clock.nowMillis())
        if (isOwned(item.id)) {
            return@withTransaction PurchaseItemOutcome.AlreadyOwned(item.id)
        }
        val stage = GrowthStage.forXp(entity.xp)
        if (!stage.isAtLeast(item.unlockStage)) {
            return@withTransaction PurchaseItemOutcome.StageLocked(item.id, item.unlockStage)
        }
        if (entity.tokens < item.price) {
            return@withTransaction PurchaseItemOutcome.InsufficientTokens(
                itemId = item.id,
                shortfall = item.price - entity.tokens
            )
        }
        val remaining = entity.tokens - item.price
        dao.upsertPet(entity.copy(tokens = remaining))
        dao.insertOwnedItem(OwnedItemEntity(itemId = item.id, ownedAtMillis = clock.nowMillis()))
        PurchaseItemOutcome.Purchased(item = item, remainingTokens = remaining)
    }

    override suspend fun equipOutfit(itemId: String?): EquipOutcome = database.withTransaction {
        val entity = currentEntity(clock.nowMillis())
        if (itemId == null) {
            dao.upsertPet(entity.copy(activeOutfitId = null))
            return@withTransaction EquipOutcome.Equipped(itemId = null)
        }
        val outfit = ShopCatalog.outfitById(itemId)
        val existing = ShopCatalog.itemById(itemId)
        if (outfit == null) {
            return@withTransaction if (existing == null) {
                EquipOutcome.ItemNotFound(itemId)
            } else {
                EquipOutcome.WrongCategory(itemId)
            }
        }
        if (!isOwned(outfit.id)) {
            return@withTransaction EquipOutcome.NotOwned(itemId)
        }
        dao.upsertPet(entity.copy(activeOutfitId = outfit.id))
        EquipOutcome.Equipped(itemId = outfit.id)
    }

    override suspend fun equipRoomTheme(itemId: String): EquipOutcome = database.withTransaction {
        val entity = currentEntity(clock.nowMillis())
        val room = ShopCatalog.roomById(itemId)
        val existing = ShopCatalog.itemById(itemId)
        if (room == null) {
            return@withTransaction if (existing == null) {
                EquipOutcome.ItemNotFound(itemId)
            } else {
                EquipOutcome.WrongCategory(itemId)
            }
        }
        if (!isOwned(room.id)) {
            return@withTransaction EquipOutcome.NotOwned(itemId)
        }
        dao.upsertPet(entity.copy(activeRoomThemeId = room.id))
        EquipOutcome.Equipped(itemId = room.id)
    }

    override suspend fun creditTokenPack(packId: String): TokenPackCreditOutcome = database.withTransaction {
        val pack = ShopCatalog.tokenPackById(packId)
            ?: return@withTransaction TokenPackCreditOutcome.PackNotFound(packId)
        val entity = currentEntity(clock.nowMillis())
        if (entity.tokens > TokenRewardRules.MAX_TOKEN_BALANCE - pack.tokens) {
            return@withTransaction TokenPackCreditOutcome.BalanceLimitReached(
                maxTokens = TokenRewardRules.MAX_TOKEN_BALANCE
            )
        }
        val balance = entity.tokens + pack.tokens
        dao.upsertPet(entity.copy(tokens = balance))
        TokenPackCreditOutcome.Granted(pack = pack, balance = balance)
    }

    override suspend fun earnTokens(source: TokenSource, requestedAmount: Int): TokenAward = database.withTransaction {
        val today = clock.todayEpochDay()
        val entity = currentEntity(clock.nowMillis())
        val earnedToday = dao.getDailyEarning(today, source.name)?.amount ?: 0
        when (val award = TokenRewardRules.award(source, requestedAmount, earnedToday)) {
            is TokenAward.Granted -> {
                val room = (TokenRewardRules.MAX_TOKEN_BALANCE - entity.tokens).coerceAtLeast(0)
                if (room == 0) {
                    TokenAward.BalanceLimitReached
                } else {
                    val granted = award.tokens.coerceAtMost(room)
                    dao.upsertPet(entity.copy(tokens = entity.tokens + granted))
                    dao.upsertDailyEarning(
                        DailyEarningEntity(
                            epochDay = today,
                            source = source.name,
                            amount = earnedToday + granted
                        )
                    )
                    dao.pruneDailyEarnings(beforeEpochDay = today - EARNINGS_RETENTION_DAYS)
                    TokenAward.Granted(tokens = granted, capped = award.capped || granted < award.tokens)
                }
            }
            is TokenAward.CapReached,
            TokenAward.BalanceLimitReached,
            TokenAward.InvalidAmount -> award
        }
    }

    private suspend fun ensureInitialPet() {
        dao.insertPetIfAbsent(PetEntity.fromPet(Pet.initial(nowMillis = clock.nowMillis())))
    }

    private suspend fun currentEntity(nowMillis: Long): PetEntity =
        dao.getPet() ?: PetEntity.fromPet(Pet.initial(nowMillis = nowMillis))

    private suspend fun feedPet(pet: Pet, foodId: String?, nowMillis: Long): CareOutcome {
        val resolvedId = foodId ?: ShopCatalog.DEFAULT_FOOD_ID
        val food = ShopCatalog.foodById(resolvedId)
        return when {
            food == null -> CareOutcome.Blocked(CareAction.FEED, CareBlockReason.UNKNOWN_FOOD)
            !isOwned(resolvedId) -> CareOutcome.Blocked(CareAction.FEED, CareBlockReason.FOOD_NOT_OWNED)
            !pet.stage.isAtLeast(food.unlockStage) ->
                CareOutcome.Blocked(CareAction.FEED, CareBlockReason.STAGE_LOCKED)
            else -> PetRules.feed(pet = pet, food = food, nowMillis = nowMillis)
        }
    }

    private suspend fun isOwned(itemId: String): Boolean =
        itemId in ShopCatalog.defaultOwnedIds || dao.getOwnedItem(itemId) != null
}
