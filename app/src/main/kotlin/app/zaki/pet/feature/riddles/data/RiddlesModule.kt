package app.zaki.pet.feature.riddles.data

import app.zaki.pet.feature.riddles.domain.RiddleProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RiddlesModule {

    @Binds
    @Singleton
    abstract fun bindRiddleProvider(provider: OnlineRiddleProvider): RiddleProvider
}
