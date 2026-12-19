package app.zaki.pet.feature.stories.data

import app.zaki.pet.feature.ai.AiGateway
import app.zaki.pet.feature.ai.AiPolicy
import app.zaki.pet.feature.ai.AiStoryCue
import app.zaki.pet.feature.ai.AiStoryKind
import app.zaki.pet.feature.ai.AiStoryRequest
import app.zaki.pet.feature.ai.AiStoryResponse
import app.zaki.pet.feature.stories.domain.Joke
import app.zaki.pet.feature.stories.domain.JokeContent
import app.zaki.pet.feature.stories.domain.JokeRequest
import app.zaki.pet.feature.stories.domain.Story
import app.zaki.pet.feature.stories.domain.StoryContent
import app.zaki.pet.feature.stories.domain.StoryCue
import app.zaki.pet.feature.stories.domain.StoryCueRules
import app.zaki.pet.feature.stories.domain.StoryProvider
import app.zaki.pet.feature.stories.domain.StoryRequest
import javax.inject.Inject

/**
 * Uses the Worker AI gateway when Smart AI is active, and silently falls back to the
 * built-in [OfflineStoryProvider] in Classic Mode or on any network/validation failure.
 */
class OnlineStoryProvider @Inject constructor(
    private val aiGateway: AiGateway,
    private val aiPolicy: AiPolicy,
    private val offlineProvider: OfflineStoryProvider
) : StoryProvider {

    private val recentTitles = ArrayDeque<String>()

    override suspend fun story(request: StoryRequest): Story? {
        if (!aiPolicy.smartAiActive()) return offlineProvider.story(request)
        return requestOnlineStory(request) ?: offlineProvider.story(request)
    }

    override suspend fun joke(request: JokeRequest): Joke? {
        if (!aiPolicy.smartAiActive()) return offlineProvider.joke(request)
        return requestOnlineJoke(request) ?: offlineProvider.joke(request)
    }

    private suspend fun requestOnlineStory(request: StoryRequest): Story? {
        val response = aiGateway.story(
            AiStoryRequest(
                kind = AiStoryKind.STORY,
                language = aiPolicy.language(),
                stage = request.stage,
                personality = request.personality,
                excludeTitles = recentTitles.toList()
            )
        ) as? AiStoryResponse.Story
        val title = response?.title?.trim().orEmpty()
        val pages = response?.pages.orEmpty().map { page -> page.trim() }.filter { page -> page.isNotEmpty() }
        return if (title.isEmpty() || pages.isEmpty()) {
            null
        } else {
            recordTitle(title)
            Story(
                id = "ai_story_${title.hashCode()}",
                stage = request.stage,
                personality = request.personality,
                cues = StoryCueRules.normalize(
                    cues = response?.cues.orEmpty().map { cue -> cue.toDomain() },
                    pageCount = pages.size,
                    stage = request.stage,
                    personality = request.personality
                ),
                content = StoryContent.Generated(title = title, pages = pages)
            )
        }
    }

    private suspend fun requestOnlineJoke(request: JokeRequest): Joke? {
        val response = aiGateway.story(
            AiStoryRequest(
                kind = AiStoryKind.JOKE,
                language = aiPolicy.language(),
                stage = request.stage,
                personality = request.personality
            )
        ) as? AiStoryResponse.Joke
        val text = response?.text?.trim().orEmpty()
        return if (text.isEmpty()) {
            null
        } else {
            Joke(
                id = "ai_joke_${text.hashCode()}",
                stage = request.stage,
                personality = request.personality,
                cue = response?.cue?.toDomain() ?: StoryCue.CURIOUS,
                content = JokeContent.Generated(text = text)
            )
        }
    }

    private fun recordTitle(title: String) {
        recentTitles.remove(title)
        recentTitles.addLast(title)
        while (recentTitles.size > MAX_RECENT_TITLES) {
            recentTitles.removeFirst()
        }
    }

    private fun AiStoryCue.toDomain(): StoryCue = when (this) {
        AiStoryCue.CALM -> StoryCue.CALM
        AiStoryCue.GIGGLY -> StoryCue.GIGGLY
        AiStoryCue.EXCITED -> StoryCue.EXCITED
        AiStoryCue.CURIOUS -> StoryCue.CURIOUS
        AiStoryCue.PROUD -> StoryCue.PROUD
    }

    private companion object {
        const val MAX_RECENT_TITLES = 5
    }
}
