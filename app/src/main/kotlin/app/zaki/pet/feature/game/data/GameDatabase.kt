package app.zaki.pet.feature.game.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PetEntity::class,
        OwnedItemEntity::class,
        DailyEarningEntity::class,
        AchievementEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pet_state ADD COLUMN lastSpinEpochDay INTEGER")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS unlocked_achievements " +
                        "(achievementId TEXT NOT NULL, unlockedAtMillis INTEGER NOT NULL, PRIMARY KEY(achievementId))"
                )
            }
        }
    }
}
