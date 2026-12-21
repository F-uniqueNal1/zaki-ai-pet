package app.zaki.pet.feature.game.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Suppress("TooManyFunctions")
@Dao
interface GameDao {
    @Query("SELECT * FROM pet_state WHERE id = 1")
    fun observePet(): Flow<PetEntity?>

    @Query("SELECT * FROM owned_items ORDER BY ownedAtMillis ASC")
    fun observeOwnedItems(): Flow<List<OwnedItemEntity>>

    @Query("SELECT * FROM unlocked_achievements ORDER BY unlockedAtMillis ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM pet_state WHERE id = 1")
    suspend fun getPet(): PetEntity?

    @Query("SELECT * FROM owned_items WHERE itemId = :itemId")
    suspend fun getOwnedItem(itemId: String): OwnedItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPet(pet: PetEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPetIfAbsent(pet: PetEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOwnedItem(item: OwnedItemEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: AchievementEntity): Long

    @Query("SELECT * FROM daily_earnings WHERE epochDay = :epochDay AND source = :source")
    suspend fun getDailyEarning(epochDay: Long, source: String): DailyEarningEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyEarning(earning: DailyEarningEntity)

    @Query("DELETE FROM daily_earnings WHERE epochDay < :beforeEpochDay")
    suspend fun pruneDailyEarnings(beforeEpochDay: Long)
}
