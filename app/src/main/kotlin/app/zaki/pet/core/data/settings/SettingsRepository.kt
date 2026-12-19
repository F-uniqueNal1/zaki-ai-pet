package app.zaki.pet.core.data.settings

import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.core.model.PetPersonality
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setLanguage(language: AppLanguage)

    suspend fun setTheme(theme: ThemePreference)

    suspend fun setSoundEffectsEnabled(enabled: Boolean)

    suspend fun setHapticsEnabled(enabled: Boolean)

    suspend fun setPersonality(personality: PetPersonality)

    suspend fun setAiDisclosureAccepted(accepted: Boolean)

    suspend fun setSmartAiEnabled(enabled: Boolean)

    suspend fun setVoiceEffectsEnabled(enabled: Boolean)

    suspend fun setReplySpeechEnabled(enabled: Boolean)

    suspend fun setCustomAiWorkerUrl(url: String?)
}
