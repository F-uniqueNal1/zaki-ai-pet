package app.zaki.pet.feature.stories.data

import app.zaki.pet.feature.stories.domain.Joke
import app.zaki.pet.feature.stories.domain.JokeRequest
import app.zaki.pet.feature.stories.domain.OfflineStoryLibrary
import app.zaki.pet.feature.stories.domain.Story
import app.zaki.pet.feature.stories.domain.StoryProvider
import app.zaki.pet.feature.stories.domain.StoryRequest
import app.zaki.pet.feature.stories.domain.StorySelectionRules
import javax.inject.Inject

class OfflineStoryProvider @Inject constructor() : StoryProvider {

    override suspend fun story(request: StoryRequest): Story? =
        StorySelectionRules.selectStory(stories = OfflineStoryLibrary.stories, request = request)

    override suspend fun joke(request: JokeRequest): Joke? =
        StorySelectionRules.selectJoke(jokes = OfflineStoryLibrary.jokes, request = request)
}
