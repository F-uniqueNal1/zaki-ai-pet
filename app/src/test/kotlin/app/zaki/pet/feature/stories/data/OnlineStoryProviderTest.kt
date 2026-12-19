package app.zaki.pet.feature.stories.data

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiChatRequest
import app.zaki.pet.feature.ai.AiChatResponse
import app.zaki.pet.feature.ai.AiGateway
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.ai.AiPolicy
import app.zaki.pet.feature.ai.AiStoryCue
import app.zaki.pet.feature.ai.AiStoryKind
import app.zaki.pet.feature.ai.AiStoryRequest
import app.zaki.pet.feature.ai.AiStoryResponse
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.stories.domain.JokeContent
import app.zaki.pet.feature.stories.domain.JokeRequest
import app.zaki.pet.feature.stories.domain.StoryContent
import app.zaki.pet.feature.stories.domain.StoryCue
import app.zaki.pet.feature.stories.domain.StoryRequest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineStoryProviderTest {

    private val offlineProvider = OfflineStoryProvider()
    private val policy = FakeAiPolicy()
    private val gateway = FakeAiGateway()
    private val provider = OnlineStoryProvider(
        aiGateway = gateway,
        aiPolicy = policy,
        offlineProvider = offlineProvider
    )

    @Test
    fun smartAiOffFallsBackToOfflineWithoutCallingGateway() = runTest {
        policy.active = false
        val storyRequest = StoryRequest(stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        val jokeRequest = JokeRequest(stage = GrowthStage.KID, personality = PetPersonality.FUNNY)

        val story = provider.story(storyRequest)
        val joke = provider.joke(jokeRequest)

        assertEquals(offlineProvider.story(storyRequest), story)
        assertEquals(offlineProvider.joke(jokeRequest), joke)
        assertTrue(gateway.storyRequests.isEmpty())
    }

    @Test
    fun onlineStoryMapsGeneratedContentAndNormalizedCues() = runTest {
        policy.active = true
        policy.language = AiLanguage.AR
        gateway.storyResponse = AiStoryResponse.Story(
            title = "  Moon Garden  ",
            pages = listOf(" Punch one ", "", "Punch two", "Punch three"),
            cues = listOf(AiStoryCue.CALM),
            provider = "gemini",
            model = "flash"
        )

        val story = provider.story(
            StoryRequest(stage = GrowthStage.TEEN, personality = PetPersonality.SERIOUS)
        )

        assertNotNull(story)
        requireNotNull(story)
        assertTrue(story.id.startsWith("ai_story_"))
        assertEquals(GrowthStage.TEEN, story.stage)
        assertEquals(PetPersonality.SERIOUS, story.personality)
        assertEquals(3, story.pageCount)
        assertEquals(StoryCue.CALM, story.cueAt(0))
        assertEquals(StoryCue.PROUD, story.cueAt(2))
        val content = story.content as StoryContent.Generated
        assertEquals("Moon Garden", content.title)
        assertEquals(listOf("Punch one", "Punch two", "Punch three"), content.pages)

        val request = gateway.storyRequests.single()
        assertEquals(AiStoryKind.STORY, request.kind)
        assertEquals(AiLanguage.AR, request.language)
        assertEquals(GrowthStage.TEEN, request.stage)
        assertEquals(PetPersonality.SERIOUS, request.personality)
        assertTrue(request.excludeTitles.isEmpty())
    }

    @Test
    fun onlineStoryFailuresFallBackToOfflineSilently() = runTest {
        policy.active = true
        val request = StoryRequest(stage = GrowthStage.KID, personality = PetPersonality.FUNNY)
        val expected = offlineProvider.story(request)

        gateway.storyResponse = null
        assertEquals(expected, provider.story(request))

        gateway.storyResponse = AiStoryResponse.Story(
            title = "   ",
            pages = listOf("p"),
            cues = emptyList(),
            provider = "p",
            model = "m"
        )
        assertEquals(expected, provider.story(request))

        gateway.storyResponse = AiStoryResponse.Story(
            title = "No pages",
            pages = emptyList(),
            cues = emptyList(),
            provider = "p",
            model = "m"
        )
        assertEquals(expected, provider.story(request))

        gateway.storyResponse = AiStoryResponse.Joke(
            text = "wrong kind",
            cue = AiStoryCue.CALM,
            provider = "p",
            model = "m"
        )
        assertEquals(expected, provider.story(request))
    }

    @Test
    fun recentGeneratedTitlesAreExcludedNewestFive() = runTest {
        policy.active = true
        gateway.storyResponse = storyResponse(title = "Start")

        for (index in 0 until 6) {
            gateway.storyResponse = storyResponse(title = "Title $index")
            provider.story(StoryRequest(stage = GrowthStage.KID, personality = PetPersonality.FUNNY))
        }

        gateway.storyResponse = storyResponse(title = "Final")
        provider.story(StoryRequest(stage = GrowthStage.KID, personality = PetPersonality.FUNNY))

        val lastExclusions = gateway.storyRequests.last().excludeTitles
        assertEquals(
            listOf("Title 1", "Title 2", "Title 3", "Title 4", "Title 5"),
            lastExclusions
        )
    }

    @Test
    fun onlineJokeMapsGeneratedTextAndFallsBackOnFailure() = runTest {
        policy.active = true
        policy.language = AiLanguage.EN
        val request = JokeRequest(stage = GrowthStage.BABY, personality = PetPersonality.SERIOUS)
        gateway.storyResponse = AiStoryResponse.Joke(
            text = "  Knock knock!  ",
            cue = AiStoryCue.GIGGLY,
            provider = "groq",
            model = "m"
        )

        val joke = provider.joke(request)

        assertNotNull(joke)
        requireNotNull(joke)
        assertTrue(joke.id.startsWith("ai_joke_"))
        assertEquals(StoryCue.GIGGLY, joke.cue)
        assertEquals(GrowthStage.BABY, joke.stage)
        assertEquals(PetPersonality.SERIOUS, joke.personality)
        assertEquals("Knock knock!", (joke.content as JokeContent.Generated).text)
        val sent = gateway.storyRequests.single()
        assertEquals(AiStoryKind.JOKE, sent.kind)
        assertEquals(GrowthStage.BABY, sent.stage)

        gateway.storyResponse = null
        assertEquals(offlineProvider.joke(request), provider.joke(request))

        gateway.storyResponse = AiStoryResponse.Joke(
            text = "   ",
            cue = AiStoryCue.GIGGLY,
            provider = "groq",
            model = "m"
        )
        assertEquals(offlineProvider.joke(request), provider.joke(request))
    }

    private fun storyResponse(title: String) = AiStoryResponse.Story(
        title = title,
        pages = listOf("Page one", "Page two", "Page three"),
        cues = listOf(AiStoryCue.EXCITED),
        provider = "worker",
        model = "m"
    )

    private class FakeAiPolicy(var active: Boolean = true, var language: AiLanguage = AiLanguage.EN) : AiPolicy {
        override suspend fun smartAiActive(): Boolean = active

        override suspend fun language(): AiLanguage = language
    }

    private class FakeAiGateway : AiGateway {
        var storyResponse: AiStoryResponse? = null
        val storyRequests = mutableListOf<AiStoryRequest>()

        override suspend fun chat(request: AiChatRequest): AiChatResponse? = null

        override suspend fun story(request: AiStoryRequest): AiStoryResponse? {
            storyRequests += request
            return storyResponse
        }
    }
}
