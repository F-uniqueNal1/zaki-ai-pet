package app.zaki.pet.feature.game.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PetEntity::class, OwnedItemEntity::class, DailyEarningEntity::class],
    version = 1,
    exportSchema = true
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
}
