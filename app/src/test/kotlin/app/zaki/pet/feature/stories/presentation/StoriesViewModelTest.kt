package app.zaki.pet.feature.stories.presentation

import androidx.lifecycle.viewModelScope
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.stories.data.OfflineStoryProvider
import app.zaki.pet.feature.stories.domain.OfflineStoryLibrary
import app.zaki.pet.feature.stories.domain.StoryCue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StoriesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var viewModel: StoriesViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = StoriesViewModel(storyProvider = OfflineStoryProvider())
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateIsClosedAndCalm() {
        val state = viewModel.uiState.value
        assertFalse(state.isOpen)
        assertEquals(StoryPlayerMode.STORY, state.mode)
        assertEquals(GrowthStage.BABY, state.stage)
        assertEquals(PetPersonality.FUNNY, state.personality)
        assertNull(state.story)
        assertNull(state.joke)
        assertEquals(0, state.pageIndex)
        assertFalse(state.isLoading)
        assertEquals(0, state.pageCount)
        assertEquals(StoryCue.CALM, state.currentCue)
    }

    @Test
    fun openStoryShowsLoadingThenSelectedStoryWithCuesPerPage() {
        viewModel.openStory(stage = GrowthStage.KID, personality = PetPersonality.SERIOUS)
        val loading = viewModel.uiState.value
        assertTrue(loading.isOpen)
        assertEquals(StoryPlayerMode.STORY, loading.mode)
        assertEquals(GrowthStage.KID, loading.stage)
        assertEquals(PetPersonality.SERIOUS, loading.personality)
        assertTrue(loading.isLoading)
        assertNull(loading.story)
        assertEquals(StoryCue.CALM, loading.currentCue)

        dispatcher.scheduler.runCurrent()
        val loaded = viewModel.uiState.value
        assertFalse(loaded.isLoading)
        assertEquals(OfflineStoryLibrary.STORY_KID_SERIOUS_ID, loaded.story?.id)
        assertEquals(3, loaded.pageCount)
        assertEquals(0, loaded.pageIndex)
        assertEquals(StoryCue.CALM, loaded.currentCue)
    }

    @Test
    fun nextPageAdvancesToLastPageAndStops() {
        viewModel.openStory(stage = GrowthStage.KID, personality = PetPersonality.SERIOUS)
        dispatcher.scheduler.runCurrent()

        viewModel.nextPage()
        assertEquals(1, viewModel.uiState.value.pageIndex)
        assertEquals(StoryCue.CURIOUS, viewModel.uiState.value.currentCue)

        viewModel.nextPage()
        assertEquals(2, viewModel.uiState.value.pageIndex)
        assertEquals(StoryCue.PROUD, viewModel.uiState.value.currentCue)

        viewModel.nextPage()
        assertEquals(2, viewModel.uiState.value.pageIndex)
    }

    @Test
    fun replayReturnsToFirstPageOnlyWhenOpenInStoryMode() {
        viewModel.replay()
        assertEquals(0, viewModel.uiState.value.pageIndex)
        assertFalse(viewModel.uiState.value.isOpen)

        viewModel.openStory(stage = GrowthStage.TEEN, personality = PetPersonality.FUNNY)
        dispatcher.scheduler.runCurrent()
        viewModel.nextPage()
        viewModel.nextPage()
        assertEquals(2, viewModel.uiState.value.pageIndex)

        viewModel.replay()
        assertEquals(0, viewModel.uiState.value.pageIndex)
        assertEquals(StoryCue.GIGGLY, viewModel.uiState.value.currentCue)

        viewModel.replay()
        assertEquals(0, viewModel.uiState.value.pageIndex)
    }

    @Test
    fun nextStoryCyclesThroughEveryBookAndResetsAtTheEnd() {
        viewModel.openStory(stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        dispatcher.scheduler.runCurrent()
        val firstId = requireNotNull(viewModel.uiState.value.story).id
        assertEquals(OfflineStoryLibrary.STORY_KID_FUNNY_ID, firstId)
        viewModel.nextPage()
        assertEquals(1, viewModel.uiState.value.pageIndex)

        viewModel.nextStory()
        assertEquals(0, viewModel.uiState.value.pageIndex)
        dispatcher.scheduler.runCurrent()

        val seen = mutableListOf(firstId, requireNotNull(viewModel.uiState.value.story).id)
        repeat(6) {
            viewModel.nextStory()
            dispatcher.scheduler.runCurrent()
            seen += requireNotNull(viewModel.uiState.value.story).id
        }
        assertEquals(8, seen.size)
        assertEquals(OfflineStoryLibrary.stories.map { story -> story.id }.toSet(), seen.toSet())

        viewModel.nextStory()
        dispatcher.scheduler.runCurrent()
        assertEquals(OfflineStoryLibrary.STORY_KID_FUNNY_ID, viewModel.uiState.value.story?.id)
    }

    @Test
    fun openJokeLoadsJokeAndHandlesNextJokeTiers() {
        viewModel.openJoke(stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        val loading = viewModel.uiState.value
        assertTrue(loading.isOpen)
        assertEquals(StoryPlayerMode.JOKE, loading.mode)
        assertTrue(loading.isLoading)
        assertNull(loading.joke)
        assertEquals(StoryCue.GIGGLY, loading.currentCue)

        dispatcher.scheduler.runCurrent()
        var state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(OfflineStoryLibrary.JOKE_KID_FUNNY_1_ID, state.joke?.id)
        assertEquals(StoryCue.GIGGLY, state.currentCue)

        viewModel.nextJoke()
        dispatcher.scheduler.runCurrent()
        state = viewModel.uiState.value
        assertEquals(OfflineStoryLibrary.JOKE_KID_FUNNY_2_ID, state.joke?.id)
        assertEquals(StoryCue.GIGGLY, state.currentCue)

        viewModel.nextJoke()
        dispatcher.scheduler.runCurrent()
        state = viewModel.uiState.value
        assertEquals(OfflineStoryLibrary.JOKE_KID_SERIOUS_1_ID, state.joke?.id)
        assertEquals(StoryCue.CURIOUS, state.currentCue)
    }

    @Test
    fun storyOnlyActionsAreIgnoredInJokeMode() {
        viewModel.openJoke(stage = GrowthStage.BABY, personality = PetPersonality.SERIOUS)
        dispatcher.scheduler.runCurrent()
        val loadedId = requireNotNull(viewModel.uiState.value.joke).id

        viewModel.nextPage()
        viewModel.replay()
        viewModel.nextStory()
        dispatcher.scheduler.runCurrent()

        val state = viewModel.uiState.value
        assertEquals(StoryPlayerMode.JOKE, state.mode)
        assertEquals(loadedId, state.joke?.id)
        assertEquals(0, state.pageIndex)

        viewModel.nextJoke()
        dispatcher.scheduler.runCurrent()
        assertEquals(
            OfflineStoryLibrary.JOKE_BABY_SERIOUS_2_ID,
            viewModel.uiState.value.joke?.id
        )
    }

    @Test
    fun openStorySwitchesModeAndClearsPreviousJoke() {
        viewModel.openJoke(stage = GrowthStage.BABY, personality = PetPersonality.FUNNY)
        dispatcher.scheduler.runCurrent()
        viewModel.openStory(stage = GrowthStage.ADULT, personality = PetPersonality.SERIOUS)
        dispatcher.scheduler.runCurrent()

        val state = viewModel.uiState.value
        assertEquals(StoryPlayerMode.STORY, state.mode)
        assertEquals(GrowthStage.ADULT, state.stage)
        assertEquals(PetPersonality.SERIOUS, state.personality)
        assertEquals(OfflineStoryLibrary.STORY_ADULT_SERIOUS_ID, state.story?.id)
        assertNull(state.joke)
        assertEquals(4, state.pageCount)
    }

    @Test
    fun closeResetsStateAndCancelsPendingLoad() {
        viewModel.openStory(stage = GrowthStage.BABY, personality = PetPersonality.FUNNY)
        viewModel.close()
        dispatcher.scheduler.runCurrent()

        val state = viewModel.uiState.value
        assertFalse(state.isOpen)
        assertEquals(StoryPlayerMode.STORY, state.mode)
        assertNull(state.story)
        assertFalse(state.isLoading)

        viewModel.openStory(stage = GrowthStage.BABY, personality = PetPersonality.FUNNY)
        dispatcher.scheduler.runCurrent()
        viewModel.close()
        assertEquals(StoryPlayerUiState(), viewModel.uiState.value)
    }
}
