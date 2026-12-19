package app.zaki.pet.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.core.model.PetPersonality
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

@Singleton
class DataStoreSettingsRepository @Inject constructor(private val dataStore: DataStore<Preferences>) :
    SettingsRepository {

    override val settings: Flow<UserSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            UserSettings(
                language = AppLanguage.fromStored(preferences[Keys.LANGUAGE]),
                theme = ThemePreference.fromStored(preferences[Keys.THEME]),
                soundEffectsEnabled = preferences[Keys.SOUND_EFFECTS] ?: true,
                hapticsEnabled = preferences[Keys.HAPTICS] ?: true,
                personality = PetPersonality.fromStored(preferences[Keys.PERSONALITY]),
                aiDisclosureAccepted = preferences[Keys.AI_DISCLOSURE_ACCEPTED] ?: false,
                smartAiEnabled = preferences[Keys.SMART_AI_ENABLED] ?: true,
                voiceEffectsEnabled = preferences[Keys.VOICE_EFFECTS_ENABLED] ?: true,
                replySpeechEnabled = preferences[Keys.REPLY_SPEECH_ENABLED] ?: true,
                customAiWorkerUrl = preferences[Keys.CUSTOM_AI_WORKER_URL]?.takeIf { url -> url.isNotBlank() }
            )
        }

    override suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { preferences ->
            preferences[Keys.LANGUAGE] = language.storageValue
        }
    }

    override suspend fun setTheme(theme: ThemePreference) {
        dataStore.edit { preferences ->
            preferences[Keys.THEME] = theme.storageValue
        }
    }

    override suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.SOUND_EFFECTS] = enabled
        }
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.HAPTICS] = enabled
        }
    }

    override suspend fun setPersonality(personality: PetPersonality) {
        dataStore.edit { preferences ->
            preferences[Keys.PERSONALITY] = personality.storageValue
        }
    }

    override suspend fun setAiDisclosureAccepted(accepted: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.AI_DISCLOSURE_ACCEPTED] = accepted
        }
    }

    override suspend fun setSmartAiEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.SMART_AI_ENABLED] = enabled
        }
    }

    override suspend fun setVoiceEffectsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.VOICE_EFFECTS_ENABLED] = enabled
        }
    }

    override suspend fun setReplySpeechEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.REPLY_SPEECH_ENABLED] = enabled
        }
    }

    override suspend fun setCustomAiWorkerUrl(url: String?) {
        dataStore.edit { preferences ->
            if (url.isNullOrBlank()) {
                preferences.remove(Keys.CUSTOM_AI_WORKER_URL)
            } else {
                preferences[Keys.CUSTOM_AI_WORKER_URL] = url.trim()
            }
        }
    }

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val PERSONALITY = stringPreferencesKey("personality")
        val AI_DISCLOSURE_ACCEPTED = booleanPreferencesKey("ai_disclosure_accepted")
        val SMART_AI_ENABLED = booleanPreferencesKey("smart_ai_enabled")
        val VOICE_EFFECTS_ENABLED = booleanPreferencesKey("voice_effects_enabled")
        val REPLY_SPEECH_ENABLED = booleanPreferencesKey("reply_speech_enabled")
        val CUSTOM_AI_WORKER_URL = stringPreferencesKey("custom_ai_worker_url")
    }
}
