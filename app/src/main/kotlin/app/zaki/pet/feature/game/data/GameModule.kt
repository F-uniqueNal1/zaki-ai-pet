package app.zaki.pet.feature.game.data

import android.content.Context
import androidx.room.Room
import app.zaki.pet.BuildConfig
import app.zaki.pet.feature.game.data.billing.PlayBillingGateway
import app.zaki.pet.feature.game.data.billing.PreviewBillingGateway
import app.zaki.pet.feature.game.domain.BillingGateway
import app.zaki.pet.feature.game.domain.GameClock
import app.zaki.pet.feature.game.domain.GameRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton

private const val GAME_DATABASE_NAME = "zaki_game.db"

@Module
@InstallIn(SingletonComponent::class)
abstract class GameModule {

    @Binds
    @Singleton
    abstract fun bindGameRepository(repository: RoomGameRepository): GameRepository

    @Binds
    @Singleton
    abstract fun bindGameClock(clock: SystemGameClock): GameClock

    companion object {
        @Provides
        @Singleton
        fun provideGameDatabase(@ApplicationContext context: Context): GameDatabase =
            Room.databaseBuilder(context, GameDatabase::class.java, GAME_DATABASE_NAME)
                .addMigrations(GameDatabase.MIGRATION_1_2)
                .build()

        @Provides
        @Singleton
        fun provideGameDao(database: GameDatabase): GameDao = database.gameDao()

        @Provides
        @Singleton
        fun provideBillingGateway(
            previewBillingGateway: PreviewBillingGateway,
            playBillingGateway: Provider<PlayBillingGateway>
        ): BillingGateway = if (BuildConfig.ENABLE_PLAY_BILLING) {
            playBillingGateway.get()
        } else {
            previewBillingGateway
        }
    }
}
