package app.zaki.pet.feature.game.data

import androidx.room.withTransaction
import app.zaki.pet.feature.game.domain.Achievement
import app.zaki.pet.feature.game.domain.CareAction
import app.zaki.pet.feature.game.domain.CareBlockReason
import app.zaki.pet.feature.game.domain.CareOutcome
import app.zaki.pet.feature.game.domain.DailyRewardOutcome
import app.zaki.pet.feature.game.domain.DailyRewardRules
import app.zaki.pet.feature.game.domain.DailySpecialRules
import app.zaki.pet.feature.game.domain.EquipOutcome
import app.zaki.pet.feature.game.domain.GameClock
import app.zaki.pet.feature.game.domain.GameRepository
import app.zaki.pet.feature.game.domain.GameSnapshot
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.Pet
import app.zaki.pet.feature.game.domain.PetRules
import app.zaki.pet.feature.game.domain.PurchaseItemOutcome
import app.zaki.pet.feature.game.domain.ShopCatalog
import app.zaki.pet.feature.game.domain.ShopCategory
import app.zaki.pet.feature.game.domain.SpinOutcome
import app.zaki.pet.feature.game.domain.SpinWheelRules
import app.zaki.pet.feature.game.domain.TokenAward
import app.zaki.pet.feature.game.domain.TokenPackCreditOutcome
import app.zaki.pet.feature.game.domain.TokenRewardRules
import app.zaki.pet.feature.game.domain.TokenSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart

private const val EARNINGS_RETENTION_DAYS = 7L
private const val WEEK_STREAK_DAYS = 7

@Singleton
class RoomGameRepository @Inject constructor(
    private val database: GameDatabase,
    private val dao: GameDao,
    private val clock: GameClock
) : GameRepository {

    override val gameState: Flow<GameSnapshot> = combine(
        dao.observePet().onStart { ensureInitialPet() },
        dao.observeOwnedItems(),
        dao.observeAchievements()
    ) { entity, ownedItems, achievements ->
        val pet = entity?.toDomain() ?: Pet.initial(nowMillis = clock.nowMillis())
        GameSnapshot(
            pet = pet,
            tokens = entity?.tokens ?: 0,
            ownedItemIds = ShopCatalog.defaultOwnedIds + ownedItems.map { item -> item.itemId },
            lastDailyClaimEpochDay = entity?.lastDailyClaimEpochDay,
            dailyStreak = entity?.dailyStreak ?: 0,
            lastSpinEpochDay = entity?.lastSpinEpochDay,
            unlockedAchievementIds = achievements.map { achievement -> achievement.achievementId }.toSet()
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
            if (outcome.action == CareAction.FEED) {
                unlockInternal(Achievement.FIRST_FEAST, now)
            }
            if (outcome.stageAfter.isAtLeast(GrowthStage.KID)) {
                unlockInternal(Achievement.GROWN_UP, now)
            }
        }
        outcome
    }

    override suspend fun claimDailyReward(todayEpochDay: Long): DailyRewardOutcome = database.withTransaction {
        val now = clock.nowMillis()
        val entity = currentEntity(now)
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
            if (preview.nextStreak >= WEEK_STREAK_DAYS) {
                unlockInternal(Achievement.WEEK_STREAK, now)
            }
            DailyRewardOutcome.Claimed(reward = preview.reward, streak = preview.nextStreak)
        }
    }

    override suspend fun purchaseItem(itemId: String): PurchaseItemOutcome = database.withTransaction {
        val item = ShopCatalog.itemById(itemId)
            ?: return@withTransaction PurchaseItemOutcome.ItemNotFound(itemId)
        val now = clock.nowMillis()
        val entity = currentEntity(now)
        if (isOwned(item.id)) {
            return@withTransaction PurchaseItemOutcome.AlreadyOwned(item.id)
        }
        val stage = GrowthStage.forXp(entity.xp)
        if (!stage.isAtLeast(item.unlockStage)) {
            return@withTransaction PurchaseItemOutcome.StageLocked(item.id, item.unlockStage)
        }
        val price = DailySpecialRules.priceFor(item, clock.todayEpochDay())
        if (entity.tokens < price) {
            return@withTransaction PurchaseItemOutcome.InsufficientTokens(
                itemId = item.id,
                shortfall = price - entity.tokens
            )
        }
        val remaining = entity.tokens - price
        dao.upsertPet(entity.copy(tokens = remaining))
        dao.insertOwnedItem(OwnedItemEntity(itemId = item.id, ownedAtMillis = now))
        when (item.category) {
            ShopCategory.OUTFIT -> unlockInternal(Achievement.DRESS_UP, now)
            ShopCategory.ROOM -> unlockInternal(Achievement.ROOM_DESIGNER, now)
            ShopCategory.FOOD -> Unit
        }
        PurchaseItemOutcome.Purchased(item = item, remainingTokens = remaining, pricePaid = price)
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
        val now = clock.nowMillis()
        val today = clock.todayEpochDay()
        val entity = currentEntity(now)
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
                    if (source == TokenSource.MINI_GAME) {
                        unlockInternal(Achievement.TREAT_DASHER, now)
                    }
                    TokenAward.Granted(tokens = granted, capped = award.capped || granted < award.tokens)
                }
            }
            is TokenAward.CapReached,
            TokenAward.BalanceLimitReached,
            TokenAward.InvalidAmount -> award
        }
    }

    override suspend fun spinWheel(todayEpochDay: Long): SpinOutcome = database.withTransaction {
        val now = clock.nowMillis()
        val entity = currentEntity(now)
        val segmentIndex = Random.nextInt(SpinWheelRules.segmentCount())
        when (
            val outcome = SpinWheelRules.resolve(
                segmentIndex = segmentIndex,
                lastSpinEpochDay = entity.lastSpinEpochDay,
                todayEpochDay = todayEpochDay,
                currentBalance = entity.tokens
            )
        ) {
            is SpinOutcome.Granted -> {
                dao.upsertPet(
                    entity.copy(
                        tokens = outcome.balance,
                        lastSpinEpochDay = todayEpochDay
                    )
                )
                unlockInternal(Achievement.SPIN_WINNER, now)
                outcome
            }
            is SpinOutcome.AlreadySpun,
            SpinOutcome.BalanceLimitReached,
            SpinOutcome.InvalidSegment -> outcome
        }
    }

    override suspend fun unlockAchievement(achievement: Achievement): Boolean = database.withTransaction {
        unlockInternal(achievement, clock.nowMillis())
    }

    private suspend fun unlockInternal(achievement: Achievement, nowMillis: Long): Boolean =
        dao.insertAchievement(AchievementEntity(achievementId = achievement.id, unlockedAtMillis = nowMillis)) != -1L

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
