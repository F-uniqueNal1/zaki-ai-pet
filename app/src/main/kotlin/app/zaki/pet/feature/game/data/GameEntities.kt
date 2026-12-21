package app.zaki.pet.feature.game.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.zaki.pet.feature.game.domain.Pet
import app.zaki.pet.feature.game.domain.ShopCatalog

private const val SINGLETON_ROW_ID = 1

@Entity(tableName = "pet_state")
data class PetEntity(
    @PrimaryKey val id: Int = SINGLETON_ROW_ID,
    val xp: Int,
    val hunger: Int,
    val happiness: Int,
    val energy: Int,
    val tokens: Int,
    val activeOutfitId: String?,
    val activeRoomThemeId: String?,
    val lastUpdatedAtMillis: Long,
    val lastDailyClaimEpochDay: Long?,
    val dailyStreak: Int,
    val lastSpinEpochDay: Long? = null
) {
    fun toDomain(): Pet = Pet(
        xp = xp,
        hunger = hunger,
        happiness = happiness,
        energy = energy,
        activeOutfitId = activeOutfitId,
        activeRoomThemeId = activeRoomThemeId ?: ShopCatalog.DEFAULT_ROOM_ID,
        lastUpdatedAtMillis = lastUpdatedAtMillis
    )

    fun withPet(pet: Pet): PetEntity = copy(
        xp = pet.xp,
        hunger = pet.hunger,
        happiness = pet.happiness,
        energy = pet.energy,
        activeOutfitId = pet.activeOutfitId,
        activeRoomThemeId = pet.activeRoomThemeId,
        lastUpdatedAtMillis = pet.lastUpdatedAtMillis
    )

    companion object {
        fun fromPet(pet: Pet, tokens: Int = 0): PetEntity = PetEntity(
            xp = pet.xp,
            hunger = pet.hunger,
            happiness = pet.happiness,
            energy = pet.energy,
            tokens = tokens,
            activeOutfitId = pet.activeOutfitId,
            activeRoomThemeId = pet.activeRoomThemeId,
            lastUpdatedAtMillis = pet.lastUpdatedAtMillis,
            lastDailyClaimEpochDay = null,
            dailyStreak = 0,
            lastSpinEpochDay = null
        )
    }
}

@Entity(tableName = "owned_items")
data class OwnedItemEntity(@PrimaryKey val itemId: String, val ownedAtMillis: Long)

@Entity(tableName = "daily_earnings", primaryKeys = ["epochDay", "source"])
data class DailyEarningEntity(val epochDay: Long, val source: String, val amount: Int)

@Entity(tableName = "unlocked_achievements")
data class AchievementEntity(@PrimaryKey val achievementId: String, val unlockedAtMillis: Long)
