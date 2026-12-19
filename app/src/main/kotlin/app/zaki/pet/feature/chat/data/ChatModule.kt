package app.zaki.pet.feature.chat.data

import android.content.Context
import androidx.room.Room
import app.zaki.pet.feature.chat.domain.ChatRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// The name matches the backup exclusion rules in res/xml/backup_rules.xml.
private const val CHAT_DATABASE_NAME = "zaki-ai.db"

@Module
@InstallIn(SingletonComponent::class)
abstract class ChatModule {

    @Binds
    @Singleton
    abstract fun bindChatRepository(repository: RoomChatRepository): ChatRepository

    companion object {
        @Provides
        @Singleton
        fun provideChatDatabase(@ApplicationContext context: Context): ChatDatabase =
            Room.databaseBuilder(context, ChatDatabase::class.java, CHAT_DATABASE_NAME).build()

        @Provides
        @Singleton
        fun provideChatDao(database: ChatDatabase): ChatDao = database.chatDao()
    }
}
