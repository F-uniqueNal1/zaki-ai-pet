package app.zaki.pet.feature.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.zaki.pet.core.data.settings.SettingsRepository
import app.zaki.pet.core.data.settings.ThemePreference
import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiChatRequest
import app.zaki.pet.feature.ai.AiGateway
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.ai.normalizeAiWorkerUrl
import app.zaki.pet.feature.game.domain.GrowthStage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val AI_WORKER_TEST_MESSAGE = "Say hello to a child in one short, cheerful sentence."

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val aiGateway: AiGateway
) : ViewModel() {

    private val _aiWorkerUrlUiState = MutableStateFlow(AiWorkerUrlUiState())
    val aiWorkerUrlUiState: StateFlow<AiWorkerUrlUiState> = _aiWorkerUrlUiState.asStateFlow()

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

    fun saveCustomAiWorkerUrl(rawUrl: String) {
        viewModelScope.launch {
            val trimmed = rawUrl.trim()
            val normalized = normalizeAiWorkerUrl(trimmed)
            if (trimmed.isNotEmpty() && normalized == null) {
                _aiWorkerUrlUiState.value = AiWorkerUrlUiState(status = AiWorkerUrlStatus.INVALID)
                return@launch
            }
            settingsRepository.setCustomAiWorkerUrl(normalized)
            _aiWorkerUrlUiState.value = AiWorkerUrlUiState(
                status = if (normalized == null) AiWorkerUrlStatus.RESET else AiWorkerUrlStatus.SAVED
            )
        }
    }

    fun resetCustomAiWorkerUrl() {
        saveCustomAiWorkerUrl("")
    }

    fun clearAiWorkerUrlStatus() {
        _aiWorkerUrlUiState.value = AiWorkerUrlUiState()
    }

    fun testCustomAiWorkerUrl(rawUrl: String) {
        viewModelScope.launch {
            val trimmed = rawUrl.trim()
            val normalized = normalizeAiWorkerUrl(trimmed)
            if (trimmed.isNotEmpty() && normalized == null) {
                _aiWorkerUrlUiState.value = AiWorkerUrlUiState(status = AiWorkerUrlStatus.INVALID)
                return@launch
            }
            settingsRepository.setCustomAiWorkerUrl(normalized)
            _aiWorkerUrlUiState.value = AiWorkerUrlUiState(status = AiWorkerUrlStatus.TESTING)
            val settings = settingsRepository.settings.first()
            val language = if (settings.language == AppLanguage.ARABIC) AiLanguage.AR else AiLanguage.EN
            val response = try {
                aiGateway.chat(
                    AiChatRequest(
                        message = AI_WORKER_TEST_MESSAGE,
                        language = language,
                        stage = GrowthStage.BABY,
                        personality = settings.personality
                    )
                )
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            }
            _aiWorkerUrlUiState.value = if (response == null) {
                AiWorkerUrlUiState(status = AiWorkerUrlStatus.FAILURE)
            } else {
                AiWorkerUrlUiState(
                    status = AiWorkerUrlStatus.SUCCESS,
                    provider = response.provider,
                    model = response.model
                )
            }
        }
    }
}
