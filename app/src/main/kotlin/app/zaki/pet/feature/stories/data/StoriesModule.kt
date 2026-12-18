package app.zaki.pet.feature.stories.data

import app.zaki.pet.feature.stories.domain.StoryProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StoriesModule {

    @Binds
    @Singleton
    abstract fun bindStoryProvider(provider: OfflineStoryProvider): StoryProvider
}
