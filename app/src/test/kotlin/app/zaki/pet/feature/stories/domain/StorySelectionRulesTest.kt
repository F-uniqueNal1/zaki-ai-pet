package app.zaki.pet.feature.stories.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StorySelectionRulesTest {

    private val exact = story("exact", GrowthStage.KID, PetPersonality.FUNNY)
    private val sameStage = story("stage", GrowthStage.KID, PetPersonality.SERIOUS)
    private val samePersonality = story("personality", GrowthStage.BABY, PetPersonality.FUNNY)
    private val unrelated = story("unrelated", GrowthStage.ADULT, PetPersonality.SERIOUS)

    @Test
    fun storySelectionPrefersExactMatchOverSameStage() {
        val stories = listOf(sameStage, unrelated, exact)
        val request = StoryRequest(stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        assertEquals(exact, StorySelectionRules.selectStory(stories, request))
    }

    @Test
    fun storySelectionFallsBackThroughTiersInOrder() {
        val stories = listOf(unrelated, samePersonality, sameStage, exact)
        val request = StoryRequest(GrowthStage.KID, PetPersonality.FUNNY)

        assertEquals(
            exact,
            StorySelectionRules.selectStory(stories, request.copy(excludeIds = emptySet()))
        )
        assertEquals(
            sameStage,
            StorySelectionRules.selectStory(stories, request.copy(excludeIds = setOf(exact.id)))
        )
        assertEquals(
            samePersonality,
            StorySelectionRules.selectStory(
                stories,
                request.copy(excludeIds = setOf(exact.id, sameStage.id))
            )
        )
        assertEquals(
            unrelated,
            StorySelectionRules.selectStory(
                stories,
                request.copy(excludeIds = setOf(exact.id, sameStage.id, samePersonality.id))
            )
        )
    }

    @Test
    fun storySelectionResetsCycleWhenEveryCandidateIsExcluded() {
        val stories = listOf(unrelated, samePersonality, sameStage, exact)
        val allExcluded = stories.map { story -> story.id }.toSet()
        val request = StoryRequest(
            stage = GrowthStage.KID,
            personality = PetPersonality.FUNNY,
            excludeIds = allExcluded
        )
        assertEquals(exact, StorySelectionRules.selectStory(stories, request))
    }

    @Test
    fun storyCycleResetFallsBackToStageWhenExactIsMissing() {
        val stories = listOf(unrelated, samePersonality, sameStage)
        val request = StoryRequest(
            stage = GrowthStage.KID,
            personality = PetPersonality.FUNNY,
            excludeIds = stories.map { story -> story.id }.toSet()
        )
        assertEquals(sameStage, StorySelectionRules.selectStory(stories, request))
    }

    @Test
    fun storySelectionReturnsNullForEmptyLibrary() {
        val request = StoryRequest(stage = GrowthStage.BABY, personality = PetPersonality.FUNNY)
        assertNull(StorySelectionRules.selectStory(emptyList(), request))
    }

    @Test
    fun jokeSelectionPrefersUnseenExactJokesThenFallsBack() {
        val firstExact = joke("exact_1", GrowthStage.KID, PetPersonality.FUNNY)
        val secondExact = joke("exact_2", GrowthStage.KID, PetPersonality.FUNNY)
        val stage = joke("stage", GrowthStage.KID, PetPersonality.SERIOUS)
        val personality = joke("personality", GrowthStage.ADULT, PetPersonality.FUNNY)
        val generic = joke("generic", GrowthStage.BABY, PetPersonality.SERIOUS)
        val jokes = listOf(generic, personality, firstExact, stage, secondExact)
        val request = JokeRequest(GrowthStage.KID, PetPersonality.FUNNY)

        assertEquals(firstExact, StorySelectionRules.selectJoke(jokes, request))
        assertEquals(
            secondExact,
            StorySelectionRules.selectJoke(jokes, request.copy(excludeIds = setOf(firstExact.id)))
        )
        assertEquals(
            stage,
            StorySelectionRules.selectJoke(
                jokes,
                request.copy(excludeIds = setOf(firstExact.id, secondExact.id))
            )
        )
        assertEquals(
            personality,
            StorySelectionRules.selectJoke(
                jokes,
                request.copy(excludeIds = setOf(firstExact.id, secondExact.id, stage.id))
            )
        )
        assertEquals(
            generic,
            StorySelectionRules.selectJoke(
                jokes,
                request.copy(excludeIds = setOf(firstExact.id, secondExact.id, stage.id, personality.id))
            )
        )
    }

    @Test
    fun jokeSelectionResetsCycleWhenEveryJokeIsExcluded() {
        val jokes = listOf(
            joke("exact_1", GrowthStage.KID, PetPersonality.FUNNY),
            joke("exact_2", GrowthStage.KID, PetPersonality.FUNNY),
            joke("stage", GrowthStage.KID, PetPersonality.SERIOUS)
        )
        val request = JokeRequest(
            stage = GrowthStage.KID,
            personality = PetPersonality.FUNNY,
            excludeIds = jokes.map { joke -> joke.id }.toSet()
        )
        assertEquals(jokes.first(), StorySelectionRules.selectJoke(jokes, request))
    }

    @Test
    fun jokeSelectionReturnsNullForEmptyLibrary() {
        val request = JokeRequest(GrowthStage.ADULT, PetPersonality.SERIOUS)
        assertNull(StorySelectionRules.selectJoke(emptyList(), request))
    }

    private fun story(id: String, stage: GrowthStage, personality: PetPersonality): Story = Story(
        id = id,
        stage = stage,
        personality = personality,
        cues = listOf(StoryCue.CALM)
    )

    private fun joke(id: String, stage: GrowthStage, personality: PetPersonality): Joke = Joke(
        id = id,
        stage = stage,
        personality = personality,
        cue = StoryCue.GIGGLY
    )
}
