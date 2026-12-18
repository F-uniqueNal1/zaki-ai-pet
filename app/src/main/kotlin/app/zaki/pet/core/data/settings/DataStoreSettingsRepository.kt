package app.zaki.pet.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import app.zaki.pet.core.i18n.AppLanguage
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
                hapticsEnabled = preferences[Keys.HAPTICS] ?: true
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

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
    }
}
