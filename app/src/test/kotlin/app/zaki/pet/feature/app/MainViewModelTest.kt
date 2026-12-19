package app.zaki.pet.feature.app

import app.zaki.pet.core.data.settings.SettingsRepository
import app.zaki.pet.core.data.settings.ThemePreference
import app.zaki.pet.core.data.settings.UserSettings
import app.zaki.pet.core.i18n.AppLanguage
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiChatRequest
import app.zaki.pet.feature.ai.AiChatResponse
import app.zaki.pet.feature.ai.AiGateway
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.ai.AiStoryRequest
import app.zaki.pet.feature.ai.AiStoryResponse
import app.zaki.pet.feature.game.domain.GrowthStage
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
    private lateinit var aiGateway: FakeAiGateway
    private lateinit var viewModel: MainViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeSettingsRepository()
        aiGateway = FakeAiGateway()
        viewModel = MainViewModel(repository, aiGateway)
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

    @Test
    fun savingWorkerUrlNormalizesBeforePersistingAndResetRestoresDefault() = runTest(dispatcher) {
        advanceUntilIdle()
        assertEquals(AiWorkerUrlStatus.IDLE, viewModel.aiWorkerUrlUiState.value.status)

        viewModel.saveCustomAiWorkerUrl("  Worker.Example.Dev/  ")
        advanceUntilIdle()

        assertEquals("https://worker.example.dev", repository.current.customAiWorkerUrl)
        assertEquals(AiWorkerUrlStatus.SAVED, viewModel.aiWorkerUrlUiState.value.status)

        viewModel.resetCustomAiWorkerUrl()
        advanceUntilIdle()

        assertEquals(null, repository.current.customAiWorkerUrl)
        assertEquals(AiWorkerUrlStatus.RESET, viewModel.aiWorkerUrlUiState.value.status)

        viewModel.clearAiWorkerUrlStatus()
        assertEquals(AiWorkerUrlStatus.IDLE, viewModel.aiWorkerUrlUiState.value.status)
    }

    @Test
    fun invalidWorkerUrlShowsErrorWithoutReplacingStoredUrl() = runTest(dispatcher) {
        advanceUntilIdle()
        viewModel.saveCustomAiWorkerUrl("https://good.workers.dev")
        advanceUntilIdle()

        viewModel.saveCustomAiWorkerUrl("http://insecure.workers.dev")
        advanceUntilIdle()

        assertEquals(AiWorkerUrlStatus.INVALID, viewModel.aiWorkerUrlUiState.value.status)
        assertEquals("https://good.workers.dev", repository.current.customAiWorkerUrl)

        viewModel.testCustomAiWorkerUrl("https://bad path.workers.dev")
        advanceUntilIdle()

        assertEquals(AiWorkerUrlStatus.INVALID, viewModel.aiWorkerUrlUiState.value.status)
        assertTrue(aiGateway.chatRequests.isEmpty())
    }

    @Test
    fun testingWorkerUrlPersistsItAndShowsProviderAndModelOnSuccess() = runTest(dispatcher) {
        repository.publishStoredSettings()
        viewModel.setLanguage(AppLanguage.ARABIC)
        advanceUntilIdle()
        aiGateway.chatResponse = AiChatResponse(
            reply = "مرحبا!",
            provider = "groq",
            model = "llama-3"
        )

        viewModel.testCustomAiWorkerUrl("Worker.Example.Dev/")
        advanceUntilIdle()

        assertEquals("https://worker.example.dev", repository.current.customAiWorkerUrl)
        val request = aiGateway.chatRequests.single()
        assertTrue(request.message.isNotBlank())
        assertEquals(AiLanguage.AR, request.language)
        assertEquals(GrowthStage.BABY, request.stage)
        assertEquals(PetPersonality.FUNNY, request.personality)
        val state = viewModel.aiWorkerUrlUiState.value
        assertEquals(AiWorkerUrlStatus.SUCCESS, state.status)
        assertEquals("groq", state.provider)
        assertEquals("llama-3", state.model)
    }

    @Test
    fun failedWorkerUrlTestShowsFailureAndKeepsClassicFallbackSafe() = runTest(dispatcher) {
        repository.publishStoredSettings()
        advanceUntilIdle()
        aiGateway.chatResponse = null

        viewModel.testCustomAiWorkerUrl("https://worker.example.dev")
        advanceUntilIdle()

        assertEquals("https://worker.example.dev", repository.current.customAiWorkerUrl)
        assertEquals(1, aiGateway.chatRequests.size)
        val state = viewModel.aiWorkerUrlUiState.value
        assertEquals(AiWorkerUrlStatus.FAILURE, state.status)
        assertEquals("", state.provider)
        assertEquals("", state.model)
    }

    private class FakeAiGateway : AiGateway {
        var chatResponse: AiChatResponse? = null
        val chatRequests = mutableListOf<AiChatRequest>()

        override suspend fun chat(request: AiChatRequest): AiChatResponse? {
            chatRequests += request
            return chatResponse
        }

        override suspend fun story(request: AiStoryRequest): AiStoryResponse? = null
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

        override suspend fun setCustomAiWorkerUrl(url: String?) {
            state.update { current -> (current ?: UserSettings()).copy(customAiWorkerUrl = url) }
        }
    }
}
