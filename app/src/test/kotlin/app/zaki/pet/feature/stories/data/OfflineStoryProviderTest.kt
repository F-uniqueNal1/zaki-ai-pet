package app.zaki.pet.feature.stories.data

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.stories.domain.JokeContent
import app.zaki.pet.feature.stories.domain.JokeRequest
import app.zaki.pet.feature.stories.domain.OfflineStoryLibrary
import app.zaki.pet.feature.stories.domain.StoryContent
import app.zaki.pet.feature.stories.domain.StoryRequest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineStoryProviderTest {

    private val provider = OfflineStoryProvider()

    @Test
    fun storyReturnsExactMatchThenSameStageAndResetsAfterFullCycle() = runTest {
        val first = provider.story(StoryRequest(GrowthStage.KID, PetPersonality.SERIOUS))
        assertEquals(OfflineStoryLibrary.STORY_KID_SERIOUS_ID, first?.id)
        assertEquals(StoryContent.BuiltIn, first?.content)
        assertEquals(3, first?.pageCount)

        val second = provider.story(
            StoryRequest(
                stage = GrowthStage.KID,
                personality = PetPersonality.SERIOUS,
                excludeIds = setOf(OfflineStoryLibrary.STORY_KID_SERIOUS_ID)
            )
        )
        assertEquals(OfflineStoryLibrary.STORY_KID_FUNNY_ID, second?.id)

        val allIds = OfflineStoryLibrary.stories.map { story -> story.id }.toSet()
        val reset = provider.story(
            StoryRequest(
                stage = GrowthStage.KID,
                personality = PetPersonality.SERIOUS,
                excludeIds = allIds
            )
        )
        assertEquals(OfflineStoryLibrary.STORY_KID_SERIOUS_ID, reset?.id)
    }

    @Test
    fun jokeReturnsUnseenExactJokesBeforeFallingBackToStageOrPersonality() = runTest {
        val first = provider.joke(JokeRequest(GrowthStage.ADULT, PetPersonality.FUNNY))
        assertEquals(OfflineStoryLibrary.JOKE_ADULT_FUNNY_1_ID, first?.id)
        assertEquals(JokeContent.BuiltIn, first?.content)

        val second = provider.joke(
            JokeRequest(
                stage = GrowthStage.ADULT,
                personality = PetPersonality.FUNNY,
                excludeIds = setOf(OfflineStoryLibrary.JOKE_ADULT_FUNNY_1_ID)
            )
        )
        assertEquals(OfflineStoryLibrary.JOKE_ADULT_FUNNY_2_ID, second?.id)

        val adultExhausted = setOf(
            OfflineStoryLibrary.JOKE_ADULT_FUNNY_1_ID,
            OfflineStoryLibrary.JOKE_ADULT_FUNNY_2_ID
        )
        val fallbackStage = provider.joke(
            JokeRequest(
                stage = GrowthStage.ADULT,
                personality = PetPersonality.FUNNY,
                excludeIds = adultExhausted
            )
        )
        assertEquals(OfflineStoryLibrary.JOKE_ADULT_SERIOUS_1_ID, fallbackStage?.id)

        val adultAllExhausted = adultExhausted + setOf(
            OfflineStoryLibrary.JOKE_ADULT_SERIOUS_1_ID,
            OfflineStoryLibrary.JOKE_ADULT_SERIOUS_2_ID
        )
        val fallbackPersonality = provider.joke(
            JokeRequest(
                stage = GrowthStage.ADULT,
                personality = PetPersonality.FUNNY,
                excludeIds = adultAllExhausted
            )
        )
        assertEquals(OfflineStoryLibrary.JOKE_BABY_FUNNY_1_ID, fallbackPersonality?.id)
    }
}
