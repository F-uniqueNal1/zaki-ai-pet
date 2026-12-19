package app.zaki.pet.feature.ai

import android.content.Context
import app.zaki.pet.BuildConfig
import app.zaki.pet.core.data.settings.SettingsRepository
import app.zaki.pet.core.i18n.AppLanguage
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

interface AiPolicy {
    suspend fun smartAiActive(): Boolean

    suspend fun language(): AiLanguage
}

@Singleton
class DeviceAiPolicy @Inject constructor(
    private val settingsRepository: SettingsRepository,
    @ApplicationContext private val context: Context
) : AiPolicy {

    override suspend fun smartAiActive(): Boolean = settingsRepository.settings.first().smartAiActive

    override suspend fun language(): AiLanguage {
        val language = settingsRepository.settings.first().language
        return when (language) {
            AppLanguage.ARABIC -> AiLanguage.AR
            AppLanguage.ENGLISH -> AiLanguage.EN
            AppLanguage.SYSTEM -> {
                val locales = context.resources.configuration.locales
                val isArabic = !locales.isEmpty && locales[0].language == ARABIC_LANGUAGE_CODE
                if (isArabic) AiLanguage.AR else AiLanguage.EN
            }
        }
    }

    private companion object {
        const val ARABIC_LANGUAGE_CODE = "ar"
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AiModule {

    @Binds
    @Singleton
    abstract fun bindAiPolicy(policy: DeviceAiPolicy): AiPolicy

    companion object {
        @Provides
        @Singleton
        fun provideAiHttpTransport(): AiHttpTransport = HttpUrlConnectionTransport()

        @Provides
        @Singleton
        fun provideAiGateway(transport: AiHttpTransport, settingsRepository: SettingsRepository): AiGateway =
            WorkerAiGateway(
                transport = transport,
                baseUrlProvider = {
                    val customUrl = settingsRepository.settings.first().customAiWorkerUrl
                    customUrl ?: BuildConfig.AI_WORKER_BASE_URL
                }
            )
    }
}
