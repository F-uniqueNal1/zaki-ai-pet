package app.zaki.pet.feature.stories.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineStoryLibraryTest {

    @Test
    fun storiesCoverEveryStageAndPersonalityWithUniqueIds() {
        assertEquals(8, OfflineStoryLibrary.stories.size)
        assertEquals(8, OfflineStoryLibrary.stories.map { story -> story.id }.toSet().size)

        GrowthStage.entries.forEach { stage ->
            PetPersonality.entries.forEach { personality ->
                val matching = OfflineStoryLibrary.stories.filter { story ->
                    story.stage == stage && story.personality == personality
                }
                assertEquals(1, matching.size)
                val story = matching.single()
                assertEquals(StoryContent.BuiltIn, story.content)
                assertEquals(expectedPageCount(stage), story.pageCount)
                assertEquals(story.pageCount, story.cues.size)
                assertEquals(StoryCue.PROUD, story.cues.last())
                val firstCue = story.cues.first()
                assertTrue(
                    firstCue == StoryCue.EXCITED ||
                        firstCue == StoryCue.CALM ||
                        firstCue == StoryCue.GIGGLY
                )
            }
        }
    }

    @Test
    fun storiesAreLookupableById() {
        OfflineStoryLibrary.stories.forEach { story ->
            assertEquals(story, OfflineStoryLibrary.storyById(story.id))
        }
        assertNull(OfflineStoryLibrary.storyById("story_missing"))
    }

    @Test
    fun cueLookupFallsBackToCalmForOutOfRangePages() {
        val story = requireNotNull(OfflineStoryLibrary.storyById(OfflineStoryLibrary.STORY_KID_FUNNY_ID))
        assertEquals(StoryCue.EXCITED, story.cueAt(0))
        assertEquals(StoryCue.GIGGLY, story.cueAt(1))
        assertEquals(StoryCue.PROUD, story.cueAt(2))
        assertEquals(StoryCue.CALM, story.cueAt(3))
        assertEquals(StoryCue.CALM, story.cueAt(-1))
    }

    @Test
    fun jokesCoverEveryStageAndPersonalityTwice() {
        assertEquals(16, OfflineStoryLibrary.jokes.size)
        assertEquals(16, OfflineStoryLibrary.jokes.map { joke -> joke.id }.toSet().size)

        stagePersonalities.forEach { (stage, personality) ->
            val matching = OfflineStoryLibrary.jokes.filter { joke ->
                joke.stage == stage && joke.personality == personality
            }
            assertEquals(2, matching.size)
            matching.forEach { joke -> assertJokeMatches(joke, personality) }
        }
    }

    private fun assertJokeMatches(joke: Joke, personality: PetPersonality) {
        assertEquals(JokeContent.BuiltIn, joke.content)
        val expectedCue = if (personality == PetPersonality.FUNNY) {
            StoryCue.GIGGLY
        } else {
            StoryCue.CURIOUS
        }
        assertEquals(expectedCue, joke.cue)
    }

    @Test
    fun jokesAreLookupableById() {
        OfflineStoryLibrary.jokes.forEach { joke ->
            assertEquals(joke, OfflineStoryLibrary.jokeById(joke.id))
        }
        assertNull(OfflineStoryLibrary.jokeById("joke_missing"))
    }

    private val stagePersonalities: List<Pair<GrowthStage, PetPersonality>> =
        GrowthStage.entries.flatMap { stage ->
            PetPersonality.entries.map { personality -> stage to personality }
        }

    private fun expectedPageCount(stage: GrowthStage): Int = when (stage) {
        GrowthStage.BABY, GrowthStage.KID -> 3
        GrowthStage.TEEN, GrowthStage.ADULT -> 4
    }
}
