package app.zaki.pet.feature.app

import app.zaki.pet.core.data.settings.SettingsRepository
import app.zaki.pet.core.data.settings.ThemePreference
import app.zaki.pet.core.data.settings.UserSettings
import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.core.model.PetPersonality
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeSettingsRepository
    private lateinit var viewModel: MainViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeSettingsRepository()
        viewModel = MainViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateStartsLoadingThenPublishesStoredSettings() = runTest(dispatcher) {
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isLoading)

        repository.publishStoredSettings()

        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(UserSettings(), state.settings)
    }

    @Test
    fun actionsPersistThroughRepositoryAndUpdateUiState() = runTest(dispatcher) {
        advanceUntilIdle()

        viewModel.setLanguage(AppLanguage.ARABIC)
        viewModel.setTheme(ThemePreference.DARK)
        viewModel.setSoundEffectsEnabled(false)
        viewModel.setHapticsEnabled(false)
        viewModel.setPersonality(PetPersonality.SERIOUS)
        advanceUntilIdle()

        val expected = UserSettings(
            language = AppLanguage.ARABIC,
            theme = ThemePreference.DARK,
            soundEffectsEnabled = false,
            hapticsEnabled = false,
            personality = PetPersonality.SERIOUS
        )
        assertEquals(expected, repository.current)
        assertEquals(expected, viewModel.uiState.value.settings)
    }

    @Test
    fun aiDisclosureChoicePersistsAcceptanceAndSmartPreference() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.publishStoredSettings()
        advanceUntilIdle()

        viewModel.acceptAiDisclosure(enableSmartAi = false)
        advanceUntilIdle()

        assertTrue(repository.current.aiDisclosureAccepted)
        assertFalse(repository.current.smartAiEnabled)
        assertFalse(repository.current.smartAiActive)

        viewModel.acceptAiDisclosure(enableSmartAi = true)
        viewModel.setVoiceEffectsEnabled(false)
        viewModel.setReplySpeechEnabled(false)
        viewModel.setSmartAiEnabled(false)
        advanceUntilIdle()

        assertTrue(repository.current.aiDisclosureAccepted)
        assertFalse(repository.current.smartAiEnabled)
        assertFalse(repository.current.smartAiActive)
        assertFalse(repository.current.voiceEffectsEnabled)
        assertFalse(repository.current.replySpeechEnabled)
    }

    @Test
    fun smartAiTogglePersistsWhenDisclosureAlreadyAccepted() = runTest(dispatcher) {
        advanceUntilIdle()
        repository.publishStoredSettings()
        advanceUntilIdle()

        viewModel.acceptAiDisclosure(enableSmartAi = true)
        advanceUntilIdle()
        assertTrue(repository.current.smartAiActive)

        viewModel.setSmartAiEnabled(false)
        advanceUntilIdle()
        assertFalse(repository.current.smartAiActive)

        viewModel.setSmartAiEnabled(true)
        advanceUntilIdle()
        assertTrue(repository.current.smartAiActive)
    }

    private class FakeSettingsRepository : SettingsRepository {
        private val state = MutableStateFlow<UserSettings?>(null)

        val current: UserSettings
            get() = state.value ?: UserSettings()

        override val settings: Flow<UserSettings> = state.filterNotNull()

        fun publishStoredSettings() {
            if (state.value == null) {
                state.value = UserSettings()
            }
        }

        override suspend fun setLanguage(language: AppLanguage) {
            state.update { current -> (current ?: UserSettings()).copy(language = language) }
        }

        override suspend fun setTheme(theme: ThemePreference) {
            state.update { current -> (current ?: UserSettings()).copy(theme = theme) }
        }

        override suspend fun setSoundEffectsEnabled(enabled: Boolean) {
            state.update { current -> (current ?: UserSettings()).copy(soundEffectsEnabled = enabled) }
        }

        override suspend fun setHapticsEnabled(enabled: Boolean) {
            state.update { current -> (current ?: UserSettings()).copy(hapticsEnabled = enabled) }
        }

        override suspend fun setPersonality(personality: PetPersonality) {
            state.update { current -> (current ?: UserSettings()).copy(personality = personality) }
        }

        override suspend fun setAiDisclosureAccepted(accepted: Boolean) {
            state.update { current -> (current ?: UserSettings()).copy(aiDisclosureAccepted = accepted) }
        }

        override suspend fun setSmartAiEnabled(enabled: Boolean) {
            state.update { current -> (current ?: UserSettings()).copy(smartAiEnabled = enabled) }
        }

        override suspend fun setVoiceEffectsEnabled(enabled: Boolean) {
            state.update { current -> (current ?: UserSettings()).copy(voiceEffectsEnabled = enabled) }
        }

        override suspend fun setReplySpeechEnabled(enabled: Boolean) {
            state.update { current -> (current ?: UserSettings()).copy(replySpeechEnabled = enabled) }
        }
    }
}
