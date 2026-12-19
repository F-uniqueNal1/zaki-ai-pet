package app.zaki.pet.feature.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.zaki.pet.core.data.settings.SettingsRepository
import app.zaki.pet.core.data.settings.ThemePreference
import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.core.model.PetPersonality
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class MainViewModel @Inject constructor(private val settingsRepository: SettingsRepository) : ViewModel() {

    val uiState: StateFlow<MainUiState> = settingsRepository.settings
        .map { settings -> MainUiState(settings = settings, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MainUiState()
        )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsRepository.setLanguage(language) }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEffectsEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHapticsEnabled(enabled) }
    }

    fun setPersonality(personality: PetPersonality) {
        viewModelScope.launch { settingsRepository.setPersonality(personality) }
    }

    fun acceptAiDisclosure(enableSmartAi: Boolean) {
        viewModelScope.launch {
            settingsRepository.setSmartAiEnabled(enableSmartAi)
            settingsRepository.setAiDisclosureAccepted(true)
        }
    }

    fun setSmartAiEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSmartAiEnabled(enabled) }
    }

    fun setVoiceEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setVoiceEffectsEnabled(enabled) }
    }

    fun setReplySpeechEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setReplySpeechEnabled(enabled) }
    }
}
