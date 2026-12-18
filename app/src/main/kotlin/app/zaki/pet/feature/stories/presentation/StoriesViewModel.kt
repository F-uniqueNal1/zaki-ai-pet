package app.zaki.pet.feature.stories.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.stories.domain.Joke
import app.zaki.pet.feature.stories.domain.JokeRequest
import app.zaki.pet.feature.stories.domain.Story
import app.zaki.pet.feature.stories.domain.StoryCue
import app.zaki.pet.feature.stories.domain.StoryProvider
import app.zaki.pet.feature.stories.domain.StoryRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class StoryPlayerMode {
    STORY,
    JOKE
}

data class StoryPlayerUiState(
    val isOpen: Boolean = false,
    val mode: StoryPlayerMode = StoryPlayerMode.STORY,
    val stage: GrowthStage = GrowthStage.BABY,
    val personality: PetPersonality = PetPersonality.FUNNY,
    val story: Story? = null,
    val joke: Joke? = null,
    val pageIndex: Int = 0,
    val isLoading: Boolean = false
) {
    val pageCount: Int
        get() = story?.pageCount ?: 0

    val currentCue: StoryCue
        get() = when (mode) {
            StoryPlayerMode.STORY -> story?.cueAt(pageIndex) ?: StoryCue.CALM
            StoryPlayerMode.JOKE -> joke?.cue ?: StoryCue.GIGGLY
        }
}

@HiltViewModel
class StoriesViewModel @Inject constructor(private val storyProvider: StoryProvider) : ViewModel() {

    private val _uiState = MutableStateFlow(StoryPlayerUiState())
    val uiState: StateFlow<StoryPlayerUiState> = _uiState.asStateFlow()

    private val seenStoryIds = mutableSetOf<String>()
    private val seenJokeIds = mutableSetOf<String>()
    private var loadJob: Job? = null

    fun openStory(stage: GrowthStage, personality: PetPersonality) {
        loadStory(stage = stage, personality = personality)
    }

    fun openJoke(stage: GrowthStage, personality: PetPersonality) {
        loadJoke(stage = stage, personality = personality)
    }

    fun nextStory() {
        val state = _uiState.value
        if (!state.isOpen || state.mode != StoryPlayerMode.STORY) return
        loadStory(stage = state.stage, personality = state.personality)
    }

    fun nextJoke() {
        val state = _uiState.value
        if (!state.isOpen || state.mode != StoryPlayerMode.JOKE) return
        loadJoke(stage = state.stage, personality = state.personality)
    }

    fun nextPage() {
        val state = _uiState.value
        val story = state.story ?: return
        if (state.mode != StoryPlayerMode.STORY) return
        if (state.pageIndex < story.pageCount - 1) {
            _uiState.value = state.copy(pageIndex = state.pageIndex + 1)
        }
    }

    fun replay() {
        val state = _uiState.value
        if (!state.isOpen || state.mode != StoryPlayerMode.STORY) return
        if (state.pageIndex != 0) {
            _uiState.value = state.copy(pageIndex = 0)
        }
    }

    fun close() {
        loadJob?.cancel()
        loadJob = null
        _uiState.value = StoryPlayerUiState()
    }

    private fun loadStory(stage: GrowthStage, personality: PetPersonality) {
        loadJob?.cancel()
        _uiState.value = StoryPlayerUiState(
            isOpen = true,
            mode = StoryPlayerMode.STORY,
            stage = stage,
            personality = personality,
            isLoading = true
        )
        loadJob = viewModelScope.launch {
            val request = StoryRequest(
                stage = stage,
                personality = personality,
                excludeIds = seenStoryIds.toSet()
            )
            val story = storyProvider.story(request)
            if (story != null) {
                if (story.id in seenStoryIds) seenStoryIds.clear()
                seenStoryIds += story.id
            }
            _uiState.value = _uiState.value.copy(story = story, isLoading = false)
        }
    }

    private fun loadJoke(stage: GrowthStage, personality: PetPersonality) {
        loadJob?.cancel()
        _uiState.value = StoryPlayerUiState(
            isOpen = true,
            mode = StoryPlayerMode.JOKE,
            stage = stage,
            personality = personality,
            isLoading = true
        )
        loadJob = viewModelScope.launch {
            val request = JokeRequest(
                stage = stage,
                personality = personality,
                excludeIds = seenJokeIds.toSet()
            )
            val joke = storyProvider.joke(request)
            if (joke != null) {
                if (joke.id in seenJokeIds) seenJokeIds.clear()
                seenJokeIds += joke.id
            }
            _uiState.value = _uiState.value.copy(joke = joke, isLoading = false)
        }
    }
}
